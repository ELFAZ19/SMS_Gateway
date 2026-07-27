package com.elfaz19.smsgateway.repository;

import android.content.Context;

import com.elfaz19.smsgateway.database.AppDatabase;
import com.elfaz19.smsgateway.storage.PreferencesManager;
import com.elfaz19.smsgateway.utils.AppExecutors;

public class SettingsRepository {

    private final PreferencesManager prefs;
    private final AppDatabase db;
    private final AppExecutors executors;

    public SettingsRepository(Context context) {
        this.prefs = PreferencesManager.getInstance(context);
        this.db = AppDatabase.getInstance(context);
        this.executors = AppExecutors.getInstance();
    }

    public PreferencesManager getPrefs() {
        return prefs;
    }

    public void resetApplication(Runnable onComplete) {
        executors.diskIO().execute(() -> {
            prefs.resetAll();
            db.whitelistDao().deleteAll();
            db.logDao().deleteAll();
            db.statsDao().resetStats();
            if (onComplete != null) {
                executors.mainThread().execute(onComplete);
            }
        });
    }
}
