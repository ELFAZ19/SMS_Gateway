package com.elfaz19.smsgateway.models;

import com.google.gson.annotations.SerializedName;

public class IncomingSmsResponse {

    @SerializedName("reply")
    private String reply;

    public IncomingSmsResponse() {
    }

    public IncomingSmsResponse(String reply) {
        this.reply = reply;
    }

    public String getReply() {
        return reply;
    }

    public void setReply(String reply) {
        this.reply = reply;
    }
}
