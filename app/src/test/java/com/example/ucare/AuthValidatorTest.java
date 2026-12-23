package com.example.ucare;

import com.example.ucare.domain.AuthValidator;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for Email/Password validation, Password Strength Bar evaluation,
 * optional 6-digit pairing code checks, and BMI pre-calculation.
 */
public class AuthValidatorTest {

    @Test
    public void emailValidation_acceptsValidAndRejectsInvalid() {
        assertTrue(AuthValidator.isValidEmail("arthur.vance@ucare.health"));
        assertTrue(AuthValidator.isValidEmail("user+1@gmail.com"));
        assertFalse(AuthValidator.isValidEmail(""));
        assertFalse(AuthValidator.isValidEmail("invalid-email"));
        assertFalse(AuthValidator.isValidEmail("missing@domain"));
    }

    @Test
    public void passwordStrength_enforcesEightCharsLettersAndNumbers() {
        assertFalse(AuthValidator.evaluatePasswordStrength("").isMeetsPolicy());
        assertFalse(AuthValidator.evaluatePasswordStrength("abc123").isMeetsPolicy());
        assertFalse(AuthValidator.evaluatePasswordStrength("onlyletters").isMeetsPolicy());
        assertFalse(AuthValidator.evaluatePasswordStrength("12345678").isMeetsPolicy());

        AuthValidator.PasswordStrengthResult fair = AuthValidator.evaluatePasswordStrength("ucare123");
        assertTrue(fair.isMeetsPolicy());
        assertEquals(AuthValidator.StrengthLevel.FAIR, fair.getLevel());

        AuthValidator.PasswordStrengthResult good = AuthValidator.evaluatePasswordStrength("Ucare2026");
        assertTrue(good.isMeetsPolicy());
        assertEquals(AuthValidator.StrengthLevel.GOOD, good.getLevel());

        AuthValidator.PasswordStrengthResult strong = AuthValidator.evaluatePasswordStrength("Ucare@2026!");
        assertTrue(strong.isMeetsPolicy());
        assertEquals(AuthValidator.StrengthLevel.STRONG, strong.getLevel());
    }

    @Test
    public void pairingCodeAndBmi_calculateAccurately() {
        assertTrue(AuthValidator.isValidOptionalPairingCode(""));
        assertTrue(AuthValidator.isValidOptionalPairingCode("482910"));
        assertFalse(AuthValidator.isValidOptionalPairingCode("12345"));
        assertFalse(AuthValidator.isValidOptionalPairingCode("abc123"));

        double bmi = AuthValidator.calculateBmi(172.0, 73.0);
        assertEquals(24.7, bmi, 0.05);
        assertEquals("Normal", AuthValidator.classifyBmi(bmi));
        assertEquals("BMI: 24.7 (Normal)", AuthValidator.formatBmiBadge(bmi));
        assertEquals(0.0, AuthValidator.calculateBmi(0, 70), 0.0);
    }
}
