"""Reference cloud API for the CW1 Event Manager admin app.

Endpoints used by the Android client (Retrofit):

    POST   /api/sync          upload unsynced events/sessions, pull everything back
    GET    /api/events        list every event with its sessions
    GET    /api/events/{id}   one event with its sessions
    DELETE /api/events/{id}   delete an event (and its sessions)
    GET    /api/exchange      changes since an ISO timestamp (multi-device pull)
    GET    /api/exports       CSV export of one event
    GET    /api/health

The database is SQLite and lives in ./cloud.db so the server restarts keep data.
"""

import csv
import io
import sqlite3
from datetime import datetime, timezone

from fastapi import FastAPI, HTTPException, Query
from pydantic import BaseModel, Field

DB_PATH = "cloud.db"

app = FastAPI(title="CW1 Event Manager Cloud API", version="1.0")

EVENT_FIELDS = [
    "id", "clientId", "name", "date", "location", "organiser", "description",
    "email", "phone", "type", "updatedAt", "sessions",
]


class SessionIn(BaseModel):
    id: int = 0
    clientId: str = ""
    eventId: int = 0
    name: str = ""
    time: str = ""
    speaker: str = ""
    room: str = ""
    type: str = ""
    description: str = ""
    updatedAt: int = 0


class EventIn(BaseModel):
    id: int = 0
    clientId: str = ""
    name: str = ""
    date: str = ""
    location: str = ""
    organiser: str = ""
    description: str = ""
    email: str = ""
    phone: str = ""
    type: str = ""
    updatedAt: int = 0
    sessions: list[SessionIn] = Field(default_factory=list)


class SyncIn(BaseModel):
    events: list[EventIn] = Field(default_factory=list)
    sessions: list[SessionIn] = Field(default_factory=list)


def connect() -> sqlite3.Connection:
    conn = sqlite3.connect(DB_PATH)
    conn.row_factory = sqlite3.Row
    return conn


def init_db() -> None:
    with connect() as conn:
        conn.executescript(
            """
            CREATE TABLE IF NOT EXISTS events (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                client_id TEXT UNIQUE NOT NULL,
                name TEXT NOT NULL DEFAULT '',
                date TEXT NOT NULL DEFAULT '',
                location TEXT NOT NULL DEFAULT '',
                organiser TEXT NOT NULL DEFAULT '',
                description TEXT NOT NULL DEFAULT '',
                email TEXT NOT NULL DEFAULT '',
                phone TEXT NOT NULL DEFAULT '',
                type TEXT NOT NULL DEFAULT '',
                updated_at INTEGER NOT NULL DEFAULT 0
            );
            CREATE TABLE IF NOT EXISTS sessions (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                client_id TEXT UNIQUE NOT NULL,
                event_id INTEGER NOT NULL DEFAULT 0,
                name TEXT NOT NULL DEFAULT '',
                time TEXT NOT NULL DEFAULT '',
                speaker TEXT NOT NULL DEFAULT '',
                room TEXT NOT NULL DEFAULT '',
                type TEXT NOT NULL DEFAULT '',
                description TEXT NOT NULL DEFAULT '',
                updated_at INTEGER NOT NULL DEFAULT 0
            );
            CREATE INDEX IF NOT EXISTS idx_sessions_event ON sessions(event_id);
            """
        )


init_db()


def event_to_dict(row: sqlite3.Row) -> dict:
    with connect() as conn:
        sessions = conn.execute(
            "SELECT * FROM sessions WHERE event_id = ? ORDER BY time, name", (row["id"],)
        ).fetchall()
    event = {field: row[field] for field in EVENT_FIELDS if field in row.keys()}
    event["id"] = row["id"]
    event["sessions"] = [session_to_dict(s, event["id"]) for s in sessions]
    return event


def session_to_dict(row: sqlite3.Row, event_id: int) -> dict:
    return {
        "id": row["id"],
        "clientId": row["client_id"],
        "eventId": event_id,
        "name": row["name"],
        "time": row["time"],
        "speaker": row["speaker"],
        "room": row["room"],
        "type": row["type"],
        "description": row["description"],
        "updatedAt": row["updated_at"],
    }


def all_events() -> list[dict]:
    with connect() as conn:
        rows = conn.execute("SELECT * FROM events ORDER BY date, name").fetchall()
    return [event_to_dict(row) for row in rows]


def upsert_event(conn: sqlite3.Connection, event: EventIn) -> dict:
    """Insert or update by client id. The newest updatedAt wins, so retries are safe."""
    existing = conn.execute(
        "SELECT * FROM events WHERE client_id = ?", (event.clientId,)
    ).fetchone()
    if existing is None:
        cur = conn.execute(
            """INSERT INTO events (client_id, name, date, location, organiser, description,
                                   email, phone, type, updated_at)
               VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)""",
            (event.clientId, event.name, event.date, event.location, event.organiser,
             event.description, event.email, event.phone, event.type, event.updatedAt),
        )
        server_id = cur.lastrowid
    elif event.updatedAt >= existing["updated_at"]:
        conn.execute(
            """UPDATE events SET name=?, date=?, location=?, organiser=?, description=?,
                                   email=?, phone=?, type=?, updated_at=?
               WHERE id=?""",
            (event.name, event.date, event.location, event.organiser, event.description,
             event.email, event.phone, event.type, event.updatedAt, existing["id"]),
        )
        server_id = existing["id"]
    else:
        server_id = existing["id"]

                                                                           
    conn.execute("DELETE FROM sessions WHERE event_id = ?", (server_id,))
    for session in event.sessions:
        upsert_session(conn, session, server_id)

    return {"id": server_id, "clientId": event.clientId}


