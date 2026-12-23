package com.example.ucare.ui.doctor;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ucare.R;
import com.example.ucare.databinding.ItemDoctorTriagePatientBinding;
import com.example.ucare.model.ManagedPatient;
import com.example.ucare.model.TriageRiskLevel;
import com.example.ucare.ui.anim.UcareMotion;

import java.util.ArrayList;
import java.util.List;

/**
 * Auto-sorted color-coded Doctor Triage patient card adapter:
 * - Red (Critical): breathing pulse dot + SOS / Call quick action
 * - Yellow (Warning): Nudge action with morphing feedback
 * - Green (Normal): normal adherence status badge
 */
public class DoctorTriageAdapter extends RecyclerView.Adapter<DoctorTriageAdapter.TriageViewHolder> {

    public interface Listener {
        void onPatientClicked(ManagedPatient patient);

        void onSosOrCallClicked(ManagedPatient patient);

        void onNudgeClicked(ManagedPatient patient);
    }

    private final List<ManagedPatient> items = new ArrayList<>();
    private final Listener listener;
    private int lastAnimatedPos = -1;

    public DoctorTriageAdapter(Listener listener) {
        this.listener = listener;
    }

    public void submitList(List<ManagedPatient> list) {
        items.clear();
        if (list != null) {
            items.addAll(list);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public TriageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemDoctorTriagePatientBinding binding = ItemDoctorTriagePatientBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new TriageViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull TriageViewHolder holder, int position) {
        if (position > lastAnimatedPos) {
            UcareMotion.animateCardEntrance(holder.itemView, position);
            lastAnimatedPos = position;
        }
        holder.bind(items.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class TriageViewHolder extends RecyclerView.ViewHolder {
        private final ItemDoctorTriagePatientBinding b;

        TriageViewHolder(ItemDoctorTriagePatientBinding b) {
            super(b.getRoot());
            this.b = b;
            UcareMotion.attachPressFeedback(b.btnTriageAction);
        }

        void bind(ManagedPatient p, Listener listener) {
            Context ctx = b.getRoot().getContext();
            b.tvPatientAvatar.setText(initialsFor(p.getFullName()));
            b.tvTriagePatientName.setText(p.getFullName());
            b.tvTriagePatientMeta.setText(p.getPatientId() + " • " + p.getAge() + "y " + p.getGender()
                    + " • " + p.getPrimaryCondition());
            b.tvTriageVitalsAndMeds.setText(p.getLatestVitalsSummary());

            TriageRiskLevel risk = p.getRiskLevel();
            if (risk == TriageRiskLevel.CRITICAL) {
                b.patientCardPulseDot.setVisibility(View.VISIBLE);
                b.patientCardPulseDot.setCritical(true);
                b.tvTriageBadge.setText("Critical • " + p.getAdherencePercent() + "%");
                b.tvTriageBadge.setBackgroundTintList(ColorStateList.valueOf(
                        ContextCompat.getColor(ctx, R.color.ucare_danger_soft)));
                b.tvTriageBadge.setTextColor(ContextCompat.getColor(ctx, R.color.ucare_danger_dark));

                String reason = p.isSosTriggered() ? "SOS Triggered!"
                        : (p.getConsecutiveMissedDays() >= 2 ? p.getConsecutiveMissedDays() + " missed days"
                        : "Adherence < 50%");
                b.tvTriageRiskHint.setText(reason + " • Immediate action");
                b.tvTriageRiskHint.setTextColor(ContextCompat.getColor(ctx, R.color.ucare_danger_dark));

                b.btnTriageAction.setVisibility(View.VISIBLE);
                b.btnTriageAction.setText("SOS / Call");
                b.btnTriageAction.setBackgroundTintList(ColorStateList.valueOf(
                        ContextCompat.getColor(ctx, R.color.ucare_danger)));
                b.btnTriageAction.setOnClickListener(v -> listener.onSosOrCallClicked(p));
            } else if (risk == TriageRiskLevel.WARNING) {
                b.patientCardPulseDot.setVisibility(View.GONE);
                b.tvTriageBadge.setText("Warning • " + p.getAdherencePercent() + "%");
                b.tvTriageBadge.setBackgroundTintList(ColorStateList.valueOf(
                        ContextCompat.getColor(ctx, R.color.ucare_warning_soft)));
                b.tvTriageBadge.setTextColor(ContextCompat.getColor(ctx, R.color.ucare_gold_badge));

                String nudgeNote = (p.getLastNudgedLabel() != null && !p.getLastNudgedLabel().isEmpty())
                        ? p.getLastNudgedLabel() : "Missed 1–2 doses • Send reminder";
                b.tvTriageRiskHint.setText(nudgeNote);
                b.tvTriageRiskHint.setTextColor(ContextCompat.getColor(ctx, R.color.ucare_gold_badge));

                b.btnTriageAction.setVisibility(View.VISIBLE);
                b.btnTriageAction.setText("Nudge");
                b.btnTriageAction.setBackgroundTintList(ColorStateList.valueOf(
                        ContextCompat.getColor(ctx, R.color.ucare_warning)));
                b.btnTriageAction.setOnClickListener(v ->
                        UcareMotion.morphMaterialButtonSuccess(b.btnTriageAction, "Sending...", "Nudged",
                                () -> listener.onNudgeClicked(p)));
            } else {
                b.patientCardPulseDot.setVisibility(View.GONE);
                b.tvTriageBadge.setText("Normal • " + p.getAdherencePercent() + "%");
                b.tvTriageBadge.setBackgroundTintList(ColorStateList.valueOf(
                        ContextCompat.getColor(ctx, R.color.ucare_success_soft)));
                b.tvTriageBadge.setTextColor(ContextCompat.getColor(ctx, R.color.ucare_success));

                b.tvTriageRiskHint.setText("Adherence ≥ 80% • On track");
                b.tvTriageRiskHint.setTextColor(ContextCompat.getColor(ctx, R.color.ucare_teal_dark));

                b.btnTriageAction.setVisibility(View.VISIBLE);
                b.btnTriageAction.setText("View");
                b.btnTriageAction.setBackgroundTintList(ColorStateList.valueOf(
                        ContextCompat.getColor(ctx, R.color.ucare_teal_primary)));
                b.btnTriageAction.setOnClickListener(v -> listener.onPatientClicked(p));
            }

            b.getRoot().setOnClickListener(v -> listener.onPatientClicked(p));
        }

        private static String initialsFor(String fullName) {
            if (fullName == null || fullName.trim().isEmpty()) return "PT";
            String[] parts = fullName.trim().split("\\s+");
            if (parts.length == 1) return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase();
            return ("" + parts[0].charAt(0) + parts[parts.length - 1].charAt(0)).toUpperCase();
        }
    }
}
