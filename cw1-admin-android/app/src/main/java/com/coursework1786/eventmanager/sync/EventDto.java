package com.coursework1786.eventmanager.sync;

import com.coursework1786.eventmanager.data.Event;
import com.coursework1786.eventmanager.data.EventType;

import java.util.ArrayList;
import java.util.List;

public class EventDto {

    public long id;
    public String clientId;
    public String name;
    public String date;
    public String location;
    public String organiser;
    public String description;
    public String email;
    public String phone;
    public String type;
    public long updatedAt;
    public List<SessionDto> sessions = new ArrayList<>();

    public static EventDto from(Event event) {
        EventDto dto = new EventDto();
        dto.id = event.getServerId() == null ? 0L : event.getServerId();
        dto.clientId = event.getClientId();
        dto.name = event.getName();
        dto.date = event.getDate();
        dto.location = event.getLocation();
        dto.organiser = event.getOrganiser();
        dto.description = event.getDescription();
        dto.email = event.getEmail();
        dto.phone = event.getPhone();
        dto.type = event.getType() == null ? null : event.getType().name();
        dto.updatedAt = event.getUpdatedAt();
        return dto;
    }

    public void applyTo(Event event, boolean synced) {
        event.setName(name);
        event.setDate(date);
        event.setLocation(location);
        event.setOrganiser(organiser);
        event.setDescription(description);
        event.setEmail(email);
        event.setPhone(phone);
        event.setType(EventType.from(type));
        event.setUpdatedAt(updatedAt);
        event.setSynced(synced);
    }

    public Event toNewEvent(String clientId) {
        Event event = new Event();
        event.setClientId(clientId);
        event.setServerId(id);
        event.setName(name);
        event.setDate(date);
        event.setLocation(location);
        event.setOrganiser(organiser);
        event.setDescription(description);
        event.setEmail(email);
        event.setPhone(phone);
        event.setType(EventType.from(type));
        event.setUpdatedAt(updatedAt);
        event.setSynced(true);
        return event;
    }
}