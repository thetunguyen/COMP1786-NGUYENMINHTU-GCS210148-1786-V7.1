package com.coursework1786.eventmanager.model;

import androidx.room.TypeConverter;

public class EventConverters {

    @TypeConverter
    public static EventStatus fromString(String value) {
        if (value == null) {
            return EventStatus.UPCOMING;
        }
        return EventStatus.valueOf(value);
    }

    @TypeConverter
    public static String toString(EventStatus status) {
        return status == null ? null : status.name();
    }

    @TypeConverter
    public static EventType fromType(String code) {
        if (code == null) {
            return EventType.OTHER;
        }
        return EventType.valueOf(code);
    }

    @TypeConverter
    public static String toStringType(EventType type) {
        return type == null ? null : type.name();
    }
}
