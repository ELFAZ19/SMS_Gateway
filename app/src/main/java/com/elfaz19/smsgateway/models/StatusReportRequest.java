package com.elfaz19.smsgateway.models;

import com.google.gson.annotations.SerializedName;

public class StatusReportRequest {

    @SerializedName("sender")
    private String sender;

    @SerializedName("status")
    private String status;

    @SerializedName("timestamp")
    private String timestamp;

    public StatusReportRequest(String sender, String status, String timestamp) {
        this.sender = sender;
        this.status = status;
        this.timestamp = timestamp;
    }

    public String getSender() {
        return sender;
    }

    public String getStatus() {
        return status;
    }

    public String getTimestamp() {
        return timestamp;
    }
}
