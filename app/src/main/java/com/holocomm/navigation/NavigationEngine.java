package com.holocomm.navigation;

import android.location.Location;

/**
 * NavigationEngine
 *
 * Provides real-time GPS-based bearing and distance calculations.
 * Uses the Haversine formula for accurate geodesic distance on Earth's surface.
 *
 * Core formula:
 *   bearing  = atan2(sin(dLng)*cos(lat2), cos(lat1)*sin(lat2) - sin(lat1)*cos(lat2)*cos(dLng))
 *   distance = 2R * asin(sqrt(sin²(dLat/2) + cos(lat1)*cos(lat2)*sin²(dLng/2)))
 *
 * AR screen angle = (gpsBearing − compassAzimuth + 360) % 360
 */
public class NavigationEngine {

    private static final double EARTH_RADIUS_M = 6_371_000.0; // metres

    // ── Bearing ────────────────────────────────────────────────────────────
    /**
     * Calculate compass bearing (0–360°) from user position to destination.
     * 0° = North, 90° = East, 180° = South, 270° = West.
     */
    public static float calculateBearing(double userLat, double userLng,
                                         double destLat, double destLng) {
        double lat1  = Math.toRadians(userLat);
        double lat2  = Math.toRadians(destLat);
        double dLng  = Math.toRadians(destLng - userLng);

        double y = Math.sin(dLng) * Math.cos(lat2);
        double x = Math.cos(lat1) * Math.sin(lat2)
                 - Math.sin(lat1) * Math.cos(lat2) * Math.cos(dLng);

        float bearing = (float) Math.toDegrees(Math.atan2(y, x));
        return (bearing + 360f) % 360f;
    }

    // ── Distance ───────────────────────────────────────────────────────────
    /**
     * Calculate great-circle distance in metres between two GPS points.
     */
    public static float calculateDistance(double userLat, double userLng,
                                          double destLat, double destLng) {
        double lat1 = Math.toRadians(userLat);
        double lat2 = Math.toRadians(destLat);
        double dLat = Math.toRadians(destLat - userLat);
        double dLng = Math.toRadians(destLng - userLng);

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                 + Math.cos(lat1) * Math.cos(lat2)
                 * Math.sin(dLng / 2) * Math.sin(dLng / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return (float) (EARTH_RADIUS_M * c);
    }

    // ── Screen Angle ───────────────────────────────────────────────────────
    /**
     * Convert GPS bearing to on-screen arrow angle by subtracting the phone's
     * current compass azimuth. This makes the arrow point correctly regardless
     * of which direction the user is facing.
     *
     * @param gpsBearing     0–360° from user to destination (north = 0)
     * @param compassAzimuth 0–360° current phone heading (north = 0)
     * @return angle in degrees for canvas.rotate() — 0 = arrow points up (toward destination)
     */
    public static float toScreenAngle(float gpsBearing, float compassAzimuth) {
        return (gpsBearing - compassAzimuth + 360f) % 360f;
    }

    // ── Formatted distance string ──────────────────────────────────────────
    public static String formatDistance(float metres) {
        if (metres < 10)   return "You are here";
        if (metres < 1000) return Math.round(metres) + " m";
        return String.format("%.1f km", metres / 1000f);
    }

    // ── Arrival check ──────────────────────────────────────────────────────
    public static boolean hasArrived(float distanceMetres) {
        return distanceMetres < 8f; // within 8 metres = arrived
    }

    // ── Android Location convenience ───────────────────────────────────────
    public static float bearingFromLocation(Location from, double destLat, double destLng) {
        return calculateBearing(from.getLatitude(), from.getLongitude(), destLat, destLng);
    }

    public static float distanceFromLocation(Location from, double destLat, double destLng) {
        return calculateDistance(from.getLatitude(), from.getLongitude(), destLat, destLng);
    }
}
