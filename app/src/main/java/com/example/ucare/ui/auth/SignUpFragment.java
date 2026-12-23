package com.example.ucare.ui.auth;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.example.ucare.R;
import com.example.ucare.data.AuthRepository;
import com.example.ucare.data.remote.UcareAuthService;
import com.example.ucare.databinding.FragmentSignUpBinding;
import com.example.ucare.domain.AuthValidator;
import com.example.ucare.model.AuthUser;
import com.example.ucare.model.UserRole;

/**
 * Glassmorphic Registration screen with staggered field entrance animation,
 * live password strength bar, role-specific optional health/pairing fields,
 * and animated success checkmark before navigating to the Role Dashboard.
 */
public class SignUpFragment extends Fragment {

    private FragmentSignUpBinding binding;
    private UserRole selectedRole = UserRole.PATIENT;
    private boolean submitting = false;
    private final Handler handler = new Handler(Looper.getMainLooper());

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentSignUpBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        AuthUiAnimations.attachTactileScale(binding.btnCreateAccountContainer);

        // Staggered entrance animation for form fields
        AuthUiAnimations.runStaggeredEntrance(
                binding.tvSignUpTitle,
                binding.tvSignUpSubtitle,
                binding.tilSignUpName,
                binding.tilSignUpEmail,
                binding.tilSignUpPassword,
                binding.layoutPasswordStrength,
                binding.tilSignUpConfirmPassword,
                binding.layoutRoleGroup,
                binding.layoutPatientOptionalFields,
                binding.btnCreateAccountContainer
        );

