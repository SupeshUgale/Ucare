package com.example.ucare;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.lifecycle.ViewModelProvider;

import com.example.ucare.accessibility.AccessibilityUiHelper;
import com.example.ucare.accessibility.VoiceAssistantHelper;
import com.example.ucare.databinding.ActivityMainBinding;
import com.example.ucare.ui.anim.UcareMotion;
import com.example.ucare.ui.chat.ChatFragment;
import com.example.ucare.ui.dashboard.UcareHostActions;
import com.example.ucare.ui.dashboard.UcareViewModel;
import com.example.ucare.ui.dialogs.BreathingExerciseDialogFragment;
import com.example.ucare.ui.dialogs.LogVitalsBottomSheet;
import com.example.ucare.ui.dialogs.NotificationsBottomSheet;
import com.example.ucare.ui.dialogs.PatientQuickActionBottomSheet;
import com.example.ucare.ui.dialogs.SosConfirmDialogFragment;
import com.example.ucare.ui.home.HomeFragment;
import com.example.ucare.ui.profile.ProfileFragment;
import com.example.ucare.ui.routine.RoutineFragment;
import com.example.ucare.ui.scanner.ScannerFragment;
import com.example.ucare.ui.video.VideoCallActivity;

import java.util.Calendar;

/**
 * Main UCARE Patient Dashboard host managing the persistent Top Header, sliding Bottom Navigation
 * indicator, directional tab transitions, TTS voice waves, and radar-pulsing SOS FAB.
 */
public class MainActivity extends AppCompatActivity implements UcareHostActions {

    private ActivityMainBinding binding;
    private UcareViewModel viewModel;
    private VoiceAssistantHelper voiceAssistant;
    private int currentTabId = R.id.nav_home;
    private int currentTabIndex = 0;

    private final ActivityResultLauncher<String> notificationPermLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        viewModel = new ViewModelProvider(this).get(UcareViewModel.class);
        voiceAssistant = new VoiceAssistantHelper(this, (spokenText, ttsEngineReady) -> {
            if (!ttsEngineReady) {
                Toast.makeText(this, "Reading aloud: " + spokenText, Toast.LENGTH_SHORT).show();
            }
        });
        voiceAssistant.setSpeakingStateListener((activeKey, speaking) -> {
            viewModel.setActiveSpeakingKey(speaking ? activeKey : null);
            if (binding != null) {
                binding.headerVoicePulse.setSpeaking(speaking && "header".equals(activeKey));
            }
        });

