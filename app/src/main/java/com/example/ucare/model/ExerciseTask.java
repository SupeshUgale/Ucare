package com.example.ucare.model;

/**
 * Daily physical exercise item tracked in the patient routine and weekly bar chart.
 */
public class ExerciseTask {

    private long id;
    private String title;
    private String subtitle;
    private int durationMinutes;
    private boolean completed;

    public ExerciseTask(long id, String title, String subtitle, int durationMinutes, boolean completed) {
        this.id = id;
        this.title = title;
        this.subtitle = subtitle;
        this.durationMinutes = durationMinutes;
        this.completed = completed;
    }

    public long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getSubtitle() {
        return subtitle;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }
}
