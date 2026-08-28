package com.example.vectorbhoomi.data.remote.model;

import com.google.gson.annotations.SerializedName;

public class SearchResultDto {
    @SerializedName("polygonGeoJson")
    public String polygonGeoJson;

    @SerializedName("bboxGeoJson")
    public String bboxGeoJson;
}