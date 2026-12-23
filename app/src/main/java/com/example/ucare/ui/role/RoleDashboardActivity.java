package com.example.ucare.ui.role;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.ucare.data.AuthRepository;
import com.example.ucare.data.UcareRepository;
import com.example.ucare.databinding.ActivityRoleDashboardBinding;
import com.example.ucare.model.DailyWellnessState;
import com.example.ucare.model.EmergencyAlertLog;
import com.example.ucare.model.PatientProfile;
import com.example.ucare.model.UserRole;
import com.example.ucare.model.VitalRecord;
import com.example.ucare.ui.auth.AuthNavigationHelper;
import com.example.ucare.ui.video.VideoCallActivity;

import java.util.List;
import java.util.Locale;

/**
 * Role-specific dashboard for Doctors and Family Caregivers displaying live patient adherence,
 * vitals, SOS alerts, and immediate clinical/emergency actions.
 */
public class RoleDashboardActivity extends AppCompatActivity {

    public static final String EXTRA_ROLE = "extra_role";
    public static final String EXTRA_NAME = "extra_name";
    public static final String EXTRA_UID = "extra_uid";
    public static final String EXTRA_PAIRING_CODE = "extra_pairing_code";

    private ActivityRoleDashboardBinding binding;
    private UserRole role = UserRole.DOCTOR;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        binding = ActivityRoleDashboardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.roleDashboardRoot, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        String roleRaw = getIntent().getStringExtra(EXTRA_ROLE);
        if (roleRaw != null) {
            try {
                role = UserRole.valueOf(roleRaw);
            } catch (IllegalArgumentException ignored) {
            }
        }
        String name = getIntent().getStringExtra(EXTRA_NAME);
        String uid = getIntent().getStringExtra(EXTRA_UID);
        String pairingCode = getIntent().getStringExtra(EXTRA_PAIRING_CODE);

        String displayName = (name == null || name.trim().isEmpty()) ? role.getDisplayName() : name;
        binding.tvRoleGreeting.setText("Welcome, " + displayName);

        if (role == UserRole.CAREGIVER) {
            String pairSuffix = (pairingCode != null && !pairingCode.isEmpty())
                    ? " • Paired #" + pairingCode : "";
            binding.tvRoleBadge.setText("Family Caregiver • " + (uid != null ? uid : "CG") + pairSuffix);
            binding.tvMonitoredSectionTitle.setText("Caregiver Monitoring Status");
            binding.btnRolePrimaryAction.setText("Call Patient / Emergency Support");
        } else {
            binding.tvRoleBadge.setText("Doctor Portal • " + (uid != null ? uid : "DOC"));
            binding.tvMonitoredSectionTitle.setText("Assigned Patient Overview");
            binding.btnRolePrimaryAction.setText("Launch Video Consultation");
        }

        bindLivePatientSnapshot();

        com.example.ucare.ui.anim.UcareMotion.animateStaggeredEntrance(binding.cardRolePatientTriage);
        com.example.ucare.ui.anim.UcareMotion.attachPressFeedback(binding.btnRolePrimaryAction);
        com.example.ucare.ui.anim.UcareMotion.attachPressFeedback(binding.btnRoleSignOut);

        binding.btnRolePrimaryAction.setOnClickListener(v -> {
            if (role == UserRole.CAREGIVER) {
                Intent dial = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:102"));
                try {
                    startActivity(dial);
                } catch (Exception e) {
                    Toast.makeText(this, "Dialer unavailable", Toast.LENGTH_SHORT).show();
                }
            } else {
                startActivity(new Intent(this, VideoCallActivity.class));
            }
        });

        binding.btnRoleSignOut.setOnClickListener(v -> {
            AuthRepository.getInstance(this).signOut();
            AuthNavigationHelper.routeToAuth(this, true);
        });
    }

    private void bindLivePatientSnapshot() {
        UcareRepository repo = UcareRepository.getInstance(this);
        PatientProfile profile = repo.getPatientProfile().getValue();
        DailyWellnessState wellness = repo.getWellnessState().getValue();
        List<VitalRecord> vitals = repo.getVitals().getValue();
        List<EmergencyAlertLog> sosLogs = repo.getSosLogs().getValue();

        if (profile != null) {
            binding.tvMonitoredPatientName.setText(profile.getFullName() + " (" + profile.getPatientId() + ")");
        }
        if (wellness != null) {
            binding.tvMonitoredAdherence.setText(String.format(
                    Locale.US,
                    "Medication Adherence: %d%% (%d/%d taken) • Daily Score: %d%% (%s)",
                    wellness.getMedicationPercent(),
                    wellness.getTakenMedications(),
                    wellness.getTotalMedications(),
                    wellness.getDailyScore(),
                    wellness.getTreeStage().getTitle()
            ));
        }
        boolean critical = false;
        if (vitals != null && !vitals.isEmpty()) {
            VitalRecord latest = vitals.get(0);
            binding.tvMonitoredVitals.setText("Latest Vitals: BP " + latest.getBpFormatted()
                    + " • Blood Sugar " + latest.getSugarFormatted());
            if (latest.isElevated()) {
                critical = true;
            }
        }
        if (sosLogs != null && !sosLogs.isEmpty()) {
            EmergencyAlertLog latestSos = sosLogs.get(0);
            binding.tvMonitoredSosStatus.setText("Latest SOS Alert (" + latestSos.getTimestampLabel()
                    + "): " + latestSos.getPatientStatusSummary());
            critical = true;
        }
        binding.triagePulseDot.setCritical(critical);
    }
}
