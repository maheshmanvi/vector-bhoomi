package com.example.vectorbhoomi.ui.map;

import android.Manifest;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.PointF;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.constraintlayout.widget.ConstraintSet;
import androidx.core.app.ActivityCompat;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;

import com.example.vectorbhoomi.R;
import com.example.vectorbhoomi.data.local.MapSettings;
import com.example.vectorbhoomi.data.remote.EsriMapClient;
import com.example.vectorbhoomi.utils.GeoJsonUtils;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.navigation.NavigationView;

import org.maplibre.android.MapLibre;
import org.maplibre.android.camera.CameraPosition;
import org.maplibre.android.camera.CameraUpdateFactory;
import org.maplibre.android.geometry.LatLng;
import org.maplibre.android.geometry.LatLngBounds;
import org.maplibre.android.location.LocationComponent;
import org.maplibre.android.location.LocationComponentActivationOptions;
import org.maplibre.android.location.modes.CameraMode;
import org.maplibre.android.location.modes.RenderMode;
import org.maplibre.android.maps.MapLibreMap;
import org.maplibre.android.maps.MapView;
import org.maplibre.android.maps.Style;
import org.maplibre.android.style.layers.FillLayer;
import org.maplibre.android.style.layers.LineLayer;
import org.maplibre.android.style.layers.Property;
import org.maplibre.android.style.layers.PropertyFactory;
import org.maplibre.android.style.layers.SymbolLayer;
import org.maplibre.android.style.sources.GeoJsonSource;
import org.maplibre.android.style.sources.VectorSource;
import org.maplibre.geojson.Feature;

import java.util.List;

import dagger.hilt.android.AndroidEntryPoint;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import android.view.Gravity;

@AndroidEntryPoint
public class MapFragment extends Fragment {

    private MapView mapView;
    private MapLibreMap map;
    private CadastralViewModel viewModel;

    private static final String LAYER_SURVEY = "survey-lines";
    private static final String LAYER_HIGHLIGHT = "highlight-fill";
    private static final String SOURCE_VECTOR = "vector-tiles";
    private static final String SOURCE_HIGHLIGHT = "highlight-source";
    private static final String LAYER_LABELS = "survey-labels-layer";

    private String currentActiveStyle = "";
    private boolean isFullScreen = false;

    private CameraPosition savedCameraPosition;
    private View loadingOverlay;

