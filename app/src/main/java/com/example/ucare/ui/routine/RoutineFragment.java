package com.example.ucare.ui.routine;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.ucare.accessibility.AccessibilityUiHelper;
import com.example.ucare.databinding.FragmentRoutineBinding;
import com.example.ucare.model.Medication;
import com.example.ucare.ui.dashboard.UcareHostActions;
import com.example.ucare.ui.dashboard.UcareViewModel;
import com.example.ucare.ui.home.MedicationAdapter;

import java.util.Locale;

/**
 * Routine tab managing physical exercise checklists, breathing practice, and full daily medications.
 */
public class RoutineFragment extends Fragment {

    private FragmentRoutineBinding binding;
    private UcareViewModel viewModel;
    private UcareHostActions hostActions;
    private ExerciseAdapter exerciseAdapter;
    private MedicationAdapter medicationAdapter;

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
        binding = FragmentRoutineBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(UcareViewModel.class);

        exerciseAdapter = new ExerciseAdapter(task -> {
            boolean next = !task.isCompleted();
            viewModel.toggleExerciseCompleted(task.getId(), next);
            if (Boolean.TRUE.equals(viewModel.getVoiceModeEnabled().getValue()) && hostActions != null) {
                hostActions.speakAloud(task.getTitle() + (next ? " completed" : " marked pending"));
            }
        });
        binding.rvRoutineExercises.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvRoutineExercises.setAdapter(exerciseAdapter);

        medicationAdapter = new MedicationAdapter(new MedicationAdapter.Listener() {
            @Override
            public void onMarkTaken(Medication medication) {
                Medication.Status next = medication.getStatus() == Medication.Status.TAKEN
                        ? Medication.Status.PENDING
                        : Medication.Status.TAKEN;
                viewModel.updateMedicationStatus(medication.getId(), next);
            }

            @Override
            public void onMarkMissed(Medication medication) {
                viewModel.updateMedicationStatus(medication.getId(), Medication.Status.MISSED);
            }

            @Override
            public void onSpeakMedication(Medication medication) {
                if (hostActions != null) {
                    hostActions.speakAloud(medication.toSpokenInstruction(), "med_" + medication.getId());
                }
            }
        });
        binding.rvRoutineMedications.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvRoutineMedications.setAdapter(medicationAdapter);

        binding.btnRoutineStartBreathing.setOnClickListener(v -> {
            if (hostActions != null) {
                hostActions.openBreathingExercise();
            }
        });

        viewModel.getExercises().observe(getViewLifecycleOwner(), exerciseAdapter::submitList);
        viewModel.getMedications().observe(getViewLifecycleOwner(), medicationAdapter::submitList);
        viewModel.getActiveSpeakingKey().observe(getViewLifecycleOwner(), medicationAdapter::setActiveSpeakingKey);
        viewModel.getWellnessState().observe(getViewLifecycleOwner(), state -> {
            if (state != null) {
                binding.tvRoutineSummary.setText(String.format(
                        Locale.US,
                        "Today: %d%% Meds • %d%% Exercise • %d%% Breathing → %d%% Daily Score (%s)",
                        state.getMedicationPercent(),
                        state.getExercisePercent(),
                        state.getBreathingPercent(),
                        state.getDailyScore(),
                        state.getTreeStage().getTitle()
                ));
            }
        });
        viewModel.getLargeTextEnabled().observe(getViewLifecycleOwner(), enabled -> {
            boolean isLarge = Boolean.TRUE.equals(enabled);
            exerciseAdapter.setLargeTextEnabled(isLarge);
            medicationAdapter.setLargeTextEnabled(isLarge);
            AccessibilityUiHelper.applyLargeText(binding.getRoot(), isLarge);
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
