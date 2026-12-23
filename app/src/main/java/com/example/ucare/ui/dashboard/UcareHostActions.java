package com.example.ucare.ui.dashboard;

/**
 * Shared host callbacks implemented by MainActivity for navigation, TTS audio, and care modals.
 */
public interface UcareHostActions {
    void speakAloud(String text);

    void speakAloud(String text, String sourceKey);

    void navigateToTab(int menuItemId);

    void openLogVitals();

    void openBreathingExercise();

    void openVideoConsultation();
}
