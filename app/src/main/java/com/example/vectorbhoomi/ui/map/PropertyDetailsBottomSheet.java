package com.example.vectorbhoomi.ui.map;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.vectorbhoomi.R;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

public class PropertyDetailsBottomSheet extends BottomSheetDialogFragment {

    private static final String ARG_VILLAGE = "village";
    private static final String ARG_SURVEY = "survey";
    private static final String ARG_HISSA = "hissa";

    public static PropertyDetailsBottomSheet newInstance(String village, String survey, String hissa) {
        PropertyDetailsBottomSheet fragment = new PropertyDetailsBottomSheet();
        Bundle args = new Bundle();
        args.putString(ARG_VILLAGE, village);
        args.putString(ARG_SURVEY, survey);
        args.putString(ARG_HISSA, hissa);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.layout_property_details, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        TextView tvVillage = view.findViewById(R.id.tvVillage);
        TextView tvSurvey = view.findViewById(R.id.tvSurvey);
        TextView tvHissa = view.findViewById(R.id.tvHissa);

        if (getArguments() != null) {
            tvVillage.setText("Village: " + getArguments().getString(ARG_VILLAGE, "N/A"));
            tvSurvey.setText("Survey No: " + getArguments().getString(ARG_SURVEY, "N/A"));
            tvHissa.setText("Hissa No: " + getArguments().getString(ARG_HISSA, "N/A"));
        }

        view.findViewById(R.id.btnClose).setOnClickListener(v -> dismiss());
    }
}