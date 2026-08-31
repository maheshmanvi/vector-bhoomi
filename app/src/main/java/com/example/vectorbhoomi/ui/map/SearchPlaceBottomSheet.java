package com.example.vectorbhoomi.ui.map;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;
import com.example.vectorbhoomi.R;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.textfield.TextInputEditText;

public class SearchPlaceBottomSheet extends BottomSheetDialogFragment {
    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.layout_search_place, container, false);
    }
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        CadastralViewModel cadastralViewModel = new ViewModelProvider(requireActivity()).get(CadastralViewModel.class);
        TextInputEditText etPlace = view.findViewById(R.id.etPlaceName);

        view.findViewById(R.id.btnSubmit).setOnClickListener(v -> {
            String query = etPlace.getText() != null ? etPlace.getText().toString().trim() : "";
            if (query.isEmpty()) {
                Toast.makeText(requireContext(), "Please enter a place name", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(requireContext(), "Searching...", Toast.LENGTH_SHORT).show();
                cadastralViewModel.searchPlaceByName(query);
                dismiss();
            }
        });
    }
}