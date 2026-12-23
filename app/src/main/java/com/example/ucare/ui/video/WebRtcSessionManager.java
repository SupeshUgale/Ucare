package com.example.ucare.ui.video;

import android.os.Handler;
import android.os.Looper;

/**
 * Modular WebRTC consultation session manager handling signaling states, ICE connection lifecycle,
 * and audio/video mute controls. Plug in a real WebRTC PeerConnectionFactory & signaling socket here.
 */
public class WebRtcSessionManager {

    public enum ConnectionState {
        INITIALIZING("Initializing WebRTC Media..."),
        SIGNALING_OFFER("Negotiating Encrypted SDP / ICE..."),
        CONNECTED("Connected • HD Encrypted Stream"),
        ENDED("Consultation Ended");

        private final String displayStatus;

        ConnectionState(String displayStatus) {
            this.displayStatus = displayStatus;
        }

        public String getDisplayStatus() {
            return displayStatus;
        }
    }

    public interface SessionListener {
        void onStateChanged(ConnectionState state);
    }

    private final Handler handler = new Handler(Looper.getMainLooper());
    private SessionListener listener;
    private boolean micMuted = false;
    private boolean cameraEnabled = true;
    private boolean speakerEnabled = true;

    public void startSession(String roomId, SessionListener listener) {
        this.listener = listener;
        emit(ConnectionState.INITIALIZING);
        handler.postDelayed(() -> emit(ConnectionState.SIGNALING_OFFER), 700L);
        handler.postDelayed(() -> emit(ConnectionState.CONNECTED), 1600L);
    }

    public boolean toggleMic() {
        micMuted = !micMuted;
        return micMuted;
    }

    public boolean toggleCamera() {
        cameraEnabled = !cameraEnabled;
        return cameraEnabled;
    }

    public boolean toggleSpeaker() {
        speakerEnabled = !speakerEnabled;
        return speakerEnabled;
    }

    public boolean isMicMuted() {
        return micMuted;
    }

    public boolean isCameraEnabled() {
        return cameraEnabled;
    }

    public boolean isSpeakerEnabled() {
        return speakerEnabled;
    }

    public void endSession() {
        handler.removeCallbacksAndMessages(null);
        emit(ConnectionState.ENDED);
    }

    private void emit(ConnectionState state) {
        if (listener != null) {
            listener.onStateChanged(state);
        }
    }
}
