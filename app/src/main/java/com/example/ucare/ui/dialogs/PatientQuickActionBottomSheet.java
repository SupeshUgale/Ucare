package com.example.ucare.ui.dialogs;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.ucare.R;
import com.example.ucare.databinding.DialogPatientQuickActionsBinding;
import com.example.ucare.ui.anim.UcareMotion;
import com.example.ucare.ui.dashboard.UcareHostActions;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

/**
 * Center "+" Quick Action bottom sheet for Patient Dashboard (Scan Rx, Log Vitals, SOS).
 */
public class PatientQuickActionBottomSheet extends BottomSheetDialogFragment {

    private DialogPatientQuickActionsBinding binding;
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
        binding = DialogPatientQuickActionsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        UcareMotion.attachPressFeedback(binding.btnQuickActionPrescription);
        UcareMotion.attachPressFeedback(binding.btnQuickActionVitals);
        UcareMotion.attachPressFeedback(binding.btnQuickActionSos);

        binding.btnQuickActionPrescription.setOnClickListener(v -> {
            dismiss();
            if (hostActions != null) {
                hostActions.navigateToTab(R.id.nav_scanner);
            }
        });

        binding.btnQuickActionVitals.setOnClickListener(v -> {
            dismiss();
            if (hostActions != null) {
                hostActions.openLogVitals();
            }
        });

        binding.btnQuickActionSos.setOnClickListener(v -> {
            dismiss();
            new SosConfirmDialogFragment().show(requireActivity().getSupportFragmentManager(), "ucare_sos");
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
