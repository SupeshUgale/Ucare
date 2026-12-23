package com.example.ucare.ui.video;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.media.AudioManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.ucare.R;
import com.example.ucare.data.UcareRepository;
import com.example.ucare.databinding.ActivityVideoCallBinding;
import com.example.ucare.databinding.DialogInCallRxBinding;
import com.example.ucare.model.DailyWellnessState;
import com.example.ucare.model.Medication;
import com.example.ucare.model.PatientProfile;
import com.example.ucare.model.VitalRecord;
import com.example.ucare.ui.anim.UcareMotion;
import com.google.common.util.concurrent.ListenableFuture;

import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutionException;

/**
 * Live WebRTC video consultation screen featuring a Live Health Overlay (adherence % & meds),
 * 3-Way Caregiver Joined badge, local CameraX preview, and In-Call Quick Rx / Note action.
 */
public class VideoCallActivity extends AppCompatActivity {

    public static final String EXTRA_REMOTE_DISPLAY_NAME = "extra_remote_name";
    public static final String EXTRA_PATIENT_ID = "extra_patient_id";
    public static final String EXTRA_PATIENT_NAME = "extra_patient_name";
    public static final String EXTRA_ADHERENCE_PCT = "extra_adherence_pct";
    public static final String EXTRA_MEDS_SUMMARY = "extra_meds_summary";
    public static final String EXTRA_CAREGIVER_JOINED = "extra_caregiver_joined";

    private ActivityVideoCallBinding binding;
    private final WebRtcSessionManager webRtcManager = new WebRtcSessionManager();
    private final Handler timerHandler = new Handler(Looper.getMainLooper());
    private ProcessCameraProvider cameraProvider;
    private long elapsedSeconds = 0L;
    private boolean callConnected = false;

    private String targetPatientId = "UC-20489";
    private String targetPatientName = "Arthur Vance";

    private final Runnable timerRunnable = new Runnable() {
        @Override
        public void run() {
            if (callConnected && binding != null) {
                elapsedSeconds++;
                long mins = elapsedSeconds / 60;
                long secs = elapsedSeconds % 60;
                binding.tvCallTimer.setText(String.format(Locale.US, "%02d:%02d", mins, secs));
                timerHandler.postDelayed(this, 1000L);
            }
        }
    };

