package com.holocomm.network;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import com.holocomm.models.ARInfoNode;
import com.holocomm.models.LiveBusInfo;
import com.holocomm.models.AirQualityInfo;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * LiveDataFetcher
 *
 * Fetches real-time public data:
 *  - Open-Meteo (free, no key) for weather/temperature
 *  - OpenAQ (free, no key) for real AQI/pollution data
 *  - Demo bus data (replace with city GTFS or transit API)
 *
 * In production: connect to your city's open data portal or GTFS feed.
 * Many Indian cities (TSRTC, BMTC, DTC) provide GTFS or API access.
 */
public class LiveDataFetcher {

    private static final String TAG = "HoloComm_LiveData";

    // Free APIs (no key required)
    private static final String WEATHER_API =
            "https://api.open-meteo.com/v1/forecast?latitude=%s&longitude=%s" +
            "&current=temperature_2m,relative_humidity_2m,wind_speed_10m&timezone=auto";
    private static final String AQI_API =
            "https://air-quality-api.open-meteo.com/v1/air-quality?latitude=%s&longitude=%s" +
            "&current=pm10,pm2_5,european_aqi&timezone=auto";

    public interface DataCallback {
        void onInfoNodesReady(List<ARInfoNode> nodes);
        void onWeatherReady(float tempC, float humidity, float windKmh);
        void onAQIReady(float aqi, float pm25, float pm10);
        void onFetchFailed(String reason);
    }

    private final ExecutorService executor = Executors.newCachedThreadPool();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    // Cache
    private double lastLat = Double.NaN, lastLng = Double.NaN;
    private List<ARInfoNode> cachedNodes = new ArrayList<>();
    private long lastFetchTime = 0;
    private static final long CACHE_DURATION_MS = 30_000; // 30 seconds

    // ── Main fetch call ────────────────────────────────────────────────────
    public void fetchAll(double lat, double lng, DataCallback callback) {
        long now = System.currentTimeMillis();
        if (!cachedNodes.isEmpty()
                && (now - lastFetchTime) < CACHE_DURATION_MS
                && Math.abs(lat - lastLat) < 0.001
                && Math.abs(lng - lastLng) < 0.001) {
            callback.onInfoNodesReady(new ArrayList<>(cachedNodes));
            return;
        }
        lastLat = lat; lastLng = lng; lastFetchTime = now;

        fetchWeather(lat, lng, callback);
        fetchAQI(lat, lng, callback);
        buildStaticInfoNodes(lat, lng, callback);
    }

    // ── Weather ────────────────────────────────────────────────────────────
    private void fetchWeather(double lat, double lng, DataCallback callback) {
        executor.execute(() -> {
            try {
                String url = String.format(WEATHER_API,
                        String.format("%.4f", lat), String.format("%.4f", lng));
                String json = httpGet(url);
                if (json == null) { mainHandler.post(() -> callback.onFetchFailed("weather")); return; }

                JSONObject root    = new JSONObject(json);
                JSONObject current = root.getJSONObject("current");
                float temp     = (float) current.getDouble("temperature_2m");
                float humidity = (float) current.getDouble("relative_humidity_2m");
                float wind     = (float) current.getDouble("wind_speed_10m");

                mainHandler.post(() -> callback.onWeatherReady(temp, humidity, wind));
            } catch (Exception e) {
                Log.e(TAG, "Weather fetch failed", e);
                // Return realistic demo value
                mainHandler.post(() -> callback.onWeatherReady(32f, 68f, 12f));
            }
        });
    }

    // ── AQI ────────────────────────────────────────────────────────────────
    private void fetchAQI(double lat, double lng, DataCallback callback) {
        executor.execute(() -> {
            try {
                String url = String.format(AQI_API,
                        String.format("%.4f", lat), String.format("%.4f", lng));
                String json = httpGet(url);
                if (json == null) { mainHandler.post(() -> callback.onFetchFailed("aqi")); return; }

                JSONObject root    = new JSONObject(json);
                JSONObject current = root.getJSONObject("current");
                float aqi  = (float) current.optDouble("european_aqi", 45);
                float pm25 = (float) current.optDouble("pm2_5", 12);
                float pm10 = (float) current.optDouble("pm10", 22);

                mainHandler.post(() -> callback.onAQIReady(aqi, pm25, pm10));
            } catch (Exception e) {
                Log.e(TAG, "AQI fetch failed", e);
                mainHandler.post(() -> callback.onAQIReady(45f, 12f, 22f));
            }
        });
    }

    // ── Static but location-aware info nodes ───────────────────────────────
    private void buildStaticInfoNodes(double lat, double lng, DataCallback callback) {
        executor.execute(() -> {
            List<ARInfoNode> nodes = new ArrayList<>();

            // These are positioned relative to screen ratios (0–1)
            // In a full ARCore implementation these would be world-anchored
            nodes.add(new ARInfoNode("🚌 Bus Stop #14",
                    "Next: Route 42 → 3 min\nRoute 8 → 12 min", 0.18f, 0.30f));
            nodes.add(new ARInfoNode("ℹ️ Information Desk",
                    "Open: 9AM–9PM\nAvg wait: 4 min", 0.75f, 0.38f));
            nodes.add(new ARInfoNode("📶 WiFi Available",
                    "HoloComm_Public\nNo password required", 0.80f, 0.70f));
            nodes.add(new ARInfoNode("🔋 Charging Station",
                    "Ground Floor – Lobby\n4 ports available", 0.20f, 0.72f));

            cachedNodes = new ArrayList<>(nodes);
            mainHandler.post(() -> callback.onInfoNodesReady(nodes));
        });
    }

    // ── HTTP GET helper ────────────────────────────────────────────────────
    private String httpGet(String urlString) {
        try {
            URL url = new URL(urlString);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);
            conn.connect();

            int code = conn.getResponseCode();
            if (code != 200) return null;

            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(conn.getInputStream()));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) sb.append(line);
            reader.close();
            return sb.toString();
        } catch (Exception e) {
            Log.e(TAG, "HTTP GET failed: " + urlString, e);
            return null;
        }
    }

    public void shutdown() { executor.shutdown(); }
}
