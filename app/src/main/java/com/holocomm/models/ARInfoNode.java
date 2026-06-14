package com.holocomm.models;

public class ARInfoNode {
    public String title;
    public String detail;
    public float xRatio;  // 0–1, relative to view width
    public float yRatio;  // 0–1, relative to view height

    public ARInfoNode(String title, String detail, float xRatio, float yRatio) {
        this.title  = title;
        this.detail = detail;
        this.xRatio = xRatio;
        this.yRatio = yRatio;
    }
}
