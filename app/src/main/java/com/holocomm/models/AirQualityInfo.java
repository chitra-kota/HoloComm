package com.holocomm.models;

public class AirQualityInfo {
    public float aqi;
    public float pm25;
    public float pm10;
    public float tempC;
    public float humidity;
    public float windKmh;

    public AirQualityInfo(float aqi, float pm25, float pm10,
                          float tempC, float humidity, float windKmh) {
        this.aqi      = aqi;
        this.pm25     = pm25;
        this.pm10     = pm10;
        this.tempC    = tempC;
        this.humidity = humidity;
        this.windKmh  = windKmh;
    }

    public String getAQILabel() {
        if (aqi <= 50)  return "Good 🟢";
        if (aqi <= 100) return "Moderate 🟡";
        if (aqi <= 150) return "Unhealthy 🟠";
        if (aqi <= 200) return "Very Unhealthy 🔴";
        return "Hazardous 🟣";
    }

    public String getSummary() {
        return String.format("AQI: %.0f – %s\nPM2.5: %.1f µg/m³  Temp: %.0f°C",
                aqi, getAQILabel(), pm25, tempC);
    }
}
