# COMP1786 Event Manager

CW1 coursework project: an offline-first Android admin app, a companion .NET MAUI
user app, and the FastAPI cloud service they share.

## Structure

```
cw1-admin-android/      Native Android admin app (Java) + FastAPI backend
  app/                  Android app (events, sessions, sync, filter, export)
  backend/              Cloud API (FastAPI, SQLite)
cw1-user-hybrid/        .NET MAUI user app (event list, search, favourites, detail)
exercise1-bmi/          BMI calculator exercise
exercise2-event-manager Event manager exercise (native Android)
exercise3-event-persistence  Event persistence exercise (native Android)
screenshots/            Captured app screens used in the report
```

## Requirements

* JDK 17+ for the Android Gradle builds
* Android SDK Platform 34 and Build-Tools 34+
* .NET SDK 10 with the `maui-android` workload for the MAUI app
* Python 3 with `fastapi` and `uvicorn` for the backend

## Build and run

Admin app:

```bash
cd cw1-admin-android
./gradlew :app:assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

The app talks to `http://10.0.2.2:8000/` by default (Android emulator -> host
loopback). Change the URL in **Settings** for a physical device.

Backend:

```bash
cd cw1-admin-android/backend
python3 -m uvicorn main:app --host 0.0.0.0 --port 8000
```

The service stores events and sessions in SQLite (`backend/cloud.db`, created
automatically) and implements the endpoints used by both apps:
`/api/health`, `/api/events`, `/api/events/{id}`, `POST /api/sync`,
`DELETE /api/events/{id}`, `/api/exchange?since=` and `/api/exports?event_id=`.

MAUI user app:

```bash
cd cw1-user-hybrid
dotnet build -f net10.0-android -c Debug
dotnet build -t:Run -f net10.0-android -c Debug
```

## Notes

* The source is comment-free and uses English strings only.
* The admin app stores events locally (Room) and syncs unsynced rows to the
  cloud with a last-write-wins merge; deleting an event also removes its
  sessions and records a tombstone so the deletion propagates.
* The MAUI app reads the same cloud API and supports search, favourites and
  event details with their sessions.
* Captured screens are in `screenshots/`.


the link to the video is here : https://drive.google.com/file/d/1gLR3uhDe2zZTXatbIAS5ReaqhbCCd3-H/view?usp=sharing
