package com.example.ucare.ui.splash;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;

import com.example.ucare.data.AuthRepository;
import com.example.ucare.databinding.ActivitySplashBinding;
import com.example.ucare.model.AuthUser;
import com.example.ucare.ui.auth.AuthNavigationHelper;

/**
 * Animated UCARE Splash Screen:
 * 1) Scales and fades in the heart-in-hands UCARE logo (0.8 -> 1.0, alpha 0 -> 1),
 * 2) Expands pulsing heartbeat glow rings behind the emblem,
 * 3) Transitions after ~2.5s to the active session's Dashboard or Login Page.
 */
public class SplashActivity extends AppCompatActivity {

    private static final long SPLASH_DELAY_MS = 2500L;

    private ActivitySplashBinding binding;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private AnimatorSet pulseSet;
    private boolean navigated = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        binding = ActivitySplashBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        runSplashSequence();

        handler.postDelayed(this::navigateNext, SPLASH_DELAY_MS);
    }

    private void runSplashSequence() {
        // 1. Scale 0.8 -> 1.0 + Fade 0 -> 1 for logo + wordmark cluster
        binding.splashBrandCluster.setScaleX(0.8f);
        binding.splashBrandCluster.setScaleY(0.8f);
        binding.splashBrandCluster.setAlpha(0f);

        binding.splashBrandCluster.animate()
                .scaleX(1.0f)
                .scaleY(1.0f)
                .alpha(1.0f)
                .setDuration(720L)
                .setInterpolator(new OvershootInterpolator(1.05f))
                .start();

        binding.tvSplashTagline.animate()
                .alpha(1.0f)
                .setStartDelay(380L)
                .setDuration(600L)
                .setInterpolator(new DecelerateInterpolator())
                .start();

        // 2. Heartbeat glow ring pulse behind logo
        pulseSet = new AnimatorSet();
        ObjectAnimator outerX = ObjectAnimator.ofFloat(binding.pulseRingOuter, View.SCALE_X, 0.9f, 1.55f);
        ObjectAnimator outerY = ObjectAnimator.ofFloat(binding.pulseRingOuter, View.SCALE_Y, 0.9f, 1.55f);
        ObjectAnimator outerA = ObjectAnimator.ofFloat(binding.pulseRingOuter, View.ALPHA, 0.65f, 0.0f);
        outerX.setRepeatCount(ObjectAnimator.INFINITE);
        outerY.setRepeatCount(ObjectAnimator.INFINITE);
        outerA.setRepeatCount(ObjectAnimator.INFINITE);

        ObjectAnimator innerX = ObjectAnimator.ofFloat(binding.pulseRingInner, View.SCALE_X, 0.85f, 1.32f);
        ObjectAnimator innerY = ObjectAnimator.ofFloat(binding.pulseRingInner, View.SCALE_Y, 0.85f, 1.32f);
        ObjectAnimator innerA = ObjectAnimator.ofFloat(binding.pulseRingInner, View.ALPHA, 0.75f, 0.0f);
        innerX.setRepeatCount(ObjectAnimator.INFINITE);
        innerY.setRepeatCount(ObjectAnimator.INFINITE);
        innerA.setRepeatCount(ObjectAnimator.INFINITE);
        innerX.setStartDelay(220L);
        innerY.setStartDelay(220L);
        innerA.setStartDelay(220L);

        pulseSet.setDuration(1450L);
        pulseSet.setInterpolator(new DecelerateInterpolator());
        pulseSet.playTogether(outerX, outerY, outerA, innerX, innerY, innerA);
        pulseSet.start();
    }

    private void navigateNext() {
        if (navigated || isFinishing()) {
            return;
        }
        navigated = true;
        AuthUser currentUser = AuthRepository.getInstance(this).getCurrentSession();
        if (currentUser != null) {
            AuthNavigationHelper.routeToRoleDashboard(this, currentUser, true);
        } else {
            AuthNavigationHelper.routeToAuth(this, true);
        }
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        if (pulseSet != null) {
            pulseSet.cancel();
        }
        super.onDestroy();
    }
}
