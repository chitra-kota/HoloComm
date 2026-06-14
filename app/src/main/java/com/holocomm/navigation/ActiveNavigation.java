package com.holocomm.navigation;

/**
 * ActiveNavigation
 * Holds the state of an ongoing navigation session.
 * Updated every time GPS or compass changes.
 */
public class ActiveNavigation {

    private final Destination destination;
    private float gpsBearing;      // 0–360° from user to destination
    private float distanceMetres;  // real-time distance
    private float screenAngle;     // bearing adjusted for compass heading
    private boolean arrived;

    public ActiveNavigation(Destination destination) {
        this.destination = destination;
    }

    /** Call every GPS / compass update to recalculate everything. */
    public void update(double userLat, double userLng, float compassAzimuth) {
        gpsBearing     = NavigationEngine.calculateBearing(
                userLat, userLng, destination.getLatitude(), destination.getLongitude());
        distanceMetres = NavigationEngine.calculateDistance(
                userLat, userLng, destination.getLatitude(), destination.getLongitude());
        screenAngle    = NavigationEngine.toScreenAngle(gpsBearing, compassAzimuth);
        arrived        = NavigationEngine.hasArrived(distanceMetres);
    }

    public Destination getDestination()  { return destination; }
    public float getGpsBearing()         { return gpsBearing; }
    public float getDistanceMetres()     { return distanceMetres; }
    public float getScreenAngle()        { return screenAngle; }
    public boolean isArrived()           { return arrived; }

    public String getFormattedDistance() {
        return NavigationEngine.formatDistance(distanceMetres);
    }
}
