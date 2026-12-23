package com.example.ucare.domain;

import com.example.ucare.model.DailyWellnessState;
import com.example.ucare.model.ExerciseTask;
import com.example.ucare.model.Medication;
import com.example.ucare.model.WellnessTreeStage;

import java.util.List;

/**
 * Pure domain calculator implementing the UCARE Weighted Daily Formula and Mindfulness Tree FSM.
 */
public final class WellnessScoreCalculator {

    public static final double WEIGHT_MEDICATION = 0.50;
    public static final double WEIGHT_EXERCISE = 0.30;
    public static final double WEIGHT_BREATHING = 0.20;
    public static final int STREAK_BONUS_POINTS = 10;

    private WellnessScoreCalculator() {
    }

    /**
     * Computes complete daily wellness metrics and FSM stage from today's medications,
     * physical exercises, breathing completions, streak days, and consecutive missed days.
     */
    public static DailyWellnessState compute(
            List<Medication> medications,
            List<ExerciseTask> exercises,
            int breathingSessionsCompleted,
            int targetBreathingSessions,
            int streakDays,
            int consecutiveMissedDays) {

        int totalMeds = medications == null ? 0 : medications.size();
        int takenMeds = 0;
        int missedMeds = 0;
        if (medications != null) {
            for (Medication med : medications) {
                if (med.getStatus() == Medication.Status.TAKEN) {
                    takenMeds++;
                } else if (med.getStatus() == Medication.Status.MISSED) {
                    missedMeds++;
                }
            }
        }
        int medicationPercent = totalMeds == 0 ? 0 : clampPercent((int) Math.round((takenMeds * 100.0) / totalMeds));

        int totalExercises = exercises == null ? 0 : exercises.size();
        int completedExercises = 0;
        if (exercises != null) {
            for (ExerciseTask ex : exercises) {
                if (ex.isCompleted()) {
                    completedExercises++;
                }
            }
        }
        int exercisePercent = totalExercises == 0 ? 0 : clampPercent((int) Math.round((completedExercises * 100.0) / totalExercises));

        int safeBreathingTarget = Math.max(1, targetBreathingSessions);
        int breathingPercent = clampPercent((int) Math.round((Math.max(0, breathingSessionsCompleted) * 100.0) / safeBreathingTarget));

        int streakBonus = calculateStreakBonus(streakDays);
        double rawScore = (WEIGHT_MEDICATION * medicationPercent)
                + (WEIGHT_EXERCISE * exercisePercent)
                + (WEIGHT_BREATHING * breathingPercent)
                + streakBonus;

        int dailyScore = clampPercent((int) Math.round(rawScore));
        WellnessTreeStage stage = resolveTreeStage(dailyScore, consecutiveMissedDays);

        return new DailyWellnessState(
                takenMeds,
                totalMeds,
                missedMeds,
                medicationPercent,
                completedExercises,
                totalExercises,
                exercisePercent,
                Math.max(0, breathingSessionsCompleted),
                breathingPercent,
                Math.max(0, streakDays),
                streakBonus,
                rawScore,
                dailyScore,
                Math.max(0, consecutiveMissedDays),
                stage
        );
    }

    /**
     * Awards +10 bonus points once a patient reaches a 3-day or 7-day (or longer) streak.
     */
    public static int calculateStreakBonus(int streakDays) {
        return streakDays >= 3 ? STREAK_BONUS_POINTS : 0;
    }

    /**
     * Finite State Machine (FSM) for the Virtual Mindfulness Tree:
     * - DECAY_WITHERING if doses are missed for 2 or more consecutive days
     * - Stage 1 (Seed/Sprout): 0–20%
     * - Stage 2 (Sapling): 21–50%
     * - Stage 3 (Growing Tree): 51–80%
     * - Stage 4 (Full Glowing Tree): 81–100%
     */
    public static WellnessTreeStage resolveTreeStage(int dailyScore, int consecutiveMissedDays) {
        if (consecutiveMissedDays >= 2) {
            return WellnessTreeStage.DECAY_WITHERING;
        }
        int clamped = clampPercent(dailyScore);
        if (clamped <= 20) {
            return WellnessTreeStage.STAGE_1_SEED_SPROUT;
        }
        if (clamped <= 50) {
            return WellnessTreeStage.STAGE_2_SAPLING;
        }
        if (clamped <= 80) {
            return WellnessTreeStage.STAGE_3_GROWING_TREE;
        }
        return WellnessTreeStage.STAGE_4_FULL_GLOWING_TREE;
    }

    private static int clampPercent(int value) {
        return Math.max(0, Math.min(100, value));
    }
}
