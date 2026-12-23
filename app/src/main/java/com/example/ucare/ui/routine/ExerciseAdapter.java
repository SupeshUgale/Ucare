package com.example.ucare.ui.routine;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ucare.R;
import com.example.ucare.accessibility.AccessibilityUiHelper;
import com.example.ucare.databinding.ItemExerciseCardBinding;
import com.example.ucare.model.ExerciseTask;
import com.example.ucare.ui.anim.UcareMotion;

import java.util.ArrayList;
import java.util.List;

/**
 * Interactive adapter for daily physical exercise tasks with staggered entrance and tactile feedback.
 */
public class ExerciseAdapter extends RecyclerView.Adapter<ExerciseAdapter.ExerciseViewHolder> {

    public interface Listener {
        void onToggleDone(ExerciseTask task);
    }

    private final List<ExerciseTask> items = new ArrayList<>();
    private final Listener listener;
    private boolean largeTextEnabled = false;
    private int lastAnimatedPos = -1;

    public ExerciseAdapter(Listener listener) {
        this.listener = listener;
    }

    public void submitList(List<ExerciseTask> newItems) {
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

    @NonNull
    @Override
    public ExerciseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemExerciseCardBinding binding = ItemExerciseCardBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ExerciseViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ExerciseViewHolder holder, int position) {
        if (position > lastAnimatedPos) {
            UcareMotion.animateCardEntrance(holder.itemView, position);
            lastAnimatedPos = position;
        }
        holder.bind(items.get(position), listener, largeTextEnabled);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ExerciseViewHolder extends RecyclerView.ViewHolder {
        private final ItemExerciseCardBinding b;

        ExerciseViewHolder(ItemExerciseCardBinding binding) {
            super(binding.getRoot());
            this.b = binding;
            UcareMotion.attachPressFeedback(b.btnExerciseDone);
        }

        void bind(ExerciseTask task, Listener listener, boolean largeTextEnabled) {
            Context ctx = b.getRoot().getContext();
            b.tvExerciseTitle.setText(task.getTitle());
            b.tvExerciseMeta.setText(task.getDurationMinutes() + " mins • " + task.getSubtitle());

            if (task.isCompleted()) {
                b.btnExerciseDone.setText("✓ Done");
                b.btnExerciseDone.setBackgroundTintList(ColorStateList.valueOf(
                        ContextCompat.getColor(ctx, R.color.ucare_success)));
            } else {
                b.btnExerciseDone.setText("Mark Done");
                b.btnExerciseDone.setBackgroundTintList(ColorStateList.valueOf(
                        ContextCompat.getColor(ctx, R.color.ucare_teal_primary)));
            }

            b.btnExerciseDone.setOnClickListener(v -> {
                if (!task.isCompleted()) {
                    UcareMotion.morphMaterialButtonSuccess(b.btnExerciseDone, "Saving...", "Done",
                            () -> listener.onToggleDone(task));
                } else {
                    listener.onToggleDone(task);
                }
            });
            AccessibilityUiHelper.applyLargeText(b.getRoot(), largeTextEnabled);
        }
    }
}
