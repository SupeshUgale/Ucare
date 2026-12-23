package com.example.ucare.model;

/**
 * Authenticated UCARE user record persisted across app launches via session token storage.
 */
public class AuthUser {

    private final String uid;
    private final String fullName;
    private final String email;
    private final String passwordHash;
    private final UserRole role;
    private final int age;
    private final double heightCm;
    private final double weightKg;
    private final double bmi;
    private final String pairingCode;
    private final String sessionToken;

    public AuthUser(String uid, String fullName, String email, String passwordHash,
                    UserRole role, int age, double heightCm, double weightKg,
                    double bmi, String pairingCode, String sessionToken) {
        this.uid = uid;
        this.fullName = fullName;
        this.email = email;
        this.passwordHash = passwordHash;
        this.role = role;
        this.age = age;
        this.heightCm = heightCm;
        this.weightKg = weightKg;
        this.bmi = bmi;
        this.pairingCode = pairingCode;
        this.sessionToken = sessionToken;
    }

    public String getUid() {
        return uid;
    }

    public String getFullName() {
        return fullName;
    }

    public String getFirstName() {
        if (fullName == null || fullName.trim().isEmpty()) {
            return "User";
        }
        return fullName.trim().split("\\s+")[0];
    }

    public String getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public UserRole getRole() {
        return role;
    }

    public int getAge() {
        return age;
    }

    public double getHeightCm() {
        return heightCm;
    }

    public double getWeightKg() {
        return weightKg;
    }

    public double getBmi() {
        return bmi;
    }

    public String getPairingCode() {
        return pairingCode;
    }

    public String getSessionToken() {
        return sessionToken;
    }
}
