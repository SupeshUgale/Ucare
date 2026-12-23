package com.example.ucare.ui.auth;

import android.app.Activity;
import android.content.Intent;

import com.example.ucare.MainActivity;
import com.example.ucare.R;
import com.example.ucare.model.AuthUser;
import com.example.ucare.model.UserRole;
import com.example.ucare.ui.doctor.DoctorMainActivity;
import com.example.ucare.ui.role.RoleDashboardActivity;

/**
 * Central router directing authenticated users to their role-specific UCARE dashboard.
 */
public final class AuthNavigationHelper {

    private AuthNavigationHelper() {
    }

    public static void routeToRoleDashboard(Activity activity, AuthUser user, boolean slideUpTransition) {
        Intent intent;
        if (user != null && user.getRole() == UserRole.DOCTOR) {
            intent = new Intent(activity, DoctorMainActivity.class);
            intent.putExtra(DoctorMainActivity.EXTRA_DOCTOR_NAME, user.getFullName());
            intent.putExtra(DoctorMainActivity.EXTRA_DOCTOR_UID, user.getUid());
        } else if (user != null && user.getRole() == UserRole.CAREGIVER) {
            intent = new Intent(activity, RoleDashboardActivity.class);
            intent.putExtra(RoleDashboardActivity.EXTRA_ROLE, user.getRole().name());
            intent.putExtra(RoleDashboardActivity.EXTRA_NAME, user.getFullName());
            intent.putExtra(RoleDashboardActivity.EXTRA_UID, user.getUid());
            intent.putExtra(RoleDashboardActivity.EXTRA_PAIRING_CODE, user.getPairingCode());
        } else {
            intent = new Intent(activity, MainActivity.class);
        }
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        activity.startActivity(intent);
        if (slideUpTransition) {
            activity.overridePendingTransition(R.anim.slide_up_enter, R.anim.slide_up_fade_out);
        }
        activity.finish();
    }

    public static void routeToAuth(Activity activity, boolean slideUpTransition) {
        Intent intent = new Intent(activity, AuthActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        activity.startActivity(intent);
        if (slideUpTransition) {
            activity.overridePendingTransition(R.anim.slide_up_enter, R.anim.slide_up_fade_out);
        }
        activity.finish();
    }
}
