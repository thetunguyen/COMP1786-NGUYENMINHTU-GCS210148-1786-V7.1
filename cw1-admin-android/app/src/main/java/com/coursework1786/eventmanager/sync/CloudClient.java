package com.coursework1786.eventmanager.sync;

import android.content.Context;

import okhttp3.OkHttpClient;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

public final class CloudClient {

    private static final Map<String, CloudApi> APIs = new ConcurrentHashMap<>();

    private CloudClient() {
    }

    public static CloudApi api(Context context) {
        String baseUrl = ServerSettings.getBaseUrl(context);
        return APIs.computeIfAbsent(baseUrl, url -> {
            OkHttpClient client = new OkHttpClient.Builder()
                    .connectTimeout(15, TimeUnit.SECONDS)
                    .readTimeout(30, TimeUnit.SECONDS)
                    .build();
            Retrofit retrofit = new Retrofit.Builder()
                    .baseUrl(url)
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
            return retrofit.create(CloudApi.class);
        });
    }
}