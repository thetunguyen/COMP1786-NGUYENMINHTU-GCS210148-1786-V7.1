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