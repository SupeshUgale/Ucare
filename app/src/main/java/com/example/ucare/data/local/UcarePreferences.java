package com.example.ucare.data.local;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Persists accessibility toggles, wellness streak state, and sync metadata.
 */
public class UcarePreferences {

    private static final String PREFS_NAME = "ucare_prefs";
    private static final String KEY_VOICE_MODE = "voice_mode_enabled";
    private static final String KEY_LARGE_TEXT = "large_text_enabled";
    private static final String KEY_STREAK_DAYS = "streak_days";
    private static final String KEY_CONSECUTIVE_MISSED_DAYS = "consecutive_missed_days";
    private static final String KEY_BREATHING_SESSIONS = "breathing_sessions_today";
    private static final String KEY_LAST_SYNC_TIME = "last_sync_time";
    private static final String KEY_REDUCED_MOTION = "reduced_motion_enabled";

    private final SharedPreferences prefs;

    public UcarePreferences(Context context) {
        this.prefs = context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public boolean isVoiceModeEnabled() {
        return prefs.getBoolean(KEY_VOICE_MODE, false);
    }

    public void setVoiceModeEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_VOICE_MODE, enabled).apply();
    }

    public boolean isLargeTextEnabled() {
        return prefs.getBoolean(KEY_LARGE_TEXT, false);
    }

    public void setLargeTextEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_LARGE_TEXT, enabled).apply();
    }

    public int getStreakDays() {
        return prefs.getInt(KEY_STREAK_DAYS, 3);
    }

    public void setStreakDays(int days) {
        prefs.edit().putInt(KEY_STREAK_DAYS, Math.max(0, days)).apply();
    }

    public int getConsecutiveMissedDays() {
        return prefs.getInt(KEY_CONSECUTIVE_MISSED_DAYS, 0);
    }

    public void setConsecutiveMissedDays(int days) {
        prefs.edit().putInt(KEY_CONSECUTIVE_MISSED_DAYS, Math.max(0, days)).apply();
    }

    public int getBreathingSessionsToday() {
        return prefs.getInt(KEY_BREATHING_SESSIONS, 0);
    }

    public void setBreathingSessionsToday(int count) {
        prefs.edit().putInt(KEY_BREATHING_SESSIONS, Math.max(0, count)).apply();
    }

    public String getLastSyncTime() {
        return prefs.getString(KEY_LAST_SYNC_TIME, "Local SQLite Ready");
    }

    public void setLastSyncTime(String label) {
        prefs.edit().putString(KEY_LAST_SYNC_TIME, label).apply();
    }

    public boolean isReducedMotionEnabled() {
        return prefs.getBoolean(KEY_REDUCED_MOTION, false);
    }

    public void setReducedMotionEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_REDUCED_MOTION, enabled).apply();
    }
}
