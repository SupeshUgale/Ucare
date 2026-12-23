package com.example.ucare.ui.custom;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.example.ucare.R;

/**
 * Animated pulsing breathing guide circle for guided mindfulness breathing exercises.
 */
public class BreathingCircleView extends View {

    private final Paint outerRingPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint innerCirclePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint phaseTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private float scaleFraction = 0.45f; // 0.35 .. 1.0
    private String phaseLabel = "Ready";

    public BreathingCircleView(Context context) {
        super(context);
        init(context);
    }

    public BreathingCircleView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public BreathingCircleView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        float sd = getResources().getDisplayMetrics().scaledDensity;

        outerRingPaint.setColor(ContextCompat.getColor(context, R.color.ucare_teal_soft));
        innerCirclePaint.setColor(ContextCompat.getColor(context, R.color.ucare_teal_primary));

        phaseTextPaint.setColor(ContextCompat.getColor(context, R.color.white));
        phaseTextPaint.setTextAlign(Paint.Align.CENTER);
        phaseTextPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        phaseTextPaint.setTextSize(22f * sd);
    }

    public void setBreathingState(String phaseLabel, float scaleFraction) {
        this.phaseLabel = phaseLabel;
        this.scaleFraction = Math.max(0.35f, Math.min(1.0f, scaleFraction));
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float cx = getWidth() / 2f;
        float cy = getHeight() / 2f;
        float maxRadius = Math.min(cx, cy) - 12f;

        canvas.drawCircle(cx, cy, maxRadius, outerRingPaint);
        float activeRadius = maxRadius * scaleFraction;
        canvas.drawCircle(cx, cy, activeRadius, innerCirclePaint);
        canvas.drawText(phaseLabel, cx, cy + phaseTextPaint.getTextSize() * 0.33f, phaseTextPaint);
    }
}
