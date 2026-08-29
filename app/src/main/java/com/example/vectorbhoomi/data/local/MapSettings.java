package com.example.vectorbhoomi.data.local;

import androidx.room.Entity;
import androidx.room.PrimaryKey;


@Entity(tableName = "map_settings")
public class MapSettings {
    // Settings Entity

    @PrimaryKey
    public int id = 1; // Single row singleton for settings
    // UI Settings
    public int appTheme = 0; // 0 = System Default, 1 = Light, 2 = Dark

    public int mapViewType = 0; // 0 = Street (Auto Theme), 1 = Satellite
    public int baseMapLayer = 0; // 0 = OpenFreeMap Liberty, 1 = Satellite (Esri), 2 = Dark Matter

    // Cadastral Settings
    public boolean showLabels = true;
    public float boundaryWidth = 2.0f;
    public int boundaryType = 0; // 0 = Solid, 1 = Dashed, 2 = Dotted
    public String surveyColor = "#000000"; // Default black
    public String highlightColor = "#FFEB3B"; // Default yellow
    public String fillColor = "#33000000"; // General field fill/tint color

}