    // 1. ADDED: A reusable, animated loader hider with failsafe protection
    private final Runnable hideLoaderRunnable = new Runnable() {
        @Override
        public void run() {
            if (loadingOverlay != null && loadingOverlay.getVisibility() == View.VISIBLE) {
                // Smoothly fade out the loader to prevent harsh flashing
                loadingOverlay.animate().alpha(0f).setDuration(400).withEndAction(() -> {
                    loadingOverlay.setVisibility(View.GONE);
                    loadingOverlay.setAlpha(1f); // Reset alpha for the next time it shows
                });
            }
        }
    };

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        MapLibre.getInstance(requireContext());
        return inflater.inflate(R.layout.activity_map, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(CadastralViewModel.class);

        mapView = view.findViewById(R.id.mapView);
        mapView.onCreate(savedInstanceState);
        loadingOverlay = view.findViewById(R.id.loadingOverlay);

        setupButtons(view);

        if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 1000);
        }

        mapView.getMapAsync(mapLibreMap -> {
            this.map = mapLibreMap;
            map.setMaxZoomPreference(19.0);

            // 1. HIDE DEFAULT WATERMARKS
            map.getUiSettings().setLogoEnabled(false);
            map.getUiSettings().setAttributionEnabled(false);

            // Enable the compass and anchor it to the bottom-right
            map.getUiSettings().setCompassEnabled(true);
            map.getUiSettings().setCompassGravity(Gravity.BOTTOM | Gravity.END);

            // Convert DP to pixels so it scales correctly on all phone sizes
            float density = getResources().getDisplayMetrics().density;
            int marginRight = (int) (16 * density);
            // 86dp (FAB margin) + 56dp (FAB height) + 16dp (Spacing) = 158dp
            int marginBottom = (int) (158 * density);

            map.getUiSettings().setCompassMargins(0, 0, marginRight, marginBottom);

            // 2. Restore Camera & Observers
            if (savedCameraPosition != null) {
                map.setCameraPosition(savedCameraPosition);
            }

            // 2. ADDED: Only hide the loader when the physical tiles have finished drawing on screen
            mapView.addOnDidFinishRenderingFrameListener(new MapView.OnDidFinishRenderingFrameListener() {
                @Override
                public void onDidFinishRenderingFrame(boolean b, double v, double v1) {
                    if (b && loadingOverlay.getVisibility() == View.VISIBLE) {
                        loadingOverlay.removeCallbacks(hideLoaderRunnable); // Cancel the failsafe timeout
                        loadingOverlay.post(hideLoaderRunnable); // Trigger the smooth fade out
                    }
                }
            });

            observeViewModel(view);
            setupMapClickListener();
        });
    }

    private void setupButtons(View view) {
        MaterialToolbar topAppBar = view.findViewById(R.id.topAppBar);
        DrawerLayout drawer = view.findViewById(R.id.drawerLayout);

        topAppBar.setNavigationOnClickListener(v -> drawer.openDrawer(GravityCompat.START));

        view.findViewById(R.id.btnSearch).setOnClickListener(v -> {
            SearchSurveyBottomSheet sheet = new SearchSurveyBottomSheet();
            sheet.show(getChildFragmentManager(), "SearchBottomSheet");
        });

        view.findViewById(R.id.fabLocation).setOnClickListener(v -> {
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

        view.findViewById(R.id.fabFullscreen).setOnClickListener(v -> {
            ConstraintLayout layout = (ConstraintLayout) view.findViewById(R.id.mapContainer).getParent();
            ConstraintSet set = new ConstraintSet();
            set.clone(layout);

            isFullScreen = !isFullScreen;
            if (isFullScreen) {
                set.constrainPercentHeight(R.id.mapContainer, 1.0f);
                view.findViewById(R.id.controlPanel).setVisibility(View.GONE);
                view.findViewById(R.id.appBarLayout).setVisibility(View.GONE);
            } else {
                set.constrainPercentHeight(R.id.mapContainer, 0.7f);
                view.findViewById(R.id.controlPanel).setVisibility(View.VISIBLE);
                view.findViewById(R.id.appBarLayout).setVisibility(View.VISIBLE);
            }
            set.applyTo(layout);
        });

        view.findViewById(R.id.fabRecenter).setOnClickListener(v -> {
            String bboxGeoJson = viewModel.getCameraBBox().getValue();
            if (bboxGeoJson != null && map != null) {
                LatLngBounds bounds = GeoJsonUtils.getBoundsFromGeoJson(bboxGeoJson);
                if (bounds != null) map.animateCamera(CameraUpdateFactory.newLatLngBounds(bounds, 150), 1000);
            }
        });

        NavigationView navView = view.findViewById(R.id.navigationView);
        navView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_settings) {
                Navigation.findNavController(view).navigate(R.id.action_map_to_appSettings);
            } else if (id == R.id.nav_map_settings) {
                Navigation.findNavController(view).navigate(R.id.action_map_to_mapSettings);
            }
            drawer.closeDrawer(GravityCompat.START);
            return true;
        });

        view.findViewById(R.id.fabInfo).setOnClickListener(v -> {
            if (map == null) return;

            // 1. Handle Vector Street Maps
            if (!"satellite".equals(currentActiveStyle)) {
                String providerName;
                String updateFrequency;

                if ("dark".equals(currentActiveStyle)) {
                    providerName = "Carto Dark Matter";
                    updateFrequency = "Monthly to Yearly (Official CARTO releases)";
                } else {
                    providerName = "OpenFreeMap Liberty";
                    updateFrequency = "Weekly (Official OpenFreeMap releases)";
                }

                new MaterialAlertDialogBuilder(requireContext())
                        .setTitle(providerName)
                        .setMessage("Source: © OpenStreetMap contributors.\n\nMap Updated on: " + updateFrequency + "\n\nCadastral Boundaries provided by Vector Bhoomi.")
                        .setIcon(R.drawable.map)
                        .setPositiveButton("Close", null)
                        .show();
                return;
            }

            // 2. Handle Satellite Maps via the new Reusable Client
            Toast.makeText(requireContext(), "Fetching satellite metadata...", Toast.LENGTH_SHORT).show();

            LatLng center = map.getCameraPosition().target;
            LatLngBounds bounds = map.getProjection().getVisibleRegion().latLngBounds;

            EsriMapClient.fetchCaptureDate(
                    center.getLatitude(), center.getLongitude(),
                    bounds.getLonWest(), bounds.getLatSouth(), bounds.getLonEast(), bounds.getLatNorth(),
                    mapView.getWidth(), mapView.getHeight(),
                    metadataString -> {
                        // Display the fully formatted string provided by the Client
                        if (isAdded() && getContext() != null) {
                            new MaterialAlertDialogBuilder(requireContext())
                                    .setTitle("Esri World Imagery")
                                    .setMessage(metadataString)
                                    .setIcon(R.drawable.map)
                                    .setPositiveButton("Close", null)
                                    .show();
                        }
                    }
            );
        });

        // 1. Wire the 3 New Bottom Sheets
        view.findViewById(R.id.btnSearchSurvey).setOnClickListener(v -> {
            new SearchSurveyBottomSheet().show(getChildFragmentManager(), "SurveySheet");
        });
        view.findViewById(R.id.btnSearchPlace).setOnClickListener(v -> {
            new SearchPlaceBottomSheet().show(getChildFragmentManager(), "PlaceSheet");
        });
        view.findViewById(R.id.btnSearchCoord).setOnClickListener(v -> {
            new SearchCoordBottomSheet().show(getChildFragmentManager(), "CoordSheet");
        });

        // 2. Updated Fullscreen Logic (Much cleaner now because of wrap_content!)
        view.findViewById(R.id.fabFullscreen).setOnClickListener(v -> {
            isFullScreen = !isFullScreen;
            if (isFullScreen) {
                view.findViewById(R.id.controlPanel).setVisibility(View.GONE);
                view.findViewById(R.id.appBarLayout).setVisibility(View.GONE);
            } else {
                view.findViewById(R.id.controlPanel).setVisibility(View.VISIBLE);
                view.findViewById(R.id.appBarLayout).setVisibility(View.VISIBLE);
            }
        });

    }

    private void setupLayers(@NonNull Style style) {
        style.addSource(new GeoJsonSource(SOURCE_HIGHLIGHT));
        FillLayer highlightLayer = new FillLayer(LAYER_HIGHLIGHT, SOURCE_HIGHLIGHT);
        style.addLayer(highlightLayer);

        String martinUrl = "http://192.168.1.15:3000/hissa_polygons/{z}/{x}/{y}.pbf";
        style.addSource(new VectorSource(SOURCE_VECTOR, martinUrl));

        LineLayer surveyLayer = new LineLayer(LAYER_SURVEY, SOURCE_VECTOR);
        surveyLayer.setSourceLayer("hissa_polygons");
        surveyLayer.setMinZoom(12f);
        style.addLayerBelow(surveyLayer, LAYER_HIGHLIGHT);

        SymbolLayer labelLayer = new SymbolLayer(LAYER_LABELS, SOURCE_VECTOR);
        labelLayer.setSourceLayer("hissa_polygons");
        labelLayer.setMinZoom(14f);
        labelLayer.setProperties(
                PropertyFactory.textField("{survey_no}"),
                PropertyFactory.textSize(14f),
                PropertyFactory.textColor(Color.BLACK),
                PropertyFactory.textHaloColor(Color.WHITE),
                PropertyFactory.textHaloWidth(1.0f)
        );
        style.addLayer(labelLayer);
    }

    private void observeViewModel(View view) {
        viewModel.getMapSettings().observe(getViewLifecycleOwner(), settings -> {
            if (settings == null || map == null) return;

            int targetNightMode = (settings.appTheme == 1) ? AppCompatDelegate.MODE_NIGHT_NO :
                    (settings.appTheme == 2) ? AppCompatDelegate.MODE_NIGHT_YES :
                    AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM;

            if (AppCompatDelegate.getDefaultNightMode() != targetNightMode) {
                if (map != null) savedCameraPosition = map.getCameraPosition();
                AppCompatDelegate.setDefaultNightMode(targetNightMode);
            }

            boolean isDarkTheme = (targetNightMode == AppCompatDelegate.MODE_NIGHT_YES) ||
                    (targetNightMode == AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM &&
                            (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES);

            String targetStyleId = (settings.mapViewType == 1) ? "satellite" : (isDarkTheme ? "dark" : "light");

            if (!targetStyleId.equals(currentActiveStyle)) {
                currentActiveStyle = targetStyleId;

                // 3. ADDED: Show Loader & Set Failsafe timeout
                loadingOverlay.setVisibility(View.VISIBLE);
                loadingOverlay.setAlpha(1f);
                loadingOverlay.removeCallbacks(hideLoaderRunnable);
                loadingOverlay.postDelayed(hideLoaderRunnable, 4000); // Failsafe: Force hide after 4 seconds if map gets stuck

                Style.Builder builder;
                if (settings.mapViewType == 1) {
                    String esriJson = "{\"version\": 8,\"sources\": {\"esri\": {\"type\": \"raster\",\"tiles\": [\"https://server.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/{z}/{y}/{x}\"],\"tileSize\": 256}},\"layers\": [{\"id\": \"satellite\",\"type\": \"raster\",\"source\": \"esri\"}]}";
                    builder = new Style.Builder().fromJson(esriJson);
                } else {
                    String uri = isDarkTheme ? "https://basemaps.cartocdn.com/gl/dark-matter-gl-style/style.json"
                            : "https://tiles.openfreemap.org/styles/liberty";
                    builder = new Style.Builder().fromUri(uri);
                }

                map.setStyle(builder, s -> {
                    setupLayers(s);
                    enableLocationComponent(s);

                    String currentGeoJson = viewModel.getHighlightGeoJson().getValue();
                    if (currentGeoJson != null) {
                        GeoJsonSource src = s.getSourceAs(SOURCE_HIGHLIGHT);
                        if (src != null) src.setGeoJson(currentGeoJson);
                    }
                    applySettingsToStyle(s, settings);
                    // Loader is intentionally NOT hidden here. The rendering listener will handle it!
                });
            } else {
                map.getStyle(s -> {
                    if (s.isFullyLoaded()) {
                        applySettingsToStyle(s, settings);
                    }
                    // Instantly hide loader if we are just tweaking colors/widths
                    loadingOverlay.removeCallbacks(hideLoaderRunnable);
                    loadingOverlay.setVisibility(View.GONE);
                });
            }
        });

        viewModel.getHighlightGeoJson().observe(getViewLifecycleOwner(), geoJson -> {
            if (geoJson != null && map != null) {
                map.getStyle(style -> {
                    if (style.isFullyLoaded()) {
                        GeoJsonSource highlightSource = style.getSourceAs(SOURCE_HIGHLIGHT);
                        if (highlightSource != null) highlightSource.setGeoJson(geoJson);
                    }
                });
            }
        });

        viewModel.getCameraBBox().observe(getViewLifecycleOwner(), bboxGeoJson -> {
            if (bboxGeoJson != null && map != null) {
                LatLngBounds bounds = GeoJsonUtils.getBoundsFromGeoJson(bboxGeoJson);
                if (bounds != null) {
                    map.animateCamera(CameraUpdateFactory.newLatLngBounds(bounds, 150), 1500);
                    view.findViewById(R.id.fabRecenter).setVisibility(View.VISIBLE);
                }
            }
        });
    }

    private void applySettingsToStyle(@NonNull Style style, @NonNull MapSettings settings) {
        boolean isDarkTheme = (settings.appTheme == 2) ||
                (settings.appTheme == 0 && (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES);

        LineLayer surveyLayer = style.getLayerAs(LAYER_SURVEY);
        if (surveyLayer != null) {
            surveyLayer.setProperties(
                    PropertyFactory.lineWidth(settings.boundaryWidth),
                    PropertyFactory.lineColor(Color.parseColor(settings.surveyColor))
            );
            if (settings.boundaryType == 1) surveyLayer.setProperties(PropertyFactory.lineDasharray(new Float[]{3f, 3f}));
            else if (settings.boundaryType == 2) surveyLayer.setProperties(PropertyFactory.lineDasharray(new Float[]{0.5f, 2f}));
            else surveyLayer.setProperties(PropertyFactory.lineDasharray(new Float[]{}));
        }

        FillLayer highlightLayer = style.getLayerAs(LAYER_HIGHLIGHT);
        if (highlightLayer != null) {
            highlightLayer.setProperties(PropertyFactory.fillColor(Color.parseColor(settings.highlightColor)));
        }

        SymbolLayer labelLayer = style.getLayerAs(LAYER_LABELS);
        if (labelLayer != null) {
            labelLayer.setProperties(
                    PropertyFactory.visibility(settings.showLabels ? Property.VISIBLE : Property.NONE),
                    PropertyFactory.textColor(isDarkTheme || settings.mapViewType == 1 ? Color.WHITE : Color.BLACK),
                    PropertyFactory.textHaloColor(isDarkTheme || settings.mapViewType == 1 ? Color.BLACK : Color.WHITE)
            );
        }
    }

    @SuppressWarnings({"MissingPermission"})
    private void enableLocationComponent(@NonNull Style loadedMapStyle) {
        if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            LocationComponent locationComponent = map.getLocationComponent();
            locationComponent.activateLocationComponent(LocationComponentActivationOptions.builder(requireContext(), loadedMapStyle).build());
            locationComponent.setLocationComponentEnabled(true);
            locationComponent.setCameraMode(CameraMode.NONE);
            locationComponent.setRenderMode(RenderMode.COMPASS);
        }
    }

    //---
    private void showDialogOnMainThread(String title, String message) {
        new Handler(Looper.getMainLooper()).post(() -> {
            if (isAdded() && getContext() != null) {
                new MaterialAlertDialogBuilder(requireContext())
                        .setTitle(title)
                        .setMessage(message)
                        .setIcon(android.R.drawable.ic_dialog_map)
                        .setPositiveButton("Close", null)
                        .show();
            }
        });
    }



    //--
    private void setupMapClickListener() {
        map.addOnMapClickListener(point -> {
            PointF pixel = map.getProjection().toScreenLocation(point);
            List<Feature> features = map.queryRenderedFeatures(pixel, LAYER_SURVEY);

            if (!features.isEmpty()) {
                Feature tappedField = features.get(0);
                String village = tappedField.getStringProperty("village_code");
                String survey = tappedField.getStringProperty("survey_no");
                String hissa = tappedField.getStringProperty("hissa_no");

                if (village != null && survey != null) {
                    viewModel.fetchAndHighlightField(village, survey, hissa);
                    PropertyDetailsBottomSheet sheet = PropertyDetailsBottomSheet.newInstance(village, survey, hissa);
                    sheet.show(getChildFragmentManager(), "PropertyDetails");
                    return true;
                }
            }
            return false;
        });
    }

    @Override public void onStart() { super.onStart(); if (mapView != null) mapView.onStart(); }
    @Override public void onResume() { super.onResume(); if (mapView != null) mapView.onResume(); }
    @Override public void onPause() { super.onPause(); if (mapView != null) mapView.onPause(); }
    @Override public void onStop() { super.onStop(); if (mapView != null) mapView.onStop(); }
    @Override public void onLowMemory() { super.onLowMemory(); if (mapView != null) mapView.onLowMemory(); }

    @Override
    public void onDestroyView() {
        super.onDestroyView();

        if (map != null) {
            savedCameraPosition = map.getCameraPosition();
        }

        currentActiveStyle = "";

        // Remove pending callbacks to prevent memory leaks
        if (loadingOverlay != null) {
            loadingOverlay.removeCallbacks(hideLoaderRunnable);
        }

        if (mapView != null) {
            mapView.onDestroy();
            mapView = null;
        }
    }
}

