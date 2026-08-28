package com.example.vectorbhoomi.ui.map;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.vectorbhoomi.R;
import org.maplibre.android.style.layers.Property;

import android.Manifest;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.lifecycle.ViewModelProvider;

import com.example.vectorbhoomi.ui.settings.SettingsBottomSheetFragment;
import com.example.vectorbhoomi.utils.GeoJsonUtils;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import org.maplibre.android.MapLibre;
import org.maplibre.android.camera.CameraPosition;
import org.maplibre.android.camera.CameraUpdateFactory;
import org.maplibre.android.geometry.LatLng;
import org.maplibre.android.geometry.LatLngBounds;
import org.maplibre.android.location.LocationComponent;
import org.maplibre.android.location.LocationComponentActivationOptions;
import org.maplibre.android.location.modes.CameraMode;
import org.maplibre.android.location.modes.RenderMode;
import org.maplibre.android.maps.MapView;
import org.maplibre.android.maps.MapLibreMap;
import org.maplibre.android.maps.Style;
import org.maplibre.android.style.layers.FillLayer;
import org.maplibre.android.style.layers.LineLayer;
import org.maplibre.android.style.layers.PropertyFactory;
import org.maplibre.android.style.sources.GeoJsonSource;
import org.maplibre.android.style.sources.VectorSource;


import org.maplibre.android.offline.OfflineManager;
import org.maplibre.android.offline.OfflineRegion;
import org.maplibre.android.offline.OfflineRegionError;
import org.maplibre.android.offline.OfflineRegionStatus;
import org.maplibre.android.offline.OfflineTilePyramidRegionDefinition;
import org.json.JSONObject;
import android.util.Log;
import android.widget.Toast;


import dagger.hilt.android.AndroidEntryPoint;

import android.graphics.PointF;
import java.util.List;
import org.maplibre.geojson.Feature;



@AndroidEntryPoint
public class MapActivity extends AppCompatActivity {
    // Main Map screen & MapLibre lifecycle

    private MapView mapView;
    private MapLibreMap map;
    private CadastralViewModel viewModel;

    private static final String LAYER_SURVEY = "survey-lines";
    private static final String LAYER_HIGHLIGHT = "highlight-fill";
    private static final String SOURCE_VECTOR = "vector-tiles";
    private static final String SOURCE_HIGHLIGHT = "highlight-source";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        MapLibre.getInstance(this);
        setContentView(R.layout.activity_map);

        viewModel = new ViewModelProvider(this).get(CadastralViewModel.class);
        mapView = findViewById(R.id.mapView);
        mapView.onCreate(savedInstanceState);

        setupButtons();