def upsert_session(conn: sqlite3.Connection, session: SessionIn, event_id: int) -> None:
    existing = conn.execute(
        "SELECT * FROM sessions WHERE client_id = ?", (session.clientId,)
    ).fetchone()
    if existing is None:
        conn.execute(
            """INSERT INTO sessions (client_id, event_id, name, time, speaker, room, type,
                                     description, updated_at)
               VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)""",
            (session.clientId, event_id, session.name, session.time, session.speaker,
             session.room, session.type, session.description, session.updatedAt),
        )
    elif session.updatedAt >= existing["updated_at"]:
        conn.execute(
            """UPDATE sessions SET event_id=?, name=?, time=?, speaker=?, room=?, type=?,
                                   description=?, updated_at=? WHERE id=?""",
            (event_id, session.name, session.time, session.speaker, session.room,
             session.type, session.description, session.updatedAt, existing["id"]),
        )


@app.get("/api/health")
def health():
    return {"status": "ok", "time": datetime.now(timezone.utc).isoformat()}


@app.post("/api/sync")
def sync(payload: SyncIn):
    """Upload everything the client still has unsynced, then return the full cloud state."""
    with connect() as conn:
        for event in payload.events:
            if not event.clientId:
                raise HTTPException(status_code=422, detail="event.clientId is required")
            upsert_event(conn, event)
                                                                                     
                                                                   
        if payload.sessions:
            for session in payload.sessions:
                existing_parent = conn.execute(
                    "SELECT id FROM events WHERE id = ?", (session.eventId,)
                ).fetchone()
                if existing_parent is not None:
                    upsert_session(conn, session, existing_parent["id"])
        conn.commit()
    return {"events": all_events()}


@app.get("/api/events")
def list_events():
    return {"events": all_events()}


@app.get("/api/events/{event_id}")
def get_event(event_id: int):
    with connect() as conn:
        row = conn.execute("SELECT * FROM events WHERE id = ?", (event_id,)).fetchone()
    if row is None:
        raise HTTPException(status_code=404, detail="event not found")
    return event_to_dict(row)


@app.delete("/api/events/{event_id}")
def delete_event(event_id: int):
    with connect() as conn:
        row = conn.execute("SELECT client_id FROM events WHERE id = ?", (event_id,)).fetchone()
        if row is None:
            raise HTTPException(status_code=404, detail="event not found")
        conn.execute("DELETE FROM sessions WHERE event_id = ?", (event_id,))
        conn.execute("DELETE FROM events WHERE id = ?", (event_id,))
        conn.commit()
    return {"deleted": event_id}


@app.get("/api/exchange")
def exchange(since: str = Query("", description="ISO-8601 timestamp")):
    """Return every event touched after `since` (used to pull a second device)."""
    with connect() as conn:
        rows = conn.execute("SELECT * FROM events").fetchall()
    events = []
    for row in rows:
        if since:
            if datetime.fromisoformat(since.replace("Z", "+00:00")).timestamp() >= row["updated_at"]:
                continue
        events.append(event_to_dict(row))
    return {"events": events, "updatedAt": int(datetime.now(timezone.utc).timestamp())}


@app.get("/api/exports")
def export_event(event_id: int = Query(..., description="Server event id")):
    event = None
    with connect() as conn:
        row = conn.execute("SELECT * FROM events WHERE id = ?", (event_id,)).fetchone()
        if row is None:
            raise HTTPException(status_code=404, detail="event not found")
        sessions = conn.execute(
            "SELECT * FROM sessions WHERE event_id = ? ORDER BY time, name", (event_id,)
        ).fetchall()
    event = event_to_dict(row)
    buffer = io.StringIO()
    writer = csv.writer(buffer)
    writer.writerow(["field", "value"])
    for key in ["clientId", "name", "date", "location", "organiser", "description",
                "email", "phone", "type", "updatedAt"]:
        writer.writerow([key, event.get(key, "")])
    writer.writerow([])
    writer.writerow(["sessionId", "name", "time", "speaker", "room", "type", "description"])
    for session in event["sessions"]:
        writer.writerow([session["id"], session["name"], session["time"], session["speaker"],
                         session["room"], session["type"], session["description"]])
    return {
        "filename": f"event-{event_id}.csv",
        "content": buffer.getvalue(),
        "contentType": "text/csv",
    }


if __name__ == "__main__":
    import uvicorn

    uvicorn.run(app, host="127.0.0.1", port=8000)