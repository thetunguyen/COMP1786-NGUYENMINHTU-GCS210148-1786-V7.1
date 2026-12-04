# CW1 Event Manager — Admin app (Android native, Java)

Part A of the COMP1786 coursework: a native Android admin app for creating and managing
events and their sessions, with offline-first storage, cloud sync and schedule export.

The companion **user app** is in `../cw1-user-hybrid` (.NET MAUI), and the **cloud API** used
by both apps is the FastAPI service in `backend/`.

## Features (mapped to the spec)

| Spec | Implementation |
| --- | --- |
| a) Event fields + validation + confirmation | Event description, contact email and contact phone; required-field, date (DD/MM/YYYY), email and phone validation; duplicate name+date check; review screen before saving; edit from the review screen |
| b) Sessions | Full session CRUD (name, time, speaker, room, type, description) with auto-generated local IDs |
| c) Event <-> sessions | Sessions shown inside the event detail screen with a count; deleting an event deletes its sessions and records a tombstone so the deletion propagates to the cloud |
| d) Search | Live search by name/description, plus advanced filters (date range, type, organiser) |
| e) Cloud upload | Retrofit sync of unsynced events/sessions with WorkManager backoff, connectivity checks, retry/alert states and a last-sync indicator |
| f) Extra | iCalendar (.ics) export of the event schedule shared via FileProvider; cloud URL settings (UI follows the system day/night theme) |

Additional behaviour: `synced` flag per row, UUID `clientId` as the idempotent sync key,
last-write-wins conflict resolution with the server, and a confirmation step before every save.

## Requirements

* JDK 17+ (the project is compiled with Java 17)
* Android SDK Platform 34, Build-Tools 34+
* Android Studio or the command-line tools (the checked-in Gradle wrapper is used)

## Build and run

```bash
cd cw1-admin-android
./gradlew :app:assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

The app talks to `http://10.0.2.2:8000/` by default (Android emulator -> host loopback).
Change the URL in **Settings** if you run the backend elsewhere or use a physical device
(replace `10.0.2.2` with the host LAN address).

### Backend

```bash
cd backend
python3 -m uvicorn main:app --host 0.0.0.0 --port 8000
```

The reference service stores events and sessions in SQLite (`backend/cloud.db`, created
automatically) and implements the endpoints the app uses:

| Method | Path | Purpose |
| --- | --- | --- |
| POST | `/api/sync` | Upload unsynced events (with their sessions) and return the full cloud state |
| GET | `/api/events` | List every event with sessions |
| GET | `/api/events/{id}` | One event with sessions |
| DELETE | `/api/events/{id}` | Delete an event and its sessions |
| GET | `/api/exchange?since=` | Changes since an ISO timestamp (multi-device pull) |
| GET | `/api/exports?event_id=` | CSV export of one event |
| GET | `/api/health` | Health check |

Run the backend before the first sync; without it the app keeps working offline and retries
when connectivity returns (WorkManager).

## Project structure

```
app/src/main/java/com/coursework1786/eventmanager/
├── data/        Room entities, DAOs, database, repositories, filters
├── sync/        Retrofit DTOs, cloud client, sync worker/scheduler/manager
├── ui/          MainActivity, list/detail fragments, adapters, edit/review dialogs, filter/settings
└── util/        Dates, validation, iCalendar export, file sharing
backend/         FastAPI reference cloud API (SQLite)
app/build/outputs/apk/debug/app-debug.apk   debug build produced by assembleDebug
```

## Notes

* All UI text is English (the existing exercise apps use Vietnamese and were not modified).
* Dates are stored in SQLite as ISO-8601 `yyyy-MM-dd` and shown/edited as `DD/MM/YYYY`.
* The APK is a debug build and is not signed for distribution.