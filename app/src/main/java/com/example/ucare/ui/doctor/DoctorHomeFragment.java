package com.example.ucare.ui.doctor;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.ucare.R;
import com.example.ucare.databinding.FragmentDoctorHomeBinding;
import com.example.ucare.model.ManagedPatient;
import com.example.ucare.model.TriageRiskLevel;
import com.example.ucare.ui.anim.UcareMotion;
import com.example.ucare.ui.dashboard.UcareViewModel;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Doctor Home Dashboard displaying Overview Stat Cards, Search Bar, Shimmer Skeleton loading,
 * and auto-sorted color-coded Patient Triage queue (Red Critical, Yellow Warning, Green Normal).
 */
public class DoctorHomeFragment extends Fragment {

    private static final String ARG_CRITICAL_ONLY = "arg_critical_only";

    private FragmentDoctorHomeBinding binding;
    private UcareViewModel viewModel;
    private DoctorTriageAdapter adapter;
    private List<ManagedPatient> allPatients = new ArrayList<>();
    private TriageRiskLevel activeFilter = null; // null = All
    private String searchQuery = "";
    private boolean skeletonShownOnce = false;

    public static DoctorHomeFragment newInstance(boolean filterCriticalOnly) {
        DoctorHomeFragment frag = new DoctorHomeFragment();
        Bundle args = new Bundle();
        args.putBoolean(ARG_CRITICAL_ONLY, filterCriticalOnly);
        frag.setArguments(args);
        return frag;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentDoctorHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(UcareViewModel.class);

        boolean criticalOnly = getArguments() != null && getArguments().getBoolean(ARG_CRITICAL_ONLY, false);
        if (criticalOnly) {
            activeFilter = TriageRiskLevel.CRITICAL;
            binding.chipTriageCritical.setChecked(true);
        }

        binding.statRedPulseDot.setCritical(true);
        UcareMotion.animateStaggeredEntrance(binding.layoutDoctorOverviewStats, binding.chipGroupTriageFilter);

        setupRecycler();
        setupSearchAndFilters();
        showBriefShimmerThenObserve();
    }

    private void setupRecycler() {
        adapter = new DoctorTriageAdapter(new DoctorTriageAdapter.Listener() {
            @Override
            public void onPatientClicked(ManagedPatient patient) {
                Intent intent = new Intent(requireContext(), PatientDetailActivity.class);
                intent.putExtra(PatientDetailActivity.EXTRA_PATIENT_ID, patient.getPatientId());
                startActivity(intent);
                if (!UcareMotion.isReducedMotion(requireContext())) {
                    requireActivity().overridePendingTransition(R.anim.slide_up_enter, R.anim.slide_up_fade_out);
                }
            }

            @Override
            public void onSosOrCallClicked(ManagedPatient patient) {
                Intent dial = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + patient.getPhone()));
                try {
                    startActivity(dial);
                } catch (Exception e) {
                    Toast.makeText(requireContext(), "Dialing " + patient.getFullName() + " (" + patient.getPhone() + ")", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onNudgeClicked(ManagedPatient patient) {
                viewModel.sendDoctorNudge(patient.getPatientId(), patient.getFullName());
                Toast.makeText(requireContext(), "Medication nudge sent to " + patient.getFullName(), Toast.LENGTH_SHORT).show();
            }
        });
        binding.rvDoctorTriageList.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvDoctorTriageList.setAdapter(adapter);
    }

    private void setupSearchAndFilters() {
        binding.etDoctorSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchQuery = s == null ? "" : s.toString().trim().toLowerCase(Locale.US);
                applyFilterAndSearch();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        binding.chipGroupTriageFilter.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            int id = checkedIds.get(0);
            if (id == R.id.chipTriageCritical) {
                activeFilter = TriageRiskLevel.CRITICAL;
            } else if (id == R.id.chipTriageWarning) {
                activeFilter = TriageRiskLevel.WARNING;
            } else if (id == R.id.chipTriageNormal) {
                activeFilter = TriageRiskLevel.NORMAL;
            } else {
                activeFilter = null;
            }
            applyFilterAndSearch();
        });
    }

    private void showBriefShimmerThenObserve() {
        if (!skeletonShownOnce && !UcareMotion.isReducedMotion(requireContext())) {
            skeletonShownOnce = true;
            binding.triageSkeletonInclude.skeletonTriageContainer.setVisibility(View.VISIBLE);
            binding.rvDoctorTriageList.setVisibility(View.GONE);
            binding.triageSkeletonInclude.skeletonTriageContainer.postDelayed(() -> {
                if (binding != null) {
                    binding.triageSkeletonInclude.skeletonTriageContainer.setVisibility(View.GONE);
                    binding.rvDoctorTriageList.setVisibility(View.VISIBLE);
                    applyFilterAndSearch();
                }
            }, 420L);
        }

        viewModel.getManagedPatients().observe(getViewLifecycleOwner(), patients -> {
            allPatients = patients == null ? new ArrayList<>() : patients;
            updateStats();
            applyFilterAndSearch();
        });

        viewModel.getAppointments().observe(getViewLifecycleOwner(), appts -> {
            if (binding != null && appts != null) {
                binding.tvStatVideoCalls.setText(String.valueOf(appts.size()));
            }
        });
    }

    private void updateStats() {
        if (binding == null) return;
        binding.tvStatTotalPatients.setText(String.valueOf(allPatients.size()));
        int redCount = 0;
        for (ManagedPatient p : allPatients) {
            if (p.getRiskLevel() == TriageRiskLevel.CRITICAL) {
                redCount++;
            }
        }
        binding.tvStatRedAlerts.setText(String.valueOf(redCount));
    }

    private void applyFilterAndSearch() {
        if (adapter == null) return;
        List<ManagedPatient> filtered = new ArrayList<>();
        for (ManagedPatient p : allPatients) {
            if (activeFilter != null && p.getRiskLevel() != activeFilter) {
                continue;
            }
            if (!searchQuery.isEmpty()) {
                boolean matches = p.getFullName().toLowerCase(Locale.US).contains(searchQuery)
                        || p.getPatientId().toLowerCase(Locale.US).contains(searchQuery)
                        || p.getPrimaryCondition().toLowerCase(Locale.US).contains(searchQuery);
                if (!matches) continue;
            }
            filtered.add(p);
        }
        adapter.submitList(filtered);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
