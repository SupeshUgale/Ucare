package com.example.ucare.ui.doctor;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.ucare.R;
import com.example.ucare.databinding.FragmentDoctorPrescribeBinding;
import com.example.ucare.model.ManagedPatient;
import com.example.ucare.ui.anim.UcareMotion;
import com.example.ucare.ui.dashboard.UcareViewModel;

import java.util.ArrayList;
import java.util.List;

/**
 * Doctor Assign Routine & E-Prescription screen syncing medicines and exercise routines
 * directly into the Patient app's SQLite schedule.
 */
public class DoctorPrescribeFragment extends Fragment {

    private static final String ARG_PRESELECT_PID = "arg_preselect_pid";

    private FragmentDoctorPrescribeBinding binding;
    private UcareViewModel viewModel;
    private List<ManagedPatient> patientList = new ArrayList<>();
    private String preselectPatientId;
    private boolean syncing = false;

    public static DoctorPrescribeFragment newInstance(@Nullable String patientId) {
        DoctorPrescribeFragment frag = new DoctorPrescribeFragment();
        if (patientId != null) {
            Bundle args = new Bundle();
            args.putString(ARG_PRESELECT_PID, patientId);
            frag.setArguments(args);
        }
        return frag;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentDoctorPrescribeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(UcareViewModel.class);
        if (getArguments() != null) {
            preselectPatientId = getArguments().getString(ARG_PRESELECT_PID);
        }

        UcareMotion.attachPressFeedback(binding.btnSyncRxContainer);

        viewModel.getManagedPatients().observe(getViewLifecycleOwner(), patients -> {
            if (patients == null || binding == null) return;
            patientList = patients;
            List<String> labels = new ArrayList<>();
            int defaultIdx = 0;
            String targetLookup = preselectPatientId != null ? preselectPatientId : "UC-20489";
            for (int i = 0; i < patients.size(); i++) {
                ManagedPatient p = patients.get(i);
                labels.add(p.getFullName() + " (" + p.getPatientId() + ")");
                if (p.getPatientId().equals(targetLookup)) {
                    defaultIdx = i;
                }
            }
            ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                    requireContext(), android.R.layout.simple_spinner_dropdown_item, labels);
            binding.spinnerTargetPatient.setAdapter(spinnerAdapter);
            binding.spinnerTargetPatient.setSelection(defaultIdx);
        });

        binding.btnSyncRxContainer.setOnClickListener(v -> submitPrescriptionAndRoutine());
    }

    private void submitPrescriptionAndRoutine() {
        if (syncing || patientList.isEmpty()) {
            return;
        }
        String medName = binding.etRxMedicineName.getText() != null
                ? binding.etRxMedicineName.getText().toString().trim() : "";
        String dosage = binding.etRxDosage.getText() != null
                ? binding.etRxDosage.getText().toString().trim() : "";
        String instruction = binding.etRxInstruction.getText() != null
                ? binding.etRxInstruction.getText().toString().trim() : "After meal";
        String exerciseTitle = binding.etRxExerciseTitle.getText() != null
                ? binding.etRxExerciseTitle.getText().toString().trim() : "";
        String minsRaw = binding.etRxExerciseMins.getText() != null
                ? binding.etRxExerciseMins.getText().toString().trim() : "15";
        String exerciseNotes = binding.etRxExerciseNotes.getText() != null
                ? binding.etRxExerciseNotes.getText().toString().trim() : "";

        if (medName.isEmpty() && exerciseTitle.isEmpty()) {
            UcareMotion.shakeError(binding.etRxMedicineName);
            Toast.makeText(requireContext(), "Enter a Medicine Name or Exercise Routine to sync.", Toast.LENGTH_LONG).show();
            return;
        }

        StringBuilder timings = new StringBuilder();
        if (binding.chipTimeMorning.isChecked()) timings.append("08:00 AM");
        if (binding.chipTimeAfternoon.isChecked()) {
            if (timings.length() > 0) timings.append(" & ");
            timings.append("02:00 PM");
        }
        if (binding.chipTimeNight.isChecked()) {
            if (timings.length() > 0) timings.append(" & ");
            timings.append("09:00 PM");
        }
        if (timings.length() == 0) timings.append("08:00 AM");

        int exerciseMins = 15;
        try {
            exerciseMins = Integer.parseInt(minsRaw);
        } catch (NumberFormatException ignored) {
        }

        int pos = binding.spinnerTargetPatient.getSelectedItemPosition();
        ManagedPatient target = patientList.get(Math.max(0, Math.min(pos, patientList.size() - 1)));

        syncing = true;
        UcareMotion.morphContainerToLoading(binding.tvSyncRxLabel, binding.pbSyncRxLoading, binding.ivSyncRxCheck);

        final int finalMins = exerciseMins;
        final String timingFinal = timings.toString();
        binding.btnSyncRxContainer.postDelayed(() -> {
            if (!isAdded() || binding == null) return;
            viewModel.assignDoctorPrescriptionAndRoutine(
                    target.getPatientId(), medName, dosage, timingFinal,
                    instruction, exerciseTitle, finalMins, exerciseNotes
            );
            UcareMotion.morphContainerToSuccess(
                    binding.btnSyncRxContainer,
                    binding.tvSyncRxLabel,
                    binding.pbSyncRxLoading,
                    binding.ivSyncRxCheck,
                    () -> {
                        if (!isAdded() || binding == null) return;
                        syncing = false;
                        binding.btnSyncRxContainer.setBackgroundResource(R.drawable.bg_gradient_primary_btn);
                        UcareMotion.resetMorphButton(binding.tvSyncRxLabel, binding.pbSyncRxLoading, binding.ivSyncRxCheck, null);
                        binding.etRxMedicineName.setText("");
                        binding.etRxDosage.setText("");
                        binding.etRxExerciseTitle.setText("");
                        Toast.makeText(requireContext(),
                                "Synced care plan directly to " + target.getFullName() + "'s app!",
                                Toast.LENGTH_LONG).show();
                    }
            );
        }, 420L);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
