package com.example.ucare.ui.profile;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ucare.accessibility.AccessibilityUiHelper;
import com.example.ucare.databinding.ItemVitalRecordBinding;
import com.example.ucare.model.VitalRecord;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter rendering patient's saved BP & Blood Sugar records.
 */
public class VitalsAdapter extends RecyclerView.Adapter<VitalsAdapter.VitalViewHolder> {

    private final List<VitalRecord> items = new ArrayList<>();
    private boolean largeTextEnabled = false;

    public void submitList(List<VitalRecord> list) {
        items.clear();
        if (list != null) {
            items.addAll(list);
        }
        notifyDataSetChanged();
    }

    public void setLargeTextEnabled(boolean enabled) {
        this.largeTextEnabled = enabled;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VitalViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemVitalRecordBinding binding = ItemVitalRecordBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new VitalViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull VitalViewHolder holder, int position) {
        com.example.ucare.ui.anim.UcareMotion.animateCardEntrance(holder.itemView, position);
        holder.bind(items.get(position), largeTextEnabled);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VitalViewHolder extends RecyclerView.ViewHolder {
        private final ItemVitalRecordBinding b;

        VitalViewHolder(ItemVitalRecordBinding b) {
            super(b.getRoot());
            this.b = b;
        }

        void bind(VitalRecord vital, boolean largeTextEnabled) {
            b.vitalPulseDot.setVisibility(vital.isElevated() ? View.VISIBLE : View.GONE);
            b.vitalPulseDot.setCritical(vital.isElevated());
            b.tvVitalBp.setText("BP: " + vital.getBpFormatted());
            b.tvVitalSugar.setText(vital.getSugarFormatted());
            b.tvVitalDateTime.setText(vital.getRecordedDateTime());
            if (vital.getNotes() == null || vital.getNotes().trim().isEmpty()) {
                b.tvVitalNotes.setVisibility(View.GONE);
            } else {
                b.tvVitalNotes.setVisibility(View.VISIBLE);
                b.tvVitalNotes.setText("Note: " + vital.getNotes());
            }
            AccessibilityUiHelper.applyLargeText(b.getRoot(), largeTextEnabled);
        }
    }
}
