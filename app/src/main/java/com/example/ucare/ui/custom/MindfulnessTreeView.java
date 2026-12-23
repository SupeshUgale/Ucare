package com.example.ucare.ui.custom;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.LinearInterpolator;

import androidx.annotation.Nullable;

import com.example.ucare.model.WellnessTreeStage;
import com.example.ucare.ui.anim.UcareMotion;

/**
 * Hero Animated Canvas for the 5-stage Virtual Mindfulness Tree FSM:
 * - Idle calming breeze & leaf sway loop
 * - Upward drifting firefly/pollen orbs (more radiant at higher stages)
 * - Smooth per-stage transition animations across all 5 FSM states
 * - Sparkle burst at 100% / Streak Bonus
 * - Nourish water/light droplet flying into the tree + floating "+XP" text on Mark Taken
 */
public class MindfulnessTreeView extends View {

    private final Paint soilPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint trunkPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint leafDarkPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint leafLightPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint blossomPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fruitPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint witheredPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint particlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dropletPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint xpTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint sparklePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final RectF oval = new RectF();

    private WellnessTreeStage stage = WellnessTreeStage.STAGE_2_SAPLING;
    private float animPhase = 0f;
    private float stageGrowth = 1f;
    private float dropletProgress = 0f; // 0 = inactive, >0..1 = flying into canopy
    private float shimmerStrength = 0f;
    private float sparkleBurstProgress = 0f;
    private String xpFloatLabel = "+12 XP";
    private boolean xpVisible = false;

    private ValueAnimator loopAnimator;
    private ValueAnimator stageAnimator;
    private ValueAnimator dropletAnimator;
    private ValueAnimator burstAnimator;

    public MindfulnessTreeView(Context context) {
        super(context);
        init();
    }

    public MindfulnessTreeView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public MindfulnessTreeView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        soilPaint.setColor(Color.parseColor("#6D4C41"));
        trunkPaint.setColor(Color.parseColor("#78350F"));
        trunkPaint.setStyle(Paint.Style.STROKE);
        trunkPaint.setStrokeCap(Paint.Cap.ROUND);

        leafDarkPaint.setColor(Color.parseColor("#0D9488"));
        leafLightPaint.setColor(Color.parseColor("#22C55E"));
        blossomPaint.setColor(Color.parseColor("#FDE047"));
        fruitPaint.setColor(Color.parseColor("#F59E0B"));
        witheredPaint.setColor(Color.parseColor("#B45309"));
        dropletPaint.setColor(Color.parseColor("#38BDF8"));
        sparklePaint.setColor(Color.parseColor("#FDE047"));

