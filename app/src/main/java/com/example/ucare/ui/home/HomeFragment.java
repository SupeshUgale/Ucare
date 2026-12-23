package com.example.ucare.ui.home;

import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.LinearInterpolator;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.ucare.R;
import com.example.ucare.accessibility.AccessibilityUiHelper;
import com.example.ucare.databinding.FragmentHomeBinding;
import com.example.ucare.domain.AuthValidator;
import com.example.ucare.model.DailyWellnessState;
import com.example.ucare.model.Medication;
import com.example.ucare.model.WellnessTreeStage;
import com.example.ucare.ui.anim.UcareMotion;
import com.example.ucare.ui.dashboard.UcareHostActions;
import com.example.ucare.ui.dashboard.UcareViewModel;

import java.util.Locale;

/**
 * Primary Patient Dashboard featuring staggered card entrance, animated adherence charts,
 * hero Virtual Mindfulness Tree with water-droplet XP feedback and inline 4-4-4 breathing orb,
 * interactive medication schedule with TTS waves, and quick care actions.
 */
public class HomeFragment extends Fragment {

    private FragmentHomeBinding binding;
    private UcareViewModel viewModel;
    private UcareHostActions hostActions;
    private MedicationAdapter medicationAdapter;
    private ValueAnimator inlineBreathingAnimator;
    private int lastKnownDailyScore = -1;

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
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(UcareViewModel.class);

        setupMedicationRecycler();
        setupListeners();
        observeState();
        startInlineBreathingLoop();

