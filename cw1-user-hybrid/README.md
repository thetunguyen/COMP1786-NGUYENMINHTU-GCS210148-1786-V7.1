# CW1 Event Manager — User app (.NET MAUI, hybrid)

Part II (features g + h) of COMP1786: a cross-platform user app that connects to the same
cloud API as the Android admin app. It lists available events, searches them, shows event
details with sessions, and lets users favourite events for quick access.

Favourites are stored locally (Preferences); the event list is cached only for the duration of
the app session and refreshed from the cloud on start and on pull-to-refresh.

## Features

* List events from the cloud API (`GET /api/events`), sorted by date.
* Search by name, date (ISO or DD/MM/YYYY) or organiser.
* Detail screen with the event fields and its sessions (name, time, speaker, room, type).
* Favourite/unfavourite events (star) — persisted locally; the counter shows how many
  favourites are saved and how many are visible.
* Pull-to-refresh and a readable error state when the cloud is unreachable.

## Build and run

Requirements: the .NET 10 SDK with the `maui-android` workload and an Android SDK (API 36).

```bash
cd cw1-user-hybrid
export ANDROID_HOME=/opt/android-sdk
export JAVA_HOME=/usr/lib/jvm/java-17-openjdk
dotnet build -f net10.0-android -c Debug
```

In this workspace the user SDK with the MAUI workload is at `~/.dotnet10/dotnet`:

```bash
~/.dotnet10/dotnet build -f net10.0-android -c Debug
adb install -r bin/Debug/net10.0-android/com.companyname.eventuserapp.apk
```

On an Android emulator the API base URL is `http://10.0.2.2:8000/` (host loopback). On a
physical device, set `ServerConfig.DefaultBaseUrl` to your machine's LAN address and make sure
the backend is reachable (`/api/health`).

The backend is the FastAPI service in `../cw1-admin-android/backend/main.py`; start it with:

```bash
cd ../cw1-admin-android/backend
python3 -m uvicorn main:app --host 0.0.0.0 --port 8000
```

## Project structure

```
Models/        Event and Session DTOs matching the cloud API
Services/      EventApi (HttpClient + JSON) and ServerConfig
Views/         EventDetailPage (event details + session list)
MainPage.xaml(.cs)   event list, search, refresh, favourites
MauiProgram.cs       DI registration (HttpClient, EventApi, pages)
```

## Notes

* The app uses `System.Text.Json` with case-insensitive property matching, so it works with the
  camelCase payloads returned by the backend.
* Debug build only; the signed/unsigned APK path is
  `bin/Debug/net10.0-android/com.companyname.eventuserapp.apk`.