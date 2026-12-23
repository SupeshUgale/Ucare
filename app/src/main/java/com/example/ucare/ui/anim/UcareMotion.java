package com.example.ucare.ui.anim;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Color;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.example.ucare.data.local.UcarePreferences;
import com.google.android.material.button.MaterialButton;

/**
 * Reusable 60fps calming animation utility for UCARE.
 * Automatically respects Android's reduced-motion setting (ANIMATOR_DURATION_SCALE == 0)
 * as well as the in-app Reduced Motion accessibility toggle.
 */
public final class UcareMotion {

    private static final DecelerateInterpolator DECEL = new DecelerateInterpolator(1.3f);
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());

    private UcareMotion() {
    }

    /**
     * Checks both system-wide reduced-motion ("Remove animations" / scale=0)
     * and the patient's in-app Reduced Motion preference.
     */
    public static boolean isReducedMotion(Context context) {
        if (context == null) {
            return false;
        }
        try {
            float scale = Settings.Global.getFloat(
                    context.getContentResolver(),
                    Settings.Global.ANIMATOR_DURATION_SCALE,
                    1.0f
            );
            if (scale <= 0.01f) {
                return true;
            }
        } catch (Exception ignored) {
        }
        return new UcarePreferences(context).isReducedMotionEnabled();
    }

    /**
     * Subtle press scale-down (0.96x) on buttons/cards without consuming click events.
     */
    @SuppressLint("ClickableViewAccessibility")
    public static void attachPressFeedback(View view) {
        if (view == null) {
            return;
        }
        view.setOnTouchListener((v, event) -> {
            if (isReducedMotion(v.getContext())) {
                return false;
            }
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    v.animate()
                            .scaleX(0.96f)
                            .scaleY(0.96f)
                            .setDuration(95L)
                            .setInterpolator(DECEL)
                            .start();
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    v.animate()
                            .scaleX(1.0f)
                            .scaleY(1.0f)
                            .setDuration(140L)
                            .setInterpolator(DECEL)
                            .start();
                    break;
                default:
                    break;
            }
            return false;
        });
    }

    /**
     * Staggered fade-in and gentle slide-up (16dp offset) for cards and sections.
     */
    public static void animateStaggeredEntrance(View... views) {
        if (views == null) {
            return;
        }
        for (int i = 0; i < views.length; i++) {
            animateCardEntrance(views[i], i);
        }
    }

    public static void animateCardEntrance(View view, int positionIndex) {
        if (view == null) {
            return;
        }
        if (isReducedMotion(view.getContext())) {
            view.setAlpha(1f);
            view.setTranslationY(0f);
            return;
        }
        float offsetPx = 16f * view.getResources().getDisplayMetrics().density;
        view.setAlpha(0f);
        view.setTranslationY(offsetPx);
        view.animate()
                .alpha(1f)
                .translationY(0f)
                .setStartDelay(Math.min(positionIndex, 8) * 55L)
                .setDuration(300L)
                .setInterpolator(DECEL)
                .start();
    }

    /**
     * Gentle horizontal shake for invalid inputs. Uses subtle highlight pulse if reduced motion is on.
     */
    public static void shakeError(View view) {
        if (view == null) {
            return;
        }
        if (isReducedMotion(view.getContext())) {
            view.setAlpha(0.7f);
            view.animate().alpha(1f).setDuration(150L).start();
            return;
        }
        ObjectAnimator shake = ObjectAnimator.ofFloat(
                view, View.TRANSLATION_X,
                0f, -14f, 14f, -10f, 10f, -5f, 5f, 0f
        );
        shake.setDuration(380L);
        shake.start();
    }

    /**
     * Gentle pop scale animation for badges, checkmarks, and newly unlocked achievements.
     */
    public static void popBadge(View view) {
        if (view == null) {
            return;
        }
        view.setVisibility(View.VISIBLE);
        if (isReducedMotion(view.getContext())) {
            view.setScaleX(1f);
            view.setScaleY(1f);
            view.setAlpha(1f);
            return;
        }
        view.setScaleX(0.72f);
        view.setScaleY(0.72f);
        view.setAlpha(0f);
        view.animate()
                .scaleX(1f)
                .scaleY(1f)
                .alpha(1f)
                .setDuration(320L)
                .setInterpolator(new OvershootInterpolator(1.25f))
                .start();
    }

    /**
     * Slides a calming green progress tint across a card when marked Taken / Completed.
     */
    public static void slideCardSuccessWash(View washOverlay) {
        if (washOverlay == null) {
            return;
        }
        if (isReducedMotion(washOverlay.getContext())) {
            washOverlay.setVisibility(View.VISIBLE);
            washOverlay.setAlpha(0.18f);
            washOverlay.setScaleX(1f);
            return;
        }
        washOverlay.setVisibility(View.VISIBLE);
        washOverlay.setPivotX(0f);
        washOverlay.setScaleX(0f);
        washOverlay.setAlpha(0.32f);
        washOverlay.animate()
                .scaleX(1f)
                .alpha(0.16f)
                .setDuration(420L)
                .setInterpolator(DECEL)
                .start();
    }

    /**
     * Morphs a container button (label -> loading spinner -> glowing green checkmark) cleanly.
     */
    public static void morphContainerToLoading(View label, View spinner, View checkIcon) {
        if (label != null) label.setVisibility(View.GONE);
        if (checkIcon != null) checkIcon.setVisibility(View.GONE);
        if (spinner != null) spinner.setVisibility(View.VISIBLE);
    }

    public static void morphContainerToSuccess(View buttonContainer, View label, View spinner,
                                               View checkIcon, Runnable afterDone) {
        if (spinner != null) spinner.setVisibility(View.GONE);
        if (label != null) label.setVisibility(View.GONE);
        if (buttonContainer != null) {
            buttonContainer.setBackgroundColor(Color.parseColor("#16A34A"));
        }
        if (checkIcon != null) {
            popBadge(checkIcon);
        }
        if (afterDone != null) {
            MAIN_HANDLER.postDelayed(afterDone, isReducedMotion(buttonContainer != null ? buttonContainer.getContext() : null) ? 180L : 520L);
        }
    }

    /**
     * Smoothly morphs a MaterialButton label through brief processing -> "✓ SuccessLabel" -> callback.
     */
    public static void morphMaterialButtonSuccess(MaterialButton button, String workingLabel,
                                                  String successLabel, Runnable onFinished) {
        if (button == null) {
            if (onFinished != null) onFinished.run();
            return;
        }
        if (isReducedMotion(button.getContext())) {
            button.setText(successLabel);
            if (onFinished != null) onFinished.run();
            return;
        }
        button.setEnabled(false);
        button.setText(workingLabel);
        button.animate().scaleX(0.97f).scaleY(0.97f).setDuration(120L).withEndAction(() -> {
            button.setText("✓ " + successLabel);
            button.animate().scaleX(1f).scaleY(1f).setDuration(180L).setInterpolator(DECEL).start();
            MAIN_HANDLER.postDelayed(() -> {
                button.setEnabled(true);
                if (onFinished != null) {
                    onFinished.run();
                }
            }, 340L);
        }).start();
    }

    /**
     * Starts a calm infinite breathing pulse on a small indicator view (e.g. Critical triage dot).
     */
    public static ValueAnimator startCalmPulse(View target) {
        if (target == null || isReducedMotion(target.getContext())) {
            return null;
        }
        ValueAnimator anim = ValueAnimator.ofFloat(0.75f, 1.25f);
        anim.setDuration(1100L);
        anim.setRepeatMode(ValueAnimator.REVERSE);
        anim.setRepeatCount(ValueAnimator.INFINITE);
        anim.setInterpolator(DECEL);
        anim.addUpdateListener(a -> {
            float s = (float) a.getAnimatedValue();
            target.setScaleX(s);
            target.setScaleY(s);
            target.setAlpha(1.4f - (s * 0.4f));
        });
        anim.start();
        return anim;
    }

    public static void resetMorphButton(View label, View spinner, View checkIcon, ProgressBar pb) {
        if (label != null) label.setVisibility(View.VISIBLE);
        if (spinner != null) spinner.setVisibility(View.GONE);
        if (checkIcon != null) checkIcon.setVisibility(View.GONE);
        if (pb != null) pb.setVisibility(View.GONE);
    }

    public static void setTextFade(TextView tv, String newText) {
        if (tv == null) return;
        if (isReducedMotion(tv.getContext())) {
            tv.setText(newText);
            return;
        }
        tv.animate().alpha(0.35f).setDuration(100L).setListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                tv.setText(newText);
                tv.animate().alpha(1f).setDuration(180L).setListener(null).start();
            }
        }).start();
    }
}
