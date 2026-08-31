package com.example.vectorbhoomi.ui.map;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.vectorbhoomi.data.local.MapSettings;
import com.example.vectorbhoomi.data.local.MapSettingsDao;
import com.example.vectorbhoomi.data.remote.NominatimClient;
import com.example.vectorbhoomi.data.remote.model.SearchResultDto;
import com.example.vectorbhoomi.data.repository.CadastralRepository;

import org.maplibre.android.geometry.LatLng;

import java.util.concurrent.ExecutorService;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

@HiltViewModel
public class CadastralViewModel extends ViewModel {

    private final MapSettingsDao settingsDao;
    private final CadastralRepository repository;
    private final ExecutorService executor;

    // Survey Field Highlighting
    private final MutableLiveData<String> highlightGeoJson = new MutableLiveData<>();
    private final MutableLiveData<String> cameraBBox = new MutableLiveData<>();

    // Place & Coordinate Search State
    private final MutableLiveData<String> placeBoundaryGeoJson = new MutableLiveData<>();
    private final MutableLiveData<LatLng> searchPinLocation = new MutableLiveData<>();
    private final MutableLiveData<double[]> placeCameraBBox = new MutableLiveData<>();
    private final MutableLiveData<String> searchErrorMessage = new MutableLiveData<>();

    @Inject
    public CadastralViewModel(MapSettingsDao settingsDao, CadastralRepository repository, ExecutorService executor) {
        this.settingsDao = settingsDao;
        this.repository = repository;
        this.executor = executor;

        executor.execute(() -> {
            if (settingsDao.getSettingsLive().getValue() == null) {
                settingsDao.saveSettings(new MapSettings());
            }
        });
    }

    public LiveData<MapSettings> getMapSettings() { return settingsDao.getSettingsLive(); }
    public LiveData<String> getHighlightGeoJson() { return highlightGeoJson; }
    public LiveData<String> getCameraBBox() { return cameraBBox; }

    public LiveData<String> getPlaceBoundaryGeoJson() { return placeBoundaryGeoJson; }
    public LiveData<LatLng> getSearchPinLocation() { return searchPinLocation; }
    public LiveData<double[]> getPlaceCameraBBox() { return placeCameraBBox; }
    public LiveData<String> getSearchErrorMessage() { return searchErrorMessage; }

    // 1. Survey Number Search (Go Backend)
    public void fetchAndHighlightField(String village, String survey, String hissa) {
        // Clear previous place searches
        placeBoundaryGeoJson.setValue(null);
        searchPinLocation.setValue(null);

        repository.searchField(village, survey, hissa, new Callback<SearchResultDto>() {
            @Override
            public void onResponse(@NonNull Call<SearchResultDto> call, @NonNull Response<SearchResultDto> response) {
                if (response.isSuccessful() && response.body() != null) {
                    highlightGeoJson.postValue(response.body().polygonGeoJson);
                    cameraBBox.postValue(response.body().bboxGeoJson);
                }
            }

            @Override
            public void onFailure(@NonNull Call<SearchResultDto> call, @NonNull Throwable t) {
                highlightGeoJson.postValue(null);
            }
        });
    }

    // 2. Place Name Search (Nominatim)
    public void searchPlaceByName(String query) {
        highlightGeoJson.setValue(null); // Clear survey highlight

        NominatimClient.searchPlace(query, new NominatimClient.PlaceCallback() {
            @Override
            public void onSuccess(String geoJsonPolygon, double[] bbox, double centerLat, double centerLon, String displayName) {
                placeBoundaryGeoJson.postValue(geoJsonPolygon);
                searchPinLocation.postValue(new LatLng(centerLat, centerLon));
                placeCameraBBox.postValue(bbox);
            }

            @Override
            public void onError(String message) {
                searchErrorMessage.postValue(message);
            }
        });
    }

    // 3. Direct Coordinate Search
    public void searchByCoordinates(double lat, double lon) {
        highlightGeoJson.setValue(null);
        placeBoundaryGeoJson.setValue(null);
        placeCameraBBox.setValue(null);
        searchPinLocation.postValue(new LatLng(lat, lon));
    }

    public void updateSettings(MapSettings settings) {
        executor.execute(() -> settingsDao.saveSettings(settings));
    }

    public void resetSettingsToDefault() {
        executor.execute(() -> settingsDao.saveSettings(new MapSettings()));
    }
}





/*
package com.example.vectorbhoomi.ui.map;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.vectorbhoomi.data.local.MapSettings;
import com.example.vectorbhoomi.data.local.MapSettingsDao;
import com.example.vectorbhoomi.data.remote.model.SearchResultDto;
import com.example.vectorbhoomi.data.repository.CadastralRepository;

import java.util.concurrent.ExecutorService;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

@HiltViewModel
public class CadastralViewModel extends ViewModel {

    private final MapSettingsDao settingsDao;
    private final CadastralRepository repository;
    private final ExecutorService executor;

    private final MutableLiveData<String> highlightGeoJson = new MutableLiveData<>();
    private final MutableLiveData<String> cameraBBox = new MutableLiveData<>();

    @Inject
    public CadastralViewModel(MapSettingsDao settingsDao, CadastralRepository repository, ExecutorService executor) {
        this.settingsDao = settingsDao;
        this.repository = repository;
        this.executor = executor;

        // Initialize default settings if none exist
        executor.execute(() -> {
            if (settingsDao.getSettingsLive().getValue() == null) {
                settingsDao.saveSettings(new MapSettings());
            }
        });
    }

    public LiveData<MapSettings> getMapSettings() { return settingsDao.getSettingsLive(); }
    public LiveData<String> getHighlightGeoJson() { return highlightGeoJson; }
    public LiveData<String> getCameraBBox() { return cameraBBox; }

    public void fetchAndHighlightField(String village, String survey, String hissa) {
        repository.searchField(village, survey, hissa, new Callback<SearchResultDto>() {
            @Override
            public void onResponse(@NonNull Call<SearchResultDto> call, @NonNull Response<SearchResultDto> response) {
                if (response.isSuccessful() && response.body() != null) {
                    highlightGeoJson.postValue(response.body().polygonGeoJson);
                    cameraBBox.postValue(response.body().bboxGeoJson);
                }
            }

            @Override
            public void onFailure(@NonNull Call<SearchResultDto> call, @NonNull Throwable t) {
                highlightGeoJson.postValue(null);
            }
        });
    }

    // Methods required by SettingsBottomSheetFragment
    public void updateSettings(MapSettings settings) {
        executor.execute(() -> settingsDao.saveSettings(settings));
    }

    public void resetSettingsToDefault() {
        executor.execute(() -> settingsDao.saveSettings(new MapSettings()));
    }
}*/
