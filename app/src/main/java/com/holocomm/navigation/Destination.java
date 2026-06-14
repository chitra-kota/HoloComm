package com.holocomm.navigation;

/**
 * Destination
 * Represents a real navigable point with GPS coordinates and metadata.
 */
public class Destination {

    public enum Category {
        PLATFORM, HOSPITAL, AIRPORT_GATE, MALL_STORE,
        EMERGENCY_EXIT, BUS_STOP, METRO_STATION, OFFICE,
        RESTROOM, FOOD_COURT, PARKING, INFORMATION_DESK
    }

    private final String id;
    private final String name;
    private final double latitude;
    private final double longitude;
    private final Category category;
    private final String description;
    private final String hours;
    private final int floorNumber;

    public Destination(String id, String name, double latitude, double longitude,
                       Category category, String description, String hours, int floorNumber) {
        this.id          = id;
        this.name        = name;
        this.latitude    = latitude;
        this.longitude   = longitude;
        this.category    = category;
        this.description = description;
        this.hours       = hours;
        this.floorNumber = floorNumber;
    }

    // Convenience constructor for simple destinations
    public Destination(String id, String name, double latitude, double longitude, Category category) {
        this(id, name, latitude, longitude, category, "", "Open", 0);
    }

    public String getId()          { return id; }
    public String getName()        { return name; }
    public double getLatitude()    { return latitude; }
    public double getLongitude()   { return longitude; }
    public Category getCategory()  { return category; }
    public String getDescription() { return description; }
    public String getHours()       { return hours; }
    public int getFloorNumber()    { return floorNumber; }

    public String getCategoryIcon() {
        switch (category) {
            case PLATFORM:          return "🚆";
            case HOSPITAL:          return "🏥";
            case AIRPORT_GATE:      return "✈️";
            case MALL_STORE:        return "🛍️";
            case EMERGENCY_EXIT:    return "🚪";
            case BUS_STOP:          return "🚌";
            case METRO_STATION:     return "🚇";
            case OFFICE:            return "🏢";
            case RESTROOM:          return "🚻";
            case FOOD_COURT:        return "🍽️";
            case PARKING:           return "🅿️";
            case INFORMATION_DESK:  return "ℹ️";
            default:                return "📍";
        }
    }
}
