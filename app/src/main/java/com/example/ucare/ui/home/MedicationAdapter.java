package com.example.ucare.ui.home;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ucare.R;
import com.example.ucare.accessibility.AccessibilityUiHelper;
import com.example.ucare.databinding.ItemMedicationCardBinding;
import com.example.ucare.model.Medication;
import com.example.ucare.ui.anim.UcareMotion;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Interactive medication cards with staggered entrance, calming green Taken progress wash,
 * morphing Mark Taken action, and pulsing sound-wave rings during TTS playback.
 */
public class MedicationAdapter extends RecyclerView.Adapter<MedicationAdapter.MedViewHolder> {

    public interface Listener {
        void onMarkTaken(Medication medication);

        void onMarkMissed(Medication medication);

        void onSpeakMedication(Medication medication);
    }

    private final List<Medication> items = new ArrayList<>();
    private final Map<Long, Medication.Status> previousStatuses = new HashMap<>();
    private final Listener listener;
    private boolean largeTextEnabled = false;
    private String activeSpeakingKey = null;
    private int lastAnimatedPos = -1;

    public MedicationAdapter(Listener listener) {
        this.listener = listener;
    }

    public void submitList(List<Medication> newItems) {
        items.clear();
        if (newItems != null) {
            items.addAll(newItems);
        }
        notifyDataSetChanged();
    }

    public void setLargeTextEnabled(boolean enabled) {
        if (this.largeTextEnabled != enabled) {
            this.largeTextEnabled = enabled;
            notifyDataSetChanged();
        }
    }

    public void setActiveSpeakingKey(String key) {
        if ((key == null && activeSpeakingKey == null)
                || (key != null && key.equals(activeSpeakingKey))) {
            return;
        }
        this.activeSpeakingKey = key;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public MedViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemMedicationCardBinding binding = ItemMedicationCardBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new MedViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull MedViewHolder holder, int position) {
        Medication med = items.get(position);
        Medication.Status prev = previousStatuses.get(med.getId());
        boolean justBecameTaken = prev != null && prev != Medication.Status.TAKEN
                && med.getStatus() == Medication.Status.TAKEN;
        previousStatuses.put(med.getId(), med.getStatus());

        if (position > lastAnimatedPos) {
            UcareMotion.animateCardEntrance(holder.itemView, position);
            lastAnimatedPos = position;
        }

        boolean isSpeaking = ("med_" + med.getId()).equals(activeSpeakingKey);
        holder.bind(med, justBecameTaken, isSpeaking, listener, largeTextEnabled);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class MedViewHolder extends RecyclerView.ViewHolder {
        private final ItemMedicationCardBinding b;

        MedViewHolder(ItemMedicationCardBinding binding) {
            super(binding.getRoot());
            this.b = binding;
            UcareMotion.attachPressFeedback(b.btnMarkTaken);
            UcareMotion.attachPressFeedback(b.btnMarkMissed);
            UcareMotion.attachPressFeedback(b.btnSpeakMedicine);
        }

        void bind(Medication med, boolean justBecameTaken, boolean isSpeaking,
                  Listener listener, boolean largeTextEnabled) {
            Context ctx = b.getRoot().getContext();
            b.tvMedName.setText(med.getName());
            b.tvMedDosage.setText(med.getDosage());
            b.tvMedTiming.setText(med.getTimingDisplay() + " • " + med.getInstruction());
            b.tvMedStatusBadge.setText(med.getStatus() == Medication.Status.TAKEN ? "✓ Taken" : med.getStatus().getLabel());

            b.speakerWavePulse.setSpeaking(isSpeaking);

            if (med.getStatus() == Medication.Status.TAKEN) {
                b.tvMedStatusBadge.setBackgroundResource(R.drawable.bg_pill_teal);
                b.tvMedStatusBadge.setBackgroundTintList(ColorStateList.valueOf(
                        ContextCompat.getColor(ctx, R.color.ucare_success_soft)));
                b.tvMedStatusBadge.setTextColor(ContextCompat.getColor(ctx, R.color.ucare_success));

                b.btnMarkTaken.setText("✓ Taken (Tap to Undo)");
                b.btnMarkTaken.setBackgroundTintList(ColorStateList.valueOf(
                        ContextCompat.getColor(ctx, R.color.ucare_success)));
                b.btnMarkMissed.setVisibility(View.GONE);

                if (justBecameTaken) {
                    UcareMotion.slideCardSuccessWash(b.viewTakenWash);
                    UcareMotion.popBadge(b.tvMedStatusBadge);
                } else {
                    b.viewTakenWash.setVisibility(View.VISIBLE);
                    b.viewTakenWash.setScaleX(1f);
                    b.viewTakenWash.setAlpha(0.14f);
                }
            } else if (med.getStatus() == Medication.Status.MISSED) {
                b.viewTakenWash.setVisibility(View.GONE);
                b.tvMedStatusBadge.setBackgroundResource(R.drawable.bg_pill_white);
                b.tvMedStatusBadge.setBackgroundTintList(ColorStateList.valueOf(
                        ContextCompat.getColor(ctx, R.color.ucare_danger_soft)));
                b.tvMedStatusBadge.setTextColor(ContextCompat.getColor(ctx, R.color.ucare_danger));

                b.btnMarkTaken.setText("Mark Taken");
                b.btnMarkTaken.setBackgroundTintList(ColorStateList.valueOf(
                        ContextCompat.getColor(ctx, R.color.ucare_blue_primary)));
                b.btnMarkMissed.setVisibility(View.GONE);
            } else {
                b.viewTakenWash.setVisibility(View.GONE);
                b.tvMedStatusBadge.setBackgroundResource(R.drawable.bg_pill_white);
                b.tvMedStatusBadge.setBackgroundTintList(ColorStateList.valueOf(
                        ContextCompat.getColor(ctx, R.color.ucare_warning_soft)));
                b.tvMedStatusBadge.setTextColor(ContextCompat.getColor(ctx, R.color.ucare_warning));

                b.btnMarkTaken.setText("Mark Taken");
                b.btnMarkTaken.setBackgroundTintList(ColorStateList.valueOf(
                        ContextCompat.getColor(ctx, R.color.ucare_blue_primary)));
                b.btnMarkMissed.setVisibility(View.VISIBLE);
            }

            b.btnMarkTaken.setOnClickListener(v -> {
                if (med.getStatus() != Medication.Status.TAKEN) {
                    UcareMotion.morphMaterialButtonSuccess(b.btnMarkTaken, "Saving...", "Taken",
                            () -> listener.onMarkTaken(med));
                } else {
                    listener.onMarkTaken(med);
                }
            });
            b.btnMarkMissed.setOnClickListener(v -> listener.onMarkMissed(med));
            b.btnSpeakMedicine.setOnClickListener(v -> listener.onSpeakMedication(med));

            AccessibilityUiHelper.applyLargeText(b.getRoot(), largeTextEnabled);
        }
    }
}
