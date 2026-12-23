package com.example.ucare.ui.auth;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.DialogFragment;

import com.example.ucare.R;
import com.example.ucare.data.AuthRepository;
import com.example.ucare.databinding.DialogForgotPasswordBinding;
import com.example.ucare.domain.AuthValidator;

/**
 * Password-reset modal triggered from "Forgot Password?" on the Login Page.
 */
public class ForgotPasswordDialogFragment extends DialogFragment {

    private DialogForgotPasswordBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = DialogForgotPasswordBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onStart() {
        super.onStart();
        if (getDialog() != null && getDialog().getWindow() != null) {
            getDialog().getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (!com.example.ucare.ui.anim.UcareMotion.isReducedMotion(requireContext())) {
                getDialog().getWindow().setWindowAnimations(R.style.UcareModalAnimation);
            }
        }
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding.btnResetCancel.setOnClickListener(v -> dismiss());
        binding.btnSendResetLink.setOnClickListener(v -> {
            String email = binding.etResetEmail.getText() != null ? binding.etResetEmail.getText().toString().trim() : "";
            if (!AuthValidator.isValidEmail(email)) {
                binding.tilResetEmail.setError("Please enter a valid email");
                AuthUiAnimations.shakeView(binding.tilResetEmail);
                return;
            }
            binding.tilResetEmail.setError(null);
            binding.btnSendResetLink.setEnabled(false);
            binding.btnSendResetLink.setText("Sending...");

            AuthRepository.getInstance(requireContext()).sendPasswordReset(email, (success, message) -> {
                if (!isAdded() || binding == null) {
                    return;
                }
                binding.btnSendResetLink.setEnabled(true);
                binding.btnSendResetLink.setText("Send Link");
                binding.tvResetStatus.setVisibility(View.VISIBLE);
                binding.tvResetStatus.setText(message);
                binding.tvResetStatus.setTextColor(ContextCompat.getColor(
                        requireContext(), success ? R.color.ucare_success : R.color.ucare_danger_dark));
                if (!success) {
                    AuthUiAnimations.shakeView(binding.tilResetEmail);
                }
            });
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