    private final ActivityResultLauncher<String[]> mediaPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), result -> {
                Boolean camGranted = result.get(Manifest.permission.CAMERA);
                if (Boolean.TRUE.equals(camGranted)) {
                    bindLocalCameraPreview();
                } else if (binding != null) {
                    binding.tvLocalCameraOff.setVisibility(View.VISIBLE);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        binding = ActivityVideoCallBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.videoCallRoot, (v, insets) -> {
            var bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        bindPatientTelemetry();
        setupControls();
        checkMediaPermissions();

        String roomId = "ucare-consult-" + targetPatientId;
        webRtcManager.startSession(roomId, state -> {
            if (binding == null) {
                return;
            }
            binding.tvWebRtcStatus.setText(state.getDisplayStatus());
            if (state == WebRtcSessionManager.ConnectionState.CONNECTED && !callConnected) {
                callConnected = true;
                timerHandler.postDelayed(timerRunnable, 1000L);
            }
        });
    }

    private void bindPatientTelemetry() {
        UcareRepository repo = UcareRepository.getInstance(this);
        PatientProfile profile = repo.getPatientProfile().getValue();
        DailyWellnessState wellness = repo.getWellnessState().getValue();
        List<Medication> meds = repo.getMedications().getValue();
        List<VitalRecord> vitals = repo.getVitals().getValue();

        String intentRemote = getIntent().getStringExtra(EXTRA_REMOTE_DISPLAY_NAME);
        String intentPid = getIntent().getStringExtra(EXTRA_PATIENT_ID);
        String intentPName = getIntent().getStringExtra(EXTRA_PATIENT_NAME);
        int intentAdherence = getIntent().getIntExtra(EXTRA_ADHERENCE_PCT, -1);
        String intentMeds = getIntent().getStringExtra(EXTRA_MEDS_SUMMARY);
        boolean caregiverJoined = getIntent().getBooleanExtra(EXTRA_CAREGIVER_JOINED, true);

        if (intentPid != null) targetPatientId = intentPid;
        if (intentPName != null) targetPatientName = intentPName;
        else if (profile != null) targetPatientName = profile.getFullName();

        if (intentRemote != null && !intentRemote.trim().isEmpty()) {
            binding.tvDoctorRemoteName.setText(intentRemote);
        } else if (profile != null) {
            binding.tvDoctorRemoteName.setText(profile.getDoctorName());
        }

        binding.caregiverDot.setCritical(false);
        binding.badgeCaregiverJoined.setVisibility(caregiverJoined ? View.VISIBLE : View.GONE);
        String caregiverName = profile != null ? profile.getCaregiverName() : "Caregiver";
        binding.tvCaregiverJoinedText.setText("3-Way • " + caregiverName + " (Caregiver) Joined");

        int adherence = intentAdherence >= 0
                ? intentAdherence
                : (wellness != null ? wellness.getMedicationPercent() : 25);
        binding.tvOverlayHeader.setText(String.format(
                Locale.US,
                "Live Health Overlay • %s (%s) • Adherence %d%%",
                targetPatientName, targetPatientId, adherence
        ));

        String medSummary = intentMeds;
        if (medSummary == null || medSummary.trim().isEmpty()) {
            StringBuilder sb = new StringBuilder();
            if (meds != null) {
                for (Medication m : meds) {
                    if (sb.length() > 0) sb.append(", ");
                    sb.append(m.getName());
                }
            }
            medSummary = sb.toString();
        }
        String vitalsText = (vitals != null && !vitals.isEmpty())
                ? " • Latest BP: " + vitals.get(0).getBpFormatted() : "";
        binding.tvSharedTelemetry.setText("Current Meds: " + medSummary + vitalsText);
    }

    private void setupControls() {
        UcareMotion.attachPressFeedback(binding.btnToggleMic);
        UcareMotion.attachPressFeedback(binding.btnToggleCam);
        UcareMotion.attachPressFeedback(binding.btnInCallQuickRx);
        UcareMotion.attachPressFeedback(binding.btnToggleSpeaker);
        UcareMotion.attachPressFeedback(binding.btnEndCall);

        AudioManager audioManager = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
        if (audioManager != null) {
            audioManager.setSpeakerphoneOn(true);
        }

        binding.btnToggleMic.setOnClickListener(v -> {
            boolean muted = webRtcManager.toggleMic();
            binding.btnToggleMic.setImageResource(muted ? R.drawable.ic_mic_off : R.drawable.ic_mic);
            Toast.makeText(this, muted ? "Microphone muted" : "Microphone active", Toast.LENGTH_SHORT).show();
        });

        binding.btnToggleCam.setOnClickListener(v -> {
            boolean enabled = webRtcManager.toggleCamera();
            binding.btnToggleCam.setImageResource(enabled ? R.drawable.ic_video_call : R.drawable.ic_videocam_off);
            binding.tvLocalCameraOff.setVisibility(enabled ? View.GONE : View.VISIBLE);
            if (enabled) {
                bindLocalCameraPreview();
            } else if (cameraProvider != null) {
                cameraProvider.unbindAll();
            }
        });

        binding.btnInCallQuickRx.setOnClickListener(v -> showQuickInCallRxDialog());

        binding.btnToggleSpeaker.setOnClickListener(v -> {
            boolean speakerOn = webRtcManager.toggleSpeaker();
            if (audioManager != null) {
                audioManager.setSpeakerphoneOn(speakerOn);
            }
            Toast.makeText(this, speakerOn ? "Speakerphone ON" : "Earpiece mode", Toast.LENGTH_SHORT).show();
        });

        binding.btnEndCall.setOnClickListener(v -> finishConsultation());
    }

    private void showQuickInCallRxDialog() {
        DialogInCallRxBinding dialogBinding = DialogInCallRxBinding.inflate(LayoutInflater.from(this));
        dialogBinding.tvInCallPatientLabel.setText("Sync prescription directly to " + targetPatientName + " (" + targetPatientId + ")");

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogBinding.getRoot())
                .create();

        dialogBinding.btnInCallSaveRx.setOnClickListener(v -> {
            String med = dialogBinding.etInCallMedName.getText() != null
                    ? dialogBinding.etInCallMedName.getText().toString().trim() : "";
            String dosage = dialogBinding.etInCallDosage.getText() != null
                    ? dialogBinding.etInCallDosage.getText().toString().trim() : "1 Tablet";
            if (med.isEmpty()) {
                UcareMotion.shakeError(dialogBinding.etInCallMedName);
                return;
            }
            UcareRepository.getInstance(this).assignDoctorPrescriptionAndRoutine(
                    targetPatientId, med, dosage, "08:00 AM", "Updated during Video Consult",
                    "", 0, ""
            );
            Toast.makeText(this, "Synced " + med + " to " + targetPatientName + "'s app!", Toast.LENGTH_LONG).show();
            dialog.dismiss();
        });
        dialog.show();
    }

    private void checkMediaPermissions() {
        boolean hasCam = ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED;
        boolean hasAudio = ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
                == PackageManager.PERMISSION_GRANTED;
        if (hasCam && hasAudio) {
            bindLocalCameraPreview();
        } else {
            mediaPermissionLauncher.launch(new String[]{
                    Manifest.permission.CAMERA,
                    Manifest.permission.RECORD_AUDIO
            });
        }
    }

    private void bindLocalCameraPreview() {
        if (!webRtcManager.isCameraEnabled()
                || ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            binding.tvLocalCameraOff.setVisibility(View.VISIBLE);
            return;
        }
        binding.tvLocalCameraOff.setVisibility(View.GONE);
        ListenableFuture<ProcessCameraProvider> future = ProcessCameraProvider.getInstance(this);
        future.addListener(() -> {
            try {
                cameraProvider = future.get();
                Preview preview = new Preview.Builder().build();
                preview.setSurfaceProvider(binding.localVideoPreview.getSurfaceProvider());
                cameraProvider.unbindAll();
                cameraProvider.bindToLifecycle(this, CameraSelector.DEFAULT_FRONT_CAMERA, preview);
            } catch (ExecutionException | InterruptedException | IllegalArgumentException e) {
                binding.tvLocalCameraOff.setVisibility(View.VISIBLE);
            }
        }, ContextCompat.getMainExecutor(this));
    }

    private void finishConsultation() {
        callConnected = false;
        timerHandler.removeCallbacksAndMessages(null);
        webRtcManager.endSession();
        finish();
    }

    @Override
    protected void onDestroy() {
        callConnected = false;
        timerHandler.removeCallbacksAndMessages(null);
        webRtcManager.endSession();
        super.onDestroy();
    }
}
