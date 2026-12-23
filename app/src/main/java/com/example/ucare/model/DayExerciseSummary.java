package com.example.ucare.model;

/**
 * Daily summary for the Mon-Sun physical exercise completion bar chart.
 */
public class DayExerciseSummary {

    private final int dayIndex; // 0 = Mon ... 6 = Sun
    private final String dayLabel;
    private final int completionPercent;
    private final boolean today;

    public DayExerciseSummary(int dayIndex, String dayLabel, int completionPercent, boolean today) {
        this.dayIndex = dayIndex;
        this.dayLabel = dayLabel;
        this.completionPercent = Math.max(0, Math.min(100, completionPercent));
        this.today = today;
    }

    public int getDayIndex() {
        return dayIndex;
    }

    public String getDayLabel() {
        return dayLabel;
    }

    public int getCompletionPercent() {
        return completionPercent;
    }

    public boolean isToday() {
        return today;
    }
}
