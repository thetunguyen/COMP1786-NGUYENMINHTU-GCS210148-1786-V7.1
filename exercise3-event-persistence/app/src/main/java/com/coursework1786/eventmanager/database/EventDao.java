package com.coursework1786.eventmanager.database;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.coursework1786.eventmanager.model.Event;

import java.util.List;

@Dao
public interface EventDao {


    @Insert
    long insert(Event event);


    @Update
    int update(Event event);


    @Delete
    int delete(Event event);


    @Query("DELETE FROM event WHERE id = :id")
    int deleteById(long id);


    @Query("SELECT * FROM event ORDER BY date ASC")
    LiveData<List<Event>> getAll();


    @Query("SELECT * FROM event WHERE id = :id")
    LiveData<Event> findById(long id);
}
