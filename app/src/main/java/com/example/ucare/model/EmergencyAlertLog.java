package com.example.ucare.model;

/**
 * Audit record of an SOS emergency alert dispatched to 102, linked doctor, and caregiver.
 */
public class EmergencyAlertLog {

    private final long id;
    private final String patientId;
    private final String emergencyServiceNumber;
    private final String doctorRecipient;
    private final String caregiverRecipient;
    private final String patientStatusSummary;
    private final String timestampLabel;

    public EmergencyAlertLog(long id, String patientId, String emergencyServiceNumber,
                             String doctorRecipient, String caregiverRecipient,
                             String patientStatusSummary, String timestampLabel) {
        this.id = id;
        this.patientId = patientId;
        this.emergencyServiceNumber = emergencyServiceNumber;
        this.doctorRecipient = doctorRecipient;
        this.caregiverRecipient = caregiverRecipient;
        this.patientStatusSummary = patientStatusSummary;
        this.timestampLabel = timestampLabel;
    }

    public long getId() {
        return id;
    }

    public String getPatientId() {
        return patientId;
    }

    public String getEmergencyServiceNumber() {
        return emergencyServiceNumber;
    }

    public String getDoctorRecipient() {
        return doctorRecipient;
    }

    public String getCaregiverRecipient() {
        return caregiverRecipient;
    }

    public String getPatientStatusSummary() {
        return patientStatusSummary;
    }

    public String getTimestampLabel() {
        return timestampLabel;
    }
}
