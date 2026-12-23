package com.example.ucare.ui.doctor;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.ucare.R;
import com.example.ucare.data.UcareRepository;
import com.example.ucare.databinding.ActivityPatientDetailBinding;
import com.example.ucare.domain.AuthValidator;
import com.example.ucare.model.DayExerciseSummary;
import com.example.ucare.model.EmergencyAlertLog;
import com.example.ucare.model.ManagedPatient;
import com.example.ucare.model.Medication;
import com.example.ucare.model.OcrBillRecord;
import com.example.ucare.model.TriageRiskLevel;
import com.example.ucare.model.VitalRecord;
import com.example.ucare.ui.anim.UcareMotion;
import com.example.ucare.ui.video.VideoCallActivity;

import java.util.Arrays;
import java.util.List;

/**
 * Doctor Patient Detail & Live Analytics screen with animated 0-100% Circular Adherence Ring,
 * Weekly Exercise Bar Chart, 3 quick tabs (Active Rx, OCR Bills, Vitals & SOS), and bottom actions.
 */
public class PatientDetailActivity extends AppCompatActivity {

    public static final String EXTRA_PATIENT_ID = "extra_patient_id";

    private ActivityPatientDetailBinding binding;
    private UcareRepository repository;
    private ManagedPatient currentPatient;
    private int activeTab = 0; // 0 = Active Rx, 1 = OCR Bills, 2 = Vitals & SOS

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        binding = ActivityPatientDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.patientDetailRoot, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        repository = UcareRepository.getInstance(this);
        String patientId = getIntent().getStringExtra(EXTRA_PATIENT_ID);
        loadPatient(patientId);
        setupListeners();

