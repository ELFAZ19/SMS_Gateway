package com.elfaz19.smsgateway.network;

import android.content.Context;

import androidx.annotation.NonNull;

import com.elfaz19.smsgateway.storage.PreferencesManager;

import java.io.IOException;

import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;

public class AuthInterceptor implements Interceptor {

    private final Context context;

    public AuthInterceptor(Context context) {
        this.context = context.getApplicationContext();
    }

    @NonNull
    @Override
    public Response intercept(@NonNull Chain chain) throws IOException {
        Request original = chain.request();
        String token = PreferencesManager.getInstance(context).getApiToken();

        if (token != null && !token.trim().isEmpty()) {
            Request.Builder builder = original.newBuilder()
                    .header("Authorization", "Bearer " + token.trim())
                    .header("Content-Type", "application/json")
                    .header("Accept", "application/json");
            return chain.proceed(builder.build());
        }

        return chain.proceed(original);
    }
}
