package com.elfaz19.smsgateway.database.entities;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "gateway_stats")
public class StatsEntity {

    @PrimaryKey
    private int id = 1;

    private int totalReceived;
    private int totalForwarded;
    private int repliesSent;
    private int failedReplies;
    private int failedServerRequests;
    private long lastIncomingTimestamp;
    private long lastSyncTimestamp;
    private long totalResponseTimeMs;
    private int responseCount;

    public StatsEntity() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getTotalReceived() {
        return totalReceived;
    }

    public void setTotalReceived(int totalReceived) {
        this.totalReceived = totalReceived;
    }

    public int getTotalForwarded() {
        return totalForwarded;
    }

    public void setTotalForwarded(int totalForwarded) {
        this.totalForwarded = totalForwarded;
    }

    public int getRepliesSent() {
        return repliesSent;
    }

    public void setRepliesSent(int repliesSent) {
        this.repliesSent = repliesSent;
    }

    public int getFailedReplies() {
        return failedReplies;
    }

    public void setFailedReplies(int failedReplies) {
        this.failedReplies = failedReplies;
    }

    public int getFailedServerRequests() {
        return failedServerRequests;
    }

    public void setFailedServerRequests(int failedServerRequests) {
        this.failedServerRequests = failedServerRequests;
    }

    public long getLastIncomingTimestamp() {
        return lastIncomingTimestamp;
    }

    public void setLastIncomingTimestamp(long lastIncomingTimestamp) {
        this.lastIncomingTimestamp = lastIncomingTimestamp;
    }

    public long getLastSyncTimestamp() {
        return lastSyncTimestamp;
    }

    public void setLastSyncTimestamp(long lastSyncTimestamp) {
        this.lastSyncTimestamp = lastSyncTimestamp;
    }

    public long getTotalResponseTimeMs() {
        return totalResponseTimeMs;
    }

    public void setTotalResponseTimeMs(long totalResponseTimeMs) {
        this.totalResponseTimeMs = totalResponseTimeMs;
    }

    public int getResponseCount() {
        return responseCount;
    }

    public void setResponseCount(int responseCount) {
        this.responseCount = responseCount;
    }

    public long getAverageResponseTimeMs() {
        return responseCount > 0 ? (totalResponseTimeMs / responseCount) : 0;
    }
}
