package com.example.vectorbhoomi.ui.settings;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;

import com.example.vectorbhoomi.R;
import com.example.vectorbhoomi.data.local.MapSettings;
import com.example.vectorbhoomi.ui.map.CadastralViewModel;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.slider.Slider;

import java.util.Objects;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class SettingsBottomSheetFragment extends BottomSheetDialogFragment {
    // Material 3 settings dialog

    public static final String TAG = "SettingsBottomSheet";

    private CadastralViewModel viewModel;
    private MaterialSwitch switchSurveyLabels;
    private Slider sliderBoundaryWidth;
    private ChipGroup chipGroupColors;
    private MaterialButton btnRestoreDefaults;

    private MapSettings currentSettings;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_map_settings, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Share the ViewModel with parent Activity
        viewModel = new ViewModelProvider(requireActivity()).get(CadastralViewModel.class);

        initViews(view);
        observeSettings();
        setupListeners();
    }

    private void initViews(@NonNull View view) {
        switchSurveyLabels = view.findViewById(R.id.switchSurveyLabels);
        sliderBoundaryWidth = view.findViewById(R.id.sliderBoundaryWidth);
        chipGroupColors = view.findViewById(R.id.chipGroupColors);
        btnRestoreDefaults = view.findViewById(R.id.btnRestoreDefaults);
    }

    private void observeSettings() {
        viewModel.getMapSettings().observe(getViewLifecycleOwner(), settings -> {
            if (settings == null) return;
            this.currentSettings = settings;

            switchSurveyLabels.setChecked(settings.showLabels);
            sliderBoundaryWidth.setValue(settings.boundaryWidth);

            if (Objects.equals(settings.highlightColor, "#00E5FF")) {
                chipGroupColors.check(R.id.chipCyan);
            } else if (Objects.equals(settings.highlightColor, "#FF9100")) {
                chipGroupColors.check(R.id.chipOrange);
            } else {
                chipGroupColors.check(R.id.chipYellow);
            }
        });
    }

    private void setupListeners() {
        switchSurveyLabels.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (currentSettings != null && buttonView.isPressed()) {
                currentSettings.showLabels = isChecked;
                viewModel.updateSettings(currentSettings);
            }
        });

        sliderBoundaryWidth.addOnSliderTouchListener(new Slider.OnSliderTouchListener() {
            @Override
            public void onStartTrackingTouch(@NonNull Slider slider) {}

            @Override
            public void onStopTrackingTouch(@NonNull Slider slider) {
                if (currentSettings != null) {
                    currentSettings.boundaryWidth = slider.getValue();
                    viewModel.updateSettings(currentSettings);
                }
            }
        });

        chipGroupColors.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (currentSettings != null && !checkedIds.isEmpty()) {
                int id = checkedIds.get(0);
                if (id == R.id.chipCyan) {
                    currentSettings.highlightColor = "#00E5FF";
                } else if (id == R.id.chipOrange) {
                    currentSettings.highlightColor = "#FF9100";
                } else {
                    currentSettings.highlightColor = "#FFEB3B";
                }
                viewModel.updateSettings(currentSettings);
            }
        });

        btnRestoreDefaults.setOnClickListener(v -> viewModel.resetSettingsToDefault());
    }
}