package com.example.ucare.ui.chat;

import android.content.Context;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ucare.R;
import com.example.ucare.accessibility.AccessibilityUiHelper;
import com.example.ucare.databinding.ItemChatMessageBinding;
import com.example.ucare.model.ChatMessage;

import java.util.ArrayList;
import java.util.List;

/**
 * RecyclerView adapter rendering patient vs AI/Doctor chat bubbles cleanly.
 */
public class ChatAdapter extends RecyclerView.Adapter<ChatAdapter.ChatViewHolder> {

    private final List<ChatMessage> items = new ArrayList<>();
    private boolean largeTextEnabled = false;

    public void submitList(List<ChatMessage> list) {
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
    public ChatViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemChatMessageBinding binding = ItemChatMessageBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ChatViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ChatViewHolder holder, int position) {
        holder.bind(items.get(position), largeTextEnabled);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ChatViewHolder extends RecyclerView.ViewHolder {
        private final ItemChatMessageBinding b;

        ChatViewHolder(ItemChatMessageBinding binding) {
            super(binding.getRoot());
            this.b = binding;
        }

        void bind(ChatMessage msg, boolean largeTextEnabled) {
            Context ctx = b.getRoot().getContext();
            boolean isPatient = msg.getSender() == ChatMessage.Sender.PATIENT;

            LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) b.cardChatBubble.getLayoutParams();
            params.gravity = isPatient ? Gravity.END : Gravity.START;
            b.cardChatBubble.setLayoutParams(params);

            b.tvChatSender.setText(msg.getSenderName() + " • " + msg.getTimeLabel());
            b.tvChatContent.setText(msg.getContent());

            if (isPatient) {
                b.cardChatBubble.setCardBackgroundColor(ContextCompat.getColor(ctx, R.color.ucare_blue_primary));
                b.tvChatSender.setTextColor(ContextCompat.getColor(ctx, R.color.ucare_blue_soft));
                b.tvChatContent.setTextColor(ContextCompat.getColor(ctx, R.color.white));
            } else {
                b.cardChatBubble.setCardBackgroundColor(ContextCompat.getColor(ctx, R.color.ucare_card_bg));
                b.tvChatSender.setTextColor(ContextCompat.getColor(ctx, R.color.ucare_teal_dark));
                b.tvChatContent.setTextColor(ContextCompat.getColor(ctx, R.color.ucare_text_primary));
            }

            AccessibilityUiHelper.applyLargeText(b.getRoot(), largeTextEnabled);
        }
    }
}
