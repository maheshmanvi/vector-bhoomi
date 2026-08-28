package com.example.vectorbhoomi.data.local;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.Database;
import androidx.room.RoomDatabase;
import androidx.room.Dao;
import androidx.room.Query;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.lifecycle.LiveData;

@Entity(tableName = "map_settings")
public class MapSettings {
    // Settings Entity

    @PrimaryKey
    public int id = 1; // Single row for settings

    public boolean showLabels = true;
    public float boundaryWidth = 2.0f;
    public String surveyColor = "#000000";
    public String highlightColor = "#FFEB3B";
}


