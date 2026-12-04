package com.coursework1786.eventmanager.model;

import com.coursework1786.eventmanager.model.EventType;

public class Event {
    private Long id;              
    private String name;
    private String date;          
    private String location;
    private String organiser;
    private EventType type;

    public Event() {
    }

    public Event(String name, String date, String location, String organiser, EventType type) {
        this.name = name;
        this.date = date;
        this.location = location;
        this.organiser = organiser;
        this.type = type;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getOrganiser() { return organiser; }
    public void setOrganiser(String organiser) { this.organiser = organiser; }

    public EventType getType() { return type; }
    public void setType(EventType type) { this.type = type; }
}
