package com.example.vectorbhoomi.data.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

@Dao
public interface MapSettingsDao {
    @Query("SELECT * FROM map_settings WHERE id = 1")
    LiveData<MapSettings> getSettingsLive();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void saveSettings(MapSettings settings);
}