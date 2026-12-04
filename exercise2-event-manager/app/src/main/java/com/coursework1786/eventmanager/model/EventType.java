package com.coursework1786.eventmanager.model;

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

    public static EventType from(String code) {
        if (code == null) {
            return OTHER;
        }
        for (EventType t : values()) {
            if (t.name().equals(code)) {
                return t;
            }
        }
        return OTHER;
    }
}
