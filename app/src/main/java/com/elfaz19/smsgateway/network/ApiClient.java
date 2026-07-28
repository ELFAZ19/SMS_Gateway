package com.elfaz19.smsgateway.network;

import android.content.Context;

import com.elfaz19.smsgateway.constants.AppConstants;
import com.elfaz19.smsgateway.storage.PreferencesManager;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {

    private static volatile ApiClient sInstance;
    private ApiService apiService;
    private String currentBaseUrl;

    private ApiClient(Context context) {
        initService(context.getApplicationContext());
    }

    public static ApiClient getInstance(Context context) {
        if (sInstance == null) {
            synchronized (ApiClient.class) {
                if (sInstance == null) {
                    sInstance = new ApiClient(context);
                }
            }
        }
        return sInstance;
    }

    private String sanitizeUrl(String rawUrl) {
        if (rawUrl == null || rawUrl.trim().isEmpty()) {
            rawUrl = AppConstants.DEFAULT_BASE_URL;
        }
        rawUrl = rawUrl.trim();
        if (!rawUrl.startsWith("http://") && !rawUrl.startsWith("https://")) {
            rawUrl = "http://" + rawUrl;
        }
        if (!rawUrl.endsWith("/")) {
            rawUrl = rawUrl + "/";
        }
        return rawUrl;
    }

    private synchronized void initService(Context context) {
        PreferencesManager prefs = PreferencesManager.getInstance(context);
        currentBaseUrl = sanitizeUrl(prefs.getServerUrl());

        int timeoutSec = prefs.getTimeoutSec();
        if (timeoutSec <= 0) timeoutSec = AppConstants.DEFAULT_TIMEOUT_SECONDS;

        HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
        String logLevel = prefs.getLogLevel();
        if ("DEBUG".equalsIgnoreCase(logLevel)) {
            logging.setLevel(HttpLoggingInterceptor.Level.BODY);
        } else {
            logging.setLevel(HttpLoggingInterceptor.Level.BASIC);
        }

        OkHttpClient okHttpClient = new OkHttpClient.Builder()
                .connectTimeout(timeoutSec, TimeUnit.SECONDS)
                .readTimeout(timeoutSec, TimeUnit.SECONDS)
                .writeTimeout(timeoutSec, TimeUnit.SECONDS)
                .addInterceptor(new AuthInterceptor(context))
                .addInterceptor(new RetryInterceptor(context))
                .addInterceptor(logging)
                .build();

        Gson gson = new GsonBuilder()
                .setLenient()
                .create();

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(currentBaseUrl)
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create(gson))
                .build();

        apiService = retrofit.create(ApiService.class);
    }

    public synchronized ApiService getApiService(Context context) {
        PreferencesManager prefs = PreferencesManager.getInstance(context);
        String freshUrl = sanitizeUrl(prefs.getServerUrl());

        if (!freshUrl.equalsIgnoreCase(currentBaseUrl) || apiService == null) {
            initService(context);
        }
        return apiService;
    }
}
