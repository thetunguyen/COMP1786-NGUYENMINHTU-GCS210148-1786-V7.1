package com.coursework1786.eventmanager.model;

public enum EventStatus {
    UPCOMING,    
    COMPLETED,   
    CANCELLED;   

    public String getLabel() {
        switch (this) {
            case UPCOMING: return "Upcoming";
            case COMPLETED: return "Completed";
            case CANCELLED: return "Cancelled";
            default: return this.name();
        }
    }

    public static EventStatus from(String code) {
        if (code == null) {
            return UPCOMING;
        }
        try {
            return EventStatus.valueOf(code);
        } catch (IllegalArgumentException e) {
            return UPCOMING;
        }
    }
}
