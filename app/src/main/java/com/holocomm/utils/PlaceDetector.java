package com.holocomm.utils;

import android.content.Context;

import com.holocomm.models.PlaceInfo;

import java.util.Arrays;
import java.util.List;

/**
 * PlaceDetector
 *
 * Takes raw OCR text and GPS coordinates and identifies the likely place.
 * In production: send text + coords to a backend NLP service or use
 * Google Places Nearby Search to correlate.
 */
public class PlaceDetector {

    public interface PlaceDetectionCallback {
        void onPlaceDetected(PlaceInfo place);
        void onPlaceDetectionFailed();
    }

    // Keywords mapped to place categories
    private static final List<String> HOSPITAL_KEYS   = Arrays.asList("hospital", "clinic", "emergency", "casualty", "icu", "pharmacy");
    private static final List<String> TRANSPORT_KEYS  = Arrays.asList("platform", "railway", "airport", "terminal", "gate", "departure", "arrival", "boarding");
    private static final List<String> MALL_KEYS       = Arrays.asList("mall", "shopping", "store", "floor", "outlet", "food court");
    private static final List<String> EXIT_KEYS       = Arrays.asList("exit", "emergency exit", "fire exit", "escape");
    private static final List<String> BUS_KEYS        = Arrays.asList("bus stop", "route", "bus", "schedule");
    private static final List<String> OFFICE_KEYS     = Arrays.asList("office", "reception", "meeting room", "lobby", "conference");

    private final Context context;
    private final PlaceDetectionCallback callback;

    public PlaceDetector(Context context, PlaceDetectionCallback callback) {
        this.context  = context;
        this.callback = callback;
    }

    public void detectPlace(String ocrText, double lat, double lng) {
        if (ocrText == null || ocrText.trim().isEmpty()) {
            callback.onPlaceDetectionFailed();
            return;
        }

        String lower = ocrText.toLowerCase();
        PlaceInfo detected = null;

        if (containsAny(lower, HOSPITAL_KEYS)) {
            detected = new PlaceInfo("Medical Facility", "24/7 Emergency",
                    extractWaitTime(lower), "~85 m");

        } else if (containsAny(lower, TRANSPORT_KEYS)) {
            String label = extractPlatformLabel(ocrText);
            detected = new PlaceInfo("Transport Hub – " + label,
                    "Operational", 5, "~60 m");

        } else if (containsAny(lower, EXIT_KEYS)) {
            detected = new PlaceInfo("Emergency Exit", "Always Open", 0, "~15 m");

        } else if (containsAny(lower, BUS_KEYS)) {
            detected = new PlaceInfo("Bus Stop", "Check schedule", 3, "~20 m");

        } else if (containsAny(lower, MALL_KEYS)) {
            detected = new PlaceInfo("Shopping Area", "10AM–10PM", 0, "~40 m");

        } else if (containsAny(lower, OFFICE_KEYS)) {
            detected = new PlaceInfo("Office Building", "9AM–6PM", 8, "~30 m");
        }

        if (detected != null) {
            callback.onPlaceDetected(detected);
        } else {
            callback.onPlaceDetectionFailed();
        }
    }

    private boolean containsAny(String text, List<String> keywords) {
        for (String kw : keywords) {
            if (text.contains(kw)) return true;
        }
        return false;
    }

    private int extractWaitTime(String text) {
        // Simple heuristic: look for digits near "wait" or "min"
        try {
            String[] tokens = text.split("\\s+");
            for (int i = 0; i < tokens.length - 1; i++) {
                if (tokens[i].matches("\\d+") &&
                        (tokens[i + 1].startsWith("min") || tokens[i - 1 > 0 ? i - 1 : 0].contains("wait"))) {
                    return Integer.parseInt(tokens[i]);
                }
            }
        } catch (Exception ignored) {}
        return 12; // default
    }

    private String extractPlatformLabel(String text) {
        // Try to extract platform number from OCR text
        java.util.regex.Matcher m = java.util.regex.Pattern
                .compile("(?i)platform\\s*([\\w]+)")
                .matcher(text);
        if (m.find()) return "Platform " + m.group(1);

        m = java.util.regex.Pattern
                .compile("(?i)(gate|terminal|gate)\\s*([\\w]+)")
                .matcher(text);
        if (m.find()) return m.group(1) + " " + m.group(2);

        return "Transit Point";
    }
}
