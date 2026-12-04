package com.coursework1786.eventmanager.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;

import com.coursework1786.eventmanager.model.Event;
import com.coursework1786.eventmanager.model.EventConverters;

@Database(entities = {Event.class}, version = 1, exportSchema = false)
@TypeConverters(EventConverters.class)   
public abstract class EventDatabase extends RoomDatabase {

    public abstract EventDao eventDao();

    private static volatile EventDatabase INSTANCE;
    private static final String DATABASE_NAME = "event_manager_db";

    public static EventDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (EventDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    EventDatabase.class,
                                    DATABASE_NAME)

                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}
