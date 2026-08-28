package com.example.vectorbhoomi.ui.map;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.vectorbhoomi.data.remote.CadastralApiService;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

@HiltViewModel
public class SearchViewModel extends ViewModel {

    private final ExecutorService executor;
    private final CadastralApiService apiService; // INJECTED HERE

    // Observable LiveData lists for dropdown menus
    private final MutableLiveData<List<String>> districts = new MutableLiveData<>();
    private final MutableLiveData<List<String>> taluks = new MutableLiveData<>();
    private final MutableLiveData<List<String>> hoblis = new MutableLiveData<>();
    private final MutableLiveData<List<String>> villages = new MutableLiveData<>();
    private final MutableLiveData<List<String>> surveys = new MutableLiveData<>();
    private final MutableLiveData<List<String>> essas = new MutableLiveData<>();

    // Selected hierarchy tracking
    private String selectedDistrict;
    private String selectedTaluk;
    private String selectedHobli;
    private String selectedVillage;
    private String selectedSurvey;
    private String selectedEssa;

    @Inject
    public SearchViewModel(ExecutorService executor, CadastralApiService apiService) {
        this.executor = executor;
        this.apiService = apiService;
        loadDistricts();
    }

    public LiveData<List<String>> getDistricts() { return districts; }
    public LiveData<List<String>> getTaluks() { return taluks; }
    public LiveData<List<String>> getHoblis() { return hoblis; }
    public LiveData<List<String>> getVillages() { return villages; }
    public LiveData<List<String>> getSurveys() { return surveys; }
    public LiveData<List<String>> getEssas() { return essas; }

    public void loadDistricts() {
        apiService.getDistricts().enqueue(new Callback<List<String>>() {
            @Override
            public void onResponse(Call<List<String>> call, Response<List<String>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    districts.postValue(response.body());
                }
            }
            @Override
            public void onFailure(Call<List<String>> call, Throwable t) {
                districts.postValue(Collections.emptyList());
            }
        });
    }

    public void onDistrictSelected(String district) {
        this.selectedDistrict = district;
        clearDownstreamFromTaluk();

        apiService.getTaluks(district).enqueue(new Callback<List<String>>() {
            @Override
            public void onResponse(Call<List<String>> call, Response<List<String>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    taluks.postValue(response.body());
                }
            }
            @Override
            public void onFailure(Call<List<String>> call, Throwable t) {
                taluks.postValue(Collections.emptyList());
            }
        });
    }

    public void onTalukSelected(String taluk) {
        this.selectedTaluk = taluk;
        clearDownstreamFromHobli();

        apiService.getHoblis(taluk).enqueue(new Callback<List<String>>() {
            @Override
            public void onResponse(Call<List<String>> call, Response<List<String>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    hoblis.postValue(response.body());
                }
            }
            @Override
            public void onFailure(Call<List<String>> call, Throwable t) {
                hoblis.postValue(Collections.emptyList());
            }
        });
    }

    public void onHobliSelected(String hobli) {
        this.selectedHobli = hobli;
        clearDownstreamFromVillage();

        apiService.getVillages(hobli).enqueue(new Callback<List<String>>() {
            @Override
            public void onResponse(Call<List<String>> call, Response<List<String>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    villages.postValue(response.body());
                }
            }
            @Override
            public void onFailure(Call<List<String>> call, Throwable t) {
                villages.postValue(Collections.emptyList());
            }
        });
    }

    public void onVillageSelected(String village) {
        this.selectedVillage = village;
        clearDownstreamFromSurvey();

        apiService.getSurveys(village).enqueue(new Callback<List<String>>() {
            @Override
            public void onResponse(Call<List<String>> call, Response<List<String>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    surveys.postValue(response.body());
                }
            }
            @Override
            public void onFailure(Call<List<String>> call, Throwable t) {
                surveys.postValue(Collections.emptyList());
            }
        });
    }

    public void onSurveySelected(String survey) {
        this.selectedSurvey = survey;
        essas.postValue(Collections.emptyList());

        apiService.getEssas(selectedVillage, survey).enqueue(new Callback<List<String>>() {
            @Override
            public void onResponse(Call<List<String>> call, Response<List<String>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    essas.postValue(response.body());
                }
            }
            @Override
            public void onFailure(Call<List<String>> call, Throwable t) {
                essas.postValue(Collections.emptyList());
            }
        });
    }

    public void onEssaSelected(String essa) {
        this.selectedEssa = essa;
    }

    private void clearDownstreamFromTaluk() {
        taluks.postValue(Collections.emptyList());
        clearDownstreamFromHobli();
    }

    private void clearDownstreamFromHobli() {
        hoblis.postValue(Collections.emptyList());
        clearDownstreamFromVillage();
    }

    private void clearDownstreamFromVillage() {
        villages.postValue(Collections.emptyList());
        clearDownstreamFromSurvey();
    }

    private void clearDownstreamFromSurvey() {
        surveys.postValue(Collections.emptyList());
        essas.postValue(Collections.emptyList());
    }
}



