package com.example.ucare.model;

/**
 * Persisted blood pressure and blood glucose entry logged by the patient.
 */
public class VitalRecord {

    private long id;
    private int systolicBp;
    private int diastolicBp;
    private int bloodSugarMgDl;
    private String sugarContext; // Fasting, Post-Meal, Random
    private String recordedDateTime;
    private long timestampMillis;
    private String notes;

    public VitalRecord(long id, int systolicBp, int diastolicBp, int bloodSugarMgDl,
                       String sugarContext, String recordedDateTime, long timestampMillis, String notes) {
        this.id = id;
        this.systolicBp = systolicBp;
        this.diastolicBp = diastolicBp;
        this.bloodSugarMgDl = bloodSugarMgDl;
        this.sugarContext = sugarContext;
        this.recordedDateTime = recordedDateTime;
        this.timestampMillis = timestampMillis;
        this.notes = notes;
    }

    public long getId() {
        return id;
    }

    public int getSystolicBp() {
        return systolicBp;
    }

    public int getDiastolicBp() {
        return diastolicBp;
    }

    public int getBloodSugarMgDl() {
        return bloodSugarMgDl;
    }

    public String getSugarContext() {
        return sugarContext;
    }

    public String getRecordedDateTime() {
        return recordedDateTime;
    }

    public long getTimestampMillis() {
        return timestampMillis;
    }

    public String getNotes() {
        return notes;
    }

    public String getBpFormatted() {
        return systolicBp + "/" + diastolicBp + " mmHg";
    }

    public String getSugarFormatted() {
        return bloodSugarMgDl + " mg/dL (" + sugarContext + ")";
    }

    public boolean isElevated() {
        return systolicBp >= 140 || diastolicBp >= 90 || bloodSugarMgDl >= 180;
    }
}
