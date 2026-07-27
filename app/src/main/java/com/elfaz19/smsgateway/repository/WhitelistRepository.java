package com.elfaz19.smsgateway.repository;

import android.content.Context;

import androidx.lifecycle.LiveData;

import com.elfaz19.smsgateway.database.AppDatabase;
import com.elfaz19.smsgateway.database.dao.WhitelistDao;
import com.elfaz19.smsgateway.database.entities.WhitelistEntity;
import com.elfaz19.smsgateway.utils.AppExecutors;
import com.elfaz19.smsgateway.utils.PhoneNumberUtils;

import java.util.List;

public class WhitelistRepository {

    private final WhitelistDao whitelistDao;
    private final AppExecutors executors;

    public WhitelistRepository(Context context) {
        AppDatabase db = AppDatabase.getInstance(context);
        this.whitelistDao = db.whitelistDao();
        this.executors = AppExecutors.getInstance();
    }

    public LiveData<List<WhitelistEntity>> getAllLive() {
        return whitelistDao.getAllLive();
    }

    public LiveData<Integer> getCountLive() {
        return whitelistDao.getCountLive();
    }

    public void insert(String name, String phone, boolean enabled, Runnable onComplete) {
        executors.diskIO().execute(() -> {
            String normPhone = PhoneNumberUtils.normalizePhoneNumber(phone);
            WhitelistEntity entity = new WhitelistEntity(
                    name == null || name.trim().isEmpty() ? normPhone : name.trim(),
                    normPhone,
                    enabled,
                    System.currentTimeMillis(),
                    0
            );
            whitelistDao.insert(entity);
            if (onComplete != null) {
                executors.mainThread().execute(onComplete);
            }
        });
    }

    public void update(WhitelistEntity entity, Runnable onComplete) {
        executors.diskIO().execute(() -> {
            whitelistDao.update(entity);
            if (onComplete != null) {
                executors.mainThread().execute(onComplete);
            }
        });
    }

    public void delete(WhitelistEntity entity, Runnable onComplete) {
        executors.diskIO().execute(() -> {
            whitelistDao.delete(entity);
            if (onComplete != null) {
                executors.mainThread().execute(onComplete);
            }
        });
    }

    public void deleteAll(Runnable onComplete) {
        executors.diskIO().execute(() -> {
            whitelistDao.deleteAll();
            if (onComplete != null) {
                executors.mainThread().execute(onComplete);
            }
        });
    }
}
