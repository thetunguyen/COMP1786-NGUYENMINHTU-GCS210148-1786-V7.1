package com.coursework1786.eventmanager.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Transaction;
import androidx.room.Update;

import java.util.List;

@Dao
public interface EventDao {

    @Query("SELECT * FROM events WHERE id = :id")
    LiveData<Event> findById(long id);

    @Query("SELECT * FROM events WHERE id = :id")
    Event getById(long id);

    @Query("SELECT * FROM events WHERE synced = 0 ORDER BY updatedAt ASC")
    List<Event> getUnsynced();

    @Query("SELECT * FROM events WHERE synced = 0")
    LiveData<List<Event>> getUnsyncedLiveData();

    @Query("SELECT * FROM events ORDER BY date ASC, name ASC")
    List<Event> getAll();

    @Query("SELECT * FROM events WHERE serverId = :serverId")
    Event findByServerId(long serverId);

    @Query("SELECT COUNT(*) FROM events WHERE name = :name AND date = :date AND id != :excludeId")
    int countSameNameAndDate(String name, String date, long excludeId);

    @Query("SELECT e.id, e.name, e.date, e.location, e.organiser, e.type, "
            + "e.description, e.email, e.phone, e.updatedAt, e.synced, COUNT(s.id) AS sessionCount "
            + "FROM events e LEFT JOIN sessions s ON s.eventId = e.id "
            + "WHERE (:query = '' OR e.name LIKE '%' || :query || '%' OR e.description LIKE '%' || :query || '%') "
            + "AND (:dateFrom = '' OR e.date >= :dateFrom) "
            + "AND (:dateTo = '' OR e.date <= :dateTo) "
            + "AND (:organiser = '' OR e.organiser LIKE '%' || :organiser || '%') "
            + "AND (:type IS NULL OR e.type = :type) "
            + "GROUP BY e.id ORDER BY e.date ASC, e.name ASC")
    LiveData<List<EventSummary>> search(String query, String dateFrom, String dateTo,
                                       String organiser, EventType type);

    @Insert
    long insert(Event event);

    @Update
    int update(Event event);

    @Delete
    int delete(Event event);

    @Query("DELETE FROM events WHERE id = :id")
    int deleteById(long id);

    @Insert
    void insertTombstone(Tombstone tombstone);

    @Query("SELECT * FROM tombstones ORDER BY deletedAt ASC")
    List<Tombstone> getTombstones();

    @Query("DELETE FROM tombstones WHERE serverId = :serverId")
    void deleteTombstone(long serverId);

    @Query("DELETE FROM sessions WHERE eventId = :eventId")
    int deleteSessionsByEvent(long eventId);

    @Transaction
    default void deleteWithTombstone(Event event) {
        if (event.getServerId() != null) {
            insertTombstone(new Tombstone(event.getServerId(), System.currentTimeMillis()));
        }
        deleteSessionsByEvent(event.getId());
        deleteById(event.getId());
    }
}