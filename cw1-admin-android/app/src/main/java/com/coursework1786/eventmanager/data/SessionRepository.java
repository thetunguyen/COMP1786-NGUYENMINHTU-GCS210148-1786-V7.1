package com.coursework1786.eventmanager.data;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import androidx.lifecycle.LiveData;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class SessionRepository {

    public interface Callback<T> {
        void onResult(T value, Exception error);
    }

    private static volatile SessionRepository instance;

    private final SessionDao dao;
    private final Executor executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private SessionRepository(SessionDao dao) {
        this.dao = dao;
    }

    public static SessionRepository get(Context context) {
        if (instance == null) {
            synchronized (SessionRepository.class) {
                if (instance == null) {
                    instance = new SessionRepository(
                            AppDatabase.getInstance(context.getApplicationContext()).sessionDao());
                }
            }
        }
        return instance;
    }

    public LiveData<List<Session>> getSessions(long eventId) {
        return dao.getByEvent(eventId);
    }

    public void save(Session session, Callback<Long> callback) {
        executor.execute(() -> {
            try {
                if (session.getId() == 0) {
                    session.setClientId(UUID.randomUUID().toString());
                    session.setUpdatedAt(System.currentTimeMillis());
                    session.setSynced(false);
                    postResult(callback, dao.insert(session), null);
                } else {
                    Session existing = dao.getById(session.getId());
                    if (existing == null) {
                        postResult(callback, null, new IllegalStateException("Session no longer exists"));
                        return;
                    }
                    session.setClientId(existing.getClientId());
                    session.setUpdatedAt(System.currentTimeMillis());
                    session.setSynced(false);
                    dao.update(session);
                    postResult(callback, session.getId(), null);
                }
            } catch (Exception e) {
                postResult(callback, null, e);
            }
        });
    }

    public void delete(Session session, Callback<Void> callback) {
        executor.execute(() -> {
            try {
                dao.delete(session);
                postResult(callback, null, null);
            } catch (Exception e) {
                postResult(callback, null, e);
            }
        });
    }

    private <T> void postResult(Callback<T> callback, T value, Exception error) {
        mainHandler.post(() -> callback.onResult(value, error));
    }
}