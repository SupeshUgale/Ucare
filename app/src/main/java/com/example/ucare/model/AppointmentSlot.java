package com.example.ucare.model;

/**
 * Scheduled video consultation slot displayed on the Doctor Appointments tab.
 */
public class AppointmentSlot {

    private final long id;
    private final String patientId;
    private final String patientName;
    private final String timeSlot;
    private final String reason;
    private final String status;
    private final TriageRiskLevel riskLevel;
    private final boolean caregiverJoined;

    public AppointmentSlot(long id, String patientId, String patientName, String timeSlot,
                           String reason, String status, TriageRiskLevel riskLevel, boolean caregiverJoined) {
        this.id = id;
        this.patientId = patientId;
        this.patientName = patientName;
        this.timeSlot = timeSlot;
        this.reason = reason;
        this.status = status;
        this.riskLevel = riskLevel;
        this.caregiverJoined = caregiverJoined;
    }

    public long getId() {
        return id;
    }

    public String getPatientId() {
        return patientId;
    }

    public String getPatientName() {
        return patientName;
    }

    public String getTimeSlot() {
        return timeSlot;
    }

    public String getReason() {
        return reason;
    }

    public String getStatus() {
        return status;
    }

    public TriageRiskLevel getRiskLevel() {
        return riskLevel;
    }

    public boolean isCaregiverJoined() {
        return caregiverJoined;
    }
}
