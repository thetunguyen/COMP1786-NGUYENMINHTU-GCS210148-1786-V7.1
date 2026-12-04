package com.coursework1786.eventmanager.data;

public enum SessionType {
    WORKSHOP("Workshop"),
    PRESENTATION("Presentation"),
    PANEL("Panel discussion"),
    NETWORKING("Networking"),
    KEYNOTE("Keynote"),
    OTHER("Other");

    private final String label;

    SessionType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    @Override
    public String toString() {
        return label;
    }

    public static SessionType fromLabel(String label) {
        if (label == null) {
            return values()[values().length - 1];
        }
        for (SessionType value : values()) {
            if (value.label.equals(label)) {
                return value;
            }
        }
        return values()[values().length - 1];
    }

    public static SessionType from(String code) {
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