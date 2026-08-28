package com.example.vectorbhoomi.di;

import com.example.vectorbhoomi.data.remote.CadastralApiService;

import javax.inject.Singleton;

import dagger.Module;
import dagger.Provides;
import dagger.hilt.InstallIn;
import dagger.hilt.components.SingletonComponent;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

@Module
@InstallIn(SingletonComponent.class)
public class NetworkModule {

    @Provides
    @Singleton
    public Retrofit provideRetrofit() {
        // 10.0.2.2 points to localhost on Windows from the Android Emulator
        return new Retrofit.Builder()
                .baseUrl("http://10.0.2.2:8080")
                .addConverterFactory(GsonConverterFactory.create())
                .build();
    }

    @Provides
    @Singleton
    public CadastralApiService provideCadastralApiService(Retrofit retrofit) {
        return retrofit.create(CadastralApiService.class);
    }
}