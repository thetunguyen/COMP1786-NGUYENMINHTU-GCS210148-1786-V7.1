package com.coursework1786.eventmanager.sync;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

public class SyncWorker extends Worker {

    public SyncWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {
        SyncResult result = SyncManager.syncBlocking(getApplicationContext());
        if (result.success) {
            return Result.success();
        }
        return result.retry ? Result.retry() : Result.failure();
    }
}