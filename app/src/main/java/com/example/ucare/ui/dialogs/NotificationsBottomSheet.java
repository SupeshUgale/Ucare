package com.example.ucare.ui.dialogs;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ucare.R;
import com.example.ucare.accessibility.AccessibilityUiHelper;
import com.example.ucare.databinding.DialogNotificationsBinding;
import com.example.ucare.databinding.ItemNotificationBinding;
import com.example.ucare.model.NotificationItem;
import com.example.ucare.ui.dashboard.UcareViewModel;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import java.util.ArrayList;
import java.util.List;

/**
 * Notifications modal listing medication reminders, wellness streaks, doctor messages, and SOS dispatches.
 */
public class NotificationsBottomSheet extends BottomSheetDialogFragment {

    private DialogNotificationsBinding binding;
    private UcareViewModel viewModel;
    private NotificationListAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = DialogNotificationsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(UcareViewModel.class);

        adapter = new NotificationListAdapter();
        binding.rvNotifications.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvNotifications.setAdapter(adapter);

        binding.btnMarkAllRead.setOnClickListener(v -> viewModel.markAllNotificationsRead());

        viewModel.getNotifications().observe(getViewLifecycleOwner(), adapter::submitList);
        viewModel.getLargeTextEnabled().observe(getViewLifecycleOwner(), enabled -> {
            adapter.setLargeTextEnabled(Boolean.TRUE.equals(enabled));
            AccessibilityUiHelper.applyLargeText(binding.getRoot(), Boolean.TRUE.equals(enabled));
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private static class NotificationListAdapter extends RecyclerView.Adapter<NotificationListAdapter.VH> {
        private final List<NotificationItem> items = new ArrayList<>();
        private boolean largeTextEnabled = false;

        void submitList(List<NotificationItem> list) {
            items.clear();
            if (list != null) {
                items.addAll(list);
            }
            notifyDataSetChanged();
        }

        void setLargeTextEnabled(boolean enabled) {
            this.largeTextEnabled = enabled;
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            ItemNotificationBinding b = ItemNotificationBinding.inflate(
                    LayoutInflater.from(parent.getContext()), parent, false);
            return new VH(b);
        }

        @Override
        public void onBindViewHolder(@NonNull VH holder, int position) {
            NotificationItem item = items.get(position);
            holder.b.tvNotifTitle.setText(item.getTitle());
            holder.b.tvNotifMessage.setText(item.getMessage());
            holder.b.tvNotifTime.setText(item.getTimeLabel());

            int bgColor = item.getCategory() == NotificationItem.Category.SOS_ALERT
                    ? ContextCompat.getColor(holder.b.getRoot().getContext(), R.color.ucare_danger_soft)
                    : (item.isRead()
                    ? ContextCompat.getColor(holder.b.getRoot().getContext(), R.color.ucare_card_bg)
                    : ContextCompat.getColor(holder.b.getRoot().getContext(), R.color.ucare_blue_soft));
            holder.b.getRoot().setCardBackgroundColor(bgColor);
            AccessibilityUiHelper.applyLargeText(holder.b.getRoot(), largeTextEnabled);
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        static class VH extends RecyclerView.ViewHolder {
            final ItemNotificationBinding b;

            VH(ItemNotificationBinding b) {
                super(b.getRoot());
                this.b = b;
            }
        }
    }
}