        xpTextPaint.setColor(Color.parseColor("#0F766E"));
        xpTextPaint.setTextAlign(Paint.Align.CENTER);
        xpTextPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        xpTextPaint.setTextSize(14f * getResources().getDisplayMetrics().scaledDensity);
    }

    public void setTreeStage(WellnessTreeStage newStage) {
        if (newStage == null || newStage == this.stage) {
            return;
        }
        this.stage = newStage;
        setContentDescription("Virtual Mindfulness Tree: " + newStage.getTitle());

        if (UcareMotion.isReducedMotion(getContext())) {
            stageGrowth = 1f;
            invalidate();
            return;
        }
        if (stageAnimator != null) {
            stageAnimator.cancel();
        }
        stageAnimator = ValueAnimator.ofFloat(0.15f, 1.0f);
        stageAnimator.setDuration(680L);
        stageAnimator.setInterpolator(new DecelerateInterpolator(1.3f));
        stageAnimator.addUpdateListener(a -> {
            stageGrowth = (float) a.getAnimatedValue();
            invalidate();
        });
        stageAnimator.start();
    }

    /**
     * Animates a glowing droplet flying into the tree canopy, causing a shimmer and floating "+XP" text.
     */
    public void triggerNourishDroplet(String xpLabel) {
        this.xpFloatLabel = xpLabel == null ? "+12 XP" : xpLabel;
        if (UcareMotion.isReducedMotion(getContext())) {
            return;
        }
        xpVisible = true;
        if (dropletAnimator != null) {
            dropletAnimator.cancel();
        }
        dropletAnimator = ValueAnimator.ofFloat(0.01f, 1.0f);
        dropletAnimator.setDuration(1150L);
        dropletAnimator.setInterpolator(new DecelerateInterpolator());
        dropletAnimator.addUpdateListener(a -> {
            float t = (float) a.getAnimatedValue();
            dropletProgress = t;
            shimmerStrength = t > 0.35f && t < 0.85f ? (float) Math.sin(((t - 0.35f) / 0.50f) * Math.PI) : 0f;
            if (t >= 0.99f) {
                dropletProgress = 0f;
                shimmerStrength = 0f;
                xpVisible = false;
            }
            invalidate();
        });
        dropletAnimator.start();
    }

    /**
     * Triggers a golden-teal celebratory sparkle burst around the canopy (e.g. 100% score or Streak Bonus).
     */
    public void triggerCelebrationBurst() {
        if (UcareMotion.isReducedMotion(getContext())) {
            return;
        }
        if (burstAnimator != null) {
            burstAnimator.cancel();
        }
        burstAnimator = ValueAnimator.ofFloat(0.01f, 1.0f);
        burstAnimator.setDuration(950L);
        burstAnimator.setInterpolator(new DecelerateInterpolator());
        burstAnimator.addUpdateListener(a -> {
            float t = (float) a.getAnimatedValue();
            sparkleBurstProgress = t >= 0.99f ? 0f : t;
            invalidate();
        });
        burstAnimator.start();
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        refreshAnimationState();
    }

    public void refreshAnimationState() {
        if (UcareMotion.isReducedMotion(getContext())) {
            if (loopAnimator != null) {
                loopAnimator.cancel();
                loopAnimator = null;
            }
            animPhase = 0f;
            stageGrowth = 1f;
            invalidate();
            return;
        }
        if (loopAnimator != null && loopAnimator.isRunning()) {
            return;
        }
        loopAnimator = ValueAnimator.ofFloat(0f, (float) (Math.PI * 2.0));
        loopAnimator.setDuration(4800L);
        loopAnimator.setRepeatCount(ValueAnimator.INFINITE);
        loopAnimator.setInterpolator(new LinearInterpolator());
        loopAnimator.addUpdateListener(a -> {
            animPhase = (float) a.getAnimatedValue();
            invalidate();
        });
        loopAnimator.start();
    }

    @Override
    protected void onDetachedFromWindow() {
        if (loopAnimator != null) loopAnimator.cancel();
        if (stageAnimator != null) stageAnimator.cancel();
        if (dropletAnimator != null) dropletAnimator.cancel();
        if (burstAnimator != null) burstAnimator.cancel();
        super.onDetachedFromWindow();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth();
        float h = getHeight();
        if (w <= 0 || h <= 0) {
            return;
        }

        float cx = w / 2f;
        float groundY = h * 0.86f;
        boolean reduced = UcareMotion.isReducedMotion(getContext());
        float sway = reduced ? 0f : (float) Math.sin(animPhase) * (w * 0.025f);
        float pulse = reduced ? 0.5f : 0.5f + 0.5f * (float) Math.sin(animPhase * 2f);

        // Soft ground mound (gentle pulse in Stage 1)
        float soilPulse = (stage == WellnessTreeStage.STAGE_1_SEED_SPROUT && !reduced)
                ? 1f + 0.04f * pulse : 1f;
        soilPaint.setColor(stage == WellnessTreeStage.DECAY_WITHERING
                ? Color.parseColor("#A8A29E") : Color.parseColor("#6D4C41"));
        oval.set(cx - w * 0.34f * soilPulse, groundY - h * 0.07f * soilPulse,
                cx + w * 0.34f * soilPulse, groundY + h * 0.07f * soilPulse);
        canvas.drawOval(oval, soilPaint);

        switch (stage) {
            case STAGE_1_SEED_SPROUT:
                drawSeedSprout(canvas, w, h, cx, groundY, sway);
                break;
            case STAGE_2_SAPLING:
                drawSapling(canvas, w, h, cx, groundY, sway);
                break;
            case STAGE_3_GROWING_TREE:
                drawGrowingTree(canvas, w, h, cx, groundY, sway, false, pulse);
                break;
            case STAGE_4_FULL_GLOWING_TREE:
                drawGrowingTree(canvas, w, h, cx, groundY, sway, true, pulse);
                break;
            case DECAY_WITHERING:
                drawDecayWithering(canvas, w, h, cx, groundY, sway);
                break;
        }

        if (!reduced) {
            drawFloatingFireflies(canvas, w, h, cx, groundY);
            drawNourishDropletAndXp(canvas, w, h, cx, groundY);
            drawSparkleBurst(canvas, w, h, cx, groundY);
        }
    }

    private void drawSeedSprout(Canvas canvas, float w, float h, float cx, float groundY, float sway) {
        Paint seedPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        seedPaint.setColor(Color.parseColor("#B45309"));
        oval.set(cx - w * 0.08f, groundY - h * 0.08f, cx + w * 0.08f, groundY + h * 0.02f);
        canvas.drawOval(oval, seedPaint);

        float g = stageGrowth;
        trunkPaint.setColor(Color.parseColor("#16A34A"));
        trunkPaint.setStrokeWidth(Math.max(4f, w * 0.03f));
        path.reset();
        path.moveTo(cx, groundY - h * 0.05f);
        path.quadTo(cx + sway * 0.4f, groundY - h * (0.18f * g), cx + sway, groundY - h * (0.30f * g));
        canvas.drawPath(path, trunkPaint);

        drawLeafOval(canvas, cx + sway - w * 0.09f * g, groundY - h * 0.31f * g,
                w * 0.12f * g, h * 0.07f * g, -24f, leafLightPaint);
        drawLeafOval(canvas, cx + sway + w * 0.09f * g, groundY - h * 0.29f * g,
                w * 0.12f * g, h * 0.07f * g, 22f, leafDarkPaint);
    }

    private void drawSapling(Canvas canvas, float w, float h, float cx, float groundY, float sway) {
        float g = stageGrowth;
        trunkPaint.setColor(Color.parseColor("#78350F"));
        trunkPaint.setStrokeWidth(Math.max(6f, w * 0.045f));

        float topY = groundY - h * 0.48f * g;
        canvas.drawLine(cx, groundY - h * 0.02f, cx + sway * 0.5f, topY, trunkPaint);

        // Unfurling twigs & leaves sequentially based on stageGrowth
        float leftBranchScale = Math.max(0f, Math.min(1f, (g - 0.2f) / 0.5f));
        float rightBranchScale = Math.max(0f, Math.min(1f, (g - 0.4f) / 0.5f));

        trunkPaint.setStrokeWidth(Math.max(4f, w * 0.026f));
        if (leftBranchScale > 0.05f) {
            canvas.drawLine(cx + sway * 0.25f, groundY - h * 0.26f * g,
                    cx - w * 0.15f * leftBranchScale + sway * 0.6f, groundY - h * 0.37f * g, trunkPaint);
            canvas.drawCircle(cx - w * 0.16f * leftBranchScale + sway * 0.6f,
                    groundY - h * 0.38f * g, w * 0.11f * leftBranchScale, leafDarkPaint);
        }
        if (rightBranchScale > 0.05f) {
            canvas.drawLine(cx + sway * 0.35f, groundY - h * 0.34f * g,
                    cx + w * 0.15f * rightBranchScale + sway * 0.7f, groundY - h * 0.44f * g, trunkPaint);
            canvas.drawCircle(cx + w * 0.16f * rightBranchScale + sway * 0.7f,
                    groundY - h * 0.44f * g, w * 0.11f * rightBranchScale, leafDarkPaint);
        }
        canvas.drawCircle(cx + sway * 0.6f, topY - h * 0.04f, w * 0.14f * g, leafLightPaint);
    }

    private void drawGrowingTree(Canvas canvas, float w, float h, float cx, float groundY,
                                 float sway, boolean fullGlowing, float pulse) {
        float g = stageGrowth;
        float canopyY = groundY - h * (fullGlowing ? 0.52f : 0.48f);

        if (fullGlowing || shimmerStrength > 0f) {
            float glowRadius = w * ((fullGlowing ? 0.44f : 0.36f) + 0.04f * pulse + 0.06f * shimmerStrength);
            int auraAlpha = fullGlowing ? 130 : Math.round(135 * shimmerStrength);
            glowPaint.setShader(new RadialGradient(
                    cx + sway * 0.5f,
                    canopyY,
                    glowRadius,
                    new int[]{Color.argb(auraAlpha, 45, 212, 191), Color.argb(Math.round(auraAlpha * 0.55f), 34, 197, 94), Color.TRANSPARENT},
                    new float[]{0.2f, 0.65f, 1f},
                    Shader.TileMode.CLAMP
            ));
            canvas.drawCircle(cx + sway * 0.5f, canopyY, glowRadius, glowPaint);
        }

        // Trunk & recursive expanding branches
        trunkPaint.setColor(Color.parseColor("#78350F"));
        trunkPaint.setStrokeWidth(Math.max(10f, w * (fullGlowing ? 0.085f : 0.07f)));
        canvas.drawLine(cx, groundY - h * 0.02f, cx + sway * 0.25f, canopyY + h * 0.12f, trunkPaint);

        trunkPaint.setStrokeWidth(Math.max(6f, w * 0.04f));
        canvas.drawLine(cx + sway * 0.2f, canopyY + h * 0.16f,
                cx - w * 0.16f * g + sway * 0.4f, canopyY + h * 0.03f, trunkPaint);
        canvas.drawLine(cx + sway * 0.2f, canopyY + h * 0.14f,
                cx + w * 0.16f * g + sway * 0.4f, canopyY + h * 0.02f, trunkPaint);

        float scale = (fullGlowing ? 1.12f : 0.94f) * (0.65f + 0.35f * g);
        int leafAlpha = Math.max(80, Math.min(255, Math.round(255 * g)));
        leafDarkPaint.setAlpha(leafAlpha);
        leafLightPaint.setAlpha(leafAlpha);

        float s = sway * 0.65f;
        canvas.drawCircle(cx - w * 0.17f * scale + s, canopyY + h * 0.04f, w * 0.17f * scale, leafDarkPaint);
        canvas.drawCircle(cx + w * 0.17f * scale + s, canopyY + h * 0.04f, w * 0.17f * scale, leafDarkPaint);
        canvas.drawCircle(cx + s, canopyY - h * 0.09f, w * 0.21f * scale, leafLightPaint);
        canvas.drawCircle(cx - w * 0.09f * scale + s, canopyY - h * 0.01f, w * 0.15f * scale, leafLightPaint);
        canvas.drawCircle(cx + w * 0.10f * scale + s, canopyY - h * 0.02f, w * 0.14f * scale, leafDarkPaint);

        leafDarkPaint.setAlpha(255);
        leafLightPaint.setAlpha(255);

        if (fullGlowing) {
            int orbAlpha = 165 + Math.round(90 * pulse);
            blossomPaint.setAlpha(orbAlpha);
            canvas.drawCircle(cx - w * 0.12f + s, canopyY - h * 0.08f, w * 0.032f, blossomPaint);
            canvas.drawCircle(cx + w * 0.11f + s, canopyY - h * 0.11f, w * 0.030f, blossomPaint);
            canvas.drawCircle(cx + s, canopyY + h * 0.02f, w * 0.028f, blossomPaint);
            // Blooming wellness fruits popping in
            canvas.drawCircle(cx - w * 0.19f + s, canopyY + h * 0.05f, w * 0.028f * g, fruitPaint);
            canvas.drawCircle(cx + w * 0.18f + s, canopyY + h * 0.03f, w * 0.028f * g, fruitPaint);
            blossomPaint.setAlpha(255);
        }
    }

    private void drawDecayWithering(Canvas canvas, float w, float h, float cx, float groundY, float sway) {
        trunkPaint.setColor(Color.parseColor("#78716C"));
        trunkPaint.setStrokeWidth(Math.max(8f, w * 0.06f));

        path.reset();
        path.moveTo(cx, groundY - h * 0.02f);
        path.quadTo(cx + w * 0.05f, groundY - h * 0.24f, cx - w * 0.04f + sway * 0.2f, groundY - h * 0.45f);
        canvas.drawPath(path, trunkPaint);

        trunkPaint.setStrokeWidth(Math.max(4f, w * 0.032f));
        path.reset();
        path.moveTo(cx, groundY - h * 0.30f);
        path.quadTo(cx - w * 0.16f, groundY - h * 0.34f, cx - w * 0.22f, groundY - h * 0.24f);
        canvas.drawPath(path, trunkPaint);

        path.reset();
        path.moveTo(cx - w * 0.02f, groundY - h * 0.36f);
        path.quadTo(cx + w * 0.16f, groundY - h * 0.40f, cx + w * 0.22f, groundY - h * 0.29f);
        canvas.drawPath(path, trunkPaint);

        witheredPaint.setColor(Color.parseColor("#B45309"));
        drawLeafOval(canvas, cx - w * 0.22f, groundY - h * 0.23f, w * 0.09f, h * 0.05f, 45f, witheredPaint);
        drawLeafOval(canvas, cx + w * 0.22f, groundY - h * 0.28f, w * 0.09f, h * 0.05f, -45f, witheredPaint);
        drawLeafOval(canvas, cx - w * 0.04f, groundY - h * 0.46f, w * 0.11f, h * 0.06f, 18f, witheredPaint);

        // Two leaves drifting gently downward as a calm reminder
        float driftT = (animPhase / (float) (Math.PI * 2.0));
        float leafFallY = groundY - h * 0.36f + (h * 0.34f * driftT);
        float leafFallX = cx + w * 0.14f + (float) Math.sin(animPhase * 2f) * (w * 0.05f);
        witheredPaint.setAlpha(Math.round(230f * (1f - driftT * 0.6f)));
        drawLeafOval(canvas, leafFallX, leafFallY, w * 0.075f, h * 0.036f, 25f * driftT, witheredPaint);
        witheredPaint.setAlpha(255);

        drawLeafOval(canvas, cx - w * 0.14f, groundY + h * 0.01f, w * 0.08f, h * 0.035f, 8f, witheredPaint);
        drawLeafOval(canvas, cx + w * 0.16f, groundY + h * 0.02f, w * 0.07f, h * 0.032f, -12f, witheredPaint);
    }

    private void drawFloatingFireflies(Canvas canvas, float w, float h, float cx, float groundY) {
        if (stage == WellnessTreeStage.DECAY_WITHERING) {
            return;
        }
        int count = stage == WellnessTreeStage.STAGE_4_FULL_GLOWING_TREE ? 8
                : (stage == WellnessTreeStage.STAGE_3_GROWING_TREE ? 5
                : (stage == WellnessTreeStage.STAGE_2_SAPLING ? 3 : 2));
        float loopT = animPhase / (float) (Math.PI * 2.0);
        for (int i = 0; i < count; i++) {
            float t = (loopT + i * 0.17f) % 1.0f;
            float xOffset = ((i % 2 == 0 ? 1 : -1) * (0.14f + 0.07f * (i % 3))) * w
                    + (float) Math.sin(animPhase + i) * (w * 0.03f);
            float yPos = groundY - h * (0.12f + 0.68f * t);
            int alpha = (int) Math.round(Math.sin(t * Math.PI) * (stage == WellnessTreeStage.STAGE_4_FULL_GLOWING_TREE ? 220f : 145f));
            particlePaint.setColor(i % 2 == 0 ? Color.parseColor("#2DD4BF") : Color.parseColor("#FDE047"));
            particlePaint.setAlpha(Math.max(0, alpha));
            canvas.drawCircle(cx + xOffset, yPos, w * 0.018f, particlePaint);
        }
    }

    private void drawNourishDropletAndXp(Canvas canvas, float w, float h, float cx, float groundY) {
        if (dropletProgress <= 0f) {
            return;
        }
        if (dropletProgress <= 0.48f) {
            float flightT = dropletProgress / 0.48f;
            float startX = cx + w * 0.36f;
            float startY = groundY + h * 0.04f;
            float endX = cx;
            float endY = groundY - h * 0.45f;
            float x = startX + (endX - startX) * flightT;
            float arcLift = (float) Math.sin(flightT * Math.PI) * h * 0.16f;
            float y = startY + (endY - startY) * flightT - arcLift;
            dropletPaint.setAlpha(240);
            canvas.drawCircle(x, y, w * 0.042f, dropletPaint);
        }

        if (xpVisible && dropletProgress >= 0.32f) {
            float xpT = (dropletProgress - 0.32f) / 0.68f;
            float xpY = groundY - h * (0.58f + 0.28f * xpT);
            xpTextPaint.setAlpha(Math.max(0, Math.round(255f * (1f - xpT * xpT))));
            canvas.drawText(xpFloatLabel, cx, xpY, xpTextPaint);
        }
    }

    private void drawSparkleBurst(Canvas canvas, float w, float h, float cx, float groundY) {
        if (sparkleBurstProgress <= 0f) {
            return;
        }
        float centerY = groundY - h * 0.48f;
        float maxRadius = w * 0.45f * sparkleBurstProgress;
        int alpha = Math.max(0, Math.round(255f * (1f - sparkleBurstProgress)));
        sparklePaint.setAlpha(alpha);
        for (int i = 0; i < 8; i++) {
            double angle = (i * Math.PI / 4.0) + sparkleBurstProgress * 0.6;
            float sx = cx + (float) Math.cos(angle) * maxRadius;
            float sy = centerY + (float) Math.sin(angle) * maxRadius;
            canvas.drawCircle(sx, sy, w * 0.024f * (1f - sparkleBurstProgress * 0.4f), sparklePaint);
        }
        sparklePaint.setAlpha(255);
    }

    private void drawLeafOval(Canvas canvas, float x, float y, float width, float height, float angleDeg, Paint paint) {
        canvas.save();
        canvas.translate(x, y);
        canvas.rotate(angleDeg);
        oval.set(-width / 2f, -height / 2f, width / 2f, height / 2f);
        canvas.drawOval(oval, paint);
        canvas.restore();
    }
}
