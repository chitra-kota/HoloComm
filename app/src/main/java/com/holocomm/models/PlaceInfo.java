package com.holocomm.models;

public class PlaceInfo {
    private String name;
    private String hours;
    private int waitTime;       // minutes
    private String distanceStr; // "~85 m"

    public PlaceInfo(String name, String hours, int waitTime, String distanceStr) {
        this.name        = name;
        this.hours       = hours;
        this.waitTime    = waitTime;
        this.distanceStr = distanceStr;
    }

    public String getName()        { return name; }
    public String getHours()       { return hours; }
    public int    getWaitTime()    { return waitTime; }
    public String getDistanceStr() { return distanceStr; }
}
