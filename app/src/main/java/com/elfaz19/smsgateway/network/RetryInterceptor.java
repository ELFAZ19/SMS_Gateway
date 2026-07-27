package com.elfaz19.smsgateway.network;

import android.content.Context;

import androidx.annotation.NonNull;

import com.elfaz19.smsgateway.storage.PreferencesManager;

import java.io.IOException;

import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;

public class RetryInterceptor implements Interceptor {

    private final Context context;

    public RetryInterceptor(Context context) {
        this.context = context.getApplicationContext();
    }

    @NonNull
    @Override
    public Response intercept(@NonNull Chain chain) throws IOException {
        Request request = chain.request();
        Response response = null;
        boolean responseOK = false;
        int tryCount = 0;
        int maxLimit = PreferencesManager.getInstance(context).getRetryCount();
        if (maxLimit < 1) maxLimit = 1;

        IOException exception = null;

        while (!responseOK && tryCount < maxLimit) {
            try {
                if (response != null) {
                    response.close();
                }
                response = chain.proceed(request);
                responseOK = response.isSuccessful();
            } catch (IOException e) {
                exception = e;
            }
            tryCount++;
            if (!responseOK && tryCount < maxLimit) {
                try {
                    Thread.sleep(1000L * tryCount);
                } catch (InterruptedException ignored) {
                }
            }
        }

        if (response == null && exception != null) {
            throw exception;
        }

        return response;
    }
}
