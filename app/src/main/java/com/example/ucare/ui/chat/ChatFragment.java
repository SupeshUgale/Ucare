package com.example.ucare.ui.chat;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.ucare.R;
import com.example.ucare.accessibility.AccessibilityUiHelper;
import com.example.ucare.databinding.FragmentChatBinding;
import com.example.ucare.model.ChatMessage;
import com.example.ucare.ui.dashboard.UcareHostActions;
import com.example.ucare.ui.dashboard.UcareViewModel;

import java.util.List;

/**
 * Care Chat screen offering both AI Health Assistant and Linked Doctor messaging + quick Video Call.
 */
public class ChatFragment extends Fragment {

    private FragmentChatBinding binding;
    private UcareViewModel viewModel;
    private UcareHostActions hostActions;
    private ChatAdapter adapter;
    private ChatMessage.Channel activeChannel = ChatMessage.Channel.AI_ASSISTANT;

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
        binding = FragmentChatBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(UcareViewModel.class);

        adapter = new ChatAdapter();
        LinearLayoutManager lm = new LinearLayoutManager(requireContext());
        lm.setStackFromEnd(true);
        binding.rvChatMessages.setLayoutManager(lm);
        binding.rvChatMessages.setAdapter(adapter);

        binding.toggleChatChannel.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (!isChecked) {
                return;
            }
            activeChannel = (checkedId == R.id.btnTabDoctorChat)
                    ? ChatMessage.Channel.DOCTOR
                    : ChatMessage.Channel.AI_ASSISTANT;
            binding.cardDoctorVideoBanner.setVisibility(
                    activeChannel == ChatMessage.Channel.DOCTOR ? View.VISIBLE : View.GONE);
            renderCurrentChannel();
        });

        binding.btnChatStartVideoCall.setOnClickListener(v -> {
            if (hostActions != null) {
                hostActions.openVideoConsultation();
            }
        });

        binding.btnSendMessage.setOnClickListener(v -> {
            String text = binding.etChatInput.getText() != null ? binding.etChatInput.getText().toString().trim() : "";
            if (!text.isEmpty()) {
                viewModel.sendPatientMessage(activeChannel, text);
                binding.etChatInput.setText("");
            }
        });

        binding.chipPromptScore.setOnClickListener(v ->
                viewModel.sendPatientMessage(activeChannel, "What's my wellness score and Virtual Tree stage?"));
        binding.chipPromptMeds.setOnClickListener(v ->
                viewModel.sendPatientMessage(activeChannel, "Check my medicines for today"));
        binding.chipPromptVitals.setOnClickListener(v ->
                viewModel.sendPatientMessage(activeChannel, "Check my latest BP and blood sugar"));

        viewModel.getAiMessages().observe(getViewLifecycleOwner(), list -> {
            if (activeChannel == ChatMessage.Channel.AI_ASSISTANT) {
                submitAndScroll(list);
            }
        });
        viewModel.getDoctorMessages().observe(getViewLifecycleOwner(), list -> {
            if (activeChannel == ChatMessage.Channel.DOCTOR) {
                submitAndScroll(list);
            }
        });
        viewModel.getLargeTextEnabled().observe(getViewLifecycleOwner(), enabled -> {
            boolean isLarge = Boolean.TRUE.equals(enabled);
            adapter.setLargeTextEnabled(isLarge);
            AccessibilityUiHelper.applyLargeText(binding.getRoot(), isLarge);
        });
    }

    private void renderCurrentChannel() {
        List<ChatMessage> list = activeChannel == ChatMessage.Channel.AI_ASSISTANT
                ? viewModel.getAiMessages().getValue()
                : viewModel.getDoctorMessages().getValue();
        submitAndScroll(list);
    }

    private void submitAndScroll(List<ChatMessage> list) {
        adapter.submitList(list);
        if (list != null && !list.isEmpty()) {
            binding.rvChatMessages.scrollToPosition(list.size() - 1);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
