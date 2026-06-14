package com.holocomm.models;

public class LiveBusInfo {
    public String stopName;
    public String[] routes;
    public int[] nextArrivalMinutes;

    public LiveBusInfo(String stopName, String[] routes, int[] nextArrivalMinutes) {
        this.stopName = stopName;
        this.routes = routes;
        this.nextArrivalMinutes = nextArrivalMinutes;
    }

    public String getSummary() {
        if (routes == null || routes.length == 0) return "No service";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < Math.min(routes.length, 3); i++) {
            sb.append("Route ").append(routes[i]);
            if (i < nextArrivalMinutes.length) {
                sb.append(": ").append(nextArrivalMinutes[i]).append(" min");
            }
            if (i < routes.length - 1) sb.append("\n");
        }
        return sb.toString();
    }
}
