package com.coursework1786.eventmanager.sync;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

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
                Log.d("SyncManager", "sync start pending=" + pendingEvents.size() + "/" + pendingSessions.size());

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
                Log.d("SyncManager", "response events=" + response.events.size());
                markPushed(events, sessions, pendingEvents, pendingSessions, response);
                deleteRemoteTombstones(api, events);
                mergeRemote(events, sessions, response.events);
                return SyncResult.ok(context.getString(R.string.sync_success));
            } catch (IOException e) {
                Log.e("SyncManager", "sync IOException", e);
                return SyncResult.retryable(e.getMessage() == null ? "Network error" : e.getMessage());
            } catch (IllegalStateException e) {
                Log.e("SyncManager", "sync illegal state", e);
                return SyncResult.failure(e.getMessage());
            } catch (Exception e) {
                Log.e("SyncManager", "sync unexpected error", e);
                return SyncResult.retryable(e.getMessage() == null ? "Sync error" : e.getMessage());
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
            if ((saved == null || saved.updatedAt != event.getUpdatedAt()) && event.getServerId() == null) {
                
                
                for (EventDto candidate : response.events) {
                    if (event.getName() != null && event.getName().equals(candidate.name)
                            && event.getDate() != null && event.getDate().equals(candidate.date)) {
                        saved = candidate;
                        break;
                    }
                }
            }
            if (saved == null) {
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
                local.setId(events.insert(local));
                eventsByServer.put(dto.id, local);
            } else if (local.isSynced() && dto.updatedAt > local.getUpdatedAt()) {
                dto.applyTo(local, true);
                events.update(local);
            }

            mergeSessions(sessions, dto, local);
        }

        
        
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