package com.example.ucare.ui.dialogs;

import android.Manifest;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.DialogFragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.ucare.MainActivity;
import com.example.ucare.R;
import com.example.ucare.UcareApplication;
import com.example.ucare.accessibility.AccessibilityUiHelper;
import com.example.ucare.databinding.DialogSosConfirmBinding;
import com.example.ucare.model.DailyWellnessState;
import com.example.ucare.model.EmergencyAlertLog;
import com.example.ucare.model.PatientProfile;
import com.example.ucare.model.VitalRecord;
import com.example.ucare.ui.dashboard.UcareHostActions;
import com.example.ucare.ui.dashboard.UcareViewModel;

import java.util.List;

/**
 * Confirmation dialog for the floating SOS button. Simultaneously dials 102 and dispatches
 * a high-priority alert notification with live patient status to linked Doctor and Caregiver.
 */
public class SosConfirmDialogFragment extends DialogFragment {

    private DialogSosConfirmBinding binding;
    private UcareViewModel viewModel;
    private UcareHostActions hostActions;

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof UcareHostActions) {
            hostActions = (UcareHostActions) context;
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = DialogSosConfirmBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onStart() {
        super.onStart();
        if (getDialog() != null && getDialog().getWindow() != null) {
            getDialog().getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (!com.example.ucare.ui.anim.UcareMotion.isReducedMotion(requireContext())) {
                getDialog().getWindow().setWindowAnimations(R.style.UcareModalAnimation);
            }
        }
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(UcareViewModel.class);

        PatientProfile profile = viewModel.getPatientProfile().getValue();
        DailyWellnessState wellness = viewModel.getWellnessState().getValue();
        List<VitalRecord> vitals = viewModel.getVitals().getValue();

        StringBuilder snapshot = new StringBuilder();
        if (profile != null) {
            binding.tvSosDetails.setText("Confirming will immediately:\n"
                    + "1. Dial Emergency Services (" + profile.getEmergencyNumber() + ")\n"
                    + "2. Send a high-priority alert with your status to "
                    + profile.getDoctorName() + " and " + profile.getCaregiverName() + ".");
            snapshot.append(profile.getFullName()).append(" (").append(profile.getPatientId()).append(")");
        }
        if (wellness != null) {
            snapshot.append("\nMed Adherence: ").append(wellness.getMedicationPercent()).append("% (")
                    .append(wellness.getTakenMedications()).append("/").append(wellness.getTotalMedications()).append(")");
        }
        if (vitals != null && !vitals.isEmpty()) {
            VitalRecord latest = vitals.get(0);
            snapshot.append("\nLatest Vitals: ").append(latest.getBpFormatted())
                    .append(", Sugar ").append(latest.getBloodSugarMgDl()).append(" mg/dL");
        }
        binding.tvSosStatusPreview.setText(snapshot.toString());

        binding.btnSosCancel.setOnClickListener(v -> dismiss());
        binding.btnSosConfirm.setOnClickListener(v -> executeEmergencySos());

        viewModel.getLargeTextEnabled().observe(getViewLifecycleOwner(), enabled ->
                AccessibilityUiHelper.applyLargeText(binding.getRoot(), Boolean.TRUE.equals(enabled)));
    }

    private void executeEmergencySos() {
        EmergencyAlertLog log = viewModel.dispatchEmergencySos();
        postHighPriorityAlertNotification(log);

        if (Boolean.TRUE.equals(viewModel.getVoiceModeEnabled().getValue()) && hostActions != null) {
            hostActions.speakAloud("Emergency SOS triggered. Dialing 102 and alerting Dr. Sarah Jenkins and Maya.");
        }

        // Dial emergency services (102): direct call if CALL_PHONE granted, otherwise instant ACTION_DIAL
        String telUri = "tel:" + log.getEmergencyServiceNumber();
        boolean canDirectCall = ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CALL_PHONE)
                == PackageManager.PERMISSION_GRANTED;
        Intent dialIntent = new Intent(canDirectCall ? Intent.ACTION_CALL : Intent.ACTION_DIAL, Uri.parse(telUri));
        try {
            startActivity(dialIntent);
        } catch (Exception e) {
            Intent fallback = new Intent(Intent.ACTION_DIAL, Uri.parse(telUri));
            try {
                startActivity(fallback);
            } catch (Exception ignored) {
            }
        }

        Toast.makeText(
                requireContext(),
                "SOS Alert Sent to Doctor & Caregiver + Dialing " + log.getEmergencyServiceNumber(),
                Toast.LENGTH_LONG
        ).show();
        dismiss();
    }

    private void postHighPriorityAlertNotification(EmergencyAlertLog log) {
        Context ctx = requireContext();
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        Intent openAppIntent = new Intent(ctx, MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                ctx, 102, openAppIntent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(ctx, UcareApplication.CHANNEL_SOS_ALERTS)
                .setSmallIcon(R.drawable.ic_sos)
                .setColor(ContextCompat.getColor(ctx, R.color.ucare_danger))
                .setContentTitle("URGENT SOS ALERT • " + log.getPatientId())
                .setContentText("Dialing 102 & alerting " + log.getDoctorRecipient() + " + " + log.getCaregiverRecipient())
                .setStyle(new NotificationCompat.BigTextStyle()
                        .bigText("Dispatched to: " + log.getDoctorRecipient() + " & " + log.getCaregiverRecipient()
                                + "\nPatient Status: " + log.getPatientStatusSummary()))
                .setPriority(NotificationCompat.PRIORITY_MAX)
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent);

        NotificationManagerCompat.from(ctx).notify(10201, builder.build());
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
