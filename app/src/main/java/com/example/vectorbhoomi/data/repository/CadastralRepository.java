package com.example.vectorbhoomi.data.repository;

import com.example.vectorbhoomi.data.remote.CadastralApiService;
import com.example.vectorbhoomi.data.remote.model.SearchResultDto;

import javax.inject.Inject;
import javax.inject.Singleton;

import retrofit2.Call;
import retrofit2.Callback;

@Singleton
public class CadastralRepository {

    private final CadastralApiService apiService;

    @Inject
    public CadastralRepository(CadastralApiService apiService) {
        this.apiService = apiService;
    }

    public void searchField(String village, String survey, String hissa, Callback<SearchResultDto> callback) {
        apiService.searchField(village, survey, hissa).enqueue(callback);
    }

    // Fetch the map metadata
//    public void fetchSatelliteMetadata(String fullUrl, Callback<okhttp3.ResponseBody> callback) {
//        apiService.getSatelliteMetadata(fullUrl).enqueue(callback);
//    }
}