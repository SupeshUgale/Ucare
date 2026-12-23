package com.example.ucare.model;

/**
 * Immutable snapshot of today's reactive patient adherence, exercise, breathing, and FSM tree state.
 */
public class DailyWellnessState {

    private final int takenMedications;
    private final int totalMedications;
    private final int missedMedications;
    private final int medicationPercent;

    private final int completedExercises;
    private final int totalExercises;
    private final int exercisePercent;

    private final int breathingSessionsCompleted;
    private final int breathingPercent;

    private final int streakDays;
    private final int streakBonus;
    private final double rawWeightedScore;
    private final int dailyScore;

    private final int consecutiveMissedDays;
    private final WellnessTreeStage treeStage;

    public DailyWellnessState(
            int takenMedications,
            int totalMedications,
            int missedMedications,
            int medicationPercent,
            int completedExercises,
            int totalExercises,
            int exercisePercent,
            int breathingSessionsCompleted,
            int breathingPercent,
            int streakDays,
            int streakBonus,
            double rawWeightedScore,
            int dailyScore,
            int consecutiveMissedDays,
            WellnessTreeStage treeStage) {
        this.takenMedications = takenMedications;
        this.totalMedications = totalMedications;
        this.missedMedications = missedMedications;
        this.medicationPercent = medicationPercent;
        this.completedExercises = completedExercises;
        this.totalExercises = totalExercises;
        this.exercisePercent = exercisePercent;
        this.breathingSessionsCompleted = breathingSessionsCompleted;
        this.breathingPercent = breathingPercent;
        this.streakDays = streakDays;
        this.streakBonus = streakBonus;
        this.rawWeightedScore = rawWeightedScore;
        this.dailyScore = dailyScore;
        this.consecutiveMissedDays = consecutiveMissedDays;
        this.treeStage = treeStage;
    }

    public int getTakenMedications() {
        return takenMedications;
    }

    public int getTotalMedications() {
        return totalMedications;
    }

    public int getMissedMedications() {
        return missedMedications;
    }

    public int getMedicationPercent() {
        return medicationPercent;
    }

    public int getCompletedExercises() {
        return completedExercises;
    }

    public int getTotalExercises() {
        return totalExercises;
    }

    public int getExercisePercent() {
        return exercisePercent;
    }

    public int getBreathingSessionsCompleted() {
        return breathingSessionsCompleted;
    }

    public int getBreathingPercent() {
        return breathingPercent;
    }

    public int getStreakDays() {
        return streakDays;
    }

    public int getStreakBonus() {
        return streakBonus;
    }

    public double getRawWeightedScore() {
        return rawWeightedScore;
    }

    public int getDailyScore() {
        return dailyScore;
    }

    public int getConsecutiveMissedDays() {
        return consecutiveMissedDays;
    }

    public WellnessTreeStage getTreeStage() {
        return treeStage;
    }

    public boolean hasThreeDayBadge() {
        return streakDays >= 3;
    }

    public boolean hasSevenDayBadge() {
        return streakDays >= 7;
    }

    public boolean hasMindfulMasterBadge() {
        return dailyScore >= 81 && treeStage == WellnessTreeStage.STAGE_4_FULL_GLOWING_TREE;
    }
}