/*
package com.example.vectorbhoomi.ui.map;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;

import javax.inject.Inject;
import dagger.hilt.android.lifecycle.HiltViewModel;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

@HiltViewModel
public class SearchViewModel extends ViewModel {

    private final ExecutorService executor;

    // Observable LiveData lists for dropdown menus
    private final MutableLiveData<List<String>> districts = new MutableLiveData<>();
    private final MutableLiveData<List<String>> taluks = new MutableLiveData<>();
    private final MutableLiveData<List<String>> hoblis = new MutableLiveData<>();
    private final MutableLiveData<List<String>> villages = new MutableLiveData<>();
    private final MutableLiveData<List<String>> surveys = new MutableLiveData<>();
    private final MutableLiveData<List<String>> essas = new MutableLiveData<>();

    // Selected hierarchy tracking
    private String selectedDistrict;
    private String selectedTaluk;
    private String selectedHobli;
    private String selectedVillage;
    private String selectedSurvey;
    private String selectedEssa;

    @Inject
    public SearchViewModel(ExecutorService executor) {
        this.executor = executor;
        loadDistricts();
    }

    // Getters for UI observation
    public LiveData<List<String>> getDistricts() { return districts; }
    public LiveData<List<String>> getTaluks() { return taluks; }
    public LiveData<List<String>> getHoblis() { return hoblis; }
    public LiveData<List<String>> getVillages() { return villages; }
    public LiveData<List<String>> getSurveys() { return surveys; }
    public LiveData<List<String>> getEssas() { return essas; }

    // Example implementation for loading districts
    public void loadDistricts() {
        repository.getApiService().getDistricts().enqueue(new Callback<List<String>>() {
            @Override
            public void onResponse(Call<List<String>> call, Response<List<String>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    districts.postValue(response.body());
                }
            }
            @Override
            public void onFailure(Call<List<String>> call, Throwable t) {
                districts.postValue(Collections.emptyList());
            }
        });
    }

    public void onDistrictSelected(String district) {
        this.selectedDistrict = district;
        clearDownstreamFromTaluk();
        executor.execute(() -> {
            // Fetch taluks belonging to the district
            List<String> list = Arrays.asList("Sirwar", "Sindhanur", "Manvi", "Raichur");
            taluks.postValue(list);
        });
    }

    // Example implementation for when a Taluk is selected
    public void onTalukSelected(String taluk) {
        this.selectedTaluk = taluk;
        clearDownstreamFromHobli();

        repository.getApiService().getVillages(taluk).enqueue(new Callback<List<String>>() {
            @Override
            public void onResponse(Call<List<String>> call, Response<List<String>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    villages.postValue(response.body());
                }
            }
            @Override
            public void onFailure(Call<List<String>> call, Throwable t) {}
        });
    }

    public void onHobliSelected(String hobli) {
        this.selectedHobli = hobli;
        clearDownstreamFromVillage();
        executor.execute(() -> {
            List<String> list = Arrays.asList("Umalihossur", "Hacholli", "Bagalwad");
            villages.postValue(list);
        });
    }

    public void onVillageSelected(String village) {
        this.selectedVillage = village;
        clearDownstreamFromSurvey();
        executor.execute(() -> {
            List<String> list = Arrays.asList("12", "14/A", "25", "42", "108");
            surveys.postValue(list);
        });
    }

    public void onSurveySelected(String survey) {
        this.selectedSurvey = survey;
        essas.postValue(Collections.emptyList());
        executor.execute(() -> {
            List<String> list = Arrays.asList("1", "2", "3/A", "3/B", "4");
            essas.postValue(list);
        });
    }

    public void onEssaSelected(String essa) {
        this.selectedEssa = essa;
    }

    // Helper clearing methods to maintain unidirectional data flow
    private void clearDownstreamFromTaluk() {
        taluks.postValue(Collections.emptyList());
        clearDownstreamFromHobli();
    }

    private void clearDownstreamFromHobli() {
        hoblis.postValue(Collections.emptyList());
        clearDownstreamFromVillage();
    }

    private void clearDownstreamFromVillage() {
        villages.postValue(Collections.emptyList());
        clearDownstreamFromSurvey();
    }

    private void clearDownstreamFromSurvey() {
        surveys.postValue(Collections.emptyList());
        essas.postValue(Collections.emptyList());
    }
}*/
