package com.elfaz19.smsgateway.database.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.elfaz19.smsgateway.database.entities.LogEntity;

import java.util.List;

@Dao
public interface LogDao {

    @Query("SELECT * FROM sms_logs ORDER BY timestamp DESC LIMIT 500")
    LiveData<List<LogEntity>> getAllLive();

    @Query("SELECT * FROM sms_logs ORDER BY timestamp DESC LIMIT 1000")
    List<LogEntity> getAllSync();

    @Query("SELECT * FROM sms_logs WHERE serverStatus = 'PENDING_RETRY' ORDER BY timestamp ASC")
    List<LogEntity> getPendingRetrySync();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(LogEntity entity);

    @Update
    void update(LogEntity entity);

    @Query("UPDATE sms_logs SET status = :status, details = :details WHERE id = :id")
    void updateStatus(long id, String status, String details);

    @Query("UPDATE sms_logs SET serverStatus = :serverStatus WHERE id = :id")
    void updateServerStatus(long id, String serverStatus);

    @Query("DELETE FROM sms_logs")
    void deleteAll();
}
