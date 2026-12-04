package com.coursework1786.eventmanager.sync;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.HTTP;
import retrofit2.http.Path;
import retrofit2.http.POST;

public interface CloudApi {

    @POST("api/sync")
    Call<SyncResponse> sync(@Body SyncRequest request);

    @GET("api/events")
    Call<List<EventDto>> getEvents();

    @GET("api/events/{id}")
    Call<EventDto> getEvent(@Path("id") long id);

    @HTTP(method = "DELETE", path = "api/events/{id}", hasBody = false)
    Call<Void> deleteEvent(@Path("id") long id);
}