        setupHeaderActions();
        setupBottomNavigation(savedInstanceState);
        observeHeaderState();
        requestNotificationPermissionIfNeeded();
        if (savedInstanceState == null && !UcareMotion.isReducedMotion(this)) {
            showFrostedEcgLoadingBrief("Loading your health dashboard...");
        }
    }

    private void showFrostedEcgLoadingBrief(String label) {
        if (binding == null) return;
        binding.loadingOverlayInclude.tvOverlayLoadingLabel.setText(label);
        binding.loadingOverlayInclude.frostedLoadingOverlay.setVisibility(View.VISIBLE);
        binding.loadingOverlayInclude.frostedLoadingOverlay.setAlpha(1f);
        binding.loadingOverlayInclude.frostedLoadingOverlay.postDelayed(() -> {
            if (binding != null) {
                binding.loadingOverlayInclude.frostedLoadingOverlay.animate()
                        .alpha(0f)
                        .setDuration(260L)
                        .withEndAction(() -> {
                            if (binding != null) {
                                binding.loadingOverlayInclude.frostedLoadingOverlay.setVisibility(View.GONE);
                            }
                        })
                        .start();
            }
        }, 420L);
    }

    private void setupHeaderActions() {
        UcareMotion.attachPressFeedback(binding.btnToggleVoiceMode);
        UcareMotion.attachPressFeedback(binding.btnToggleLargeText);
        UcareMotion.attachPressFeedback(binding.fabSos);
        UcareMotion.attachPressFeedback(binding.fabCenterQuickAction);

        binding.fabCenterQuickAction.setOnClickListener(v ->
                new PatientQuickActionBottomSheet().show(getSupportFragmentManager(), "ucare_patient_quick"));

        binding.btnToggleVoiceMode.setOnClickListener(v -> {
            boolean next = !Boolean.TRUE.equals(viewModel.getVoiceModeEnabled().getValue());
            viewModel.setVoiceModeEnabled(next);
            if (next) {
                voiceAssistant.speak(binding.tvGreeting.getText() + ". Voice guidance mode enabled.", "header");
            } else {
                voiceAssistant.stop();
            }
        });

        binding.btnToggleLargeText.setOnClickListener(v -> {
            boolean next = !Boolean.TRUE.equals(viewModel.getLargeTextEnabled().getValue());
            viewModel.setLargeTextEnabled(next);
        });

        binding.btnNotifications.setOnClickListener(v ->
                new NotificationsBottomSheet().show(getSupportFragmentManager(), "ucare_notifications"));

        binding.fabSos.setOnClickListener(v ->
                new SosConfirmDialogFragment().show(getSupportFragmentManager(), "ucare_sos"));
    }

    private void setupBottomNavigation(Bundle savedInstanceState) {
        binding.bottomNavigation.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == currentTabId && getSupportFragmentManager().findFragmentById(R.id.fragmentContainer) != null) {
                return true;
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
            tx.replace(R.id.fragmentContainer, target).commit();
            moveNavIndicatorToIndex(nextIndex);
            return true;
        });

        binding.bottomNavigation.post(() -> moveNavIndicatorToIndex(indexForTab(currentTabId)));

        if (savedInstanceState == null) {
            binding.bottomNavigation.setSelectedItemId(R.id.nav_home);
        }
    }

    private void moveNavIndicatorToIndex(int tabIndex) {
        if (binding == null) {
            return;
        }
        int navWidth = binding.bottomNavigation.getWidth();
        if (navWidth <= 0) {
            return;
        }
        float slotWidth = navWidth / 5f;
        float indicatorWidth = binding.bottomNavActiveIndicator.getWidth();
        float targetX = (slotWidth * tabIndex) + (slotWidth - indicatorWidth) / 2f;

        if (UcareMotion.isReducedMotion(this)) {
            binding.bottomNavActiveIndicator.setTranslationX(targetX);
        } else {
            binding.bottomNavActiveIndicator.animate()
                    .translationX(targetX)
                    .setDuration(260L)
                    .setInterpolator(new DecelerateInterpolator(1.3f))
                    .start();
        }
    }

    private int indexForTab(int tabId) {
        if (tabId == R.id.nav_routine) return 1;
        if (tabId == R.id.nav_scanner) return 2;
        if (tabId == R.id.nav_chat) return 3;
        if (tabId == R.id.nav_profile) return 4;
        return 0;
    }

    private Fragment createFragmentForTab(int tabId) {
        if (tabId == R.id.nav_routine) {
            return new RoutineFragment();
        } else if (tabId == R.id.nav_scanner) {
            return new ScannerFragment();
        } else if (tabId == R.id.nav_chat) {
            return new ChatFragment();
        } else if (tabId == R.id.nav_profile) {
            return new ProfileFragment();
        }
        return new HomeFragment();
    }

    private void observeHeaderState() {
        viewModel.getPatientProfile().observe(this, profile -> {
            if (profile != null) {
                binding.tvGreeting.setText(buildGreeting(profile.getFirstName()));
                binding.tvPatientIdBadge.setText("Patient ID: " + profile.getPatientId());
            }
        });

        viewModel.getUnreadNotificationsCount().observe(this, count -> {
            int unread = count == null ? 0 : count;
            if (unread > 0) {
                binding.tvNotificationBadge.setVisibility(View.VISIBLE);
                binding.tvNotificationBadge.setText(String.valueOf(Math.min(unread, 99)));
                UcareMotion.popBadge(binding.tvNotificationBadge);
            } else {
                binding.tvNotificationBadge.setVisibility(View.GONE);
            }
        });

        viewModel.getVoiceModeEnabled().observe(this, enabled -> {
            boolean active = Boolean.TRUE.equals(enabled);
            if (active) {
                binding.btnToggleVoiceMode.setBackgroundTintList(ColorStateList.valueOf(
                        ContextCompat.getColor(this, R.color.ucare_teal_primary)));
                binding.btnToggleVoiceMode.setTextColor(ContextCompat.getColor(this, R.color.white));
                binding.btnToggleVoiceMode.setIconTintResource(R.color.white);
            } else {
                binding.btnToggleVoiceMode.setBackgroundTintList(ColorStateList.valueOf(
                        ContextCompat.getColor(this, R.color.ucare_card_bg)));
                binding.btnToggleVoiceMode.setTextColor(ContextCompat.getColor(this, R.color.ucare_teal_dark));
                binding.btnToggleVoiceMode.setIconTintResource(R.color.ucare_teal_dark);
            }
        });

        viewModel.getLargeTextEnabled().observe(this, enabled -> {
            boolean active = Boolean.TRUE.equals(enabled);
            if (active) {
                binding.btnToggleLargeText.setBackgroundTintList(ColorStateList.valueOf(
                        ContextCompat.getColor(this, R.color.ucare_blue_primary)));
                binding.btnToggleLargeText.setTextColor(ContextCompat.getColor(this, R.color.white));
            } else {
                binding.btnToggleLargeText.setBackgroundTintList(ColorStateList.valueOf(
                        ContextCompat.getColor(this, R.color.ucare_card_bg)));
                binding.btnToggleLargeText.setTextColor(ContextCompat.getColor(this, R.color.ucare_blue_primary));
            }
            AccessibilityUiHelper.applyLargeText(binding.topHeaderContainer, active);
        });

        viewModel.getReducedMotionEnabled().observe(this, reduced -> {
            if (binding != null) {
                binding.sosRadarPulse.refreshAnimationState();
            }
        });
    }

    private String buildGreeting(String firstName) {
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        if (hour < 12) {
            return "Good Morning, " + firstName;
        } else if (hour < 17) {
            return "Good Afternoon, " + firstName;
        }
        return "Good Evening, " + firstName;
    }

    private void requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            notificationPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
        }
    }

    @Override
    public void speakAloud(String text) {
        speakAloud(text, "header");
    }

    @Override
    public void speakAloud(String text, String sourceKey) {
        if (voiceAssistant != null) {
            voiceAssistant.speak(text, sourceKey);
        }
    }

    @Override
    public void navigateToTab(int menuItemId) {
        binding.bottomNavigation.setSelectedItemId(menuItemId);
    }

    @Override
    public void openLogVitals() {
        new LogVitalsBottomSheet().show(getSupportFragmentManager(), "ucare_log_vitals");
    }

    @Override
    public void openBreathingExercise() {
        new BreathingExerciseDialogFragment().show(getSupportFragmentManager(), "ucare_breathing");
    }

    @Override
    public void openVideoConsultation() {
        startActivity(new Intent(this, VideoCallActivity.class));
        if (!UcareMotion.isReducedMotion(this)) {
            overridePendingTransition(R.anim.slide_up_enter, R.anim.slide_up_fade_out);
        }
    }

    @Override
    protected void onDestroy() {
        if (voiceAssistant != null) {
            voiceAssistant.shutdown();
        }
        super.onDestroy();
    }
}
