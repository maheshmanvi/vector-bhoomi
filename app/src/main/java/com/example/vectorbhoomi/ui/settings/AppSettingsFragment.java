package com.example.vectorbhoomi.ui.settings;


import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.example.vectorbhoomi.R;
import com.example.vectorbhoomi.ui.map.CadastralViewModel;
import com.google.android.material.chip.ChipGroup;

public class AppSettingsFragment extends Fragment {

    private CadastralViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // We will create fragment_app_settings.xml next
        return inflater.inflate(R.layout.fragment_app_settings, container, false);
    }


    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(CadastralViewModel.class);

        ChipGroup cgAppTheme = view.findViewById(R.id.cgAppTheme);

        viewModel.getMapSettings().observe(getViewLifecycleOwner(), settings -> {
            if (settings != null) {
                if (settings.appTheme == 1) cgAppTheme.check(R.id.chipThemeLight);
                else if (settings.appTheme == 2) cgAppTheme.check(R.id.chipThemeDark);
                else cgAppTheme.check(R.id.chipThemeSystem);
            }
        });

        cgAppTheme.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (!checkedIds.isEmpty() && viewModel.getMapSettings().getValue() != null) {
                int id = checkedIds.get(0);
                com.example.vectorbhoomi.data.local.MapSettings currentSettings = viewModel.getMapSettings().getValue();

                if (id == R.id.chipThemeLight) currentSettings.appTheme = 1;
                else if (id == R.id.chipThemeDark) currentSettings.appTheme = 2;
                else currentSettings.appTheme = 0;

                viewModel.updateSettings(currentSettings);
            }
        });


        androidx.appcompat.widget.Toolbar toolbar = view.findViewById(R.id.toolbarAppSettings);
        toolbar.setNavigationOnClickListener(v -> {
            androidx.navigation.Navigation.findNavController(view).navigateUp();
        });
    }
}