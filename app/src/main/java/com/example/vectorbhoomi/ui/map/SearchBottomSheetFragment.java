package com.example.vectorbhoomi.ui.map;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;

import com.example.vectorbhoomi.R;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputLayout;

import java.util.List;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class SearchBottomSheetFragment extends BottomSheetDialogFragment {

    private SearchViewModel viewModel;

    private TextInputLayout tilDistrict, tilTaluk, tilHobli, tilVillage, tilSurvey, tilEssa;
    private MaterialAutoCompleteTextView actvDistrict, actvTaluk, actvHobli, actvVillage, actvSurvey, actvEssa;
    private MaterialButton btnViewPlot;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.layout_cascading_search, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // This handles your dropdown cascading logic
        viewModel = new ViewModelProvider(this).get(SearchViewModel.class);

        // ADD THIS: This connects the bottom sheet to the MapActivity's drawing logic
        CadastralViewModel cadastralViewModel = new ViewModelProvider(requireActivity()).get(CadastralViewModel.class);

        initViews(view);
        setupObservers();
        setupListeners(cadastralViewModel); // Pass it to the listeners method
    }

    private void initViews(@NonNull View view) {
        tilDistrict = view.findViewById(R.id.tilDistrict);
        tilTaluk = view.findViewById(R.id.tilTaluk);
        tilHobli = view.findViewById(R.id.tilHobli);
        tilVillage = view.findViewById(R.id.tilVillage);
        tilSurvey = view.findViewById(R.id.tilSurvey);
        tilEssa = view.findViewById(R.id.tilEssa);

        actvDistrict = view.findViewById(R.id.actvDistrict);
        actvTaluk = view.findViewById(R.id.actvTaluk);
        actvHobli = view.findViewById(R.id.actvHobli);
        actvVillage = view.findViewById(R.id.actvVillage);
        actvSurvey = view.findViewById(R.id.actvSurvey);
        actvEssa = view.findViewById(R.id.actvEssa);

        btnViewPlot = view.findViewById(R.id.btnViewPlot);
    }

    private void setupObservers() {
        viewModel.getDistricts().observe(getViewLifecycleOwner(), list -> populateAdapter(actvDistrict, tilDistrict, list));
        viewModel.getTaluks().observe(getViewLifecycleOwner(), list -> populateAdapter(actvTaluk, tilTaluk, list));
        viewModel.getHoblis().observe(getViewLifecycleOwner(), list -> populateAdapter(actvHobli, tilHobli, list));
        viewModel.getVillages().observe(getViewLifecycleOwner(), list -> populateAdapter(actvVillage, tilVillage, list));
        viewModel.getSurveys().observe(getViewLifecycleOwner(), list -> populateAdapter(actvSurvey, tilSurvey, list));
        viewModel.getEssas().observe(getViewLifecycleOwner(), list -> populateAdapter(actvEssa, tilEssa, list));
    }

    private void populateAdapter(MaterialAutoCompleteTextView actv, TextInputLayout til, List<String> items) {
        actv.setText("", false); // Clear text safely without triggering filtering
        if (items != null && !items.isEmpty()) {
            ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_dropdown_item_1line, items);
            actv.setAdapter(adapter);
            til.setEnabled(true);
        } else {
            actv.setAdapter(null);
            til.setEnabled(false);
        }
    }

    private void setupListeners(CadastralViewModel cadastralViewModel) {
        actvDistrict.setOnItemClickListener((parent, view, position, id) -> {
            String selected = (String) parent.getItemAtPosition(position);
            viewModel.onDistrictSelected(selected);
            btnViewPlot.setEnabled(false);
        });

        actvTaluk.setOnItemClickListener((parent, view, position, id) -> {
            String selected = (String) parent.getItemAtPosition(position);
            viewModel.onTalukSelected(selected);
            btnViewPlot.setEnabled(false);
        });

        actvHobli.setOnItemClickListener((parent, view, position, id) -> {
            String selected = (String) parent.getItemAtPosition(position);
            viewModel.onHobliSelected(selected);
            btnViewPlot.setEnabled(false);
        });

        actvVillage.setOnItemClickListener((parent, view, position, id) -> {
            String selected = (String) parent.getItemAtPosition(position);
            viewModel.onVillageSelected(selected);
            // Village alone can be located if user doesn't specify survey
            btnViewPlot.setEnabled(true);
        });

        actvSurvey.setOnItemClickListener((parent, view, position, id) -> {
            String selected = (String) parent.getItemAtPosition(position);
            viewModel.onSurveySelected(selected);
            btnViewPlot.setEnabled(true);
        });

        actvEssa.setOnItemClickListener((parent, view, position, id) -> {
            String selected = (String) parent.getItemAtPosition(position);
            viewModel.onEssaSelected(selected);
            btnViewPlot.setEnabled(true);
        });

        btnViewPlot.setOnClickListener(v -> {
            // Trigger MapActivity polygon search & camera trajectory
            dismiss();
        });

        btnViewPlot.setOnClickListener(v -> {
            // 1. Read the final selected values from the UI
            String village = actvVillage.getText().toString();
            String survey = actvSurvey.getText().toString();
            String essa = actvEssa.getText().toString();

            // 2. Ensure the user selected the mandatory fields
            if (!village.isEmpty() && !survey.isEmpty() && !essa.isEmpty()) {
                // 3. Trigger the Go API call!
                cadastralViewModel.fetchAndHighlightField(village, survey, essa);
            }

            // 4. Close the bottom sheet so the user can see the map fly
            dismiss();
        });
    }
}