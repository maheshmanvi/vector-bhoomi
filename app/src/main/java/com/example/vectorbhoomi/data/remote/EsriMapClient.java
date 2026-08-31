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

public class EsriMapClient {

    private static final OkHttpClient client = new OkHttpClient();

    // Renamed callback to reflect that we are returning a full metadata block
    public interface EsriMetadataCallback {
        void onMetadataFetched(String metadataString);
    }

    public static void fetchCaptureDate(double centerLat, double centerLon,
                                        double boundsWest, double boundsSouth,
                                        double boundsEast, double boundsNorth,
                                        int width, int height,
                                        EsriMetadataCallback callback) {

        String url = "https://server.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/identify" +
                "?geometry=" + centerLon + "," + centerLat +
                "&geometryType=esriGeometryPoint" +
                "&sr=4326" +
                "&tolerance=2" +
                "&mapExtent=" + boundsWest + "," + boundsSouth + "," + boundsEast + "," + boundsNorth +
                "&imageDisplay=" + width + "," + height + ",96" +
                "&returnGeometry=false" +
                "&f=json";

        Request request = new Request.Builder().url(url).build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {
                deliverResult("Unable to fetch metadata. Please check your connection.", callback);
            }

            @Override
            public void onResponse(@NonNull Call call, @NonNull Response response) {
                String captureDate = "Unknown Date";
                String resolution = "Unknown";
                String accuracy = "Unknown";
                String source = "Esri, Maxar";

                try {
                    if (response.isSuccessful() && response.body() != null) {
                        JSONObject json = new JSONObject(response.body().string());
                        JSONArray results = json.optJSONArray("results");
                        if (results != null && results.length() > 0) {
                            JSONObject attributes = results.getJSONObject(0).optJSONObject("attributes");
                            if (attributes != null) {
                                // FIXED: Using the exact JSON keys from your response
                                captureDate = attributes.optString("SRC_DATE2", attributes.optString("DATE (YYYYMMDD)", "Unknown Date"));
                                resolution = attributes.optString("RESOLUTION (M)", "Unknown") + " meters";
                                accuracy = attributes.optString("ACCURACY (M)", "Unknown") + " meters";
                                source = attributes.optString("SOURCE", attributes.optString("SOURCE_INFO", "Esri, Maxar"));
                            }
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }

                // Construct the comprehensive integrity message
                String finalMessage = "Source: " + source +
                        "\n\nAcquisition Date: " + captureDate +
                        "\nResolution: " + resolution +
                        "\nAccuracy: " + accuracy +
                        "\n\nCadastral Boundaries provided by Vector Bhoomi.";

                deliverResult(finalMessage, callback);
            }
        });
    }

    private static void deliverResult(String result, EsriMetadataCallback callback) {
        new Handler(Looper.getMainLooper()).post(() -> callback.onMetadataFetched(result));
    }
}