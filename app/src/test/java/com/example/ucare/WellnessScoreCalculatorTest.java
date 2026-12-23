package com.example.ucare;

import com.example.ucare.domain.WellnessScoreCalculator;
import com.example.ucare.model.DailyWellnessState;
import com.example.ucare.model.ExerciseTask;
import com.example.ucare.model.Medication;
import com.example.ucare.model.WellnessTreeStage;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests verifying UCARE's Weighted Daily Formula and 5-stage Mindfulness Tree FSM.
 */
public class WellnessScoreCalculatorTest {

    @Test
    public void weightedFormula_calculatesExactScoreAndStreakBonus() {
        List<Medication> meds = Arrays.asList(
                new Medication(1, "Metformin", "500mg", "08:00 AM", "After meal", 1, Medication.Status.TAKEN, 0),
                new Medication(2, "Amlodipine", "5mg", "09:00 AM", "With water", 2, Medication.Status.TAKEN, 0),
                new Medication(3, "Atorvastatin", "20mg", "01:30 PM", "After lunch", 3, Medication.Status.PENDING, 0),
                new Medication(4, "Glimepiride", "2mg", "08:30 PM", "Before dinner", 4, Medication.Status.PENDING, 0)
        ); // 2/4 = 50%
        List<ExerciseTask> exercises = Arrays.asList(
                new ExerciseTask(1, "Walk", "15m", 15, true),
                new ExerciseTask(2, "Stretch", "10m", 10, false)
        ); // 1/2 = 50%

        // Formula: (0.50 * 50) + (0.30 * 50) + (0.20 * 100) + 10 = 25 + 15 + 20 + 10 = 70
        DailyWellnessState state = WellnessScoreCalculator.compute(meds, exercises, 1, 1, 3, 0);

        assertEquals(50, state.getMedicationPercent());
        assertEquals(50, state.getExercisePercent());
        assertEquals(100, state.getBreathingPercent());
        assertEquals(10, state.getStreakBonus());
        assertEquals(70, state.getDailyScore());
        assertEquals(WellnessTreeStage.STAGE_3_GROWING_TREE, state.getTreeStage());
        assertTrue(state.hasThreeDayBadge());
        assertFalse(state.hasSevenDayBadge());
    }

    @Test
    public void fsmTransitions_coverAllFiveStagesIncludingDecay() {
        assertEquals(WellnessTreeStage.STAGE_1_SEED_SPROUT, WellnessScoreCalculator.resolveTreeStage(0, 0));
        assertEquals(WellnessTreeStage.STAGE_1_SEED_SPROUT, WellnessScoreCalculator.resolveTreeStage(20, 0));

        assertEquals(WellnessTreeStage.STAGE_2_SAPLING, WellnessScoreCalculator.resolveTreeStage(21, 0));
        assertEquals(WellnessTreeStage.STAGE_2_SAPLING, WellnessScoreCalculator.resolveTreeStage(50, 0));

        assertEquals(WellnessTreeStage.STAGE_3_GROWING_TREE, WellnessScoreCalculator.resolveTreeStage(51, 0));
        assertEquals(WellnessTreeStage.STAGE_3_GROWING_TREE, WellnessScoreCalculator.resolveTreeStage(80, 0));

        assertEquals(WellnessTreeStage.STAGE_4_FULL_GLOWING_TREE, WellnessScoreCalculator.resolveTreeStage(81, 0));
        assertEquals(WellnessTreeStage.STAGE_4_FULL_GLOWING_TREE, WellnessScoreCalculator.resolveTreeStage(100, 1));

        // 2 consecutive missed days triggers Decay State regardless of today's score
        assertEquals(WellnessTreeStage.DECAY_WITHERING, WellnessScoreCalculator.resolveTreeStage(95, 2));
        assertEquals(WellnessTreeStage.DECAY_WITHERING, WellnessScoreCalculator.resolveTreeStage(10, 3));
    }

    @Test
    public void streakBonus_awardsTenForThreeOrSevenDayStreaksOnly() {
        assertEquals(0, WellnessScoreCalculator.calculateStreakBonus(0));
        assertEquals(0, WellnessScoreCalculator.calculateStreakBonus(2));
        assertEquals(10, WellnessScoreCalculator.calculateStreakBonus(3));
        assertEquals(10, WellnessScoreCalculator.calculateStreakBonus(7));

        DailyWellnessState sevenDayState = WellnessScoreCalculator.compute(
                Collections.singletonList(new Medication(1, "Med", "5mg", "08:00 AM", "Water", 1, Medication.Status.TAKEN, 0)),
                Collections.singletonList(new ExerciseTask(1, "Walk", "15m", 15, true)),
                1, 1, 7, 0
        );
        assertEquals(100, sevenDayState.getDailyScore());
        assertEquals(WellnessTreeStage.STAGE_4_FULL_GLOWING_TREE, sevenDayState.getTreeStage());
        assertTrue(sevenDayState.hasSevenDayBadge());
        assertTrue(sevenDayState.hasMindfulMasterBadge());
    }
}
