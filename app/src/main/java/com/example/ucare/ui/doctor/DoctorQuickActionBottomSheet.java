package com.example.ucare.ui.doctor;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.ucare.R;
import com.example.ucare.databinding.DialogDoctorQuickActionsBinding;
import com.example.ucare.ui.anim.UcareMotion;
import com.example.ucare.ui.video.VideoCallActivity;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

/**
 * Center "+" Quick Action modal for the Doctor Portal.
 */
public class DoctorQuickActionBottomSheet extends BottomSheetDialogFragment {

    private DialogDoctorQuickActionsBinding binding;
    private DoctorHostActions hostActions;

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof DoctorHostActions) {
            hostActions = (DoctorHostActions) context;
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = DialogDoctorQuickActionsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        UcareMotion.attachPressFeedback(binding.btnDocQuickPrescribe);
        UcareMotion.attachPressFeedback(binding.btnDocQuickVideo);
        UcareMotion.attachPressFeedback(binding.btnDocQuickTriageRed);

        binding.btnDocQuickPrescribe.setOnClickListener(v -> {
            dismiss();
            if (hostActions != null) {
                hostActions.openPrescribeForPatient(null);
            }
        });

        binding.btnDocQuickVideo.setOnClickListener(v -> {
            dismiss();
            startActivity(new Intent(requireContext(), VideoCallActivity.class)
                    .putExtra(VideoCallActivity.EXTRA_REMOTE_DISPLAY_NAME, "Arthur Vance (Patient)")
                    .putExtra(VideoCallActivity.EXTRA_PATIENT_ID, "UC-20489")
                    .putExtra(VideoCallActivity.EXTRA_PATIENT_NAME, "Arthur Vance")
                    .putExtra(VideoCallActivity.EXTRA_CAREGIVER_JOINED, true));
        });

        binding.btnDocQuickTriageRed.setOnClickListener(v -> {
            dismiss();
            if (hostActions != null) {
                hostActions.navigateToDoctorTab(R.id.nav_doc_triage, true);
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
