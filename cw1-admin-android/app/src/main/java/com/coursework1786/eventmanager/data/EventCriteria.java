package com.coursework1786.eventmanager.data;


public class EventCriteria {

    public final String query;
    public final String dateFrom;
    public final String dateTo;
    public final String organiser;
    public final EventType type;

    public EventCriteria(String query, String dateFrom, String dateTo, String organiser, EventType type) {
        this.query = query == null ? "" : query.trim();
        this.dateFrom = dateFrom == null ? "" : dateFrom;
        this.dateTo = dateTo == null ? "" : dateTo;
        this.organiser = organiser == null ? "" : organiser.trim();
        this.type = type;
    }

    public static EventCriteria empty() {
        return new EventCriteria("", "", "", "", null);
    }
}