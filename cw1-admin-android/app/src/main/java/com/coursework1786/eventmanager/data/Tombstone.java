package com.coursework1786.eventmanager.data;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;


@Entity(tableName = "tombstones")
public class Tombstone {

    @PrimaryKey
    private long serverId;
    private long deletedAt;

    public Tombstone() {
    }

    @Ignore
    public Tombstone(long serverId, long deletedAt) {
        this.serverId = serverId;
        this.deletedAt = deletedAt;
    }

    public long getServerId() {
        return serverId;
    }

    public long getDeletedAt() {
        return deletedAt;
    }

    public void setServerId(long serverId) {
        this.serverId = serverId;
    }

    public void setDeletedAt(long deletedAt) {
        this.deletedAt = deletedAt;
    }
}