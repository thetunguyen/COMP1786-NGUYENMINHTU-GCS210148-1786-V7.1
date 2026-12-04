package com.coursework1786.eventmanager.data;

import androidx.room.TypeConverter;

public final class Converters {

    private Converters() {
    }

    @TypeConverter
    public static EventType fromType(String value) {
        return value == null ? null : EventType.valueOf(value);
    }

    @TypeConverter
    public static String toType(EventType type) {
        return type == null ? null : type.name();
    }

    @TypeConverter
    public static SessionType fromSessionType(String value) {
        return value == null ? null : SessionType.valueOf(value);
    }

    @TypeConverter
    public static String toSessionType(SessionType type) {
        return type == null ? null : type.name();
    }
}