        UcareMotion.animateStaggeredEntrance(binding.cardDetailHeader, binding.cardDetailGraphs);
        if (!UcareMotion.isReducedMotion(this)) {
            showBriefLoading();
        }
    }

    private void showBriefLoading() {
        binding.detailLoadingOverlayInclude.tvOverlayLoadingLabel.setText("Loading live patient telemetry...");
        binding.detailLoadingOverlayInclude.frostedLoadingOverlay.setVisibility(View.VISIBLE);
        binding.detailLoadingOverlayInclude.frostedLoadingOverlay.postDelayed(() -> {
            if (binding != null) {
                binding.detailLoadingOverlayInclude.frostedLoadingOverlay.animate()
                        .alpha(0f).setDuration(240L)
                        .withEndAction(() -> {
                            if (binding != null) {
                                binding.detailLoadingOverlayInclude.frostedLoadingOverlay.setVisibility(View.GONE);
                            }
                        }).start();
            }
        }, 380L);
    }

    private void loadPatient(String patientId) {
        List<ManagedPatient> list = repository.getManagedPatients().getValue();
        if (list != null) {
            for (ManagedPatient p : list) {
                if (p.getPatientId().equals(patientId)) {
                    currentPatient = p;
                    break;
                }
            }
            if (currentPatient == null && !list.isEmpty()) {
                currentPatient = list.get(0);
            }
        }
        if (currentPatient == null) {
            finish();
            return;
        }

        binding.tvDetailIdBadge.setText(currentPatient.getPatientId());
        binding.tvDetailAvatar.setText(initialsFor(currentPatient.getFullName()));
        binding.tvDetailName.setText(currentPatient.getFullName());
        binding.tvDetailDemographics.setText(currentPatient.getAge() + "y • " + currentPatient.getGender()
                + " • Blood Group " + currentPatient.getBloodGroup());
        binding.tvDetailBmiBadge.setText(AuthValidator.formatBmiBadge(currentPatient.getBmi()));
        binding.tvDetailCondition.setText(currentPatient.getPrimaryCondition());
        binding.tvDetailLatestVitalsLine.setText(currentPatient.getLatestVitalsSummary());

        styleRiskBadge(currentPatient.getRiskLevel());

        // Live Circular Adherence Ring + Weekly Exercise Bar Chart
        boolean isPrimary = "UC-20489".equals(currentPatient.getPatientId());
        if (isPrimary && repository.getWellnessState().getValue() != null) {
            var state = repository.getWellnessState().getValue();
            binding.detailAdherenceRing.setProgress(state.getMedicationPercent(),
                    state.getTakenMedications(), state.getTotalMedications());
            binding.detailExerciseBarChart.setWeeklyData(repository.getWeeklyExercises().getValue());
        } else {
            int total = 3;
            int taken = Math.max(0, Math.round((currentPatient.getAdherencePercent() / 100f) * total));
            binding.detailAdherenceRing.setProgress(currentPatient.getAdherencePercent(), taken, total);
            int base = currentPatient.getAdherencePercent();
            binding.detailExerciseBarChart.setWeeklyData(Arrays.asList(
                    new DayExerciseSummary(0, "Mon", Math.min(100, base + 10), false),
                    new DayExerciseSummary(1, "Tue", Math.max(20, base - 5), false),
                    new DayExerciseSummary(2, "Wed", Math.min(100, base + 5), false),
                    new DayExerciseSummary(3, "Thu", base, false),
                    new DayExerciseSummary(4, "Fri", Math.min(100, base + 8), false),
                    new DayExerciseSummary(5, "Sat", Math.max(15, base - 10), false),
                    new DayExerciseSummary(6, "Sun", base, true)
            ));
        }

        renderActiveTab();
    }

    private void styleRiskBadge(TriageRiskLevel level) {
        if (level == TriageRiskLevel.CRITICAL) {
            binding.tvDetailRiskBadge.setText("Critical");
            binding.tvDetailRiskBadge.setBackgroundTintList(ColorStateList.valueOf(
                    ContextCompat.getColor(this, R.color.ucare_danger_soft)));
            binding.tvDetailRiskBadge.setTextColor(ContextCompat.getColor(this, R.color.ucare_danger_dark));
        } else if (level == TriageRiskLevel.WARNING) {
            binding.tvDetailRiskBadge.setText("Warning");
            binding.tvDetailRiskBadge.setBackgroundTintList(ColorStateList.valueOf(
                    ContextCompat.getColor(this, R.color.ucare_warning_soft)));
            binding.tvDetailRiskBadge.setTextColor(ContextCompat.getColor(this, R.color.ucare_gold_badge));
        } else {
            binding.tvDetailRiskBadge.setText("Normal");
            binding.tvDetailRiskBadge.setBackgroundTintList(ColorStateList.valueOf(
                    ContextCompat.getColor(this, R.color.ucare_success_soft)));
            binding.tvDetailRiskBadge.setTextColor(ContextCompat.getColor(this, R.color.ucare_success));
        }
    }

    private void setupListeners() {
        UcareMotion.attachPressFeedback(binding.btnDetailCallPatient);
        UcareMotion.attachPressFeedback(binding.btnDetailEditRx);
        UcareMotion.attachPressFeedback(binding.btnDetailStartVideo);

        binding.btnDetailBack.setOnClickListener(v -> finish());

        binding.toggleDetailTabs.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (!isChecked) return;
            if (checkedId == R.id.btnTabOcrBills) activeTab = 1;
            else if (checkedId == R.id.btnTabVitals) activeTab = 2;
            else activeTab = 0;
            renderActiveTab();
        });

        binding.btnDetailCallPatient.setOnClickListener(v -> {
            if (currentPatient == null) return;
            Intent dial = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + currentPatient.getPhone()));
            try {
                startActivity(dial);
            } catch (Exception e) {
                Toast.makeText(this, "Phone: " + currentPatient.getPhone(), Toast.LENGTH_SHORT).show();
            }
        });

        binding.btnDetailEditRx.setOnClickListener(v -> {
            if (currentPatient == null) return;
            Intent intent = new Intent(this, DoctorMainActivity.class);
            intent.putExtra(DoctorMainActivity.EXTRA_START_PRESCRIBE_PATIENT_ID, currentPatient.getPatientId());
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });

        binding.btnDetailStartVideo.setOnClickListener(v -> {
            if (currentPatient == null) return;
            Intent intent = new Intent(this, VideoCallActivity.class);
            intent.putExtra(VideoCallActivity.EXTRA_REMOTE_DISPLAY_NAME, currentPatient.getFullName() + " (Patient)");
            intent.putExtra(VideoCallActivity.EXTRA_PATIENT_ID, currentPatient.getPatientId());
            intent.putExtra(VideoCallActivity.EXTRA_PATIENT_NAME, currentPatient.getFullName());
            intent.putExtra(VideoCallActivity.EXTRA_ADHERENCE_PCT, currentPatient.getAdherencePercent());
            intent.putExtra(VideoCallActivity.EXTRA_MEDS_SUMMARY, currentPatient.getActiveMedSummary());
            intent.putExtra(VideoCallActivity.EXTRA_CAREGIVER_JOINED, true);
            startActivity(intent);
        });
    }

    private void renderActiveTab() {
        binding.layoutDetailTabContent.removeAllViews();
        if (currentPatient == null) return;

        boolean isPrimary = "UC-20489".equals(currentPatient.getPatientId());

        if (activeTab == 0) {
            // Active Prescriptions
            if (isPrimary && repository.getMedications().getValue() != null) {
                List<Medication> meds = repository.getMedications().getValue();
                for (int i = 0; i < meds.size(); i++) {
                    Medication m = meds.get(i);
                    addInfoRowCard(
                            m.getName() + " • " + m.getDosage(),
                            m.getTimingDisplay() + " (" + m.getInstruction() + ") — Status: " + m.getStatus().getLabel(),
                            i
                    );
                }
            } else {
                String[] parts = currentPatient.getActiveMedSummary().split(",");
                for (int i = 0; i < parts.length; i++) {
                    addInfoRowCard(parts[i].trim(), "Prescribed daily regimen • Active", i);
                }
            }
        } else if (activeTab == 1) {
            // OCR Medical Bills
            List<OcrBillRecord> bills = repository.getOcrBillsForPatient(currentPatient.getPatientId());
            if (bills.isEmpty()) {
                addInfoRowCard("No OCR Medical Bills Scanned Yet",
                        "Bills scanned from the Patient OCR Scanner appear here automatically.", 0);
            } else {
                for (int i = 0; i < bills.size(); i++) {
                    OcrBillRecord b = bills.get(i);
                    addInfoRowCard(
                            b.getPharmacyOrClinic() + " — " + b.getTotalCost(),
                            b.getExtractedMedicinesSummary() + "\nScanned: " + b.getScannedAtLabel(),
                            i
                    );
                }
            }
        } else {
            // Vitals & SOS Logs
            if (isPrimary && repository.getVitals().getValue() != null) {
                List<VitalRecord> vitals = repository.getVitals().getValue();
                for (int i = 0; i < vitals.size(); i++) {
                    VitalRecord v = vitals.get(i);
                    addInfoRowCard(
                            "BP " + v.getBpFormatted() + " • Sugar " + v.getSugarFormatted(),
                            v.getRecordedDateTime() + (v.getNotes() == null || v.getNotes().isEmpty() ? "" : "\n" + v.getNotes()),
                            i
                    );
                }
                List<EmergencyAlertLog> sosLogs = repository.getSosLogs().getValue();
                if (sosLogs != null) {
                    for (int i = 0; i < sosLogs.size(); i++) {
                        EmergencyAlertLog log = sosLogs.get(i);
                        addInfoRowCard("SOS Triggered (" + log.getTimestampLabel() + ")",
                                log.getPatientStatusSummary(), vitals.size() + i);
                    }
                }
            } else {
                addInfoRowCard("Latest Vitals Reading", currentPatient.getLatestVitalsSummary(), 0);
                if (currentPatient.isSosTriggered()) {
                    addInfoRowCard("SOS Alert Active", "Emergency alert flagged for immediate doctor follow-up.", 1);
                }
            }
        }
    }

    private void addInfoRowCard(String title, String subtitle, int index) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackgroundResource(R.drawable.bg_pill_white);
        int pad = (int) (14f * getResources().getDisplayMetrics().density);
        card.setPadding(pad, pad, pad, pad);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = (int) (8f * getResources().getDisplayMetrics().density);
        card.setLayoutParams(lp);

        TextView tvTitle = new TextView(this);
        tvTitle.setText(title);
        tvTitle.setTextColor(ContextCompat.getColor(this, R.color.ucare_text_primary));
        tvTitle.setTextSize(15.5f);
        tvTitle.setTypeface(null, android.graphics.Typeface.BOLD);

        TextView tvSub = new TextView(this);
        tvSub.setText(subtitle);
        tvSub.setTextColor(ContextCompat.getColor(this, R.color.ucare_text_secondary));
        tvSub.setTextSize(13.5f);
        tvSub.setPadding(0, (int) (4f * getResources().getDisplayMetrics().density), 0, 0);

        card.addView(tvTitle);
        card.addView(tvSub);
        binding.layoutDetailTabContent.addView(card);
        UcareMotion.animateCardEntrance(card, index);
    }

    private static String initialsFor(String fullName) {
        if (fullName == null || fullName.trim().isEmpty()) return "PT";
        String[] parts = fullName.trim().split("\\s+");
        if (parts.length == 1) return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase();
        return ("" + parts[0].charAt(0) + parts[parts.length - 1].charAt(0)).toUpperCase();
    }
}
