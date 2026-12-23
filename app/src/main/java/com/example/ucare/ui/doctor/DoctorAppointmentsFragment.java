package com.example.ucare.ui.doctor;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ucare.R;
import com.example.ucare.databinding.FragmentDoctorAppointmentsBinding;
import com.example.ucare.databinding.ItemAppointmentSlotBinding;
import com.example.ucare.model.AppointmentSlot;
import com.example.ucare.model.ManagedPatient;
import com.example.ucare.model.TriageRiskLevel;
import com.example.ucare.ui.anim.UcareMotion;
import com.example.ucare.ui.dashboard.UcareViewModel;
import com.example.ucare.ui.video.VideoCallActivity;

import java.util.ArrayList;
import java.util.List;

/**
 * Doctor Video Appointments tab listing scheduled tele-consultation slots with one-tap WebRTC join.
 */
public class DoctorAppointmentsFragment extends Fragment {

    private FragmentDoctorAppointmentsBinding binding;
    private UcareViewModel viewModel;
    private AppointmentsAdapter adapter;
    private List<ManagedPatient> managedPatients = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentDoctorAppointmentsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(UcareViewModel.class);

        adapter = new AppointmentsAdapter(slot -> {
            ManagedPatient match = findPatient(slot.getPatientId());
            Intent intent = new Intent(requireContext(), VideoCallActivity.class);
            intent.putExtra(VideoCallActivity.EXTRA_REMOTE_DISPLAY_NAME, slot.getPatientName() + " (Patient)");
            intent.putExtra(VideoCallActivity.EXTRA_PATIENT_ID, slot.getPatientId());
            intent.putExtra(VideoCallActivity.EXTRA_PATIENT_NAME, slot.getPatientName());
            intent.putExtra(VideoCallActivity.EXTRA_CAREGIVER_JOINED, slot.isCaregiverJoined());
            if (match != null) {
                intent.putExtra(VideoCallActivity.EXTRA_ADHERENCE_PCT, match.getAdherencePercent());
                intent.putExtra(VideoCallActivity.EXTRA_MEDS_SUMMARY, match.getActiveMedSummary());
            }
            startActivity(intent);
        });
        binding.rvDoctorAppointments.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvDoctorAppointments.setAdapter(adapter);

        viewModel.getManagedPatients().observe(getViewLifecycleOwner(), list -> {
            if (list != null) managedPatients = list;
        });
        viewModel.getAppointments().observe(getViewLifecycleOwner(), adapter::submitList);
    }

    private ManagedPatient findPatient(String patientId) {
        for (ManagedPatient p : managedPatients) {
            if (p.getPatientId().equals(patientId)) {
                return p;
            }
        }
        return null;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private static class AppointmentsAdapter extends RecyclerView.Adapter<AppointmentsAdapter.VH> {
        interface Listener {
            void onJoin(AppointmentSlot slot);
        }

        private final List<AppointmentSlot> items = new ArrayList<>();
        private final Listener listener;

        AppointmentsAdapter(Listener listener) {
            this.listener = listener;
        }

        void submitList(List<AppointmentSlot> list) {
            items.clear();
            if (list != null) items.addAll(list);
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new VH(ItemAppointmentSlotBinding.inflate(
                    LayoutInflater.from(parent.getContext()), parent, false));
        }

        @Override
        public void onBindViewHolder(@NonNull VH holder, int position) {
            UcareMotion.animateCardEntrance(holder.itemView, position);
            AppointmentSlot slot = items.get(position);
            var ctx = holder.b.getRoot().getContext();

            holder.b.tvApptTime.setText(slot.getTimeSlot() + " • " + slot.getStatus());
            holder.b.tvApptPatientName.setText(slot.getPatientName() + " (" + slot.getPatientId() + ")");
            holder.b.tvApptReason.setText(slot.getReason());
            holder.b.tvApptCaregiverBadge.setVisibility(slot.isCaregiverJoined() ? View.VISIBLE : View.GONE);

            if (slot.getRiskLevel() == TriageRiskLevel.CRITICAL) {
                holder.b.tvApptTime.setTextColor(ContextCompat.getColor(ctx, R.color.ucare_danger_dark));
                holder.b.btnJoinVideoSlot.setText("Urgent Video Follow-Up");
            } else {
                holder.b.tvApptTime.setTextColor(ContextCompat.getColor(ctx, R.color.ucare_teal_dark));
                holder.b.btnJoinVideoSlot.setText("Join WebRTC Video Call");
            }

            UcareMotion.attachPressFeedback(holder.b.btnJoinVideoSlot);
            holder.b.btnJoinVideoSlot.setOnClickListener(v -> listener.onJoin(slot));
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        static class VH extends RecyclerView.ViewHolder {
            final ItemAppointmentSlotBinding b;

            VH(ItemAppointmentSlotBinding b) {
                super(b.getRoot());
                this.b = b;
            }
        }
    }
}
