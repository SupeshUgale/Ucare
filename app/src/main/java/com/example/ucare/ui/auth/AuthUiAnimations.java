package com.example.ucare.ui.auth;

import android.view.View;

import com.example.ucare.ui.anim.UcareMotion;

/**
 * Auth animation facade delegating to UcareMotion so reduced-motion preferences apply everywhere.
 */
public final class AuthUiAnimations {

    private AuthUiAnimations() {
    }

    public static void shakeView(View view) {
        UcareMotion.shakeError(view);
    }

    public static void attachTactileScale(View view) {
        UcareMotion.attachPressFeedback(view);
    }

    public static void runStaggeredEntrance(View... views) {
        UcareMotion.animateStaggeredEntrance(views);
    }

    public static void popInView(View view) {
        UcareMotion.popBadge(view);
    }
}
