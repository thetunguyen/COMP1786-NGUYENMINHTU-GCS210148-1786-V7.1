package com.coursework1786.eventmanager.data;

public enum EventType {
    CONFERENCE("Conference"),
    WORKSHOP("Workshop"),
    SEMINAR("Seminar"),
    SOCIAL("Social"),
    OTHER("Other");

    private final String label;

    EventType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    @Override
    public String toString() {
        return label;
    }

    public static EventType fromLabel(String label) {
        if (label == null) {
            return values()[values().length - 1];
        }
        for (EventType value : values()) {
            if (value.label.equals(label)) {
                return value;
            }
        }
        return values()[values().length - 1];
    }

    public static EventType from(String code) {
        if (code == null) {
            return OTHER;
        }
        try {
            return valueOf(code);
        } catch (IllegalArgumentException ignored) {
            
        }
        return fromLabel(code);
    }
}