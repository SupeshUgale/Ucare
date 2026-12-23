package com.example.ucare.model;

/**
 * Core patient identity, linked clinical contacts, anthropometric metrics, and emergency configuration.
 */
public class PatientProfile {

    private String fullName;
    private String patientId;
    private int age;
    private String bloodGroup;
    private String primaryCondition;
    private String doctorName;
    private String doctorSpecialty;
    private String doctorPhone;
    private String caregiverName;
    private String caregiverRelation;
    private String caregiverPhone;
    private String emergencyNumber;
    private double heightCm;
    private double weightKg;
    private double bmi;

    public PatientProfile(String fullName, String patientId, int age, String bloodGroup,
                          String primaryCondition, String doctorName, String doctorSpecialty,
                          String doctorPhone, String caregiverName, String caregiverRelation,
                          String caregiverPhone, String emergencyNumber) {
        this(fullName, patientId, age, bloodGroup, primaryCondition, doctorName, doctorSpecialty,
                doctorPhone, caregiverName, caregiverRelation, caregiverPhone, emergencyNumber,
                172.0, 73.0, 24.7);
    }

    public PatientProfile(String fullName, String patientId, int age, String bloodGroup,
                          String primaryCondition, String doctorName, String doctorSpecialty,
                          String doctorPhone, String caregiverName, String caregiverRelation,
                          String caregiverPhone, String emergencyNumber,
                          double heightCm, double weightKg, double bmi) {
        this.fullName = fullName;
        this.patientId = patientId;
        this.age = age;
        this.bloodGroup = bloodGroup;
        this.primaryCondition = primaryCondition;
        this.doctorName = doctorName;
        this.doctorSpecialty = doctorSpecialty;
        this.doctorPhone = doctorPhone;
        this.caregiverName = caregiverName;
        this.caregiverRelation = caregiverRelation;
        this.caregiverPhone = caregiverPhone;
        this.emergencyNumber = emergencyNumber;
        this.heightCm = heightCm;
        this.weightKg = weightKg;
        this.bmi = bmi;
    }

    public String getFirstName() {
        if (fullName == null || fullName.trim().isEmpty()) {
            return "Patient";
        }
        String[] parts = fullName.trim().split("\\s+");
        return parts[0];
    }

    public String getFullName() {
        return fullName;
    }

    public String getPatientId() {
        return patientId;
    }

    public int getAge() {
        return age;
    }

    public String getBloodGroup() {
        return bloodGroup;
    }

    public String getPrimaryCondition() {
        return primaryCondition;
    }

    public String getDoctorName() {
        return doctorName;
    }

    public String getDoctorSpecialty() {
        return doctorSpecialty;
    }

    public String getDoctorPhone() {
        return doctorPhone;
    }

    public String getCaregiverName() {
        return caregiverName;
    }

    public String getCaregiverRelation() {
        return caregiverRelation;
    }

    public String getCaregiverPhone() {
        return caregiverPhone;
    }

    public String getEmergencyNumber() {
        return emergencyNumber;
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
}
