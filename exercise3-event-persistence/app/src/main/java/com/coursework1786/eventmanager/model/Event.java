package com.coursework1786.eventmanager.model;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

import com.coursework1786.eventmanager.model.EventType;
import com.coursework1786.eventmanager.model.EventStatus;

@Entity(tableName = "event")
public class Event {
    @PrimaryKey(autoGenerate = true)
    private Long id;
    private String name;
    private String date;       
    private String location;
    private String organiser;
    private EventType type;
    private EventStatus status;

    public Event() {
    }

    public Event(String name, String date, String location, String organiser,
                 EventType type, EventStatus status) {
        this.name = name;
        this.date = date;
        this.location = location;
        this.organiser = organiser;
        this.type = type;
        this.status = status;
    }

    
    @Ignore
    public Event(Long id, String name, String date, String location,
                 String organiser, EventType type, EventStatus status) {
        this.id = id;
        this.name = name;
        this.date = date;
        this.location = location;
        this.organiser = organiser;
        this.type = type;
        this.status = status;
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
    public EventStatus getStatus() { return status; }
    public void setStatus(EventStatus status) { this.status = status; }

    @Override
    public String toString() {
        return name + " (" + date + ")";
    }
}
