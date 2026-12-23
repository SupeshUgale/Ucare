package com.example.ucare.model;

/**
 * Supported UCARE account roles determining post-authentication dashboard routing.
 */
public enum UserRole {
    PATIENT("Patient"),
    DOCTOR("Doctor"),
    CAREGIVER("Family Caregiver");

    private final String displayName;

    UserRole(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
