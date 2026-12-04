package com.coursework1786.eventmanager.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface SessionDao {

    @Query("SELECT * FROM sessions WHERE eventId = :eventId ORDER BY time ASC, id ASC")
    LiveData<List<Session>> getByEvent(long eventId);

    @Query("SELECT * FROM sessions WHERE id = :id")
    Session getById(long id);

    @Query("SELECT * FROM sessions WHERE serverId = :serverId")
    Session findByServerId(long serverId);

    @Query("SELECT * FROM sessions WHERE synced = 0 ORDER BY updatedAt ASC")
    List<Session> getUnsynced();

    @Query("SELECT * FROM sessions WHERE eventId = :eventId ORDER BY time ASC, id ASC")
    List<Session> getSyncByEvent(long eventId);

    @Insert
    long insert(Session session);

    @Update
    int update(Session session);

    @Delete
    int delete(Session session);
}