package com.elfaz19.smsgateway.models;

import com.google.gson.annotations.SerializedName;

public class IncomingSmsRequest {

    @SerializedName("sender")
    private String sender;

    @SerializedName("message")
    private String message;

    @SerializedName("receivedAt")
    private String receivedAt;

    @SerializedName("deviceId")
    private String deviceId;

    @SerializedName("simSlot")
    private int simSlot;

    public IncomingSmsRequest(String sender, String message, String receivedAt, String deviceId, int simSlot) {
        this.sender = sender;
        this.message = message;
        this.receivedAt = receivedAt;
        this.deviceId = deviceId;
        this.simSlot = simSlot;
    }

    public String getSender() {
        return sender;
    }

    public String getMessage() {
        return message;
    }

    public String getReceivedAt() {
        return receivedAt;
    }

    public String getDeviceId() {
        return deviceId;
    }

    public int getSimSlot() {
        return simSlot;
    }
}
