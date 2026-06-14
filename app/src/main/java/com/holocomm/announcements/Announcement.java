package com.holocomm.announcements;

/**
 * Announcement
 * Represents a live public AR announcement (delay, notice, schedule, alert).
 */
public class Announcement {

    public enum Type {
        DELAY, NOTICE, SCHEDULE, EMERGENCY, GENERAL
    }

    private String id;
    private String title;
    private String body;
    private Type type;
    private long timestamp;
    private int durationSeconds; // how long to show it
    private String venue;        // which venue/area it applies to

    public Announcement(String id, String title, String body,
                        Type type, long timestamp, int durationSeconds, String venue) {
        this.id              = id;
        this.title           = title;
        this.body            = body;
        this.type            = type;
        this.timestamp       = timestamp;
        this.durationSeconds = durationSeconds;
        this.venue           = venue;
    }

    public String getId()              { return id; }
    public String getTitle()           { return title; }
    public String getBody()            { return body; }
    public Type   getType()            { return type; }
    public long   getTimestamp()       { return timestamp; }
    public int    getDurationSeconds() { return durationSeconds; }
    public String getVenue()           { return venue; }

    public String getTypeIcon() {
        switch (type) {
            case DELAY:     return "⏰";
            case NOTICE:    return "📢";
            case SCHEDULE:  return "📅";
            case EMERGENCY: return "🚨";
            default:        return "ℹ️";
        }
    }

    public int getBorderColor() {
        switch (type) {
            case DELAY:     return 0xFFFF9100;
            case NOTICE:    return 0xFF00E5FF;
            case SCHEDULE:  return 0xFF00E676;
            case EMERGENCY: return 0xFFFF1744;
            default:        return 0xFF00E5FF;
        }
    }

    public boolean isExpired() {
        long ageMs = System.currentTimeMillis() - timestamp;
        return ageMs > (durationSeconds * 1000L);
    }
}
