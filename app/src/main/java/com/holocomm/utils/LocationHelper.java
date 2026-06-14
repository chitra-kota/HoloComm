package com.holocomm.utils;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.location.Location;
import android.os.Looper;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;

import com.google.android.gms.location.*;

public class LocationHelper implements SensorEventListener {

    public interface LocationCallback {
        void onLocationUpdated(double lat, double lng, float bearing);
        void onCompassUpdated(float azimuth);
    }

    private final Context context;
    private final LocationCallback callback;
    private final FusedLocationProviderClient fusedClient;
    private final SensorManager sensorManager;
    private final Sensor accelerometer, magnetometer;

    private double lastLat = 17.3850, lastLng = 78.4867; // default: Hyderabad
    private float lastBearing = 0;
    private float lastAzimuth = 0;
    private float[] gravity = new float[3];
    private float[] geomagnetic = new float[3];

    private final LocationRequest locationRequest = new LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY, 2000)
            .setMinUpdateIntervalMillis(1000)
            .build();

    private final com.google.android.gms.location.LocationCallback locationCallback =
            new com.google.android.gms.location.LocationCallback() {
                @Override
                public void onLocationResult(@NonNull LocationResult result) {
                    Location loc = result.getLastLocation();
                    if (loc != null) {
                        lastLat     = loc.getLatitude();
                        lastLng     = loc.getLongitude();
                        lastBearing = loc.getBearing();
                        callback.onLocationUpdated(lastLat, lastLng, lastBearing);
                    }
                }
            };

    public LocationHelper(Context context, LocationCallback callback) {
        this.context      = context;
        this.callback     = callback;
        this.fusedClient  = LocationServices.getFusedLocationProviderClient(context);
        this.sensorManager = (SensorManager) context.getSystemService(Context.SENSOR_SERVICE);
        this.accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        this.magnetometer  = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD);
    }

    public void startLocationUpdates() {
        if (ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) return;

        fusedClient.requestLocationUpdates(locationRequest, locationCallback, Looper.getMainLooper());

        if (accelerometer != null)
            sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_GAME);
        if (magnetometer != null)
            sensorManager.registerListener(this, magnetometer, SensorManager.SENSOR_DELAY_GAME);
    }

    public void stopLocationUpdates() {
        fusedClient.removeLocationUpdates(locationCallback);
        sensorManager.unregisterListener(this);
    }

    public double getLastLatitude()  { return lastLat; }
    public double getLastLongitude() { return lastLng; }
    public float  getLastBearing()   { return lastBearing; }
    public float  getLastAzimuth()   { return lastAzimuth; }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() == Sensor.TYPE_ACCELEROMETER)
            gravity = event.values.clone();
        if (event.sensor.getType() == Sensor.TYPE_MAGNETIC_FIELD)
            geomagnetic = event.values.clone();

        float[] R = new float[9], I = new float[9];
        if (SensorManager.getRotationMatrix(R, I, gravity, geomagnetic)) {
            float[] orientation = new float[3];
            SensorManager.getOrientation(R, orientation);
            float azimuth = (float) Math.toDegrees(orientation[0]);
            if (azimuth < 0) azimuth += 360;
            lastAzimuth = azimuth;
            callback.onCompassUpdated(azimuth);
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {}
}
