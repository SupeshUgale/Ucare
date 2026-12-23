package com.example.ucare.accessibility;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;

import java.util.Locale;

/**
 * Elderly-friendly Android Text-To-Speech helper emitting live utterance start/stop
 * events so speaker sound-wave rings animate cleanly while medicine instructions are spoken.
 */
public class VoiceAssistantHelper {

    public interface StatusListener {
        void onSpeakingFeedback(String spokenText, boolean ttsEngineReady);
    }

    public interface SpeakingStateListener {
        void onSpeakingStateChanged(String activeKey, boolean speaking);
    }

    private TextToSpeech textToSpeech;
    private boolean initialized = false;
    private String pendingSpeech = null;
    private String pendingKey = null;
    private StatusListener statusListener;
    private SpeakingStateListener speakingStateListener;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private Runnable fallbackStopRunnable;

    public VoiceAssistantHelper(Context context, StatusListener listener) {
        this.statusListener = listener;
        Context appContext = context.getApplicationContext();
        try {
            textToSpeech = new TextToSpeech(appContext, status -> {
                if (status == TextToSpeech.SUCCESS) {
                    int langResult = textToSpeech.setLanguage(Locale.US);
                    if (langResult == TextToSpeech.LANG_MISSING_DATA || langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
                        textToSpeech.setLanguage(Locale.getDefault());
                    }
                    textToSpeech.setSpeechRate(0.88f);
                    textToSpeech.setPitch(1.0f);
                    textToSpeech.setOnUtteranceProgressListener(new UtteranceProgressListener() {
                        @Override
                        public void onStart(String utteranceId) {
                            notifySpeaking(utteranceId, true);
                        }

                        @Override
                        public void onDone(String utteranceId) {
                            notifySpeaking(utteranceId, false);
                        }

                        @Override
                        public void onError(String utteranceId) {
                            notifySpeaking(utteranceId, false);
                        }
                    });
                    initialized = true;
                    if (pendingSpeech != null) {
                        String toSpeak = pendingSpeech;
                        String toKey = pendingKey;
                        pendingSpeech = null;
                        pendingKey = null;
                        speak(toSpeak, toKey);
                    }
                } else {
                    initialized = false;
                }
            });
        } catch (Exception ignored) {
            initialized = false;
        }
    }

    public void setStatusListener(StatusListener listener) {
        this.statusListener = listener;
    }

    public void setSpeakingStateListener(SpeakingStateListener listener) {
        this.speakingStateListener = listener;
    }

    public void speak(String text) {
        speak(text, "global");
    }

    public void speak(String text, String sourceKey) {
        if (text == null || text.trim().isEmpty()) {
            return;
        }
        String safeKey = sourceKey == null ? "global" : sourceKey;
        if (fallbackStopRunnable != null) {
            mainHandler.removeCallbacks(fallbackStopRunnable);
        }

        if (initialized && textToSpeech != null) {
            notifySpeaking(safeKey, true);
            textToSpeech.speak(text, TextToSpeech.QUEUE_FLUSH, null, safeKey);
        } else {
            pendingSpeech = text;
            pendingKey = safeKey;
            notifySpeaking(safeKey, true);
            long estimatedMs = Math.max(1800L, Math.min(5000L, text.length() * 55L));
            fallbackStopRunnable = () -> notifySpeaking(safeKey, false);
            mainHandler.postDelayed(fallbackStopRunnable, estimatedMs);
        }

        if (statusListener != null) {
            final boolean ready = initialized;
            mainHandler.post(() -> statusListener.onSpeakingFeedback(text, ready));
        }
    }

    public void stop() {
        if (fallbackStopRunnable != null) {
            mainHandler.removeCallbacks(fallbackStopRunnable);
        }
        if (textToSpeech != null && initialized) {
            textToSpeech.stop();
        }
        notifySpeaking(null, false);
    }

    public void shutdown() {
        if (fallbackStopRunnable != null) {
            mainHandler.removeCallbacks(fallbackStopRunnable);
        }
        if (textToSpeech != null) {
            textToSpeech.stop();
            textToSpeech.shutdown();
            textToSpeech = null;
        }
        initialized = false;
    }

    private void notifySpeaking(String key, boolean speaking) {
        if (speakingStateListener != null) {
            mainHandler.post(() -> {
                if (speakingStateListener != null) {
                    speakingStateListener.onSpeakingStateChanged(key, speaking);
                }
            });
        }
    }
}
