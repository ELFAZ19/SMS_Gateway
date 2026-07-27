package com.elfaz19.smsgateway.database.entities;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "sms_logs")
public class LogEntity {

    @PrimaryKey(autoGenerate = true)
    private long id;

    private String sender;
    private String message;
    private String direction;
    private String status;
    private String serverStatus;
    private long timestamp;
    private long responseTimeMs;
    private String details;

    public LogEntity(String sender, String message, String direction, String status,
                     String serverStatus, long timestamp, long responseTimeMs, String details) {
        this.sender = sender;
        this.message = message;
        this.direction = direction;
        this.status = status;
        this.serverStatus = serverStatus;
        this.timestamp = timestamp;
        this.responseTimeMs = responseTimeMs;
        this.details = details;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getSender() {
        return sender;
    }

    public void setSender(String sender) {
        this.sender = sender;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getDirection() {
        return direction;
    }

    public void setDirection(String direction) {
        this.direction = direction;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getServerStatus() {
        return serverStatus;
    }

    public void setServerStatus(String serverStatus) {
        this.serverStatus = serverStatus;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public long getResponseTimeMs() {
        return responseTimeMs;
    }

    public void setResponseTimeMs(long responseTimeMs) {
        this.responseTimeMs = responseTimeMs;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
    }
}
