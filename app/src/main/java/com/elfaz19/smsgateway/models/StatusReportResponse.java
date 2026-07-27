package com.elfaz19.smsgateway.models;

import com.google.gson.annotations.SerializedName;

public class StatusReportResponse {

    @SerializedName("success")
    private boolean success;

    @SerializedName("message")
    private String message;

    public StatusReportResponse() {
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }
}
