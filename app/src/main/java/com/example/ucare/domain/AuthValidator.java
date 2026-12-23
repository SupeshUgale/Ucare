package com.example.ucare.domain;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Pure Java authentication input validator, password strength evaluator, and BMI calculator.
 */
public final class AuthValidator {

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );

    private static final Pattern SIX_DIGIT_PATTERN = Pattern.compile("^\\d{6}$");

    public enum StrengthLevel {
        EMPTY("Enter at least 8 characters (letters + numbers)", 0),
        WEAK("Weak • Add letters & numbers (8+ chars)", 25),
        FAIR("Fair • Almost there, add uppercase or symbol", 55),
        GOOD("Good • Meets security policy", 80),
        STRONG("Strong • Great password!", 100);

        private final String label;
        private final int progress;

        StrengthLevel(String label, int progress) {
            this.label = label;
            this.progress = progress;
        }

        public String getLabel() {
            return label;
        }

        public int getProgress() {
            return progress;
        }
    }

    public static class PasswordStrengthResult {
        private final StrengthLevel level;
        private final boolean meetsPolicy;

        public PasswordStrengthResult(StrengthLevel level, boolean meetsPolicy) {
            this.level = level;
            this.meetsPolicy = meetsPolicy;
        }

        public StrengthLevel getLevel() {
            return level;
        }

        public boolean isMeetsPolicy() {
            return meetsPolicy;
        }
    }

    private AuthValidator() {
    }

    public static boolean isValidEmail(String email) {
        return email != null && EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    /**
     * Policy: minimum 8 characters containing at least one letter and one digit.
     */
    public static PasswordStrengthResult evaluatePasswordStrength(String password) {
        if (password == null || password.isEmpty()) {
            return new PasswordStrengthResult(StrengthLevel.EMPTY, false);
        }

        boolean hasLetter = false;
        boolean hasDigit = false;
        boolean hasUpper = false;
        boolean hasSymbol = false;

        for (int i = 0; i < password.length(); i++) {
            char c = password.charAt(i);
            if (Character.isLetter(c)) {
                hasLetter = true;
                if (Character.isUpperCase(c)) {
                    hasUpper = true;
                }
            } else if (Character.isDigit(c)) {
                hasDigit = true;
            } else {
                hasSymbol = true;
            }
        }

        boolean longEnough = password.length() >= 8;
        boolean meetsPolicy = longEnough && hasLetter && hasDigit;

        if (!meetsPolicy) {
            if (password.length() >= 6 && (hasLetter || hasDigit)) {
                return new PasswordStrengthResult(StrengthLevel.WEAK, false);
            }
            return new PasswordStrengthResult(StrengthLevel.WEAK, false);
        }

        int bonus = 0;
        if (password.length() >= 10) bonus++;
        if (hasUpper) bonus++;
        if (hasSymbol) bonus++;

        if (bonus >= 3) {
            return new PasswordStrengthResult(StrengthLevel.STRONG, true);
        } else if (bonus >= 1) {
            return new PasswordStrengthResult(StrengthLevel.GOOD, true);
        }
        return new PasswordStrengthResult(StrengthLevel.FAIR, true);
    }

    public static boolean isValidOptionalPairingCode(String code) {
        if (code == null || code.trim().isEmpty()) {
            return true;
        }
        return SIX_DIGIT_PATTERN.matcher(code.trim()).matches();
    }

    /**
     * Computes BMI from height in centimeters and weight in kilograms. Returns 0 if invalid/unset.
     */
    public static double calculateBmi(double heightCm, double weightKg) {
        if (heightCm <= 0 || weightKg <= 0) {
            return 0.0;
        }
        double heightMeters = heightCm / 100.0;
        double raw = weightKg / (heightMeters * heightMeters);
        return Math.round(raw * 10.0) / 10.0;
    }

    public static String classifyBmi(double bmi) {
        if (bmi <= 0) {
            return "Not set";
        }
        if (bmi < 18.5) {
            return "Underweight";
        }
        if (bmi < 25.0) {
            return "Normal";
        }
        if (bmi < 30.0) {
            return "Overweight";
        }
        return "Obese";
    }

    public static String formatBmiBadge(double bmi) {
        if (bmi <= 0) {
            return "BMI: --";
        }
        return String.format(Locale.US, "BMI: %.1f (%s)", bmi, classifyBmi(bmi));
    }
}