        setupRoleToggle();
        setupRealTimeValidation();
        setupBmiPreviewWatcher();
        setupClicks();
    }

    private void setupRoleToggle() {
        binding.toggleSignUpRole.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (!isChecked) {
                return;
            }
            if (checkedId == R.id.btnSignUpDoctor) {
                selectedRole = UserRole.DOCTOR;
                binding.layoutPatientOptionalFields.setVisibility(View.GONE);
                binding.tilPairingCode.setVisibility(View.GONE);
            } else if (checkedId == R.id.btnSignUpCaregiver) {
                selectedRole = UserRole.CAREGIVER;
                binding.layoutPatientOptionalFields.setVisibility(View.GONE);
                binding.tilPairingCode.setVisibility(View.VISIBLE);
                AuthUiAnimations.runStaggeredEntrance(binding.tilPairingCode);
            } else {
                selectedRole = UserRole.PATIENT;
                binding.tilPairingCode.setVisibility(View.GONE);
                binding.layoutPatientOptionalFields.setVisibility(View.VISIBLE);
                AuthUiAnimations.runStaggeredEntrance(binding.layoutPatientOptionalFields);
            }
        });
    }

    private void setupRealTimeValidation() {
        binding.etSignUpName.addTextChangedListener(simpleClearWatcher(() -> binding.tilSignUpName.setError(null)));

        binding.etSignUpEmail.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                binding.tvSignUpError.setVisibility(View.GONE);
                String text = s == null ? "" : s.toString().trim();
                if (!text.isEmpty() && !AuthValidator.isValidEmail(text)) {
                    binding.tilSignUpEmail.setError("Invalid email format");
                } else {
                    binding.tilSignUpEmail.setError(null);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        binding.etSignUpPassword.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                binding.tilSignUpPassword.setError(null);
                binding.tvSignUpError.setVisibility(View.GONE);
                String pw = s == null ? "" : s.toString();
                updatePasswordStrengthUi(pw);
                checkConfirmMatch();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        binding.etSignUpConfirmPassword.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                checkConfirmMatch();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void updatePasswordStrengthUi(String password) {
        AuthValidator.PasswordStrengthResult result = AuthValidator.evaluatePasswordStrength(password);
        AuthValidator.StrengthLevel level = result.getLevel();
        binding.pbPasswordStrength.setProgress(level.getProgress());
        binding.tvPasswordStrengthLabel.setText(level.getLabel());

        int colorRes;
        switch (level) {
            case WEAK:
                colorRes = R.color.ucare_danger;
                break;
            case FAIR:
                colorRes = R.color.ucare_warning;
                break;
            case GOOD:
                colorRes = R.color.ucare_teal_primary;
                break;
            case STRONG:
                colorRes = R.color.ucare_success;
                break;
            default:
                colorRes = R.color.ucare_text_muted;
                break;
        }
        int color = ContextCompat.getColor(requireContext(), colorRes);
        binding.pbPasswordStrength.setProgressTintList(ColorStateList.valueOf(color));
        binding.tvPasswordStrengthLabel.setTextColor(color);
    }

    private void checkConfirmMatch() {
        String pw = binding.etSignUpPassword.getText() != null ? binding.etSignUpPassword.getText().toString() : "";
        String confirm = binding.etSignUpConfirmPassword.getText() != null ? binding.etSignUpConfirmPassword.getText().toString() : "";
        if (!confirm.isEmpty() && !confirm.equals(pw)) {
            binding.tilSignUpConfirmPassword.setError("Passwords do not match");
        } else {
            binding.tilSignUpConfirmPassword.setError(null);
        }
    }

    private void setupBmiPreviewWatcher() {
        TextWatcher bmiWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                double h = parseDoubleSafe(binding.etSignUpHeight.getText());
                double w = parseDoubleSafe(binding.etSignUpWeight.getText());
                double bmi = AuthValidator.calculateBmi(h, w);
                binding.tvLiveBmiPreview.setText(AuthValidator.formatBmiBadge(bmi));
            }

            @Override
            public void afterTextChanged(Editable s) {}
        };
        binding.etSignUpHeight.addTextChangedListener(bmiWatcher);
        binding.etSignUpWeight.addTextChangedListener(bmiWatcher);
    }

    private void setupClicks() {
        binding.tvGoToLogin.setOnClickListener(v -> {
            if (getActivity() instanceof AuthActivity) {
                ((AuthActivity) getActivity()).showLogin();
            }
        });

        binding.btnCreateAccountContainer.setOnClickListener(v -> submitRegistration());
    }

    private void submitRegistration() {
        if (submitting) {
            return;
        }
        String fullName = binding.etSignUpName.getText() != null ? binding.etSignUpName.getText().toString().trim() : "";
        String email = binding.etSignUpEmail.getText() != null ? binding.etSignUpEmail.getText().toString().trim() : "";
        String password = binding.etSignUpPassword.getText() != null ? binding.etSignUpPassword.getText().toString() : "";
        String confirm = binding.etSignUpConfirmPassword.getText() != null ? binding.etSignUpConfirmPassword.getText().toString() : "";

        if (fullName.length() < 2) {
            binding.tilSignUpName.setError("Please enter your full name");
            AuthUiAnimations.shakeView(binding.tilSignUpName);
            return;
        }
        if (!AuthValidator.isValidEmail(email)) {
            binding.tilSignUpEmail.setError("Enter a valid email address");
            AuthUiAnimations.shakeView(binding.tilSignUpEmail);
            return;
        }
        AuthValidator.PasswordStrengthResult strength = AuthValidator.evaluatePasswordStrength(password);
        if (!strength.isMeetsPolicy()) {
            binding.tilSignUpPassword.setError("Use 8+ characters with both letters and numbers");
            AuthUiAnimations.shakeView(binding.tilSignUpPassword);
            return;
        }
        if (!password.equals(confirm)) {
            binding.tilSignUpConfirmPassword.setError("Passwords must match");
            AuthUiAnimations.shakeView(binding.tilSignUpConfirmPassword);
            return;
        }

        int age = 0;
        double heightCm = 0;
        double weightKg = 0;
        String pairingCode = "";

        if (selectedRole == UserRole.PATIENT) {
            age = (int) parseDoubleSafe(binding.etSignUpAge.getText());
            heightCm = parseDoubleSafe(binding.etSignUpHeight.getText());
            weightKg = parseDoubleSafe(binding.etSignUpWeight.getText());
        } else if (selectedRole == UserRole.CAREGIVER) {
            pairingCode = binding.etPairingCode.getText() != null ? binding.etPairingCode.getText().toString().trim() : "";
            if (!AuthValidator.isValidOptionalPairingCode(pairingCode)) {
                binding.tilPairingCode.setError("Pairing code must be 6 digits");
                AuthUiAnimations.shakeView(binding.tilPairingCode);
                return;
            }
        }

        setLoadingState(true);
        AuthRepository.getInstance(requireContext()).signUp(
                fullName, email, password, selectedRole,
                age, heightCm, weightKg, pairingCode,
                new UcareAuthService.AuthCallback() {
                    @Override
                    public void onSuccess(AuthUser user) {
                        if (!isAdded() || binding == null) {
                            return;
                        }
                        showSuccessCheckAndNavigate(user);
                    }

                    @Override
                    public void onError(String message) {
                        if (!isAdded() || binding == null) {
                            return;
                        }
                        setLoadingState(false);
                        binding.tvSignUpError.setText(message);
                        binding.tvSignUpError.setVisibility(View.VISIBLE);
                        AuthUiAnimations.shakeView(binding.tilSignUpEmail);
                        AuthUiAnimations.shakeView(binding.tvSignUpError);
                    }
                }
        );
    }

    private void setLoadingState(boolean loading) {
        submitting = loading;
        binding.btnCreateAccountContainer.setEnabled(!loading);
        binding.tvCreateAccountLabel.setVisibility(loading ? View.GONE : View.VISIBLE);
        binding.pbSignUpLoading.setVisibility(loading ? View.VISIBLE : View.GONE);
        binding.ivSignUpSuccessCheck.setVisibility(View.GONE);
    }

    private void showSuccessCheckAndNavigate(AuthUser user) {
        com.example.ucare.ui.anim.UcareMotion.morphContainerToSuccess(
                binding.btnCreateAccountContainer,
                binding.tvCreateAccountLabel,
                binding.pbSignUpLoading,
                binding.ivSignUpSuccessCheck,
                () -> {
                    if (isAdded()) {
                        AuthNavigationHelper.routeToRoleDashboard(requireActivity(), user, true);
                    }
                }
        );
    }

    private static double parseDoubleSafe(@Nullable Editable editable) {
        if (editable == null) {
            return 0;
        }
        String str = editable.toString().trim();
        if (str.isEmpty()) {
            return 0;
        }
        try {
            return Double.parseDouble(str);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private static TextWatcher simpleClearWatcher(Runnable action) {
        return new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                action.run();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        };
    }

    @Override
    public void onDestroyView() {
        handler.removeCallbacksAndMessages(null);
        super.onDestroyView();
        binding = null;
    }
}
