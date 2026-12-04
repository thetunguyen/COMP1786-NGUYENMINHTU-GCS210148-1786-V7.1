package com.coursework1786.eventmanager.sync;

public class SyncResult {

    public final boolean success;
    public final boolean retry;
    public final String message;

    private SyncResult(boolean success, boolean retry, String message) {
        this.success = success;
        this.retry = retry;
        this.message = message;
    }

    public static SyncResult ok(String message) {
        return new SyncResult(true, false, message);
    }

    public static SyncResult failure(String message) {
        return new SyncResult(false, false, message);
    }

    public static SyncResult retryable(String message) {
        return new SyncResult(false, true, message);
    }
}