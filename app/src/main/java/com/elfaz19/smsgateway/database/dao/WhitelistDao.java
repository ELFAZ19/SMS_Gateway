package com.elfaz19.smsgateway.database.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.elfaz19.smsgateway.database.entities.WhitelistEntity;

import java.util.List;

@Dao
public interface WhitelistDao {

    @Query("SELECT * FROM whitelist ORDER BY createdAt DESC")
    LiveData<List<WhitelistEntity>> getAllLive();

    @Query("SELECT * FROM whitelist ORDER BY createdAt DESC")
    List<WhitelistEntity> getAllSync();

    @Query("SELECT * FROM whitelist WHERE phone = :phone LIMIT 1")
    WhitelistEntity findByPhoneSync(String phone);

    @Query("SELECT * FROM whitelist WHERE id = :id LIMIT 1")
    WhitelistEntity findByIdSync(long id);

    @Query("SELECT COUNT(*) FROM whitelist")
    LiveData<Integer> getCountLive();

    @Query("SELECT COUNT(*) FROM whitelist")
    int getCountSync();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(WhitelistEntity entity);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<WhitelistEntity> entities);

    @Update
    void update(WhitelistEntity entity);

    @Delete
    void delete(WhitelistEntity entity);

    @Query("DELETE FROM whitelist WHERE id = :id")
    void deleteById(long id);

    @Query("DELETE FROM whitelist")
    void deleteAll();
}
