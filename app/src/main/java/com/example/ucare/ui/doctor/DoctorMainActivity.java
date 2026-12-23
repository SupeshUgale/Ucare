package com.example.ucare.ui.doctor;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.lifecycle.ViewModelProvider;

import com.example.ucare.R;
import com.example.ucare.data.AuthRepository;
import com.example.ucare.databinding.ActivityDoctorMainBinding;
import com.example.ucare.ui.anim.UcareMotion;
import com.example.ucare.ui.auth.AuthNavigationHelper;
import com.example.ucare.ui.dashboard.UcareViewModel;
import com.example.ucare.ui.dialogs.NotificationsBottomSheet;

import java.util.Calendar;

/**
 * Complete Doctor Portal host with floating white bottom navigation bar, centered circular
 * teal (+) quick action button, frosted ECG loading overlay, and Doctor screens.
 */
public class DoctorMainActivity extends AppCompatActivity implements DoctorHostActions {

    public static final String EXTRA_DOCTOR_NAME = "extra_doctor_name";
    public static final String EXTRA_DOCTOR_UID = "extra_doctor_uid";
    public static final String EXTRA_START_PRESCRIBE_PATIENT_ID = "extra_start_prescribe_patient_id";

    private ActivityDoctorMainBinding binding;
    private UcareViewModel viewModel;
    private int currentTabId = R.id.nav_doc_home;
    private int currentTabIndex = 0;
    private String preselectedPrescribePatientId = null;
    private boolean pendingCriticalFilter = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        binding = ActivityDoctorMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.doctorMainRoot, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        viewModel = new ViewModelProvider(this).get(UcareViewModel.class);

        String docName = getIntent().getStringExtra(EXTRA_DOCTOR_NAME);
        String docUid = getIntent().getStringExtra(EXTRA_DOCTOR_UID);
        if (docName == null || docName.trim().isEmpty()) {
            docName = "Dr. Sarah Jenkins";
        }
        binding.tvDoctorGreeting.setText(buildDoctorGreeting(docName));
        binding.tvDoctorSpecialtyBadge.setText("Cardiology & Geriatrics • " + (docUid != null ? docUid : "DOC-8812"));

        setupHeaderAndFab();
        setupBottomNavigation(savedInstanceState);

        String startPrescribePid = getIntent().getStringExtra(EXTRA_START_PRESCRIBE_PATIENT_ID);
        if (startPrescribePid != null) {
            openPrescribeForPatient(startPrescribePid);
        }

