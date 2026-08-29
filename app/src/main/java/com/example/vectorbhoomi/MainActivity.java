package com.example.vectorbhoomi;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.lifecycle.ViewModelProvider;

import com.example.vectorbhoomi.ui.map.CadastralViewModel;
import com.google.android.material.internal.EdgeToEdgeUtils;

import dagger.hilt.android.AndroidEntryPoint;




@AndroidEntryPoint
public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Listen for Theme Settings globally
        CadastralViewModel viewModel = new ViewModelProvider(this).get(CadastralViewModel.class);
        viewModel.getMapSettings().observe(this, settings -> {
            if (settings != null) {
                int targetNightMode = (settings.appTheme == 1) ? AppCompatDelegate.MODE_NIGHT_NO :
                        (settings.appTheme == 2) ? AppCompatDelegate.MODE_NIGHT_YES :
                        AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM;

                if (AppCompatDelegate.getDefaultNightMode() != targetNightMode) {
                    AppCompatDelegate.setDefaultNightMode(targetNightMode);
                }
            }
        });
    }
}