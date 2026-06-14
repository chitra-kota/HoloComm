package com.holocomm.announcements;

import android.content.Context;
import android.util.Log;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * AnnouncementManager
 *
 * Listens to Firebase Realtime Database for live announcements:
 * delays, notices, schedules, emergency alerts.
 *
 * Firebase structure:
 * /announcements/{id}/
 *   title, body, type, timestamp, durationSeconds, venue
 *
 * Falls back to rich demo announcements if Firebase is not configured.
 */
public class AnnouncementManager {

    private static final String TAG = "HoloComm_Announce";
    private static final String FB_PATH = "announcements";

    private final Context context;
    private final List<Announcement> activeAnnouncements = new CopyOnWriteArrayList<>();
    private AnnouncementListener listener;
    private DatabaseReference dbRef;
    private boolean firebaseAvailable = false;

    public interface AnnouncementListener {
        void onNewAnnouncement(Announcement announcement);
        void onAnnouncementsUpdated(List<Announcement> announcements);
    }

    public AnnouncementManager(Context context) {
        this.context = context;
        initFirebase();
        loadDemoAnnouncements(); // Always load demo data for offline/dev use
    }

    public void setListener(AnnouncementListener l) {
        this.listener = l;
        if (!activeAnnouncements.isEmpty() && listener != null) {
            listener.onAnnouncementsUpdated(new ArrayList<>(activeAnnouncements));
        }
    }

    // ── Firebase Init ──────────────────────────────────────────────────────
    private void initFirebase() {
        try {
            FirebaseDatabase db = FirebaseDatabase.getInstance();
            dbRef = db.getReference(FB_PATH);
            startListening();
            firebaseAvailable = true;
            Log.d(TAG, "Firebase Realtime DB connected for announcements");
        } catch (Exception e) {
            Log.w(TAG, "Firebase not configured — using demo announcements only");
            firebaseAvailable = false;
        }
    }

    private void startListening() {
        if (dbRef == null) return;

        dbRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                List<Announcement> fresh = new ArrayList<>();
                for (DataSnapshot child : snapshot.getChildren()) {
                    try {
                        String id    = child.getKey();
                        String title = child.child("title").getValue(String.class);
                        String body  = child.child("body").getValue(String.class);
                        String type  = child.child("type").getValue(String.class);
                        Long   ts    = child.child("timestamp").getValue(Long.class);
                        Long   dur   = child.child("durationSeconds").getValue(Long.class);
                        String venue = child.child("venue").getValue(String.class);

                        if (title != null && body != null) {
                            Announcement.Type aType = parseType(type);
                            Announcement ann = new Announcement(
                                    id != null ? id : "fb_" + System.currentTimeMillis(),
                                    title, body, aType,
                                    ts != null ? ts : System.currentTimeMillis(),
                                    dur != null ? dur.intValue() : 60,
                                    venue != null ? venue : "all"
                            );
                            if (!ann.isExpired()) {
                                fresh.add(ann);
                            }
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "Error parsing announcement", e);
                    }
                }

                // Merge with demo announcements
                for (Announcement demo : activeAnnouncements) {
                    if (demo.getId().startsWith("demo_")) fresh.add(0, demo);
                }

                activeAnnouncements.clear();
                activeAnnouncements.addAll(fresh);

                if (listener != null) {
                    listener.onAnnouncementsUpdated(new ArrayList<>(activeAnnouncements));
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Log.e(TAG, "Firebase listener cancelled: " + error.getMessage());
            }
        });
    }

    private Announcement.Type parseType(String type) {
        if (type == null) return Announcement.Type.GENERAL;
        switch (type.toLowerCase()) {
            case "delay":     return Announcement.Type.DELAY;
            case "notice":    return Announcement.Type.NOTICE;
            case "schedule":  return Announcement.Type.SCHEDULE;
            case "emergency": return Announcement.Type.EMERGENCY;
            default:          return Announcement.Type.GENERAL;
        }
    }

    // ── Demo Announcements ─────────────────────────────────────────────────
    private void loadDemoAnnouncements() {
        long now = System.currentTimeMillis();

        activeAnnouncements.add(new Announcement(
                "demo_1",
                "Train Delay – Platform 3",
                "Rajdhani Express delayed by 25 minutes. New arrival: 14:45",
                Announcement.Type.DELAY, now, 3600, "railway_station"
        ));
        activeAnnouncements.add(new Announcement(
                "demo_2",
                "OPD Closed Today",
                "Out-Patient Dept closed for maintenance. Emergency open 24/7.",
                Announcement.Type.NOTICE, now, 7200, "hospital"
        ));
        activeAnnouncements.add(new Announcement(
                "demo_3",
                "Flight AI-202 – Gate Changed",
                "Boarding gate changed from B1 to B6. Please proceed immediately.",
                Announcement.Type.SCHEDULE, now, 1800, "airport"
        ));
        activeAnnouncements.add(new Announcement(
                "demo_4",
                "Weekend Sale – 3rd Floor",
                "Flat 40% off on all electronics. Valid Sat–Sun only.",
                Announcement.Type.GENERAL, now, 86400, "mall"
        ));
        activeAnnouncements.add(new Announcement(
                "demo_5",
                "Metro Line 1 – Service Alert",
                "Reduced frequency until 6PM due to maintenance work on Blue Line.",
                Announcement.Type.DELAY, now, 14400, "metro"
        ));

        if (listener != null) {
            listener.onAnnouncementsUpdated(new ArrayList<>(activeAnnouncements));
        }
    }

    // ── Public API ─────────────────────────────────────────────────────────

    public List<Announcement> getActiveAnnouncements() {
        List<Announcement> valid = new ArrayList<>();
        for (Announcement a : activeAnnouncements) {
            if (!a.isExpired()) valid.add(a);
        }
        return valid;
    }

    /** Push a local emergency announcement immediately (from FCM or sensor). */
    public void pushEmergency(String title, String body) {
        Announcement emergency = new Announcement(
                "emergency_" + System.currentTimeMillis(),
                title, body,
                Announcement.Type.EMERGENCY,
                System.currentTimeMillis(),
                300, "all"
        );
        activeAnnouncements.add(0, emergency);
        if (listener != null) {
            listener.onNewAnnouncement(emergency);
            listener.onAnnouncementsUpdated(new ArrayList<>(activeAnnouncements));
        }
    }

    public void destroy() {
        // Firebase listeners auto-cleanup when app closes
        activeAnnouncements.clear();
    }
}
