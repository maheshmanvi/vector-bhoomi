package com.example.vectorbhoomi.data.remote;

import android.os.Handler;
import android.os.Looper;
import androidx.annotation.NonNull;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.IOException;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class NominatimClient {

    private static final OkHttpClient client = new OkHttpClient();

    public interface SearchCallback {
        // Returns the GeoJSON boundary, the bounding box array, and the center coordinates
        void onResult(String geoJsonPolygon, double[] bbox, double centerLat, double centerLon);
        void onError(String message);
    }

    public static void searchLocation(String query, SearchCallback callback) {
        // Industry standard parameters: format=json, polygon_geojson=1 gets the borders
        String url = "https://nominatim.openstreetmap.org/search?q=" + query +
                "&format=json&polygon_geojson=1&limit=1";

        // Nominatim requires a custom User-Agent to prevent blocking
        Request request = new Request.Builder()
                .url(url)
                .header("User-Agent", "VectorBhoomiApp/1.0")
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {
                new Handler(Looper.getMainLooper()).post(() -> callback.onError("Network error"));
            }

            @Override
            public void onResponse(@NonNull Call call, @NonNull Response response) {
                try {
                    if (response.isSuccessful() && response.body() != null) {
                        JSONArray results = new JSONArray(response.body().string());
                        if (results.length() > 0) {
                            JSONObject firstResult = results.getJSONObject(0);

                            // Extract Center Points
                            double lat = firstResult.getDouble("lat");
                            double lon = firstResult.getDouble("lon");

                            // Extract Bounding Box [South, North, West, East] -> needs parsing
                            JSONArray bboxArr = firstResult.getJSONArray("boundingbox");
                            double[] bbox = new double[]{
                                    bboxArr.getDouble(0), bboxArr.getDouble(1),
                                    bboxArr.getDouble(2), bboxArr.getDouble(3)
                            };

                            // Extract the Border Geometry
                            JSONObject geojson = firstResult.getJSONObject("geojson");

                            new Handler(Looper.getMainLooper()).post(() ->
                                    callback.onResult(geojson.toString(), bbox, lat, lon));
                            return;
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
                new Handler(Looper.getMainLooper()).post(() -> callback.onError("Location not found"));
            }
        });
    }
}