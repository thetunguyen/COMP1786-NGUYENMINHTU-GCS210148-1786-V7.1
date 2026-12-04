package com.coursework1786.eventmanager.repository;

import com.coursework1786.eventmanager.model.Event;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class EventRepository {

    private final List<Event> events = new ArrayList<>();
    private Long nextId = 1L;


    public long add(Event event) {
        event.setId(nextId++);
        events.add(event);
        return event.getId();
    }


    public List<Event> getAll() {
        List<Event> sorted = new ArrayList<>(events);
        sorted.sort(Comparator.comparing(Event::getDate));
        return sorted;
    }


    public Event findById(long id) {
        for (Event e : events) {
            if (e.getId().equals(id)) {
                return e;
            }
        }
        return null;
    }


    public boolean deleteById(long id) {
        return events.removeIf(e -> e.getId().equals(id));
    }
}
