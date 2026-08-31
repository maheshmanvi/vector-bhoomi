package com.example.vectorbhoomi.data.remote;

import com.example.vectorbhoomi.data.remote.model.SearchResultDto;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface CadastralApiService {
    @GET("/api/search")
    Call<SearchResultDto> searchField(
            @Query("village") String village,
            @Query("survey") String survey,
            @Query("hissa") String hissa
    );


    @GET("/api/districts")
    Call<List<String>> getDistricts();

    @GET("/api/taluks")
    Call<List<String>> getTaluks(@Query("district") String district);

    @GET("/api/hoblis")
    Call<List<String>> getHoblis(@Query("taluk") String taluk);

    @GET("/api/villages")
    Call<List<String>> getVillages(@Query("hobli") String hobli);

    @GET("/api/surveys")
    Call<List<String>> getSurveys(@Query("village") String village);

    @GET("/api/essas")
    Call<List<String>> getEssas(@Query("village") String village, @Query("survey") String survey);

    // Add this to your existing CadastralApiService interface
//    @GET
//    Call<okhttp3.ResponseBody> getSatelliteMetadata(@Url String url);
}