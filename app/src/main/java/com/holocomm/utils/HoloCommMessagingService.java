package com.holocomm.utils;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Log;

import androidx.core.app.NotificationCompat;

import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;
import com.holocomm.R;
import com.holocomm.activities.EmergencyAlertActivity;

public class HoloCommMessagingService extends FirebaseMessagingService {

    private static final String TAG = "HoloComm_FCM";
    private static final String CHANNEL_ID = "holocomm_alerts";

    @Override
    public void onMessageReceived(RemoteMessage message) {
        Log.d(TAG, "Message received: " + message.getData());

        if (message.getData().containsKey("alert_type")) {
            handleEmergencyAlert(message.getData());
        } else {
            handleNotification(message);
        }
    }

    private void handleEmergencyAlert(java.util.Map<String, String> data) {
        String alertType = data.get("alert_type");
        String evacRoute = data.get("evacuation_route");

        Intent intent = new Intent(this, EmergencyAlertActivity.class);
        intent.putExtra("alert_type", alertType);
        intent.putExtra("evacuation_route", evacRoute);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        startActivity(intent);

        // Also send notification
        showNotification("🚨 EMERGENCY", alertType);
    }

    private void handleNotification(RemoteMessage message) {
        String title = message.getNotification() != null ? message.getNotification().getTitle() : "HoloComm";
        String body  = message.getNotification() != null ? message.getNotification().getBody() : "";
        showNotification(title, body);
    }

    private void showNotification(String title, String message) {
        createNotificationChannel();

        Intent intent = new Intent(this, com.holocomm.activities.MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);

        PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle(title)
                .setContentText(message)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)
                .setPriority(NotificationCompat.PRIORITY_HIGH);

        NotificationManager manager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager != null) {
            manager.notify((int) System.currentTimeMillis(), builder.build());
        }
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID, "HoloComm Alerts", NotificationManager.IMPORTANCE_HIGH);
            channel.setDescription("Real-time AR alerts and navigation");
            NotificationManager manager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
            if (manager != null) manager.createNotificationChannel(channel);
        }
    }

    @Override
    public void onNewToken(String token) {
        Log.d(TAG, "New FCM token: " + token);
        // In production: send token to backend for device registration
    }
}
