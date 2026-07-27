package com.elfaz19.smsgateway.database.entities;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "whitelist")
public class WhitelistEntity {

    @PrimaryKey(autoGenerate = true)
    private long id;

    private String name;
    private String phone;
    private boolean enabled;
    private long createdAt;
    private long lastReceivedAt;

    public WhitelistEntity(String name, String phone, boolean enabled, long createdAt, long lastReceivedAt) {
        this.name = name;
        this.phone = phone;
        this.enabled = enabled;
        this.createdAt = createdAt;
        this.lastReceivedAt = lastReceivedAt;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public long getLastReceivedAt() {
        return lastReceivedAt;
    }

    public void setLastReceivedAt(long lastReceivedAt) {
        this.lastReceivedAt = lastReceivedAt;
    }
}
