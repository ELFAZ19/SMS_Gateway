package com.elfaz19.smsgateway.database.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.elfaz19.smsgateway.database.entities.StatsEntity;

@Dao
public interface StatsDao {

    @Query("SELECT * FROM gateway_stats WHERE id = 1 LIMIT 1")
    LiveData<StatsEntity> getStatsLive();

    @Query("SELECT * FROM gateway_stats WHERE id = 1 LIMIT 1")
    StatsEntity getStatsSync();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertOrUpdate(StatsEntity stats);

    @Update
    void update(StatsEntity stats);

    @Query("DELETE FROM gateway_stats")
    void resetStats();
}
