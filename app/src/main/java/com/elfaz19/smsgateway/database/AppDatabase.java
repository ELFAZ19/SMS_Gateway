package com.elfaz19.smsgateway.database;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.sqlite.db.SupportSQLiteDatabase;

import com.elfaz19.smsgateway.constants.AppConstants;
import com.elfaz19.smsgateway.database.dao.LogDao;
import com.elfaz19.smsgateway.database.dao.StatsDao;
import com.elfaz19.smsgateway.database.dao.WhitelistDao;
import com.elfaz19.smsgateway.database.entities.LogEntity;
import com.elfaz19.smsgateway.database.entities.StatsEntity;
import com.elfaz19.smsgateway.database.entities.WhitelistEntity;
import com.elfaz19.smsgateway.utils.AppExecutors;

@Database(
        entities = {WhitelistEntity.class, LogEntity.class, StatsEntity.class},
        version = 1,
        exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {

    private static volatile AppDatabase sInstance;

    public abstract WhitelistDao whitelistDao();
    public abstract LogDao logDao();
    public abstract StatsDao statsDao();

    public static AppDatabase getInstance(final Context context) {
        if (sInstance == null) {
            synchronized (AppDatabase.class) {
                if (sInstance == null) {
                    sInstance = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    AppConstants.DATABASE_NAME
                            )
                            .fallbackToDestructiveMigration()
                            .addCallback(new Callback() {
                                @Override
                                public void onCreate(@NonNull SupportSQLiteDatabase db) {
                                    super.onCreate(db);
                                    // Initialize default Stats row
                                    AppExecutors.getInstance().diskIO().execute(() -> {
                                        StatsEntity defaultStats = new StatsEntity();
                                        getInstance(context).statsDao().insertOrUpdate(defaultStats);
                                    });
                                }
                            })
                            .build();
                }
            }
        }
        return sInstance;
    }
}
