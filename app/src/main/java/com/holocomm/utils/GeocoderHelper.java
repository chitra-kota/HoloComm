package com.holocomm.utils;

import android.content.Context;
import android.location.Address;
import android.location.Geocoder;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.io.IOException;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * GeocoderHelper
 *
 * Provides real reverse geocoding using Android's Geocoder API.
 * Converts GPS lat/lng → human-readable area name, street, city.
 *
 * All geocoder calls happen off the main thread to avoid blocking the UI.
 */
public class GeocoderHelper {

    private static final String TAG = "HoloComm_Geocoder";

    public interface GeocodeCallback {
        void onGeocodeResult(String areaName, String fullAddress, String city);
        void onGeocodeFailed();
    }

    private final Context context;
    private final Geocoder geocoder;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    // Cache last result to avoid repeated calls for same location
    private double lastLat = Double.NaN, lastLng = Double.NaN;
    private String cachedArea = null, cachedAddress = null, cachedCity = null;
    private static final double CACHE_THRESHOLD = 0.0005; // ~55m

    public GeocoderHelper(Context context) {
        this.context = context;
        this.geocoder = new Geocoder(context, Locale.getDefault());
    }

    /**
     * Reverse geocode a GPS position.
     * Returns cached result immediately if user hasn't moved significantly.
     */
    public void reverseGeocode(double lat, double lng, GeocodeCallback callback) {
        // Use cache if user hasn't moved much
        if (cachedArea != null
                && Math.abs(lat - lastLat) < CACHE_THRESHOLD
                && Math.abs(lng - lastLng) < CACHE_THRESHOLD) {
            callback.onGeocodeResult(cachedArea, cachedAddress, cachedCity);
            return;
        }

        executor.execute(() -> {
            try {
                if (!Geocoder.isPresent()) {
                    mainHandler.post(callback::onGeocodeFailed);
                    return;
                }

                List<Address> addresses = geocoder.getFromLocation(lat, lng, 1);

                if (addresses != null && !addresses.isEmpty()) {
                    Address addr = addresses.get(0);

                    // Build area name from most specific → least specific
                    String area = addr.getSubLocality();
                    if (area == null || area.isEmpty()) area = addr.getLocality();
                    if (area == null || area.isEmpty()) area = addr.getSubAdminArea();
                    if (area == null || area.isEmpty()) area = addr.getAdminArea();
                    if (area == null || area.isEmpty()) area = "Unknown Area";

                    String street = addr.getThoroughfare();
                    if (street == null) street = addr.getFeatureName();
                    if (street == null) street = area;

                    String city = addr.getLocality();
                    if (city == null) city = addr.getAdminArea();
                    if (city == null) city = "";

                    // Build full address string
                    StringBuilder fullAddr = new StringBuilder();
                    for (int i = 0; i <= addr.getMaxAddressLineIndex(); i++) {
                        if (i > 0) fullAddr.append(", ");
                        fullAddr.append(addr.getAddressLine(i));
                    }

                    // Cache
                    lastLat      = lat;
                    lastLng      = lng;
                    cachedArea   = area;
                    cachedAddress = fullAddr.toString();
                    cachedCity   = city;

                    final String fa = area;
                    final String fb = cachedAddress;
                    final String fc = city;
                    mainHandler.post(() -> callback.onGeocodeResult(fa, fb, fc));

                } else {
                    mainHandler.post(callback::onGeocodeFailed);
                }

            } catch (IOException e) {
                Log.e(TAG, "Geocoder IO error", e);
                mainHandler.post(callback::onGeocodeFailed);
            }
        });
    }

    public void shutdown() {
        executor.shutdown();
    }
}
