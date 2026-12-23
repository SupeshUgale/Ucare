package com.example.ucare.ui.auth;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.ucare.R;
import com.example.ucare.data.AuthRepository;
import com.example.ucare.data.remote.UcareAuthService;
import com.example.ucare.databinding.FragmentLoginBinding;
import com.example.ucare.domain.AuthValidator;
import com.example.ucare.model.AuthUser;
import com.example.ucare.model.UserRole;
import com.example.ucare.ui.anim.UcareMotion;

/**
 * Glassmorphic Login screen with Role Selector pills, inline email validation,
 * password visibility toggle, forgot password modal, shake errors, and morphing Sign-In button.
 */
public class LoginFragment extends Fragment {

    private FragmentLoginBinding binding;
    private UserRole selectedRole = UserRole.PATIENT;
    private boolean submitting = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentLoginBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        AuthUiAnimations.attachTactileScale(binding.btnSignInContainer);
        AuthUiAnimations.attachTactileScale(binding.tvDemoQuickFill);

        setupRoleSelector();
        setupInlineValidation();
        setupClicks();
    }

    private void setupRoleSelector() {
        updateDemoHintForRole(selectedRole);
        binding.toggleLoginRole.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (!isChecked) {
                return;
            }
            if (checkedId == R.id.btnRoleDoctor) {
                selectedRole = UserRole.DOCTOR;
            } else if (checkedId == R.id.btnRoleCaregiver) {
                selectedRole = UserRole.CAREGIVER;
            } else {
                selectedRole = UserRole.PATIENT;
            }
            binding.tvLoginError.setVisibility(View.GONE);
            updateDemoHintForRole(selectedRole);
        });
    }

    private void updateDemoHintForRole(UserRole role) {
        if (role == UserRole.DOCTOR) {
            binding.tvDemoQuickFill.setText("Demo Doctor: sarah.jenkins@ucare.health / Doctor2026 (Tap to fill)");
        } else if (role == UserRole.CAREGIVER) {
            binding.tvDemoQuickFill.setText("Demo Caregiver: maya@ucare.health / Care2026 (Tap to fill)");
        } else {
            binding.tvDemoQuickFill.setText("Demo Patient: arthur@ucare.health / Ucare2026 (Tap to fill)");
        }
    }

    private void setupInlineValidation() {
        binding.etLoginEmail.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                binding.tvLoginError.setVisibility(View.GONE);
                String text = s == null ? "" : s.toString().trim();
                if (!text.isEmpty() && !AuthValidator.isValidEmail(text)) {
                    binding.tilLoginEmail.setError("Enter a valid email (e.g. name@domain.com)");
                } else {
                    binding.tilLoginEmail.setError(null);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        binding.etLoginPassword.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                binding.tilLoginPassword.setError(null);
                binding.tvLoginError.setVisibility(View.GONE);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void setupClicks() {
        binding.tvDemoQuickFill.setOnClickListener(v -> {
            if (selectedRole == UserRole.DOCTOR) {
                binding.etLoginEmail.setText("sarah.jenkins@ucare.health");
                binding.etLoginPassword.setText("Doctor2026");
            } else if (selectedRole == UserRole.CAREGIVER) {
                binding.etLoginEmail.setText("maya@ucare.health");
                binding.etLoginPassword.setText("Care2026");
            } else {
                binding.etLoginEmail.setText("arthur@ucare.health");
                binding.etLoginPassword.setText("Ucare2026");
            }
        });

        binding.tvForgotPassword.setOnClickListener(v ->
                new ForgotPasswordDialogFragment().show(getParentFragmentManager(), "ucare_forgot_pw"));

        binding.tvGoToSignUp.setOnClickListener(v -> {
            if (getActivity() instanceof AuthActivity) {
                ((AuthActivity) getActivity()).showSignUp();
            }
        });

        binding.btnSignInContainer.setOnClickListener(v -> submitSignIn());
    }

    private void submitSignIn() {
        if (submitting) {
            return;
        }
        String email = binding.etLoginEmail.getText() != null ? binding.etLoginEmail.getText().toString().trim() : "";
        String password = binding.etLoginPassword.getText() != null ? binding.etLoginPassword.getText().toString() : "";

        if (!AuthValidator.isValidEmail(email)) {
            binding.tilLoginEmail.setError("Please enter a valid email address");
            AuthUiAnimations.shakeView(binding.tilLoginEmail);
            return;
        }
        if (password.isEmpty()) {
            binding.tilLoginPassword.setError("Please enter your password");
            AuthUiAnimations.shakeView(binding.tilLoginPassword);
            return;
        }

        setLoadingState(true);
        AuthRepository.getInstance(requireContext()).signIn(email, password, selectedRole,
                new UcareAuthService.AuthCallback() {
                    @Override
                    public void onSuccess(AuthUser user) {
                        if (!isAdded() || binding == null) {
                            return;
                        }
                        UcareMotion.morphContainerToSuccess(
                                binding.btnSignInContainer,
                                binding.tvSignInLabel,
                                binding.pbSignInLoading,
                                binding.ivSignInSuccessCheck,
                                () -> {
                                    if (isAdded()) {
                                        AuthNavigationHelper.routeToRoleDashboard(requireActivity(), user, true);
                                    }
                                }
                        );
                    }

                    @Override
                    public void onError(String message) {
                        if (!isAdded() || binding == null) {
                            return;
                        }
                        setLoadingState(false);
                        binding.tvLoginError.setText(message);
                        binding.tvLoginError.setVisibility(View.VISIBLE);
                        AuthUiAnimations.shakeView(binding.tilLoginEmail);
                        AuthUiAnimations.shakeView(binding.tilLoginPassword);
                        AuthUiAnimations.shakeView(binding.tvLoginError);
                    }
                });
    }

    private void setLoadingState(boolean loading) {
        submitting = loading;
        binding.btnSignInContainer.setEnabled(!loading);
        binding.tvSignInLabel.setVisibility(loading ? View.GONE : View.VISIBLE);
        binding.pbSignInLoading.setVisibility(loading ? View.VISIBLE : View.GONE);
        binding.ivSignInSuccessCheck.setVisibility(View.GONE);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