        // Request location permission dynamically
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 1000);
        }

        mapView.getMapAsync(mapLibreMap -> {
            this.map = mapLibreMap;

            // To prevent the camera from zooming into the black void
            map.setMaxZoomPreference(19.0);

            map.setStyle(new Style.Builder().fromUri("asset://style.json"), style -> {
                setupLayers(style);
                observeViewModel(style);
                enableLocationComponent(style);
            });

            // To activate the click listener once the map is fully loaded
            setupMapClickListener();
        });
    }

    private void setupButtons() {
        findViewById(R.id.fabLocation).setOnClickListener(v -> {
            if (map != null && map.getLocationComponent().isLocationComponentActivated()) {
                android.location.Location loc = map.getLocationComponent().getLastKnownLocation();
                if (loc != null) {
                    map.animateCamera(CameraUpdateFactory.newCameraPosition(
                            new CameraPosition.Builder()
                                    .target(new LatLng(loc.getLatitude(), loc.getLongitude()))
                                    .zoom(16.0)
                                    .build()), 1000);
                }
            }
        });

        findViewById(R.id.fabSettings).setOnClickListener(v -> {
            SettingsBottomSheetFragment sheet = new SettingsBottomSheetFragment();
            sheet.show(getSupportFragmentManager(), SettingsBottomSheetFragment.TAG);
        });

        findViewById(R.id.fabSearch).setOnClickListener(v -> {
            SearchBottomSheetFragment sheet = new SearchBottomSheetFragment();
            sheet.show(getSupportFragmentManager(), "SearchBottomSheet");
        });
    }

    private void setupLayers(@NonNull Style style) {
        // 1. Highlight Layer (Fed by your Go API)
        style.addSource(new GeoJsonSource(SOURCE_HIGHLIGHT));
        FillLayer highlightLayer = new FillLayer(LAYER_HIGHLIGHT, SOURCE_HIGHLIGHT);
        highlightLayer.setProperties(
                PropertyFactory.fillColor(Color.parseColor("#FFEB3B")),
                PropertyFactory.fillOutlineColor(Color.RED)
        );
        style.addLayer(highlightLayer);

        // 2. Vector Tile Source (Fed by Martin Server)
        // MapLibre replaces {z}/{x}/{y} dynamically as the user zooms and pans
        String martinUrl = "http://10.0.2.2:3000/hissa_polygons/{z}/{x}/{y}.pbf";
        style.addSource(new VectorSource(SOURCE_VECTOR, martinUrl));

        // 3. Render the Survey Boundaries
        LineLayer surveyLayer = new LineLayer(LAYER_SURVEY, SOURCE_VECTOR);

        // IMPORTANT: The source layer name MUST match your PostGIS table name exactly
        surveyLayer.setSourceLayer("hissa_polygons");

        surveyLayer.setProperties(
                PropertyFactory.lineColor(Color.BLACK),
                PropertyFactory.lineWidth(2.0f)
        );

        // Prevent rendering the whole state at once (saves massive GPU memory)
        surveyLayer.setMinZoom(12f);

        // Put boundaries under the highlight layer
        style.addLayerBelow(surveyLayer, LAYER_HIGHLIGHT);
    }


    private void observeViewModel(@NonNull Style style) {
        // Reactively update map properties when User changes Settings
        viewModel.getMapSettings().observe(this, settings -> {
            if (settings == null) return;

            LineLayer surveyLayer = style.getLayerAs(LAYER_SURVEY);
            if (surveyLayer != null) {
                surveyLayer.setProperties(
                        PropertyFactory.lineWidth(settings.boundaryWidth),
                        PropertyFactory.lineColor(Color.parseColor(settings.surveyColor)),
                        // FIXED: Changed from PropertyFactory to Property for VISIBLE/NONE constants
                        PropertyFactory.visibility(settings.showLabels ? Property.VISIBLE : Property.NONE)
                );
            }

            FillLayer highlightLayer = style.getLayerAs(LAYER_HIGHLIGHT);
            if (highlightLayer != null) {
                highlightLayer.setProperties(
                        PropertyFactory.fillColor(Color.parseColor(settings.highlightColor))
                );
            }
        });

        // Reactively inject GeoJSON when a user searches a specific field
        viewModel.getHighlightGeoJson().observe(this, geoJson -> {
            if (geoJson != null) {
                GeoJsonSource highlightSource = style.getSourceAs(SOURCE_HIGHLIGHT);
                if (highlightSource != null) {
                    highlightSource.setGeoJson(geoJson);
                }
            }
        });

        viewModel.getCameraBBox().observe(this, bboxGeoJson -> {
            if (bboxGeoJson != null && map != null) {
                // 1. Convert the JSON string to MapLibre bounds
                LatLngBounds bounds = GeoJsonUtils.getBoundsFromGeoJson(bboxGeoJson);

                if (bounds != null) {
                    // 2. Define padding (Left, Top, Right, Bottom) in pixels
                    int padding = 150;

                    // 3. Fly the camera smoothly over 1.5 seconds (1500 ms)
                    map.animateCamera(
                            CameraUpdateFactory.newLatLngBounds(bounds, padding),
                            1500
                    );


                    // Trigger offline download for this specific bounds after flying there
                    downloadCurrentMapRegion("Saved_Survey_Area");
                }
            }
        });
    }

    @SuppressWarnings({"MissingPermission"})
    private void enableLocationComponent(@NonNull Style loadedMapStyle) {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            LocationComponent locationComponent = map.getLocationComponent();
            locationComponent.activateLocationComponent(
                    LocationComponentActivationOptions.builder(this, loadedMapStyle).build());
            locationComponent.setLocationComponentEnabled(true);
            locationComponent.setCameraMode(CameraMode.TRACKING);
            locationComponent.setRenderMode(RenderMode.COMPASS);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 1000 && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            if (map != null) {
                map.getStyle(this::enableLocationComponent);
            }
        }
    }

    //-----------
    // Add this method to MapActivity.java
    private void downloadCurrentMapRegion(String regionName) {
        if (map == null || map.getStyle() == null) return;

        Toast.makeText(this, "Downloading map for offline use...", Toast.LENGTH_SHORT).show();

        // 1. Get the current screen bounds and zoom level
        LatLngBounds bounds = map.getProjection().getVisibleRegion().latLngBounds;
        double currentZoom = map.getCameraPosition().zoom;
        String styleUrl = map.getStyle().getUri();
        float pixelRatio = getResources().getDisplayMetrics().density;

        // 2. Define the download region (Current zoom to max zoom 19)
        OfflineTilePyramidRegionDefinition definition = new OfflineTilePyramidRegionDefinition(
                styleUrl, bounds, currentZoom, 19.0, pixelRatio);

        // 3. Attach metadata (like the village name) so you can manage it later
        byte[] metadata;
        try {
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("region_name", regionName);
            metadata = jsonObject.toString().getBytes();
        } catch (Exception e) {
            metadata = new byte[0];
        }

        // 4. Start the download via OfflineManager
        OfflineManager offlineManager = OfflineManager.getInstance(this);
        offlineManager.createOfflineRegion(definition, metadata, new OfflineManager.CreateOfflineRegionCallback() {
            @Override
            public void onCreate(OfflineRegion offlineRegion) {
                offlineRegion.setDownloadState(OfflineRegion.STATE_ACTIVE);

                // Monitor the download progress
                offlineRegion.setObserver(new OfflineRegion.OfflineRegionObserver() {
                    @Override
                    public void onStatusChanged(OfflineRegionStatus status) {
                        double percentage = status.getRequiredResourceCount() >= 0
                                ? (100.0 * status.getCompletedResourceCount() / status.getRequiredResourceCount()) : 0.0;

                        if (status.isComplete()) {
                            Log.i("OfflineMap", "Download complete!");
                            // You can update a UI progress bar here
                        } else if (status.isRequiredResourceCountPrecise()) {
                            Log.i("OfflineMap", "Downloading: " + Math.round(percentage) + "%");
                        }
                    }

                    @Override
                    public void onError(OfflineRegionError error) {
                        Log.e("OfflineMap", "Error: " + error.getMessage() + ", Reason: " + error.getReason());
                    }

                    @Override
                    public void mapboxTileCountLimitExceeded(long limit) {
                        Log.e("OfflineMap", "MapLibre tile limit exceeded: " + limit);
                    }
                });
            }

            @Override
            public void onError(String error) {
                Log.e("OfflineMap", "Error creating region: " + error);
            }
        });
    }


    //-----
    // Add this method
    private void setupMapClickListener() {
        map.addOnMapClickListener(point -> {
            // 1. Convert the tapped GPS LatLng into an exact X/Y screen pixel
            PointF pixel = map.getProjection().toScreenLocation(point);

            // 2. Query the vector tiles at that pixel specifically on the survey layer
            List<Feature> features = map.queryRenderedFeatures(pixel, LAYER_SURVEY);

            if (!features.isEmpty()) {
                // 3. Grab the first feature found at the tap location
                Feature tappedField = features.get(0);

                // 4. Extract the properties embedded by Martin/PostgreSQL
                String village = tappedField.getStringProperty("village_code");
                String survey = tappedField.getStringProperty("survey_no");
                String hissa = tappedField.getStringProperty("hissa_no");

                if (village != null && survey != null) {
                    // 5. Instantly highlight the field via the Go API
                    // (This keeps the yellow highlight logic unified!)
                    viewModel.fetchAndHighlightField(village, survey, hissa);

                    // 6. Show the details bottom sheet
                    PropertyDetailsBottomSheet sheet = PropertyDetailsBottomSheet.newInstance(village, survey, hissa);
                    sheet.show(getSupportFragmentManager(), "PropertyDetails");

                    return true; // We successfully handled the click
                }
            }
            return false; // Let the map handle normal panning/zooming if they tapped empty space
        });
    }

    // --- Mandatory MapLibre Lifecycle for Memory Management ---
    @Override protected void onStart() { super.onStart(); mapView.onStart(); }
    @Override protected void onResume() { super.onResume(); mapView.onResume(); }
    @Override protected void onPause() { super.onPause(); mapView.onPause(); }
    @Override protected void onStop() { super.onStop(); mapView.onStop(); }
    @Override public void onLowMemory() { super.onLowMemory(); mapView.onLowMemory(); }
    @Override protected void onDestroy() { super.onDestroy(); mapView.onDestroy(); }
}
