package com.holocomm.models;

public class ARNavigationArrow {
    public String label;
    public float xRatio;    // 0–1
    public float yRatio;    // 0–1
    public float angle;     // degrees, 0 = up, 90 = right
    public float distance;  // metres

    public ARNavigationArrow(String label, float xRatio, float yRatio,
                              float angle, float distance) {
        this.label    = label;
        this.xRatio   = xRatio;
        this.yRatio   = yRatio;
        this.angle    = angle;
        this.distance = distance;
    }
}
