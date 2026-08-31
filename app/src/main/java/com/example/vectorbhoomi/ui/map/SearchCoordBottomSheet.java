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

public class SearchCoordBottomSheet extends BottomSheetDialogFragment {
    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.layout_search_coord, container, false);
    }
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        CadastralViewModel cadastralViewModel = new ViewModelProvider(requireActivity()).get(CadastralViewModel.class);
        TextInputEditText etLat = view.findViewById(R.id.etLat);
        TextInputEditText etLon = view.findViewById(R.id.etLon);

        view.findViewById(R.id.btnSubmit).setOnClickListener(v -> {
            String latStr = etLat.getText() != null ? etLat.getText().toString().trim() : "";
            String lonStr = etLon.getText() != null ? etLon.getText().toString().trim() : "";

            if (latStr.isEmpty() || lonStr.isEmpty()) {
                Toast.makeText(requireContext(), "Enter both latitude and longitude", Toast.LENGTH_SHORT).show();
                return;
            }
            try {
                double lat = Double.parseDouble(latStr);
                double lon = Double.parseDouble(lonStr);
                if (lat < -90 || lat > 90 || lon < -180 || lon > 180) {
                    Toast.makeText(requireContext(), "Coordinates out of bounds", Toast.LENGTH_SHORT).show();
                    return;
                }
                cadastralViewModel.searchByCoordinates(lat, lon);
                dismiss();
            } catch (NumberFormatException e) {
                Toast.makeText(requireContext(), "Invalid number format", Toast.LENGTH_SHORT).show();
            }
        });
    }
}