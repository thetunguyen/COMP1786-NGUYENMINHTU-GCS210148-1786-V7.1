package com.coursework1786.eventmanager.sync;

import android.content.Context;
import android.content.SharedPreferences;

public final class ServerSettings {

    private static final String PREFS = "sync_settings";
    private static final String KEY_URL = "base_url";
    private static final String DEFAULT_URL = "http://10.0.2.2:8000/";

    private ServerSettings() {
    }

    public static String getBaseUrl(Context context) {
        return prefs(context).getString(KEY_URL, DEFAULT_URL);
    }

    public static void setBaseUrl(Context context, String url) {
        String normalized = url.endsWith("/") ? url : url + "/";
        prefs(context).edit().putString(KEY_URL, normalized).apply();
    }

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
}