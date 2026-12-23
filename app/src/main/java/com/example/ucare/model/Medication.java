package com.example.ucare.model;

/**
 * Scheduled medication entry for a patient's daily routine.
 */
public class Medication {

    public enum Status {
        PENDING("Pending"),
        TAKEN("Taken"),
        MISSED("Missed");

        private final String label;

        Status(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }
    }

    private long id;
    private String name;
    private String dosage;
    private String timingDisplay;
    private String instruction;
    private int sortOrder;
    private Status status;
    private long updatedAtMillis;

    public Medication(long id, String name, String dosage, String timingDisplay,
                      String instruction, int sortOrder, Status status, long updatedAtMillis) {
        this.id = id;
        this.name = name;
        this.dosage = dosage;
        this.timingDisplay = timingDisplay;
        this.instruction = instruction;
        this.sortOrder = sortOrder;
        this.status = status;
        this.updatedAtMillis = updatedAtMillis;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public String getDosage() {
        return dosage;
    }

    public String getTimingDisplay() {
        return timingDisplay;
    }

    public String getInstruction() {
        return instruction;
    }

    public int getSortOrder() {
        return sortOrder;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public long getUpdatedAtMillis() {
        return updatedAtMillis;
    }

    public void setUpdatedAtMillis(long updatedAtMillis) {
        this.updatedAtMillis = updatedAtMillis;
    }

    /**
     * Builds an elderly-friendly spoken summary for Android Text-To-Speech.
     */
    public String toSpokenInstruction() {
        return name + ", " + dosage + ". Scheduled for " + timingDisplay
                + ", " + instruction + ". Current status is " + status.getLabel() + ".";
    }
}
