package com.coursework1786.eventmanager.repository;

import androidx.lifecycle.LiveData;

import com.coursework1786.eventmanager.database.EventDao;
import com.coursework1786.eventmanager.model.Event;

import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class EventRepository {

    private final EventDao eventDao;
    private final LiveData<List<Event>> allEvents;
    private final Executor writeExecutor = Executors.newSingleThreadExecutor();

    public EventRepository(EventDao eventDao) {
        this.eventDao = eventDao;

        this.allEvents = eventDao.getAll();
    }


    public LiveData<List<Event>> getAllEvents() {
        return allEvents;
    }


    public void insert(Event event) {
        writeExecutor.execute(() -> eventDao.insert(event));
    }


    public void update(Event event) {
        writeExecutor.execute(() -> eventDao.update(event));
    }


    public void delete(Event event) {
        writeExecutor.execute(() -> eventDao.delete(event));
    }


    public void deleteById(long id) {
        writeExecutor.execute(() -> eventDao.deleteById(id));
    }


    public boolean isDuplicate(String name, String date) {
        List<Event> current = allEvents.getValue();
        if (current == null) {
            return true;
        }
        for (Event e : current) {
            if (e != null && e.getName().equals(name) && e.getDate().equals(date)) {
                return false;
            }
        }
        return true;
    }
}
