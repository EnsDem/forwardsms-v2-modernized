package com.example.forwardsms;

import android.Manifest;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;

import java.util.concurrent.atomic.AtomicInteger;

public final class NotificationHelper {

    private static final String CHANNEL_ID = "forward_sms_status";
    private static final String SERVICE_CHANNEL_ID = "forward_sms_service";
    public static final int SERVICE_NOTIFICATION_ID = 1;
    private static final AtomicInteger NEXT_NOTIFICATION_ID = new AtomicInteger(1000);

    private NotificationHelper() {
    }

    public static void ensureChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationManager manager = context.getSystemService(NotificationManager.class);
            if (manager == null) {
                return;
            }
            NotificationChannel existing = manager.getNotificationChannel(CHANNEL_ID);
            if (existing == null) {
                NotificationChannel channel = new NotificationChannel(
                        CHANNEL_ID,
                        context.getString(R.string.notif_channel_name),
                        NotificationManager.IMPORTANCE_DEFAULT
                );
                channel.setDescription(context.getString(R.string.notif_channel_desc));
                manager.createNotificationChannel(channel);
            }
            NotificationChannel serviceExisting = manager.getNotificationChannel(SERVICE_CHANNEL_ID);
            if (serviceExisting == null) {
                NotificationChannel serviceChannel = new NotificationChannel(
                        SERVICE_CHANNEL_ID,
                        context.getString(R.string.service_channel_name),
                        NotificationManager.IMPORTANCE_LOW
                );
                serviceChannel.setDescription(context.getString(R.string.service_channel_desc));
                serviceChannel.setShowBadge(false);
                manager.createNotificationChannel(serviceChannel);
            }
        }
    }

    public static Notification buildServiceNotification(Context context) {
        ensureChannel(context);

        Intent launchIntent = new Intent(context, MainActivity.class);
        launchIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        int pendingFlags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            pendingFlags |= PendingIntent.FLAG_IMMUTABLE;
        }
        PendingIntent contentIntent = PendingIntent.getActivity(context, 0, launchIntent, pendingFlags);

        return new NotificationCompat.Builder(context, SERVICE_CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_sms_forward)
                .setContentTitle(context.getString(R.string.service_notif_title))
                .setContentText(context.getString(R.string.service_notif_body))
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .setCategory(NotificationCompat.CATEGORY_SERVICE)
                .setOngoing(true)
                .setSilent(true)
                .setContentIntent(contentIntent)
                .build();
    }

    public static void showForwardedNotification(Context context,
                                                 String sender,
                                                 String recipient,
                                                 boolean success,
                                                 String errorDetail) {
        if (!AppPreferences.areNotificationsEnabled(context)) {
            return;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        ensureChannel(context);
        NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager == null) {
            return;
        }

        Intent launchIntent = new Intent(context, MainActivity.class);
        launchIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        int pendingFlags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            pendingFlags |= PendingIntent.FLAG_IMMUTABLE;
        }
        PendingIntent contentIntent = PendingIntent.getActivity(context, 0, launchIntent, pendingFlags);

        String title = context.getString(success ? R.string.notif_title_sent : R.string.notif_title_failed);
        String body = context.getString(R.string.notif_body_route, sender, recipient);
        if (!success && errorDetail != null && !errorDetail.trim().isEmpty()) {
            body = body + " (" + errorDetail.trim() + ")";
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_sms_forward)
                .setContentTitle(title)
                .setContentText(body)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(body))
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setContentIntent(contentIntent)
                .setAutoCancel(true);

        manager.notify(NEXT_NOTIFICATION_ID.getAndIncrement(), builder.build());
    }
}