        if (savedInstanceState == null && !UcareMotion.isReducedMotion(this)) {
            showFrostedEcgOverlay("Loading Doctor Triage Portal...");
        }
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        String startPid = intent.getStringExtra(EXTRA_START_PRESCRIBE_PATIENT_ID);
        if (startPid != null) {
            openPrescribeForPatient(startPid);
        }
    }

    private void showFrostedEcgOverlay(String text) {
        if (binding == null) return;
        binding.doctorLoadingOverlayInclude.tvOverlayLoadingLabel.setText(text);
        binding.doctorLoadingOverlayInclude.frostedLoadingOverlay.setVisibility(View.VISIBLE);
        binding.doctorLoadingOverlayInclude.frostedLoadingOverlay.setAlpha(1f);
        binding.doctorLoadingOverlayInclude.frostedLoadingOverlay.postDelayed(() -> {
            if (binding != null) {
                binding.doctorLoadingOverlayInclude.frostedLoadingOverlay.animate()
                        .alpha(0f)
                        .setDuration(260L)
                        .withEndAction(() -> {
                            if (binding != null) {
                                binding.doctorLoadingOverlayInclude.frostedLoadingOverlay.setVisibility(View.GONE);
                            }
                        })
                        .start();
            }
        }, 450L);
    }

    private void setupHeaderAndFab() {
        UcareMotion.attachPressFeedback(binding.btnDoctorHeaderSignOut);
        UcareMotion.attachPressFeedback(binding.fabDoctorCenterAction);

        binding.btnDoctorHeaderSignOut.setOnClickListener(v -> {
            AuthRepository.getInstance(this).signOut();
            AuthNavigationHelper.routeToAuth(this, true);
        });

        binding.btnDoctorNotifications.setOnClickListener(v ->
                new NotificationsBottomSheet().show(getSupportFragmentManager(), "doc_notifications"));

        binding.fabDoctorCenterAction.setOnClickListener(v ->
                new DoctorQuickActionBottomSheet().show(getSupportFragmentManager(), "doc_quick_actions"));

        viewModel.getUnreadNotificationsCount().observe(this, count -> {
            int unread = count == null ? 0 : count;
            if (unread > 0) {
                binding.tvDoctorNotifBadge.setVisibility(View.VISIBLE);
                binding.tvDoctorNotifBadge.setText(String.valueOf(Math.min(unread, 99)));
            } else {
                binding.tvDoctorNotifBadge.setVisibility(View.GONE);
            }
        });
    }

    private void setupBottomNavigation(Bundle savedInstanceState) {
        binding.doctorBottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_doc_placeholder) {
                return false;
            }
            int nextIndex = indexForTab(id);
            boolean forward = nextIndex >= currentTabIndex;
            currentTabId = id;
            currentTabIndex = nextIndex;

            Fragment target = createFragmentForTab(id);
            FragmentTransaction tx = getSupportFragmentManager().beginTransaction();
            if (!UcareMotion.isReducedMotion(this)) {
                if (forward) {
                    tx.setCustomAnimations(R.anim.slide_in_right_fade, R.anim.slide_out_left_fade);
                } else {
                    tx.setCustomAnimations(R.anim.slide_in_left_fade, R.anim.slide_out_right_fade);
                }
            }
            tx.replace(R.id.doctorFragmentContainer, target).commit();
            moveIndicatorToIndex(nextIndex);
            return true;
        });

        binding.doctorBottomNav.post(() -> moveIndicatorToIndex(indexForTab(currentTabId)));

        if (savedInstanceState == null) {
            binding.doctorBottomNav.setSelectedItemId(R.id.nav_doc_home);
        }
    }

    private void moveIndicatorToIndex(int slotIndex) {
        if (binding == null) return;
        int w = binding.doctorBottomNav.getWidth();
        if (w <= 0) return;
        float slotWidth = w / 5f;
        float indW = binding.doctorNavIndicator.getWidth();
        float targetX = (slotWidth * slotIndex) + (slotWidth - indW) / 2f;
        if (UcareMotion.isReducedMotion(this)) {
            binding.doctorNavIndicator.setTranslationX(targetX);
        } else {
            binding.doctorNavIndicator.animate()
                    .translationX(targetX)
                    .setDuration(260L)
                    .setInterpolator(new DecelerateInterpolator(1.3f))
                    .start();
        }
    }

    private int indexForTab(int tabId) {
        if (tabId == R.id.nav_doc_triage) return 1;
        if (tabId == R.id.nav_doc_appointments) return 3;
        if (tabId == R.id.nav_doc_prescribe) return 4;
        return 0;
    }

    private Fragment createFragmentForTab(int tabId) {
        if (tabId == R.id.nav_doc_appointments) {
            return new DoctorAppointmentsFragment();
        } else if (tabId == R.id.nav_doc_prescribe) {
            DoctorPrescribeFragment fragment = DoctorPrescribeFragment.newInstance(preselectedPrescribePatientId);
            preselectedPrescribePatientId = null;
            return fragment;
        } else if (tabId == R.id.nav_doc_triage) {
            DoctorHomeFragment frag = DoctorHomeFragment.newInstance(pendingCriticalFilter);
            pendingCriticalFilter = false;
            return frag;
        }
        DoctorHomeFragment frag = DoctorHomeFragment.newInstance(pendingCriticalFilter);
        pendingCriticalFilter = false;
        return frag;
    }

    private String buildDoctorGreeting(String doctorName) {
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        String prefix = hour < 12 ? "Good Morning" : (hour < 17 ? "Good Afternoon" : "Good Evening");
        return prefix + ", " + doctorName;
    }

    @Override
    public void navigateToDoctorTab(int menuId, boolean filterCriticalOnly) {
        this.pendingCriticalFilter = filterCriticalOnly;
        binding.doctorBottomNav.setSelectedItemId(menuId);
    }

    @Override
    public void openPrescribeForPatient(String patientId) {
        this.preselectedPrescribePatientId = patientId;
        binding.doctorBottomNav.setSelectedItemId(R.id.nav_doc_prescribe);
    }
}
