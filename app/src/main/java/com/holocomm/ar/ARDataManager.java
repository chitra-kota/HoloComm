package com.holocomm.ar;

import android.content.Context;
import android.util.Log;

import com.holocomm.models.ARInfoNode;
import com.holocomm.models.PlaceInfo;

import java.util.ArrayList;
import java.util.List;

/**
 * ARDataManager
 *
 * Manages fetching, caching, and distributing data to the AR overlay.
 * In production this would connect to Firebase / Node.js backend.
 * For the demo we use rich mock data that simulates real responses.
 */
public class ARDataManager {

    private static final String TAG = "ARDataManager";
    private final Context context;
    private DataUpdateListener listener;

    public interface DataUpdateListener {
        void onInfoNodesUpdated(List<ARInfoNode> nodes);
        void onEmergencyAlert(String message, String route);
    }

    public ARDataManager(Context context) {
        this.context = context;
    }

    public void setDataUpdateListener(DataUpdateListener l) {
        listener = l;
    }

    /**
     * Fetch context-aware info nodes for a given location.
     * In production: GET /api/nearby?lat=X&lng=Y → JSON
     */
    public void fetchNearbyInfo(double lat, double lng) {
        // Simulate network latency with a mock response
        List<ARInfoNode> nodes = generateMockNodes(lat, lng);
        if (listener != null) {
            listener.onInfoNodesUpdated(nodes);
        }
    }

    private List<ARInfoNode> generateMockNodes(double lat, double lng) {
        List<ARInfoNode> nodes = new ArrayList<>();

        // These would come from a backend / IoT sensors
        nodes.add(new ARInfoNode(
                "Bus Stop #14",
                "Next bus: 3 min | Route 42",
                0.2f, 0.35f));

        nodes.add(new ARInfoNode(
                "Information Desk",
                "Open: 9AM–9PM | Avg wait: 4 min",
                0.75f, 0.4f));

        nodes.add(new ARInfoNode(
                "AQI: Good (45)",
                "PM2.5: 12 µg/m³",
                0.5f, 0.15f));

        nodes.add(new ARInfoNode(
                "WiFi Available",
                "HoloComm_Public | No password",
                0.8f, 0.75f));

        return nodes;
    }

    /**
     * Mock emergency alert trigger.
     * In production: Firebase Realtime DB push triggers this.
     */
    public void simulateEmergencyAlert() {
        if (listener != null) {
            listener.onEmergencyAlert(
                    "FIRE ALARM ACTIVATED – Floor 3",
                    "Use staircase B → Exit East → Assembly Point A"
            );
        }
    }

    /**
     * Return mock place info by detected text keyword.
     */
    public PlaceInfo getPlaceInfoByKeyword(String keyword) {
        keyword = keyword.toLowerCase();

        if (keyword.contains("hospital") || keyword.contains("clinic")) {
            return new PlaceInfo("City General Hospital",
                    "24/7 Emergency", 12, "~85 m");
        } else if (keyword.contains("airport") || keyword.contains("terminal")) {
            return new PlaceInfo("International Terminal 2",
                    "5:00 AM – 11:59 PM", 25, "~300 m");
        } else if (keyword.contains("platform") || keyword.contains("railway")) {
            return new PlaceInfo("Railway Station Platform 3",
                    "Operational", 5, "~60 m");
        } else if (keyword.contains("mall") || keyword.contains("shop")) {
            return new PlaceInfo("CityMall Ground Floor",
                    "10:00 AM – 10:00 PM", 0, "~40 m");
        } else if (keyword.contains("exit") || keyword.contains("emergency")) {
            return new PlaceInfo("Emergency Exit",
                    "Always Open", 0, "~15 m");
        }
        return new PlaceInfo("Unknown Location",
                "No info available", 0, "-- m");
    }
}
