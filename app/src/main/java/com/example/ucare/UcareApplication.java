package com.example.ucare;

import android.app.Application;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.os.Build;

/**
 * Application entry point configuring high-priority SOS and medication reminder notification channels.
 */
public class UcareApplication extends Application {

    public static final String CHANNEL_SOS_ALERTS = "ucare_sos_alerts";
    public static final String CHANNEL_WELLNESS_REMINDERS = "ucare_wellness_reminders";

    @Override
    public void onCreate() {
        super.onCreate();
        createNotificationChannels();
    }

    private void createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager == null) {
                return;
            }

            NotificationChannel sosChannel = new NotificationChannel(
                    CHANNEL_SOS_ALERTS,
                    "Emergency SOS Alerts",
                    NotificationManager.IMPORTANCE_HIGH
            );
            sosChannel.setDescription("Immediate critical patient alerts sent to linked Doctor and Caregiver.");
            sosChannel.enableVibration(true);
            manager.createNotificationChannel(sosChannel);

            NotificationChannel wellnessChannel = new NotificationChannel(
                    CHANNEL_WELLNESS_REMINDERS,
                    "Medication & Wellness Reminders",
                    NotificationManager.IMPORTANCE_DEFAULT
            );
            wellnessChannel.setDescription("Daily medication schedules, breathing sessions, and adherence updates.");
            manager.createNotificationChannel(wellnessChannel);
        }
    }
}
