package com.coursework1786.eventmanager.sync;

import com.coursework1786.eventmanager.data.Session;
import com.coursework1786.eventmanager.data.SessionType;

public class SessionDto {

    public long id;
    public String clientId;
    public String name;
    public String time;
    public String speaker;
    public String room;
    public String type;
    public String description;
    public long eventId;
    public long updatedAt;

    public static SessionDto from(Session session) {
        SessionDto dto = new SessionDto();
        dto.id = session.getServerId() == null ? 0L : session.getServerId();
        dto.clientId = session.getClientId();
        dto.name = session.getName();
        dto.time = session.getTime();
        dto.speaker = session.getSpeaker();
        dto.room = session.getRoom();
        dto.type = session.getType() == null ? null : session.getType().name();
        dto.description = session.getDescription();
        dto.updatedAt = session.getUpdatedAt();
        return dto;
    }

    public void applyTo(Session session, boolean synced) {
        session.setName(name);
        session.setTime(time);
        session.setSpeaker(speaker);
        session.setRoom(room);
        session.setType(SessionType.from(type));
        session.setDescription(description);
        session.setUpdatedAt(updatedAt);
        session.setSynced(synced);
    }

    public Session toNewSession(long localEventId, String preferredClientId) {
        Session session = new Session();
        session.setClientId(preferredClientId != null ? preferredClientId : java.util.UUID.randomUUID().toString());
        session.setEventId(localEventId);
        if (id > 0) {
            session.setServerId(id);
        }
        session.setName(name);
        session.setTime(time);
        session.setSpeaker(speaker);
        session.setRoom(room);
        session.setType(SessionType.from(type));
        session.setDescription(description);
        session.setUpdatedAt(updatedAt);
        session.setSynced(true);
        return session;
    }
}