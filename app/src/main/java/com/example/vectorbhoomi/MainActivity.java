package com.example.vectorbhoomi;

import android.os.Bundle;
import android.view.WindowInsets;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import com.example.vectorbhoomi.ui.map.CadastralViewModel;
import com.google.android.material.internal.EdgeToEdgeUtils;

import dagger.hilt.android.AndroidEntryPoint;




@AndroidEntryPoint
public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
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

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.nav_host_fragment), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
}