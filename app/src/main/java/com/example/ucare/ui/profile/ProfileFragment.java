package com.example.ucare.ui.profile;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.ucare.accessibility.AccessibilityUiHelper;
import com.example.ucare.databinding.FragmentProfileBinding;
import com.example.ucare.ui.dashboard.UcareHostActions;
import com.example.ucare.ui.dashboard.UcareViewModel;

/**
 * Profile tab displaying Patient identity, Doctor & Caregiver contacts, Vitals history,
 * accessibility toggles, FSM/Streak testers, and REST/Firebase sync preview.
 */
public class ProfileFragment extends Fragment {

    private FragmentProfileBinding binding;
    private UcareViewModel viewModel;
    private UcareHostActions hostActions;
    private VitalsAdapter vitalsAdapter;
    private boolean updatingSwitches = false;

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
        binding = FragmentProfileBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(UcareViewModel.class);

        vitalsAdapter = new VitalsAdapter();
        binding.rvProfileVitals.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvProfileVitals.setAdapter(vitalsAdapter);

        binding.switchProfileVoice.setOnCheckedChangeListener((btn, isChecked) -> {
            if (!updatingSwitches) {
                viewModel.setVoiceModeEnabled(isChecked);
            }
        });

        binding.switchProfileLargeText.setOnCheckedChangeListener((btn, isChecked) -> {
            if (!updatingSwitches) {
                viewModel.setLargeTextEnabled(isChecked);
            }
        });

        binding.switchProfileReducedMotion.setOnCheckedChangeListener((btn, isChecked) -> {
            if (!updatingSwitches) {
                viewModel.setReducedMotionEnabled(isChecked);
            }
        });

        com.example.ucare.ui.anim.UcareMotion.attachPressFeedback(binding.btnSyncBackendNow);
        com.example.ucare.ui.anim.UcareMotion.attachPressFeedback(binding.btnProfileLogVitals);
        com.example.ucare.ui.anim.UcareMotion.attachPressFeedback(binding.btnProfileSignOut);

        binding.btnProfileLogVitals.setOnClickListener(v -> {
            if (hostActions != null) {
                hostActions.openLogVitals();
            }
        });

        binding.btnSimStreak3.setOnClickListener(v -> {
            viewModel.setConsecutiveMissedDaysForDemo(0);
            viewModel.setStreakDaysForDemo(3);
            Toast.makeText(requireContext(), "3-Day Streak (+10 bonus) applied!", Toast.LENGTH_SHORT).show();
        });

        binding.btnSimStreak7.setOnClickListener(v -> {
            viewModel.setConsecutiveMissedDaysForDemo(0);
            viewModel.setStreakDaysForDemo(7);
            Toast.makeText(requireContext(), "7-Day Champion Streak (+10 bonus) applied!", Toast.LENGTH_SHORT).show();
        });

        binding.btnSimDecay.setOnClickListener(v -> {
            viewModel.setConsecutiveMissedDaysForDemo(2);
            Toast.makeText(requireContext(), "Simulated 2 missed days: Tree entered Decay State!", Toast.LENGTH_LONG).show();
        });

        binding.btnSyncBackendNow.setOnClickListener(v ->
                com.example.ucare.ui.anim.UcareMotion.morphMaterialButtonSuccess(
                        binding.btnSyncBackendNow,
                        "Syncing...",
                        "Synced to Patient App",
                        () -> viewModel.syncNow()
                ));

        binding.btnProfileSignOut.setOnClickListener(v -> {
            com.example.ucare.data.AuthRepository.getInstance(requireContext()).signOut();
            com.example.ucare.ui.auth.AuthNavigationHelper.routeToAuth(requireActivity(), true);
        });

        observeViewModel();
    }

    private void observeViewModel() {
        viewModel.getPatientProfile().observe(getViewLifecycleOwner(), profile -> {
            if (profile != null) {
                binding.tvProfileName.setText(profile.getFullName());
                String bmiText = profile.getBmi() > 0
                        ? " • " + com.example.ucare.domain.AuthValidator.formatBmiBadge(profile.getBmi())
                        : "";
                binding.tvProfileMeta.setText("Patient ID: " + profile.getPatientId()
                        + " • Age " + profile.getAge() + " • Blood Group " + profile.getBloodGroup() + bmiText);
                binding.tvProfileCondition.setText("Care Focus: " + profile.getPrimaryCondition());
                binding.tvLinkedDoctor.setText("Linked Doctor: " + profile.getDoctorName()
                        + " (" + profile.getDoctorPhone() + ")");
                binding.tvLinkedCaregiver.setText("Family Caregiver: " + profile.getCaregiverName()
                        + " (" + profile.getCaregiverPhone() + ")");
            }
        });

        viewModel.getVitals().observe(getViewLifecycleOwner(), vitalsAdapter::submitList);

        viewModel.getVoiceModeEnabled().observe(getViewLifecycleOwner(), enabled -> {
            updatingSwitches = true;
            binding.switchProfileVoice.setChecked(Boolean.TRUE.equals(enabled));
            updatingSwitches = false;
        });

        viewModel.getLargeTextEnabled().observe(getViewLifecycleOwner(), enabled -> {
            boolean isLarge = Boolean.TRUE.equals(enabled);
            updatingSwitches = true;
            binding.switchProfileLargeText.setChecked(isLarge);
            updatingSwitches = false;
            vitalsAdapter.setLargeTextEnabled(isLarge);
            AccessibilityUiHelper.applyLargeText(binding.getRoot(), isLarge);
        });

        viewModel.getReducedMotionEnabled().observe(getViewLifecycleOwner(), enabled -> {
            updatingSwitches = true;
            binding.switchProfileReducedMotion.setChecked(Boolean.TRUE.equals(enabled));
            updatingSwitches = false;
        });

        viewModel.getLastSyncPayload().observe(getViewLifecycleOwner(), json -> {
            if (json != null && !json.trim().isEmpty()) {
                binding.tvSyncJsonPreview.setText(json);
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
