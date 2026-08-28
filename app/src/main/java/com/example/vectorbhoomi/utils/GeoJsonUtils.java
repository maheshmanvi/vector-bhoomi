package com.example.vectorbhoomi.utils;


import org.maplibre.android.geometry.LatLng;
import org.maplibre.android.geometry.LatLngBounds;
import org.maplibre.geojson.Point;
import org.maplibre.geojson.Polygon;

import java.util.List;

public class GeoJsonUtils {
    // BBox parsing & coordinate math

    /**
     * Converts a GeoJSON Polygon string (BBox) from PostGIS into MapLibre LatLngBounds.
     */
    public static LatLngBounds getBoundsFromGeoJson(String bboxGeoJson) {
        try {
            Polygon polygon = Polygon.fromJson(bboxGeoJson);
            List<Point> points = polygon.coordinates().get(0);

            LatLngBounds.Builder boundsBuilder = new LatLngBounds.Builder();

            // PostGIS ST_Envelope returns 5 points for a rectangle (start and end are the same)
            for (Point point : points) {
                boundsBuilder.include(new LatLng(point.latitude(), point.longitude()));
            }

            return boundsBuilder.build();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}