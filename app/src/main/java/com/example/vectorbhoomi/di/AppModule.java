package com.example.vectorbhoomi.di;

import android.content.Context;
import androidx.room.Room;

import com.example.vectorbhoomi.data.local.AppDatabase;
import com.example.vectorbhoomi.data.local.MapSettingsDao;

import dagger.Module;
import dagger.Provides;
import dagger.hilt.InstallIn;
import dagger.hilt.android.qualifiers.ApplicationContext;
import dagger.hilt.components.SingletonComponent;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import javax.inject.Singleton;

@Module
@InstallIn(SingletonComponent.class)
public class AppModule {
    // Room DB & Executor providers

    @Provides
    @Singleton
    public AppDatabase provideDatabase(@ApplicationContext Context context) {
        return Room.databaseBuilder(context, AppDatabase.class, "cadastral_db")
                .fallbackToDestructiveMigration()
                .build();
    }

    @Provides
    @Singleton
    public MapSettingsDao provideMapSettingsDao(AppDatabase database) {
        return database.mapSettingsDao();
    }

    // Thread pool for background network/DB operations
    @Provides
    @Singleton
    public ExecutorService provideExecutorService() {
        return Executors.newFixedThreadPool(4);
    }
}