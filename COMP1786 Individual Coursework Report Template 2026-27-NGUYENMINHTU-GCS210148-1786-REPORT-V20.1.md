# COMP1786 – Mobile Application Design and Development Report

**Individual Coursework – Term 1, 2026/27**

| | |
|---|---|
| Your name | NGUYEN MINH TU |
| Your Student ID | GCS210148 |

## Brief statement of features you have implemented (2%)

This report describes the individual coursework submission for COMP1786: an Android native admin/event-management app (Java, Room, WorkManager and Retrofit), a small FastAPI/SQLite cloud backend, and a .NET MAUI user-facing app (C#/XAML). The Android app was built incrementally from the three lab exercises (BMI calculation, an in-memory event manager, and a Room-persistent version) and then extended with the coursework requirements: richer event data and validation, full session management, event-session relationships and cascade deletion, search and filtering, cloud synchronisation with retry and offline handling, an iCalendar export, and a hybrid MAUI app that lists and searches events, opens event details and keeps a local set of favourites. The implementations were checked with clean Gradle builds and by exercising the backend API with real requests; runtime testing on a physical device or emulator is recorded as a limitation in Section 3 rather than assumed.

| Feature | Status | Your Comments |
|---|---|---|
| A. Enhanced Event management | Fully completed | The event form collects name, date, time, location, organiser, type, description and contact email and phone. Email is checked with Patterns.EMAIL_ADDRESS and the phone with a 7-15 digit rule, dates are entered as DD/MM/YYYY and stored as ISO-8601, duplicate name+date is rejected before the review step, and the review/confirmation panel is shown before a new event is saved or an existing one edited. The app uses Material 3 widgets and a consistent list/detail flow. |
| B. Session management | Fully completed | The app supports full CRUD for sessions: add, edit and delete a session, with the list on the event detail screen. Fields are session name, time, speaker, room, type and description; each session is tied to its parent event, and deleting the event also deletes its sessions (Room foreign-key cascade plus an explicit delete in the repository). Session validation requires a name and time. |
| C. Event-session linking and cascade | Fully completed | The event detail screen shows the event's sessions and a count. Deleting an event removes its sessions locally and records a tombstone on the cloud so the deletion converges; the sync layer treats a server-side removal of a synced event as a remote delete and keeps the local deletion. |
| D. Search and filtering | Fully completed | The event list searches by name and description as the user types, and the advanced filter dialog adds date range, event type and organiser. The event detail screen has a session search box that filters sessions by name and description. The list shows a result count and distinct empty-search messages, so a filtered-out view is not mistaken for an empty database. |
| E. Cloud upload and sync | Fully completed (implementation and API verified; not on device) | The app uses Retrofit against the FastAPI backend and WorkManager for periodic and on-demand sync. Rows carry a client id and a server id, unsynced rows are queued, a connectivity check returns a retryable error when offline, and successful creates/updates are marked synced. Remote deletions are detected and recorded as tombstones. The backend exposes health, sync, list, exchange and export endpoints; these were exercised with create, update, list, delete and export requests. |
| F. Additional features | Partially completed | One additional feature is implemented: the schedule can be exported as an iCalendar (.ics) file and shared through the Android share sheet using a FileProvider. A settings dialog lets the user point the app at a server URL. Optional extras such as camera capture, geolocation and QR codes were not implemented, so the additional-features requirement is only partly met. |
| G. Hybrid app | Fully completed | A .NET MAUI app in C#/XAML lists events from the cloud, searches by name, date and organiser, opens an event detail screen with its sessions, and supports pull-to-refresh with error and empty states. It builds cleanly and is presented as the user-facing companion to the admin app. |
| H. Favourites | Partially completed | Events can be starred from the hybrid list; the starred ids are persisted in Preferences, a star is shown on each row and the count is displayed. There is no favourites-only filter or list, so the 'quick access' part of the requirement is only partly met. |

## SECTION 2 - REFLECTION (4%)

This project started from three small exercises and grew into two applications plus a backend. The most useful lesson was to build from the simplest working version upwards. Exercise 1 forced me to separate calculation from input validation; Exercise 2 showed how an in-memory repository becomes a real list with adapters and state; Exercise 3 introduced Room, and the DAO/entity split made the data layer cleaner and replaced direct file handling. When the coursework required cloud sync, I reused that layering: the UI kept calling repositories, and a repository could add a remote source without changing the screens. That separation has been useful beyond this coursework.

The hardest part was deciding what 'synced' means. I kept a client-side UUID and a server id, marked each row unsynced until the server confirmed it, and used WorkManager so a failed sync retries when connectivity returns rather than blocking the UI. Deletes were the subtle case: removing a row locally is easy, but the server must know about it, so I used tombstones and a sync endpoint that replaces an event's session set. The same code path then had to handle create, update, remote delete and local delete, and I spent more time on those states than on the happy path. Those cases are where the design holds or falls apart.

What went well was incremental checking: each layer was built before the next, and the API was exercised with real requests before the app depended on it. What I would improve is runtime testing: my environment could not boot an emulator, so I verified builds and API behaviour but did not walk every screen on a device. I would also add automated tests for the validator and sync state machine, and a favourites-only view, which the hybrid app still lacks. Overall, the project taught me that the interface is the easy part; reliable local state, conflict handling and clear error messages are what make an app usable. With another week I would start with a device test plan and a test checklist.

## SECTION 3 - EVALUATION (10%)

The evaluation below is based on the code as it stands and on the checks I could actually run. It is deliberately specific about what was verified and what was not.

**i. Human computer interaction**

The admin app is oriented around data entry and review. The event form collects the required fields, validates them inline, and then shows a review/confirmation screen before saving, which reduces the chance of an accidental or incomplete write. The list uses one search field plus an advanced filter, so the common search is immediate while the less common filters do not crowd the screen. The detail screen separates event information from session management, with a session search and a count, which keeps a long session list scannable. Errors are keyed to the field that owns the message, and deletions require a confirmation dialog that names the item. That is a reasonable flow for an internal tool, but it is not the same as a finished consumer product.

The hybrid app is simpler: a list, a search box, a detail screen and a star on each row. It handles empty results and load errors with a message, which is better than a blank screen, but it has no favourites-only view and no offline indication beyond the load error. The advanced filter dialog adds a second screen for a task that could often be one search. Accessibility was not systematically tested: content descriptions, contrast and touch targets were not checked with TalkBack or the Android accessibility scanner, and the screens were not examined at large font scales. A favourites filter, a clearer empty-state action and an accessibility pass are the most direct improvements.

**ii. Security**

The app stores data in a private Room database, so other apps on the same device cannot read it through normal storage. The reference backend uses SQLite over HTTP on a local or LAN address and has no authentication or authorisation: anyone who can reach the port can read or modify the data. That is fine for a local coursework deployment but not for a live service. Data is not encrypted at rest beyond the operating-system sandbox, and no secrets are stored in the app; the server URL is user-configurable, which is convenient but also means a build can be pointed at an arbitrary endpoint.

For production I would add TLS, authenticated API access (token or session), server-side validation, rate limiting and audit logging; the client would keep tokens in the Android Keystore, and the database would use SQLCipher if the data were sensitive. The sync logic trusts the server response and uses the client id for idempotence; there is no signature or replay protection. The backend also has no backup, retention or deletion policy. These gaps mean the backend should be described as a local reference implementation, not as a production service, and the report should not imply otherwise.

**iii. Screen sizes and adaptability**

The layouts use adaptive containers (ConstraintLayout and LinearLayout with weights, dp and sp), and the lists use RecyclerViews, which handle long lists better than nested scrolling. The event list, detail and session screens are functional at the default configuration. I did not test the app on multiple screen sizes, orientations or font scales, and the advanced filter and review screens were not checked on a small phone or a tablet. The hybrid app uses a MAUI page with list and detail navigation; its layout has not been checked on tablets or with large accessibility text.

The main risks are the fixed-ish spacing in the filter and review dialogs, the possibility that a long event name or a long session description overflows its container, and loss of search/filter state on rotation if the UI state is not saved. Improvements are to test with the emulator's size and font presets, use a two-pane layout on tablets, save the query and criteria in the fragment state, and run an accessibility font-scale check. The current designs are usable at the default configuration but are not proven across the range.

**iv. Changes needed for live deployment**

The app is a coursework prototype. To deploy it for live use, the backend would move from SQLite on a local process to a managed database with migrations, backups and a connection pool; the API would need authentication and authorisation (currently anyone can call it), HTTPS, server-side validation and rate limiting. The Android app would use HTTPS and secure token storage, and the local HTTP fallback would not be public-facing. Room's destructive migration fallback is convenient during development but not acceptable once users have data, so a real migration path is required.

Sync would need explicit conflict-resolution rules and monitoring; today the server applies the client's version, which is fine for a single client but not for concurrent edits. The app would also need crash reporting, logging without personal data, app signing and store metadata, a privacy policy, and a support/update path. The hybrid app would need its own production configuration and error handling for the live API. A phased plan is: stabilise the API and authentication, add tests and CI, then pilot with a closed group.

**v. Others**

Performance: the app indexes clientId and eventId, uses LiveData and RecyclerViews for list updates, and offloads sync to WorkManager so the UI is not blocked. The main risk is retrieving the whole dataset at once; pagination or an incremental API would be needed at scale. The backend's exchange endpoint is a simple since-timestamp read, which is adequate for the current data volume.

Maintainability: the code was cleaned of template comments, with short comments kept only where a rule or non-obvious logic needs them. Validation, date handling and sync are separated into their own classes, and the repository sits between the UI and Room. Testing is the biggest gap: there are no automated unit or UI tests in the repository, so verification was by clean builds and by exercising the backend API with real HTTP requests. Accessibility and usability were checked by reading the code and screens, not by a formal user study.

Overall, the app is complete for the coursework scope and is honest about its limits. The next priorities are runtime testing, automated tests for the validator and sync states, a favourites-only view, and the production security work described above.

## SECTION 4 - DESIGN (2%)

The screenshots below demonstrate the main features. Insert the final screen captures in the table and keep the captions; each caption states what the viewer should see.

| # | Screenshot | Feature shown | Caption / what to look for |
|---|---|---|---|
| 1 | [Insert screenshot: admin event list with live search and the advanced filter open.] | Admin event list with live search and the advanced filter open. | Shows the search box, the result count, a filtered list and the empty-state message when no event matches. |
| 2 | [Insert screenshot: add/edit event form with a validation error.] | Add/edit event form with a validation error. | Shows the required-field, email/phone or duplicate name+date message before the review step. |
| 3 | [Insert screenshot: review/confirmation panel before saving.] | Review/confirmation panel before saving. | Shows the event summary and the Confirm button that writes the change. |
| 4 | [Insert screenshot: event detail screen with the session list and count.] | Event detail screen with the session list and count. | Shows the session search box, the session rows and the number of sessions for the event. |
| 5 | [Insert screenshot: add/edit session form.] | Add/edit session form. | Shows the session fields (name, time, speaker, room, type, description) and a validation error if one applies. |
| 6 | [Insert screenshot: sync/settings screen.] | Sync/settings screen. | Shows the server URL and a sync status, ideally a successful sync and a retryable offline error in sequence. |
| 7 | [Insert screenshot: exported icalendar file shared through the android share sheet.] | Exported iCalendar file shared through the Android share sheet. | Shows the .ics export and the share target; the caption should note which event was exported. |
| 8 | [Insert screenshot: hybrid app list with search and favourites.] | Hybrid app list with search and favourites. | Shows the MAUI list, a search term, the star on a favourite and the favourite count. |
| 9 | [Insert screenshot: hybrid app event detail and favourites state.] | Hybrid app event detail and favourites state. | Shows the event sessions and a starred event. Note that a favourites-only view is not implemented. |

## SECTION 5 – CODE (2%)

The listings below are the main source files for the admin app, the backend and the hybrid app. Generated code and resource files are not included. The full source is in the submitted folder.

### cw1-admin-android: validation/EventValidator.java (Java)

```java
package com.coursework1786.eventmanager.validation;

import android.content.Context;
import android.util.Patterns;

import com.coursework1786.eventmanager.R;
import com.coursework1786.eventmanager.util.Dates;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Errors are keyed by the view id of the field that owns the message; an empty map means valid.
 */
public final class EventValidator {

    private EventValidator() {
    }

    public static Map<String, String> validate(Context context,
                                              String name,
                                              String dateInput,
                                              String location,
                                              String organiser,
                                              String email,
                                              String phone) {
        Map<String, String> errors = new LinkedHashMap<>();

        if (isBlank(name)) {
            errors.put("name", context.getString(R.string.validation_name));
        }
        if (isBlank(dateInput)) {
            errors.put("date", context.getString(R.string.validation_date));
        } else if (Dates.toIso(dateInput) == null) {
            errors.put("date", context.getString(R.string.validation_date_format));
        }
        if (isBlank(location)) {
            errors.put("location", context.getString(R.string.validation_location));
        }
        if (isBlank(organiser)) {
            errors.put("organiser", context.getString(R.string.validation_organiser));
        }
        if (!isBlank(email) && !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) {
            errors.put("email", context.getString(R.string.validation_email));
        }
        if (!isBlank(phone) && !isValidPhone(phone.trim())) {
            errors.put("phone", context.getString(R.string.validation_phone));
        }
        return errors;
    }

    public static Map<String, String> validateSession(Context context, String name, String time) {
        Map<String, String> errors = new LinkedHashMap<>();
        if (isBlank(name)) {
            errors.put("name", context.getString(R.string.validation_session_name));
        }
        if (isBlank(time)) {
            errors.put("time", context.getString(R.string.validation_session_time));
        }
        return errors;
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private static boolean isValidPhone(String phone) {
        if (!phone.matches("[0-9+()\\-\\s]+")) {
            return false;
        }
        int digits = 0;
        for (char c : phone.toCharArray()) {
            if (Character.isDigit(c)) {
                digits++;
            }
        }
        return digits >= 7 && digits <= 15;
    }
}
```

### cw1-admin-android: util/Dates.java (Java)

```java
package com.coursework1786.eventmanager.util;

import java.text.ParsePosition;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** Date helpers. The database stores ISO-8601 (yyyy-MM-dd); users enter DD/MM/YYYY. */
public final class Dates {

    private static final String INPUT = "dd/MM/yyyy";
    private static final String ISO = "yyyy-MM-dd";

    private Dates() {
    }


    public static String toIso(String ddMonthYYYY) {
        if (ddMonthYYYY == null) {
            return null;
        }
        String value = ddMonthYYYY.trim();
        if (value.length() != 10) {
            return null;
        }
        SimpleDateFormat input = new SimpleDateFormat(INPUT, Locale.US);
        input.setLenient(false);
        ParsePosition position = new ParsePosition(0);
        Date date = input.parse(value, position);
        if (date == null || position.getIndex() != value.length()) {
            return null;
        }
        return new SimpleDateFormat(ISO, Locale.US).format(date);
    }


    public static java.util.Calendar toCalendar(String iso) {
        if (iso == null || iso.isEmpty()) {
            return null;
        }
        SimpleDateFormat input = new SimpleDateFormat(ISO, Locale.US);
        input.setLenient(false);
        try {
            java.util.Calendar calendar = java.util.Calendar.getInstance();
            calendar.setTime(input.parse(iso));
            return calendar;
        } catch (Exception e) {
            return null;
        }
    }


    public static String toDisplay(String iso) {
        if (iso == null || iso.isEmpty()) {
            return "";
        }
        SimpleDateFormat input = new SimpleDateFormat(ISO, Locale.US);
        input.setLenient(false);
        try {
            Date date = input.parse(iso);
            return new SimpleDateFormat(INPUT, Locale.US).format(date);
        } catch (Exception e) {
            return iso;
        }
    }
}
```

### cw1-admin-android: data/EventRepository.java (Java)

```java
package com.coursework1786.eventmanager.data;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.Transformations;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class EventRepository {

    public interface Callback<T> {
        void onResult(T value, Exception error);
    }

    private static volatile EventRepository instance;

    private final EventDao dao;
    private final Executor executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private EventRepository(EventDao dao) {
        this.dao = dao;
    }

    public static EventRepository get(Context context) {
        if (instance == null) {
            synchronized (EventRepository.class) {
                if (instance == null) {
                    instance = new EventRepository(
                            AppDatabase.getInstance(context.getApplicationContext()).eventDao());
                }
            }
        }
        return instance;
    }

    public LiveData<Event> getEvent(long eventId) {
        return dao.findById(eventId);
    }

    public LiveData<List<EventSummary>> search(EventCriteria criteria) {
        return dao.search(criteria.query, criteria.dateFrom, criteria.dateTo,
                criteria.organiser, criteria.type);
    }

    public LiveData<Integer> getPendingCount() {
        return Transformations.map(dao.getUnsyncedLiveData(), list -> list == null ? 0 : list.size());
    }

    public void save(Event event, Callback<Long> callback) {
        executor.execute(() -> {
            try {
                if (event.getId() == 0) {
                    event.setClientId(UUID.randomUUID().toString());
                    event.setUpdatedAt(System.currentTimeMillis());
                    event.setSynced(false);
                    postResult(callback, dao.insert(event), null);
                } else {
                    Event existing = dao.getById(event.getId());
                    if (existing == null) {
                        postResult(callback, null, new IllegalStateException("Event no longer exists"));
                        return;
                    }
                    event.setClientId(existing.getClientId());
                    event.setUpdatedAt(System.currentTimeMillis());
                    event.setSynced(false);
                    dao.update(event);
                    postResult(callback, event.getId(), null);
                }
            } catch (Exception e) {
                postResult(callback, null, e);
            }
        });
    }

    public void delete(long eventId, Callback<Void> callback) {
        executor.execute(() -> {
            try {
                Event event = dao.getById(eventId);
                if (event != null) {
                    dao.deleteWithTombstone(event);
                }
                postResult(callback, null, null);
            } catch (Exception e) {
                postResult(callback, null, e);
            }
        });
    }

    public void checkDuplicate(String name, String date, long excludeId, Callback<Boolean> callback) {
        executor.execute(() -> {
            try {
                postResult(callback, dao.countSameNameAndDate(name, date, excludeId) > 0, null);
            } catch (Exception e) {
                postResult(callback, null, e);
            }
        });
    }

    private <T> void postResult(Callback<T> callback, T value, Exception error) {
        mainHandler.post(() -> callback.onResult(value, error));
    }
}
```

### cw1-admin-android: sync/SyncManager.java (Java)

```java
package com.coursework1786.eventmanager.sync;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import com.coursework1786.eventmanager.R;
import com.coursework1786.eventmanager.data.AppDatabase;
import com.coursework1786.eventmanager.data.Event;
import com.coursework1786.eventmanager.data.EventDao;
import com.coursework1786.eventmanager.data.Session;
import com.coursework1786.eventmanager.data.SessionDao;
import com.coursework1786.eventmanager.data.Tombstone;

import java.io.IOException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import retrofit2.Response;

/**
 * Syncs unsynced rows with the cloud; WorkManager retries while offline.
 */
public final class SyncManager {

    public interface Callback {
        void onResult(boolean success, String message);
    }

    private static final Object LOCK = new Object();
    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private SyncManager() {
    }


    public static SyncResult syncBlocking(Context context) {
        if (!NetworkUtils.isConnected(context)) {
            return SyncResult.retryable(context.getString(R.string.sync_offline));
        }
        synchronized (LOCK) {
            try {
                AppDatabase database = AppDatabase.getInstance(context);
                EventDao events = database.eventDao();
                SessionDao sessions = database.sessionDao();
                CloudApi api = CloudClient.api(context);

                List<Event> pendingEvents = events.getUnsynced();
                List<Session> pendingSessions = sessions.getUnsynced();

                SyncRequest request = new SyncRequest();
                for (Event event : pendingEvents) {
                    EventDto dto = EventDto.from(event);
                    dto.id = event.getServerId() == null ? 0L : event.getServerId();
                    for (Session session : pendingSessions) {
                        if (session.getEventId() != event.getId()) {
                            continue;
                        }
                        SessionDto sessionDto = SessionDto.from(session);
                        sessionDto.id = session.getServerId() == null ? 0L : session.getServerId();
                        sessionDto.eventId = dto.id;
                        dto.sessions.add(sessionDto);
                    }
                    request.events.add(dto);
                }

                SyncResponse response = post(api, request);
                markPushed(events, sessions, pendingEvents, pendingSessions, response);
                deleteRemoteTombstones(api, events);
                mergeRemote(events, sessions, response.events);
                return SyncResult.ok(context.getString(R.string.sync_success));
            } catch (IOException e) {
                return SyncResult.retryable(e.getMessage() == null ? "Network error" : e.getMessage());
            } catch (IllegalStateException e) {
                return SyncResult.failure(e.getMessage() == null ? "Sync failed" : e.getMessage());
            }
        }
    }


    public static void syncAsync(Context context, Callback callback) {
        EXECUTOR.execute(() -> {
            SyncResult result = syncBlocking(context);
            MAIN.post(() -> callback.onResult(result.success, result.message));
        });
    }

    private static SyncResponse post(CloudApi api, SyncRequest request) throws IOException {
        Response<SyncResponse> response = api.sync(request).execute();
        if (response.isSuccessful() && response.body() != null) {
            return response.body();
        }
        if (response.code() >= 500 || response.code() == 429) {
            throw new IOException("Server error " + response.code());
        }
        throw new IllegalStateException("Server rejected the request (" + response.code() + ")");
    }

    private static void markPushed(EventDao events, SessionDao sessions,
                                  List<Event> pendingEvents, List<Session> pendingSessions,
                                  SyncResponse response) {
        Map<String, EventDto> eventsByClient = new HashMap<>();
        for (EventDto dto : response.events) {
            if (dto.clientId != null) {
                eventsByClient.put(dto.clientId, dto);
            }
        }
        for (Event event : pendingEvents) {
            EventDto saved = eventsByClient.get(event.getClientId());
            if (saved == null || saved.updatedAt != event.getUpdatedAt()) {
                continue;
            }
            event.setServerId(saved.id);
            event.setSynced(true);
            events.update(event);
        }

        Map<String, SessionDto> sessionsByClient = new HashMap<>();
        for (EventDto dto : response.events) {
            if (dto.sessions == null) {
                continue;
            }
            for (SessionDto dtoSession : dto.sessions) {
                if (dtoSession.clientId != null) {
                    sessionsByClient.put(dtoSession.clientId, dtoSession);
                }
            }
        }
        for (Session session : pendingSessions) {
            SessionDto saved = sessionsByClient.get(session.getClientId());
            if (saved == null || saved.updatedAt != session.getUpdatedAt()) {
                continue;
            }
            session.setServerId(saved.id);
            session.setSynced(true);
            sessions.update(session);
        }
    }

    private static void deleteRemoteTombstones(CloudApi api, EventDao events) throws IOException {
        for (Tombstone tombstone : events.getTombstones()) {
            Response<Void> response = api.deleteEvent(tombstone.getServerId()).execute();
            if (!response.isSuccessful() && response.code() != 404) {
                if (response.code() >= 500 || response.code() == 429) {
                    throw new IOException("Delete failed with " + response.code());
                }
                throw new IllegalStateException("Delete rejected with " + response.code());
            }
            events.deleteTombstone(tombstone.getServerId());
        }
    }

    private static void mergeRemote(EventDao events, SessionDao sessions, List<EventDto> remoteEvents) {
        Map<Long, Event> eventsByServer = new HashMap<>();
        for (Event event : events.getAll()) {
            if (event.getServerId() != null) {
                eventsByServer.put(event.getServerId(), event);
            }
        }

        Set<Long> seenEventIds = new HashSet<>();
        for (EventDto dto : remoteEvents) {
            if (dto.id <= 0) {
                continue;
            }
            seenEventIds.add(dto.id);

            Event local = eventsByServer.get(dto.id);
            if (local == null) {
                local = dto.toNewEvent(UUID.randomUUID().toString());
                events.insert(local);
                eventsByServer.put(dto.id, local);
            } else if (local.isSynced() && dto.updatedAt > local.getUpdatedAt()) {
                dto.applyTo(local, true);
                events.update(local);
            }

            mergeSessions(sessions, dto, local);
        }

        // A synced event the server no longer returns was deleted remotely; keep the local
        // deletion and queue a cleanup of the cloud entry.
        for (Event event : eventsByServer.values()) {
            if (event.isSynced() && event.getServerId() != null && !seenEventIds.contains(event.getServerId())) {
                events.deleteWithTombstone(event);
            }
        }
    }

    private static void mergeSessions(SessionDao sessions, EventDto eventDto, Event localEvent) {
        List<Session> localSessions = sessions.getSyncByEvent(localEvent.getId());
        Set<Long> seenSessionIds = new HashSet<>();
        if (eventDto.sessions != null) {
            for (SessionDto dto : eventDto.sessions) {
                if (dto.id <= 0) {
                    continue;
                }
                seenSessionIds.add(dto.id);

                Session local = findSessionByServerId(localSessions, dto.id);
                if (local == null) {
                    sessions.insert(dto.toNewSession(localEvent.getId(), UUID.randomUUID().toString()));
                } else if (local.isSynced() && dto.updatedAt > local.getUpdatedAt()) {
                    dto.applyTo(local, true);
                    sessions.update(local);
                }
            }
        }

        for (Session local : localSessions) {
            if (local.isSynced() && local.getServerId() != null && !seenSessionIds.contains(local.getServerId())) {
                sessions.delete(local);
            }
        }
    }

    private static Session findSessionByServerId(List<Session> sessions, long serverId) {
        for (Session session : sessions) {
            if (session.getServerId() != null && session.getServerId() == serverId) {
                return session;
            }
        }
        return null;
    }
}
```

### cw1-admin-android: ui/EventListFragment.java (Java)

```java
package com.coursework1786.eventmanager.ui;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.coursework1786.eventmanager.R;
import com.coursework1786.eventmanager.data.EventCriteria;
import com.coursework1786.eventmanager.data.EventRepository;
import com.coursework1786.eventmanager.data.EventSummary;
import com.coursework1786.eventmanager.databinding.FragmentEventListBinding;
import com.coursework1786.eventmanager.sync.SyncManager;
import com.coursework1786.eventmanager.sync.SyncScheduler;

import java.util.List;

public class EventListFragment extends Fragment implements EventListAdapter.OnItemClickListener {

    private FragmentEventListBinding binding;
    private EventListAdapter adapter;
    private final MutableLiveData<EventCriteria> criteria =
            new MutableLiveData<>(EventCriteria.empty());
    private EventCriteria currentCriteria = EventCriteria.empty();
    private String query = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                            @Nullable Bundle savedInstanceState) {
        binding = FragmentEventListBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        EventRepository repository = EventRepository.get(requireContext());
        adapter = new EventListAdapter();
        adapter.setOnItemClickListener(this);
        binding.recyclerEvents.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerEvents.setAdapter(adapter);

        binding.toolbar.inflateMenu(R.menu.menu_main_list);
        binding.toolbar.setOnMenuItemClickListener(this::onToolbarMenuItem);

        binding.searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                query = s == null ? "" : s.toString().trim();
                applyCriteria();
            }
        });

        binding.fabAdd.setOnClickListener(v ->
                EventEditDialog.newEvent().show(getParentFragmentManager(), "event-edit"));

        LiveData<List<EventSummary>> events =
                Transformations.switchMap(criteria, repository::search);
        events.observe(getViewLifecycleOwner(), summaries -> {
            adapter.setSummaries(summaries);
            boolean empty = summaries.isEmpty();
            boolean filtered = !query.isEmpty()
                    || !currentCriteria.dateFrom.isEmpty()
                    || !currentCriteria.dateTo.isEmpty()
                    || !currentCriteria.organiser.isEmpty()
                    || currentCriteria.type != null;

            binding.recyclerEvents.setVisibility(empty ? View.GONE : View.VISIBLE);
            binding.emptyView.setVisibility(empty ? View.VISIBLE : View.GONE);
            binding.emptyTitle.setText(filtered ? R.string.empty_search_title : R.string.empty_title);
            binding.emptyMessage.setText(filtered ? R.string.empty_search_message : R.string.empty_message);
            binding.tvResultCount.setText(getString(R.string.filter_results, summaries.size()));
        });

        repository.getPendingCount().observe(getViewLifecycleOwner(), count -> {
            int pending = count == null ? 0 : count;
            binding.tvSyncStatus.setText(pending == 0
                    ? getString(R.string.all_changes_synced)
                    : getString(R.string.pending_changes, pending));
        });
    }

    private void applyCriteria() {
        EventCriteria updated = new EventCriteria(query,
                currentCriteria.dateFrom,
                currentCriteria.dateTo,
                currentCriteria.organiser,
                currentCriteria.type);
        currentCriteria = updated;
        criteria.setValue(updated);
    }

    private void showFilters() {
        FilterDialog dialog = new FilterDialog(currentCriteria);
        dialog.setOnApplyListener(updated -> {
            currentCriteria = updated;
            query = updated.query;
            binding.searchInput.setText(updated.query);
            applyCriteria();
        });
        dialog.show(getParentFragmentManager(), "filter");
    }

    private void syncNow() {
        SyncManager.syncAsync(requireContext(), (success, message) -> {
            if (success) {
                Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(requireContext(), R.string.sync_failed, Toast.LENGTH_LONG).show();
                SyncScheduler.syncNow(requireContext());
            }
        });
    }

    private boolean onToolbarMenuItem(MenuItem item) {
        if (item.getItemId() == R.id.action_filter) {
            showFilters();
            return true;
        }
        if (item.getItemId() == R.id.action_sync) {
            syncNow();
            return true;
        }
        if (item.getItemId() == R.id.action_settings) {
            new SettingsDialog().show(getParentFragmentManager(), "settings");
            return true;
        }
        return false;
    }

    @Override
    public void onEventClick(EventSummary event) {
        requireActivity().getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragmentContainer, EventDetailFragment.newInstance(event.id))
                .addToBackStack("event-detail")
                .commit();
    }
}
```

### cw1-admin-android: ui/EventDetailFragment.java (Java)

```java
package com.coursework1786.eventmanager.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.coursework1786.eventmanager.R;
import com.coursework1786.eventmanager.data.Event;
import com.coursework1786.eventmanager.data.EventRepository;
import com.coursework1786.eventmanager.data.Session;
import com.coursework1786.eventmanager.data.SessionRepository;
import com.coursework1786.eventmanager.databinding.FragmentEventDetailBinding;
import com.coursework1786.eventmanager.sync.SyncScheduler;
import com.coursework1786.eventmanager.util.FileSharing;
import com.coursework1786.eventmanager.util.ScheduleExporter;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class EventDetailFragment extends Fragment
        implements EventDetailAdapter.HeaderListener, EventDetailAdapter.SessionListener {

    private static final String ARG_EVENT_ID = "eventId";

    private FragmentEventDetailBinding binding;
    private EventDetailAdapter adapter;
    private Event currentEvent;
    private List<Session> currentSessions = new ArrayList<>();
    private long eventId;

    public static EventDetailFragment newInstance(long eventId) {
        Bundle args = new Bundle();
        args.putLong(ARG_EVENT_ID, eventId);
        EventDetailFragment fragment = new EventDetailFragment();
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                            @Nullable Bundle savedInstanceState) {
        binding = FragmentEventDetailBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        eventId = requireArguments().getLong(ARG_EVENT_ID);

        adapter = new EventDetailAdapter();
        adapter.setHeaderListener(this);
        adapter.setSessionListener(this);
        binding.recyclerDetail.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerDetail.setAdapter(adapter);

        binding.toolbar.setNavigationOnClickListener(v -> requireActivity()
                .getSupportFragmentManager().popBackStack());
        binding.toolbar.inflateMenu(R.menu.menu_main_detail);
        binding.toolbar.setOnMenuItemClickListener(this::onToolbarMenuItem);

        EventRepository.get(requireContext()).getEvent(eventId).observe(getViewLifecycleOwner(), event -> {
            currentEvent = event;
            if (event != null) {
                adapter.setEvent(event);
                binding.toolbar.setTitle(event.getName());
            }
        });

        SessionRepository.get(requireContext()).getSessions(eventId).observe(getViewLifecycleOwner(), sessions -> {
            currentSessions = sessions == null ? new ArrayList<>() : sessions;
            adapter.setSessions(currentSessions);
        });
    }

    private boolean onToolbarMenuItem(MenuItem item) {
        if (item.getItemId() == R.id.action_edit) {
            EventEditDialog.newEvent(eventId).show(getParentFragmentManager(), "event-edit");
            return true;
        }
        if (item.getItemId() == R.id.action_export) {
            exportSchedule();
            return true;
        }
        if (item.getItemId() == R.id.action_delete) {
            confirmDeleteEvent();
            return true;
        }
        return false;
    }

    @Override
    public void onAddSession() {
        SessionEditDialog.newEvent(eventId).show(getParentFragmentManager(), "session-edit");
    }

    @Override
    public void onSessionSearch(String query) {
        adapter.setQuery(query);
    }

    @Override
    public void onSessionClick(Session session) {
        SessionEditDialog.newInstance(session.getId())
                .show(getParentFragmentManager(), "session-edit");
    }

    @Override
    public void onDeleteSession(Session session) {
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.delete_session_title)
                .setMessage(getString(R.string.delete_session_message, session.getName()))
                .setNegativeButton(R.string.action_cancel, null)
                .setPositiveButton(R.string.action_delete, (dialog, which) ->
                        SessionRepository.get(requireContext()).delete(session, (value, error) -> {
                            if (error != null) {
                                Toast.makeText(requireContext(), error.getMessage(), Toast.LENGTH_LONG).show();
                                return;
                            }
                            SyncScheduler.syncNow(requireContext());
                        }))
                .show();
    }

    private void confirmDeleteEvent() {
        if (currentEvent == null) {
            return;
        }
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.delete_event_title)
                .setMessage(getString(R.string.delete_event_message, currentEvent.getName()))
                .setNegativeButton(R.string.action_cancel, null)
                .setPositiveButton(R.string.action_delete, (dialog, which) ->
                        EventRepository.get(requireContext()).delete(eventId, (value, error) -> {
                            if (error != null) {
                                Toast.makeText(requireContext(), error.getMessage(), Toast.LENGTH_LONG).show();
                                return;
                            }
                            SyncScheduler.syncNow(requireContext());
                            requireActivity().getSupportFragmentManager().popBackStack();
                        }))
                .show();
    }

    private void exportSchedule() {
        if (currentEvent == null) {
            return;
        }
        try {
            File file = ScheduleExporter.write(requireContext(),
                    ScheduleExporter.buildIcs(currentEvent, currentSessions));
            startActivity(FileSharing.share(requireContext(), file, "text/calendar", currentEvent.getName()));
        } catch (Exception e) {
            Toast.makeText(requireContext(), R.string.export_error, Toast.LENGTH_LONG).show();
        }
    }
}
```

### cw1-admin-android: util/ScheduleExporter.java (Java)

```java
package com.coursework1786.eventmanager.util;

import android.content.Context;

import com.coursework1786.eventmanager.data.Event;
import com.coursework1786.eventmanager.data.Session;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public final class ScheduleExporter {

    private static final String UTC = "UTC";

    private ScheduleExporter() {
    }

    public static String buildIcs(Event event, java.util.List<Session> sessions) {
        StringBuilder calendar = new StringBuilder();
        calendar.append("BEGIN:VCALENDAR\r\n");
        calendar.append("VERSION:2.0\r\n");
        calendar.append("PRODID:-//Event Manager//EN\r\n");
        calendar.append("CALSCALE:GREGORIAN\r\n");
        calendar.append("METHOD:PUBLISH\r\n");

        appendEvent(calendar, "event-" + event.getId(), event.getName(), event.getDate(), "09:00",
                "Organiser: " + event.getOrganiser() + "\n"
                        + "Location: " + event.getLocation() + "\n"
                        + description(event.getDescription()));

        for (Session session : sessions) {
            appendEvent(calendar, "session-" + session.getId(), session.getName(), event.getDate(),
                    session.getTime() == null || session.getTime().isEmpty() ? "09:00" : session.getTime(),
                    "Speaker: " + description(session.getSpeaker())
                            + "\nRoom: " + description(session.getRoom()) + "\n"
                            + description(session.getDescription()));
        }

        calendar.append("END:VCALENDAR\r\n");
        return calendar.toString();
    }

    public static File write(Context context, String ics) throws IOException {
        File directory = new File(context.getCacheDir(), "exports");
        if (!directory.exists() && !directory.mkdirs()) {
            throw new IOException("Could not create the export directory");
        }
        File file = new File(directory, "event-schedule.ics");
        try (FileWriter writer = new FileWriter(file)) {
            writer.write(ics);
        }
        return file;
    }

    private static void appendEvent(StringBuilder calendar, String uid, String summary, String date,
                                   String time, String details) {
        Calendar start = start(date, time);
        if (start == null) {
            return;
        }
        calendar.append("BEGIN:VEVENT\r\n");
        calendar.append("UID:").append(uid).append("@eventmanager\r\n");
        calendar.append("DTSTAMP:").append(utcNow()).append("\r\n");
        calendar.append("SUMMARY:").append(escape(summary)).append("\r\n");
        calendar.append("DTSTART:").append(utcFormat(start)).append("\r\n");
        Calendar end = (Calendar) start.clone();
        end.add(Calendar.HOUR_OF_DAY, 1);
        calendar.append("DTEND:").append(utcFormat(end)).append("\r\n");
        if (details != null && !details.isEmpty()) {
            calendar.append("DESCRIPTION:").append(escape(details)).append("\r\n");
        }
        calendar.append("END:VEVENT\r\n");
    }

    private static Calendar start(String dateIso, String time) {
        try {
            Calendar calendar = Calendar.getInstance(TimeZone.getTimeZone(UTC), Locale.US);
            calendar.setLenient(false);
            String[] parts = dateIso.split("-");
            String[] clock = time.split(":");
            calendar.set(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]) - 1,
                    Integer.parseInt(parts[2]), Integer.parseInt(clock[0]), Integer.parseInt(clock[1]), 0);
            return calendar;
        } catch (Exception e) {
            return null;
        }
    }

    private static String utcNow() {
        return new SimpleDateFormat("yyyyMMdd'T'HHmmss'Z'", Locale.US)
                .format(new Date());
    }

    private static String utcFormat(Calendar calendar) {
        SimpleDateFormat format = new SimpleDateFormat("yyyyMMdd'T'HHmmss'Z'", Locale.US);
        format.setTimeZone(TimeZone.getTimeZone(UTC));
        return format.format(calendar.getTime());
    }

    private static String description(String value) {
        return value == null ? "" : value.trim();
    }

    private static String escape(String value) {
        return value.replace("\\", "\\\\")
                .replace(";", "\\;")
                .replace(",", "\\,")
                .replace("\n", "\\n");
    }
}
```

### cw1-admin-android: ui/EventEditDialog.java (Java)

```java
package com.coursework1786.eventmanager.ui;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.DialogFragment;

import com.coursework1786.eventmanager.R;
import com.coursework1786.eventmanager.data.AppDatabase;
import com.coursework1786.eventmanager.data.Event;
import com.coursework1786.eventmanager.data.EventRepository;
import com.coursework1786.eventmanager.data.EventType;
import com.coursework1786.eventmanager.databinding.DialogEventEditBinding;
import com.coursework1786.eventmanager.sync.SyncScheduler;
import com.coursework1786.eventmanager.util.Dates;
import com.coursework1786.eventmanager.validation.EventValidator;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class EventEditDialog extends DialogFragment {

    private static final String ARG_EVENT_ID = "eventId";
    private static final String INPUT = "dd/MM/yyyy";

    private DialogEventEditBinding binding;
    private long eventId;
    private Event draft;
    private final Executor executor = Executors.newSingleThreadExecutor();

    public static EventEditDialog newEvent() {
        return newEvent(0L);
    }

    public static EventEditDialog newEvent(long eventId) {
        EventEditDialog dialog = new EventEditDialog();
        Bundle args = new Bundle();
        args.putLong(ARG_EVENT_ID, eventId);
        dialog.setArguments(args);
        return dialog;
    }

    @NonNull
    @Override
    public android.app.Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        eventId = requireArguments().getLong(ARG_EVENT_ID);
        Activity activity = requireActivity();
        binding = DialogEventEditBinding.inflate(LayoutInflater.from(requireContext()));

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setTitle(eventId == 0 ? R.string.form_title_add : R.string.form_title_edit)
                .setView(binding.getRoot())
                .create();

        setupTypeSpinner();
        binding.tilDate.setOnClickListener(v -> pickDate(binding.etDate));
        binding.btnCancelForm.setOnClickListener(v -> dismiss());
        binding.btnReview.setOnClickListener(v -> onReview());
        binding.btnBackToEdit.setOnClickListener(v -> showForm());
        binding.btnConfirm.setOnClickListener(v -> onConfirm());

        Dialogs.fit(dialog);
        loadEvent(activity);
        return dialog;
    }

    private void setupTypeSpinner() {
        ArrayAdapter<EventType> adapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_dropdown_item, EventType.values());
        binding.spinnerType.setAdapter(adapter);
    }

    private void loadEvent(Activity activity) {
        if (eventId == 0) {
            binding.etDate.setText(new SimpleDateFormat(INPUT, Locale.US)
                    .format(Calendar.getInstance().getTime()));
            binding.spinnerType.setText(EventType.CONFERENCE.getLabel(), false);
            return;
        }
        executor.execute(() -> {
            Event event = AppDatabase.getInstance(requireContext().getApplicationContext())
                    .eventDao().getById(eventId);
            if (activity != null) {
                activity.runOnUiThread(() -> {
                    if (isAdded() && event != null) {
                        populate(event);
                    }
                });
            }
        });
    }

    private void populate(Event event) {
        binding.etName.setText(event.getName());
        binding.etDate.setText(Dates.toDisplay(event.getDate()));
        binding.etLocation.setText(event.getLocation());
        binding.etOrganiser.setText(event.getOrganiser());
        binding.spinnerType.setText(event.getType() == null ? EventType.CONFERENCE.getLabel()
                : event.getType().getLabel(), false);
        binding.etDescription.setText(event.getDescription());
        binding.etEmail.setText(event.getEmail());
        binding.etPhone.setText(event.getPhone());
        this.draft = event;
    }

    private void onReview() {
        clearErrors();

        String name = text(binding.etName).trim();
        String dateInput = text(binding.etDate).trim();
        String location = text(binding.etLocation).trim();
        String organiser = text(binding.etOrganiser).trim();
        String email = text(binding.etEmail).trim();
        String phone = text(binding.etPhone).trim();

        Map<String, String> errors = EventValidator.validate(requireContext(),
                name, dateInput, location, organiser, email, phone);
        if (!errors.isEmpty()) {
            setError(binding.etName, errors.get("name"));
            setError(binding.etDate, errors.get("date"));
            setError(binding.etLocation, errors.get("location"));
            setError(binding.etOrganiser, errors.get("organiser"));
            setError(binding.etEmail, errors.get("email"));
            setError(binding.etPhone, errors.get("phone"));
            binding.tvFormError.setText(errors.values().iterator().next());
            binding.tvFormError.setVisibility(View.VISIBLE);
            return;
        }

        String isoDate = Dates.toIso(dateInput);
        Event candidate = new Event();
        candidate.setId(eventId);
        candidate.setName(name);
        candidate.setDate(isoDate);
        candidate.setLocation(location);
        candidate.setOrganiser(organiser);
        candidate.setType(EventType.fromLabel(text(binding.spinnerType)));
        candidate.setDescription(text(binding.etDescription).trim());
        candidate.setEmail(email);
        candidate.setPhone(phone);

        EventRepository.get(requireContext()).checkDuplicate(name, isoDate, eventId, (duplicate, error) -> {
            if (error != null) {
                binding.tvFormError.setText(error.getMessage());
                binding.tvFormError.setVisibility(View.VISIBLE);
                return;
            }
            if (duplicate) {
                binding.tvFormError.setText(R.string.validation_duplicate);
                binding.tvFormError.setVisibility(View.VISIBLE);
                return;
            }
            draft = candidate;
            showReview();
        });
    }

    private void onConfirm() {
        if (draft == null) {
            return;
        }
        Event toSave = draft;
        final boolean wasNew = toSave.getId() == 0L;
        EventRepository.get(requireContext()).save(toSave, (id, error) -> {
            if (error != null) {
                Toast.makeText(requireContext(), error.getMessage(), Toast.LENGTH_LONG).show();
                return;
            }
            dismiss();
            Toast.makeText(requireContext(),
                    wasNew ? R.string.event_added : R.string.event_updated,
                    Toast.LENGTH_SHORT).show();
            SyncScheduler.syncNow(requireContext());
        });
    }

    private void showForm() {
        binding.formScroll.setVisibility(View.VISIBLE);
        binding.formFooter.setVisibility(View.VISIBLE);
        binding.reviewScroll.setVisibility(View.GONE);
        binding.reviewFooter.setVisibility(View.GONE);
        getDialog().setTitle(eventId == 0 ? R.string.form_title_add : R.string.form_title_edit);
    }

    private void showReview() {
        binding.formScroll.setVisibility(View.GONE);
        binding.formFooter.setVisibility(View.GONE);
        binding.reviewScroll.setVisibility(View.VISIBLE);
        binding.reviewFooter.setVisibility(View.VISIBLE);
        getDialog().setTitle(R.string.review_title);
        populateReview();
    }

    private void populateReview() {
        LinearLayout container = binding.llReview;
        container.removeAllViews();
        addRow(container, getString(R.string.event_name), draft.getName());
        addRow(container, getString(R.string.event_date), Dates.toDisplay(draft.getDate()));
        addRow(container, getString(R.string.event_location), draft.getLocation());
        addRow(container, getString(R.string.event_organiser), draft.getOrganiser());
        addRow(container, getString(R.string.event_type),
                draft.getType() == null ? "" : draft.getType().getLabel());
        addRow(container, getString(R.string.event_description), blankTo(draft.getDescription()));
        addRow(container, getString(R.string.event_email), blankTo(draft.getEmail()));
        addRow(container, getString(R.string.event_phone), blankTo(draft.getPhone()));
    }

    private void addRow(LinearLayout parent, String label, String value) {
        LinearLayout row = new LinearLayout(parent.getContext());
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(0, dp(8), 0, 0);

        TextView labelView = new TextView(parent.getContext());
        labelView.setText(label);
        labelView.setTextSize(12f);
        labelView.setTextColor(ContextCompat.getColor(parent.getContext(), R.color.text_secondary));

        TextView valueView = new TextView(parent.getContext());
        valueView.setText(value);
        valueView.setTextSize(16f);
        valueView.setTextColor(ContextCompat.getColor(parent.getContext(), R.color.text_primary));
        valueView.setPadding(0, dp(2), 0, 0);

        row.addView(labelView);
        row.addView(valueView);
        parent.addView(row);
    }

    private void clearErrors() {
        setError(binding.etName, null);
        setError(binding.etDate, null);
        setError(binding.etLocation, null);
        setError(binding.etOrganiser, null);
        setError(binding.etEmail, null);
        setError(binding.etPhone, null);
        binding.tvFormError.setVisibility(View.GONE);
    }

    private void setError(TextInputEditText field, String message) {
        View parent = (View) field.getParent();
        if (parent instanceof TextInputLayout) {
            ((TextInputLayout) parent).setError(message);
        }
    }

    private String text(TextView field) {
        return field == null || field.getText() == null ? "" : field.getText().toString();
    }

    private String blankTo(String value) {
        return TextUtils.isEmpty(value) || value.trim().isEmpty()
                ? getString(R.string.review_not_provided)
                : value;
    }

    private void pickDate(TextInputEditText field) {
        String current = text(field).trim();
        Calendar selected = Calendar.getInstance();
        Calendar existing = current.isEmpty() ? null : Dates.toCalendar(Dates.toIso(current));
        if (existing != null) {
            selected = existing;
        }
        new DatePickerDialog(requireContext(), (view, year, month, day) -> {
            Calendar picked = Calendar.getInstance();
            picked.set(year, month, day);
            field.setText(new SimpleDateFormat(INPUT, Locale.US).format(picked.getTime()));
        }, selected.get(Calendar.YEAR), selected.get(Calendar.MONTH), selected.get(Calendar.DAY_OF_MONTH))
                .show();
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }
}
```

### backend/main.py (Python)

```python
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

    # Replace the session set for this event so edits and deletes converge.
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
        # Flat sessions are accepted too, but the client nests them under their event
        # (which is also how new events carry their first session).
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
```

### cw1-user-hybrid: MainPage.xaml.cs (C#)

```csharp
﻿using System.Collections.ObjectModel;
using EventUserApp.Models;
using EventUserApp.Services;
using EventUserApp.Views;
using Microsoft.Maui.Storage;

namespace EventUserApp;

public partial class MainPage : ContentPage
{
    private const string FavoritesKey = "favourite_events_v1";

    private readonly EventApi _api;
    private readonly ObservableCollection<EventItem> _events = new();
    private readonly HashSet<string> _favorites = new(StringComparer.Ordinal);
    private readonly List<EventItem> _loaded = new();
    private string _query = "";

    public MainPage(EventApi api)
    {
        _api = api;
        InitializeComponent();
        EventsView.ItemsSource = _events;
        LoadFavorites();
    }

    protected override async void OnAppearing()
    {
        base.OnAppearing();
        await LoadAsync();
    }

    private async Task LoadAsync()
    {
        ErrorLabel.IsVisible = false;
        try
        {
            var remote = await _api.GetEventsAsync();
            _loaded.Clear();
            _loaded.AddRange(remote.Select(evt => new EventItem(evt)));
            ApplyFilter();
        }
        catch (Exception ex)
        {
            ErrorLabel.Text = $"Could not load events: {ex.Message}";
            ErrorLabel.IsVisible = true;
        }
        finally
        {
            RefreshView.IsRefreshing = false;
        }
    }

    private void OnSearchTextChanged(object? sender, TextChangedEventArgs e)
    {
        _query = e.NewTextValue?.Trim() ?? "";
        ApplyFilter();
    }

    private void ApplyFilter()
    {
        IEnumerable<EventItem> visible = _loaded;

        if (!string.IsNullOrEmpty(_query))
        {
            visible = visible.Where(item =>
                item.Name.Contains(_query, StringComparison.OrdinalIgnoreCase) ||
                item.Event.Date.Contains(_query, StringComparison.OrdinalIgnoreCase) ||
                item.DisplayDate.Contains(_query, StringComparison.OrdinalIgnoreCase) ||
                item.Organiser.Contains(_query, StringComparison.OrdinalIgnoreCase));
        }

        _events.Clear();
                foreach (var item in visible.OrderBy(item => item.Event.Date).ThenBy(item => item.Name, StringComparer.OrdinalIgnoreCase))
                {
                    _events.Add(item);
                }

        var favorites = _events.Count(item => item.IsFavorite);
        StatusLabel.Text = $"{_events.Count} shown · {_favorites.Count} favourites · {favorites} favourite(s) shown";
        EmptyLabel.Text = string.IsNullOrEmpty(_query) ? "No events yet" : "No matching events";
    }

    private void OnRefreshing(object? sender, EventArgs e) => _ = LoadAsync();

    private async void OnEventTapped(object? sender, TappedEventArgs e)
    {
        if (e.Parameter is EventItem item)
        {
            await Navigation.PushAsync(new EventDetailPage(item));
        }
    }

    private void OnFavoriteTapped(object? sender, TappedEventArgs e)
    {
        if (e.Parameter is not EventItem item) return;

        if (_favorites.Remove(item.Id.ToString()))
        {
            item.IsFavorite = false;
        }
        else
        {
            _favorites.Add(item.Id.ToString());
            item.IsFavorite = true;
        }

        Preferences.Set(FavoritesKey, string.Join(",", _favorites));
        ApplyFilter();
    }

    private void LoadFavorites()
    {
        var stored = Preferences.Get(FavoritesKey, "");
        foreach (var id in stored.Split(',', StringSplitOptions.RemoveEmptyEntries))
        {
            _favorites.Add(id);
        }
    }
}
```

### cw1-user-hybrid: Services/EventApi.cs (C#)

```csharp
using System.Text.Json;
using EventUserApp.Models;

namespace EventUserApp.Services;

public sealed class EventApi
{
    private static readonly JsonSerializerOptions JsonOptions = new()
    {
        PropertyNameCaseInsensitive = true,
    };

    private readonly HttpClient _http;

    public EventApi(HttpClient http)
    {
        _http = http;
    }

    public async Task<List<Event>> GetEventsAsync(CancellationToken cancellationToken = default)
    {
        using var response = await _http.GetAsync("api/events", cancellationToken);
        var body = await response.Content.ReadAsStringAsync(cancellationToken);
        if (!response.IsSuccessStatusCode)
        {
            throw new HttpRequestException(
                $"Server returned {(int)response.StatusCode}: {Truncate(body)}");
        }
        return JsonSerializer.Deserialize<List<Event>>(body, JsonOptions) ?? new List<Event>();
    }

    private static string Truncate(string value, int max = 200)
        => value.Length <= max ? value : value[..max];
}
```
