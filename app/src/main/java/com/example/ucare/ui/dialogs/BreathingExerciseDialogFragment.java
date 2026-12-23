package com.example.ucare.ui.dialogs;

import android.content.Context;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.ucare.accessibility.AccessibilityUiHelper;
import com.example.ucare.databinding.DialogBreathingExerciseBinding;
import com.example.ucare.ui.dashboard.UcareHostActions;
import com.example.ucare.ui.dashboard.UcareViewModel;

/**
 * Interactive guided calm-breathing exercise modal that updates Breathing% and Mindfulness Tree live.
 */
public class BreathingExerciseDialogFragment extends DialogFragment {

    private static final long TOTAL_DURATION_MS = 24_000L; // Two 12-second cycles (Inhale 4s, Hold 4s, Exhale 4s)

    private DialogBreathingExerciseBinding binding;
    private UcareViewModel viewModel;
    private UcareHostActions hostActions;
    private CountDownTimer timer;
    private String lastSpokenPhase = "";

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
        binding = DialogBreathingExerciseBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onStart() {
        super.onStart();
        if (getDialog() != null && getDialog().getWindow() != null) {
            getDialog().getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (!com.example.ucare.ui.anim.UcareMotion.isReducedMotion(requireContext())) {
                getDialog().getWindow().setWindowAnimations(com.example.ucare.R.style.UcareModalAnimation);
            }
        }
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(UcareViewModel.class);

        binding.btnCancelBreathing.setOnClickListener(v -> dismiss());
        binding.btnCompleteBreathingNow.setOnClickListener(v -> completeAndDismiss());

        viewModel.getLargeTextEnabled().observe(getViewLifecycleOwner(), enabled ->
                AccessibilityUiHelper.applyLargeText(binding.getRoot(), Boolean.TRUE.equals(enabled)));

        startBreathingTimer();
    }

    private void startBreathingTimer() {
        timer = new CountDownTimer(TOTAL_DURATION_MS, 50L) {
            @Override
            public void onTick(long millisUntilFinished) {
                if (binding == null) {
                    return;
                }
                long elapsed = TOTAL_DURATION_MS - millisUntilFinished;
                long cycleElapsed = elapsed % 12_000L;
                int cycleNum = (int) (elapsed / 12_000L) + 1;
                int secondsLeft = (int) Math.ceil(millisUntilFinished / 1000.0);

                String phase;
                float scale;
                if (cycleElapsed < 4_000L) {
                    phase = "Inhale";
                    scale = 0.42f + 0.55f * (cycleElapsed / 4000f);
                } else if (cycleElapsed < 8_000L) {
                    phase = "Hold";
                    scale = 0.97f;
                } else {
                    phase = "Exhale";
                    scale = 0.97f - 0.55f * ((cycleElapsed - 8000L) / 4000f);
                }

                binding.breathingCircleView.setBreathingState(phase, scale);
                binding.tvBreathingTimer.setText("Cycle " + Math.min(cycleNum, 2) + " of 2 • " + secondsLeft + "s left");

                if (!phase.equals(lastSpokenPhase)) {
                    lastSpokenPhase = phase;
                    if (Boolean.TRUE.equals(viewModel.getVoiceModeEnabled().getValue()) && hostActions != null) {
                        hostActions.speakAloud(phase);
                    }
                }
            }

            @Override
            public void onFinish() {
                if (isAdded() && binding != null) {
                    completeAndDismiss();
                }
            }
        }.start();
    }

    private void completeAndDismiss() {
        if (timer != null) {
            timer.cancel();
            timer = null;
        }
        viewModel.recordBreathingSessionCompleted();
        if (Boolean.TRUE.equals(viewModel.getVoiceModeEnabled().getValue()) && hostActions != null) {
            hostActions.speakAloud("Well done! Breathing session completed. Your Virtual Mindfulness Tree score increased.");
        }
        Toast.makeText(requireContext(), "Breathing completed! Wellness score updated.", Toast.LENGTH_LONG).show();
        dismiss();
    }

    @Override
    public void onDestroyView() {
        if (timer != null) {
            timer.cancel();
            timer = null;
        }
        super.onDestroyView();
        binding = null;
    }
}
