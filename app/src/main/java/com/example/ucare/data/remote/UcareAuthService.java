package com.example.ucare.data.remote;

import com.example.ucare.model.AuthUser;
import com.example.ucare.model.UserRole;

/**
 * Modular authentication service contract designed for seamless swap between local persisted
 * JWT/session authentication and Firebase Auth / REST API endpoints.
 */
public interface UcareAuthService {

    interface AuthCallback {
        void onSuccess(AuthUser user);

        void onError(String message);
    }

    interface ResetCallback {
        void onResult(boolean success, String message);
    }

    void signIn(String email, String password, UserRole selectedRole, AuthCallback callback);

    void signUp(String fullName, String email, String password, UserRole role,
                int age, double heightCm, double weightKg, String pairingCode,
                AuthCallback callback);

    void sendPasswordReset(String email, ResetCallback callback);

    AuthUser getCurrentSession();

    boolean isSignedIn();

    void signOut();
}
