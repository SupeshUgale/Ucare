package com.example.ucare.model;

/**
 * Patient summary card and detail entity monitored in the Doctor Portal.
 */
public class ManagedPatient {

    private final String patientId;
    private final String fullName;
    private final int age;
    private final String gender;
    private final String bloodGroup;
    private final double bmi;
    private final String phone;
    private final String primaryCondition;
    private final int adherencePercent;
    private final int consecutiveMissedDays;
    private final boolean sosTriggered;
    private final String activeMedSummary;
    private final String latestVitalsSummary;
    private final String lastNudgedLabel;
    private final TriageRiskLevel riskLevel;

    public ManagedPatient(String patientId, String fullName, int age, String gender,
                          String bloodGroup, double bmi, String phone, String primaryCondition,
                          int adherencePercent, int consecutiveMissedDays, boolean sosTriggered,
                          String activeMedSummary, String latestVitalsSummary,
                          String lastNudgedLabel, TriageRiskLevel riskLevel) {
        this.patientId = patientId;
        this.fullName = fullName;
        this.age = age;
        this.gender = gender;
        this.bloodGroup = bloodGroup;
        this.bmi = bmi;
        this.phone = phone;
        this.primaryCondition = primaryCondition;
        this.adherencePercent = adherencePercent;
        this.consecutiveMissedDays = consecutiveMissedDays;
        this.sosTriggered = sosTriggered;
        this.activeMedSummary = activeMedSummary;
        this.latestVitalsSummary = latestVitalsSummary;
        this.lastNudgedLabel = lastNudgedLabel;
        this.riskLevel = riskLevel;
    }

    public String getPatientId() {
        return patientId;
    }

    public String getFullName() {
        return fullName;
    }

    public int getAge() {
        return age;
    }

    public String getGender() {
        return gender;
    }

    public String getBloodGroup() {
        return bloodGroup;
    }

    public double getBmi() {
        return bmi;
    }

    public String getPhone() {
        return phone;
    }

    public String getPrimaryCondition() {
        return primaryCondition;
    }

    public int getAdherencePercent() {
        return adherencePercent;
    }

    public int getConsecutiveMissedDays() {
        return consecutiveMissedDays;
    }

    public boolean isSosTriggered() {
        return sosTriggered;
    }

    public String getActiveMedSummary() {
        return activeMedSummary;
    }

    public String getLatestVitalsSummary() {
        return latestVitalsSummary;
    }

    public String getLastNudgedLabel() {
        return lastNudgedLabel;
    }

    public TriageRiskLevel getRiskLevel() {
        return riskLevel;
    }
}
