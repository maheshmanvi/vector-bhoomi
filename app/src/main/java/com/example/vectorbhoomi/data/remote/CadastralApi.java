package com.example.vectorbhoomi.data.remote;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

// 2. The Retrofit Interface
public interface CadastralApi {
    @GET("/api/search")
    Call<SearchResponse> searchField(
            @Query("village") String village,
            @Query("survey") String survey,
            @Query("hissa") String hissa
    );
}