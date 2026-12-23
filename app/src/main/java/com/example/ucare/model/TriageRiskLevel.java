package com.example.ucare.model;

/**
 * Color-coded clinical triage risk levels ordered from highest urgency (CRITICAL) to NORMAL.
 */
public enum TriageRiskLevel {
    CRITICAL(0, "Critical"),
    WARNING(1, "Warning"),
    NORMAL(2, "Normal");

    private final int sortPriority;
    private final String label;

    TriageRiskLevel(int sortPriority, String label) {
        this.sortPriority = sortPriority;
        this.label = label;
    }

    public int getSortPriority() {
        return sortPriority;
    }

    public String getLabel() {
        return label;
    }
}
