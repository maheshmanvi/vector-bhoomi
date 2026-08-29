package com.example.vectorbhoomi.ui.settings;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;

import com.example.vectorbhoomi.R;
import com.example.vectorbhoomi.data.local.MapSettings;
import com.example.vectorbhoomi.ui.map.CadastralViewModel;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.slider.Slider;

public class MapSettingsFragment extends Fragment {

    private CadastralViewModel viewModel;
    private MapSettings currentSettings;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_map_settings, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Wire up the Back Button
        MaterialToolbar toolbar = view.findViewById(R.id.toolbarMapSettings);
        toolbar.setNavigationOnClickListener(v -> Navigation.findNavController(view).navigateUp());

        // Scope to the Activity so state is shared with the Map
        viewModel = new ViewModelProvider(requireActivity()).get(CadastralViewModel.class);

        ChipGroup cgBoundaryType = view.findViewById(R.id.cgBoundaryType);
        ChipGroup cgBoundaryColor = view.findViewById(R.id.cgBoundaryColor);
        ChipGroup cgHighlightColor = view.findViewById(R.id.cgHighlightColor);
        MaterialSwitch switchLabels = view.findViewById(R.id.switchLabels);
        Slider sliderBoundaryWidth = view.findViewById(R.id.sliderBoundaryWidth);

        ChipGroup cgMapViewType = view.findViewById(R.id.cgMapViewType);

        // 1. Observe and bind settings
        viewModel.getMapSettings().observe(getViewLifecycleOwner(), settings -> {
            if (settings != null && currentSettings == null) {
                currentSettings = settings;

                // Set Map View Chip
                if (settings.mapViewType == 1) cgMapViewType.check(R.id.chipMapSatellite);
                else cgMapViewType.check(R.id.chipMapStreet);

                // Boundary Line Type
                if (settings.boundaryType == 1) cgBoundaryType.check(R.id.chipBoundDashed);
                else if (settings.boundaryType == 2) cgBoundaryType.check(R.id.chipBoundDotted);
                else cgBoundaryType.check(R.id.chipBoundSolid);

                // Boundary Color
                if ("#FFFFFF".equalsIgnoreCase(settings.surveyColor)) cgBoundaryColor.check(R.id.chipColorWhite);
                else if ("#1E88E5".equalsIgnoreCase(settings.surveyColor)) cgBoundaryColor.check(R.id.chipColorBlue);
                else if ("#E53935".equalsIgnoreCase(settings.surveyColor)) cgBoundaryColor.check(R.id.chipColorRed);
                else cgBoundaryColor.check(R.id.chipColorBlack);

                // Highlight Color
                if ("#4CAF50".equalsIgnoreCase(settings.highlightColor)) cgHighlightColor.check(R.id.chipHighlightGreen);
                else if ("#FF9800".equalsIgnoreCase(settings.highlightColor)) cgHighlightColor.check(R.id.chipHighlightOrange);
                else if ("#00BCD4".equalsIgnoreCase(settings.highlightColor)) cgHighlightColor.check(R.id.chipHighlightCyan);
                else cgHighlightColor.check(R.id.chipHighlightYellow);

                switchLabels.setChecked(settings.showLabels);
                sliderBoundaryWidth.setValue(settings.boundaryWidth);
            }
        });

        cgMapViewType.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (currentSettings != null && !checkedIds.isEmpty()) {
                currentSettings.mapViewType = (checkedIds.get(0) == R.id.chipMapSatellite) ? 1 : 0;
                viewModel.updateSettings(currentSettings);
            }
        });

        // 2. Listeners
        cgBoundaryType.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (currentSettings != null && !checkedIds.isEmpty()) {
                int id = checkedIds.get(0);
                if (id == R.id.chipBoundDashed) currentSettings.boundaryType = 1;
                else if (id == R.id.chipBoundDotted) currentSettings.boundaryType = 2;
                else currentSettings.boundaryType = 0;
                viewModel.updateSettings(currentSettings);
            }
        });

        cgBoundaryColor.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (currentSettings != null && !checkedIds.isEmpty()) {
                int id = checkedIds.get(0);
                if (id == R.id.chipColorWhite) currentSettings.surveyColor = "#FFFFFF";
                else if (id == R.id.chipColorBlue) currentSettings.surveyColor = "#1E88E5";
                else if (id == R.id.chipColorRed) currentSettings.surveyColor = "#E53935";
                else currentSettings.surveyColor = "#000000";
                viewModel.updateSettings(currentSettings);
            }
        });

        cgHighlightColor.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (currentSettings != null && !checkedIds.isEmpty()) {
                int id = checkedIds.get(0);
                if (id == R.id.chipHighlightGreen) currentSettings.highlightColor = "#4CAF50";
                else if (id == R.id.chipHighlightOrange) currentSettings.highlightColor = "#FF9800";
                else if (id == R.id.chipHighlightCyan) currentSettings.highlightColor = "#00BCD4";
                else currentSettings.highlightColor = "#FFEB3B";
                viewModel.updateSettings(currentSettings);
            }
        });

        switchLabels.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (currentSettings != null) {
                currentSettings.showLabels = isChecked;
                viewModel.updateSettings(currentSettings);
            }
        });

        sliderBoundaryWidth.addOnChangeListener((slider, value, fromUser) -> {
            if (currentSettings != null && fromUser) {
                currentSettings.boundaryWidth = value;
                viewModel.updateSettings(currentSettings);
            }
        });
    }
}