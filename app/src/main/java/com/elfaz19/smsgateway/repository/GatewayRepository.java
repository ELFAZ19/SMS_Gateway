package com.elfaz19.smsgateway.repository;

import android.content.Context;

import androidx.lifecycle.LiveData;

import com.elfaz19.smsgateway.database.AppDatabase;
import com.elfaz19.smsgateway.database.dao.StatsDao;
import com.elfaz19.smsgateway.database.entities.StatsEntity;
import com.elfaz19.smsgateway.network.ApiClient;
import com.elfaz19.smsgateway.network.ApiService;
import com.elfaz19.smsgateway.storage.PreferencesManager;
import com.elfaz19.smsgateway.utils.AppExecutors;

import retrofit2.Response;

public class GatewayRepository {

    private final Context context;
    private final StatsDao statsDao;
    private final PreferencesManager prefs;
    private final AppExecutors executors;

    public GatewayRepository(Context context) {
        this.context = context.getApplicationContext();
        AppDatabase db = AppDatabase.getInstance(context);
        this.statsDao = db.statsDao();
        this.prefs = PreferencesManager.getInstance(context);
        this.executors = AppExecutors.getInstance();
    }

    public LiveData<StatsEntity> getStatsLive() {
        return statsDao.getStatsLive();
    }

    public boolean isGatewayRunning() {
        return prefs.isGatewayRunning();
    }

    public void setGatewayRunning(boolean running) {
        prefs.setGatewayRunning(running);
    }

    public void testServerConnection(TestServerCallback callback) {
        executors.networkIO().execute(() -> {
            try {
                ApiService apiService = ApiClient.getInstance(context).getApiService(context);
                long start = System.currentTimeMillis();
                Response<Void> response = apiService.checkHealth().execute();
                long latency = System.currentTimeMillis() - start;

                if (response.isSuccessful() || response.code() == 404 || response.code() == 401) {
                    // Endpoint reached (even 404/401 indicates valid host connection)
                    executors.mainThread().execute(() -> callback.onResult(true, "Server reachable (" + latency + "ms)"));
                } else {
                    executors.mainThread().execute(() -> callback.onResult(false, "HTTP error " + response.code()));
                }
            } catch (Exception e) {
                executors.mainThread().execute(() -> callback.onResult(false, "Connection failed: " + e.getMessage()));
            }
        });
    }

    public interface TestServerCallback {
        void onResult(boolean success, String message);
    }
}
