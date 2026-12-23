package com.example.ucare.model;

/**
 * Finite State Machine (FSM) stages for the gamified Virtual Mindfulness Tree.
 */
public enum WellnessTreeStage {
    STAGE_1_SEED_SPROUT(
            1,
            "Seed & Sprout",
            "0–20%",
            "Your wellness seed is planted. Take a dose or stretch to help it sprout!"
    ),
    STAGE_2_SAPLING(
            2,
            "Young Sapling",
            "21–50%",
            "New leaves are opening! Keep following your medication and movement plan."
    ),
    STAGE_3_GROWING_TREE(
            3,
            "Growing Tree",
            "51–80%",
            "Strong trunk and vibrant canopy! A short breathing session will boost it further."
    ),
    STAGE_4_FULL_GLOWING_TREE(
            4,
            "Full Glowing Tree",
            "81–100%",
            "Radiant full bloom! Your daily adherence and mindfulness are thriving."
    ),
    DECAY_WITHERING(
            5,
            "Withering (Decay)",
            "Missed 2+ Days",
            "Doses were missed for 2 consecutive days. Mark today's dose taken to revive your tree!"
    );

    private final int stageNumber;
    private final String title;
    private final String scoreRangeLabel;
    private final String encouragement;

    WellnessTreeStage(int stageNumber, String title, String scoreRangeLabel, String encouragement) {
        this.stageNumber = stageNumber;
        this.title = title;
        this.scoreRangeLabel = scoreRangeLabel;
        this.encouragement = encouragement;
    }

    public int getStageNumber() {
        return stageNumber;
    }

    public String getTitle() {
        return title;
    }

    public String getScoreRangeLabel() {
        return scoreRangeLabel;
    }

    public String getEncouragement() {
        return encouragement;
    }
}