        UcareMotion.animateStaggeredEntrance(
                binding.cardLiveProgressOverview,
                binding.cardMindfulnessTree,
                binding.layoutScheduleHeader,
                binding.layoutQuickActionsRow
        );
    }

    private void setupMedicationRecycler() {
        medicationAdapter = new MedicationAdapter(new MedicationAdapter.Listener() {
            @Override
            public void onMarkTaken(Medication medication) {
                boolean becomingTaken = medication.getStatus() != Medication.Status.TAKEN;
                Medication.Status next = becomingTaken ? Medication.Status.TAKEN : Medication.Status.PENDING;
                viewModel.updateMedicationStatus(medication.getId(), next);
                if (becomingTaken && binding != null) {
                    binding.mindfulnessTreeView.triggerNourishDroplet("+13 XP");
                }
                if (Boolean.TRUE.equals(viewModel.getVoiceModeEnabled().getValue()) && hostActions != null) {
                    hostActions.speakAloud(medication.getName() + " marked as " + next.getLabel(), "med_" + medication.getId());
                }
            }

            @Override
            public void onMarkMissed(Medication medication) {
                viewModel.updateMedicationStatus(medication.getId(), Medication.Status.MISSED);
                if (Boolean.TRUE.equals(viewModel.getVoiceModeEnabled().getValue()) && hostActions != null) {
                    hostActions.speakAloud(medication.getName() + " marked as missed", "med_" + medication.getId());
                }
            }

            @Override
            public void onSpeakMedication(Medication medication) {
                if (hostActions != null) {
                    hostActions.speakAloud(medication.toSpokenInstruction(), "med_" + medication.getId());
                }
            }
        });

        binding.rvTodayMedications.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvTodayMedications.setAdapter(medicationAdapter);
    }

    private void setupListeners() {
        UcareMotion.attachPressFeedback(binding.btnQuickExerciseDone);
        UcareMotion.attachPressFeedback(binding.btnStartBreathing);
        UcareMotion.attachPressFeedback(binding.cardQuickScanOcr);
        UcareMotion.attachPressFeedback(binding.cardQuickLogVitals);
        UcareMotion.attachPressFeedback(binding.cardQuickVideoConsult);

        binding.btnQuickExerciseDone.setOnClickListener(v -> {
            viewModel.markNextPendingExerciseDone();
            if (binding != null) {
                binding.mindfulnessTreeView.triggerNourishDroplet("+10 XP");
            }
            if (Boolean.TRUE.equals(viewModel.getVoiceModeEnabled().getValue()) && hostActions != null) {
                hostActions.speakAloud("Exercise marked complete. Your weekly progress chart and daily score have been updated.", "header");
            }
        });

        binding.btnStartBreathing.setOnClickListener(v -> {
            if (hostActions != null) {
                hostActions.openBreathingExercise();
            }
        });

        binding.layoutInlineBreathing.setOnClickListener(v -> {
            if (hostActions != null) {
                hostActions.openBreathingExercise();
            }
        });

        binding.cardQuickScanOcr.setOnClickListener(v -> {
            if (hostActions != null) {
                hostActions.navigateToTab(R.id.nav_scanner);
            }
        });

        binding.cardQuickLogVitals.setOnClickListener(v -> {
            if (hostActions != null) {
                hostActions.openLogVitals();
            }
        });

        binding.cardQuickVideoConsult.setOnClickListener(v -> {
            if (hostActions != null) {
                hostActions.openVideoConsultation();
            }
        });
    }

    private void startInlineBreathingLoop() {
        if (binding == null) {
            return;
        }
        if (inlineBreathingAnimator != null) {
            inlineBreathingAnimator.cancel();
        }
        if (UcareMotion.isReducedMotion(requireContext())) {
            binding.inlineBreathingCircle.setBreathingState("Breathe", 0.72f);
            binding.tvInlineBreathingPhase.setText("Calm Breathing Ready");
            return;
        }
        inlineBreathingAnimator = ValueAnimator.ofFloat(0f, 12000f);
        inlineBreathingAnimator.setDuration(12000L);
        inlineBreathingAnimator.setRepeatCount(ValueAnimator.INFINITE);
        inlineBreathingAnimator.setInterpolator(new LinearInterpolator());
        inlineBreathingAnimator.addUpdateListener(a -> {
            if (binding == null) {
                return;
            }
            float ms = (float) a.getAnimatedValue();
            if (ms < 4000f) {
                float scale = 0.44f + 0.52f * (ms / 4000f);
                binding.inlineBreathingCircle.setBreathingState("Inhale", scale);
                binding.tvInlineBreathingPhase.setText("Inhale slowly (4s)...");
            } else if (ms < 8000f) {
                binding.inlineBreathingCircle.setBreathingState("Hold", 0.96f);
                binding.tvInlineBreathingPhase.setText("Hold gently (4s)...");
            } else {
                float scale = 0.96f - 0.52f * ((ms - 8000f) / 4000f);
                binding.inlineBreathingCircle.setBreathingState("Exhale", scale);
                binding.tvInlineBreathingPhase.setText("Exhale calmly (4s)...");
            }
        });
        inlineBreathingAnimator.start();
    }

    private void observeState() {
        viewModel.getMedications().observe(getViewLifecycleOwner(), medications ->
                medicationAdapter.submitList(medications));

        viewModel.getWeeklyExercises().observe(getViewLifecycleOwner(), summaries ->
                binding.weeklyExerciseBarChart.setWeeklyData(summaries));

        viewModel.getWellnessState().observe(getViewLifecycleOwner(), this::bindWellnessState);

        viewModel.getPatientProfile().observe(getViewLifecycleOwner(), profile -> {
            if (profile != null && binding != null) {
                if (profile.getBmi() > 0) {
                    binding.tvPatientBmiBadge.setVisibility(View.VISIBLE);
                    binding.tvPatientBmiBadge.setText(AuthValidator.formatBmiBadge(profile.getBmi()));
                } else {
                    binding.tvPatientBmiBadge.setVisibility(View.GONE);
                }
            }
        });

        viewModel.getActiveSpeakingKey().observe(getViewLifecycleOwner(), key ->
                medicationAdapter.setActiveSpeakingKey(key));

        viewModel.getReducedMotionEnabled().observe(getViewLifecycleOwner(), reduced -> {
            if (binding != null) {
                binding.mindfulnessTreeView.refreshAnimationState();
                startInlineBreathingLoop();
                binding.weeklyExerciseBarChart.setWeeklyData(viewModel.getWeeklyExercises().getValue());
            }
        });

        viewModel.getLargeTextEnabled().observe(getViewLifecycleOwner(), enabled -> {
            boolean isLarge = Boolean.TRUE.equals(enabled);
            medicationAdapter.setLargeTextEnabled(isLarge);
            AccessibilityUiHelper.applyLargeText(binding.getRoot(), isLarge);
        });
    }

    private void bindWellnessState(DailyWellnessState state) {
        if (state == null || binding == null) {
            return;
        }

        binding.medicationProgressRing.setProgress(
                state.getMedicationPercent(),
                state.getTakenMedications(),
                state.getTotalMedications()
        );
        binding.tvMedicationAdherenceSummary.setText(String.format(
                Locale.US,
                "%d of %d prescribed doses taken today",
                state.getTakenMedications(),
                state.getTotalMedications()
        ));
        binding.tvScheduleCount.setText(String.format(
                Locale.US,
                "%d / %d Taken",
                state.getTakenMedications(),
                state.getTotalMedications()
        ));
        binding.tvExerciseTodaySummary.setText(String.format(
                Locale.US,
                "Exercises Today: %d / %d (%d%%)",
                state.getCompletedExercises(),
                state.getTotalExercises(),
                state.getExercisePercent()
        ));

        boolean allExercisesDone = state.getTotalExercises() > 0
                && state.getCompletedExercises() >= state.getTotalExercises();
        binding.btnQuickExerciseDone.setText(allExercisesDone ? "Exercises Done ✓" : "+ Mark Exercise Done");

        WellnessTreeStage stage = state.getTreeStage();
        binding.mindfulnessTreeView.setTreeStage(stage);
        binding.tvDailyScoreValue.setText(state.getDailyScore() + "%");

        if (lastKnownDailyScore >= 0 && lastKnownDailyScore < 100 && state.getDailyScore() == 100) {
            binding.mindfulnessTreeView.triggerCelebrationBurst();
        }
        lastKnownDailyScore = state.getDailyScore();

        if (stage == WellnessTreeStage.DECAY_WITHERING) {
            binding.tvTreeStageBadge.setText("Decay State • " + stage.getTitle());
            binding.tvTreeStageBadge.setBackgroundTintList(ColorStateList.valueOf(
                    ContextCompat.getColor(requireContext(), R.color.ucare_danger_soft)));
            binding.tvTreeStageBadge.setTextColor(ContextCompat.getColor(requireContext(), R.color.ucare_danger_dark));
            binding.tvDecayWarningBanner.setVisibility(View.VISIBLE);
        } else {
            binding.tvTreeStageBadge.setText("Stage " + stage.getStageNumber()
                    + " • " + stage.getTitle() + " (" + stage.getScoreRangeLabel() + ")");
            binding.tvTreeStageBadge.setBackgroundTintList(ColorStateList.valueOf(
                    ContextCompat.getColor(requireContext(), R.color.ucare_teal_soft)));
            binding.tvTreeStageBadge.setTextColor(ContextCompat.getColor(requireContext(), R.color.ucare_teal_dark));
            binding.tvDecayWarningBanner.setVisibility(View.GONE);
        }

        binding.tvTreeEncouragement.setText(stage.getEncouragement());
        binding.tvWeightedFormulaBreakdown.setText(String.format(
                Locale.US,
                "Score = 0.50×Meds (%d%%) + 0.30×Ex (%d%%) + 0.20×Breath (%d%%) + Streak (+%d)",
                state.getMedicationPercent(),
                state.getExercisePercent(),
                state.getBreathingPercent(),
                state.getStreakBonus()
        ));

        binding.badgeCurrentStreak.setText(state.getStreakDays() + "-Day Active Streak");
        styleBadge(binding.badgeThreeDay, state.hasThreeDayBadge(), "3-Day Bonus (+10) ✓", "3-Day Bonus (+10)");
        styleBadge(binding.badgeSevenDay, state.hasSevenDayBadge(), "7-Day Champion ✓", "7-Day Champion");
        styleBadge(binding.badgeFullBloom, state.hasMindfulMasterBadge(), "Glowing Tree Master ✓", "Glowing Tree Master");
    }

    private void styleBadge(TextView badge, boolean unlocked, String unlockedText, String lockedText) {
        boolean newlyUnlocked = unlocked && !badge.getText().toString().equals(unlockedText);
        badge.setText(unlocked ? unlockedText : lockedText);
        if (unlocked) {
            badge.setBackgroundResource(R.drawable.bg_pill_teal);
            badge.setBackgroundTintList(ColorStateList.valueOf(
                    ContextCompat.getColor(requireContext(), R.color.ucare_gold_soft)));
            badge.setTextColor(ContextCompat.getColor(requireContext(), R.color.ucare_gold_badge));
            if (newlyUnlocked) {
                UcareMotion.popBadge(badge);
            }
        } else {
            badge.setBackgroundResource(R.drawable.bg_pill_white);
            badge.setBackgroundTintList(null);
            badge.setTextColor(ContextCompat.getColor(requireContext(), R.color.ucare_text_secondary));
        }
    }

    @Override
    public void onDestroyView() {
        if (inlineBreathingAnimator != null) {
            inlineBreathingAnimator.cancel();
            inlineBreathingAnimator = null;
        }
        super.onDestroyView();
        binding = null;
    }
}
