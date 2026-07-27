package com.elfaz19.smsgateway.network;

import com.elfaz19.smsgateway.models.IncomingSmsRequest;
import com.elfaz19.smsgateway.models.IncomingSmsResponse;
import com.elfaz19.smsgateway.models.StatusReportRequest;
import com.elfaz19.smsgateway.models.StatusReportResponse;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;

public interface ApiService {

    @POST("api/sms/incoming")
    Call<IncomingSmsResponse> postIncomingSms(@Body IncomingSmsRequest request);

    @POST("api/sms/status")
    Call<StatusReportResponse> postSmsStatus(@Body StatusReportRequest request);

    @GET("api/health")
    Call<Void> checkHealth();
}
