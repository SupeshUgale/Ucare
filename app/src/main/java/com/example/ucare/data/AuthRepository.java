package com.example.ucare.data;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;

import com.example.ucare.data.local.UcareDatabaseHelper;
import com.example.ucare.data.remote.UcareAuthService;
import com.example.ucare.domain.AuthValidator;
import com.example.ucare.model.AuthUser;
import com.example.ucare.model.UserRole;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * Persisted Email/Password authentication repository with SHA-256 credential hashing,
 * session token persistence, duplicate-email protection, and patient profile synchronization.
 */
public class AuthRepository implements UcareAuthService {

    private static final String AUTH_PREFS = "ucare_auth_session";
    private static final String KEY_USERS_JSON = "registered_users_json";
    private static final String KEY_CURRENT_EMAIL = "current_session_email";
    private static final String KEY_SESSION_TOKEN = "current_session_token";

    private static volatile AuthRepository instance;

    private final Context appContext;
    private final SharedPreferences prefs;
    private final Gson gson = new Gson();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private AuthRepository(Context context) {
        this.appContext = context.getApplicationContext();
        this.prefs = appContext.getSharedPreferences(AUTH_PREFS, Context.MODE_PRIVATE);
        seedDefaultAccountsIfNeeded();
    }

    public static AuthRepository getInstance(Context context) {
        if (instance == null) {
            synchronized (AuthRepository.class) {
                if (instance == null) {
                    instance = new AuthRepository(context);
                }
            }
        }
        return instance;
    }

    private void seedDefaultAccountsIfNeeded() {
        Map<String, AuthUser> users = loadUsersMap();
        if (!users.isEmpty()) {
            return;
        }
        // Seed ready-to-test role accounts alongside open Sign Up registration
        users.put("arthur@ucare.health", new AuthUser(
                "UC-20489",
                "Arthur Vance",
                "arthur@ucare.health",
                hashPassword("Ucare2026"),
                UserRole.PATIENT,
                68,
                172.0,
                73.0,
                AuthValidator.calculateBmi(172.0, 73.0),
                "482910",
                "jwt_demo_patient_token"
        ));
        users.put("sarah.jenkins@ucare.health", new AuthUser(
                "DOC-8812",
                "Dr. Sarah Jenkins",
                "sarah.jenkins@ucare.health",
                hashPassword("Doctor2026"),
                UserRole.DOCTOR,
                42,
                0,
                0,
                0,
                "",
                "jwt_demo_doctor_token"
        ));
        users.put("maya@ucare.health", new AuthUser(
                "CG-5104",
                "Maya Vance",
                "maya@ucare.health",
                hashPassword("Care2026"),
                UserRole.CAREGIVER,
                39,
                0,
                0,
                0,
                "482910",
                "jwt_demo_caregiver_token"
        ));
        saveUsersMap(users);
    }

    @Override
    public void signIn(String email, String password, UserRole selectedRole, AuthCallback callback) {
        String normalizedEmail = normalizeEmail(email);
        String passHash = hashPassword(password == null ? "" : password);

        // Simulated realistic network latency for spinner feedback
        mainHandler.postDelayed(() -> {
            Map<String, AuthUser> users = loadUsersMap();
            AuthUser existing = users.get(normalizedEmail);
            if (existing == null || !existing.getPasswordHash().equals(passHash)) {
                if (callback != null) {
                    callback.onError("Invalid email or password");
                }
                return;
            }
            if (selectedRole != null && existing.getRole() != selectedRole) {
                if (callback != null) {
                    callback.onError("This account is registered as " + existing.getRole().getDisplayName()
                            + ". Switch role pill or sign in as " + existing.getRole().getDisplayName() + ".");
                }
                return;
            }

            String freshToken = "ucare_jwt_" + UUID.randomUUID().toString().replace("-", "");
            AuthUser authenticated = new AuthUser(
                    existing.getUid(),
                    existing.getFullName(),
                    existing.getEmail(),
                    existing.getPasswordHash(),
                    existing.getRole(),
                    existing.getAge(),
                    existing.getHeightCm(),
                    existing.getWeightKg(),
                    existing.getBmi(),
                    existing.getPairingCode(),
                    freshToken
            );
            users.put(normalizedEmail, authenticated);
            saveUsersMap(users);
            persistSession(normalizedEmail, freshToken);
            syncUserToLocalProfile(authenticated);

            if (callback != null) {
                callback.onSuccess(authenticated);
            }
        }, 550L);
    }

    @Override
    public void signUp(String fullName, String email, String password, UserRole role,
                       int age, double heightCm, double weightKg, String pairingCode,
                       AuthCallback callback) {
        String normalizedEmail = normalizeEmail(email);
        String cleanName = fullName == null ? "" : fullName.trim();

        mainHandler.postDelayed(() -> {
            Map<String, AuthUser> users = loadUsersMap();
            if (users.containsKey(normalizedEmail)) {
                if (callback != null) {
                    callback.onError("Email already in use");
                }
                return;
            }

            UserRole finalRole = role == null ? UserRole.PATIENT : role;
            int safeAge = age > 0 ? age : (finalRole == UserRole.PATIENT ? 65 : 38);
            double bmi = finalRole == UserRole.PATIENT
                    ? AuthValidator.calculateBmi(heightCm, weightKg)
                    : 0.0;

            String prefix = finalRole == UserRole.DOCTOR ? "DOC-" : (finalRole == UserRole.CAREGIVER ? "CG-" : "UC-");
            String uid = prefix + (10000 + Math.abs(normalizedEmail.hashCode() % 89999));
            String token = "ucare_jwt_" + UUID.randomUUID().toString().replace("-", "");

            AuthUser newUser = new AuthUser(
                    uid,
                    cleanName,
                    normalizedEmail,
                    hashPassword(password),
                    finalRole,
                    safeAge,
                    heightCm,
                    weightKg,
                    bmi,
                    pairingCode == null ? "" : pairingCode.trim(),
                    token
            );

            users.put(normalizedEmail, newUser);
            saveUsersMap(users);
            persistSession(normalizedEmail, token);
            syncUserToLocalProfile(newUser);

            if (callback != null) {
                callback.onSuccess(newUser);
            }
        }, 650L);
    }

    @Override
    public void sendPasswordReset(String email, ResetCallback callback) {
        String normalized = normalizeEmail(email);
        mainHandler.postDelayed(() -> {
            if (!AuthValidator.isValidEmail(normalized)) {
                if (callback != null) {
                    callback.onResult(false, "Please enter a valid email address.");
                }
                return;
            }
            Map<String, AuthUser> users = loadUsersMap();
            if (!users.containsKey(normalized)) {
                if (callback != null) {
                    callback.onResult(false, "No UCARE account found for " + normalized + ".");
                }
                return;
            }
            if (callback != null) {
                callback.onResult(true, "Password reset instructions sent to " + normalized + ".");
            }
        }, 500L);
    }

    @Override
    public AuthUser getCurrentSession() {
        String email = prefs.getString(KEY_CURRENT_EMAIL, null);
        String token = prefs.getString(KEY_SESSION_TOKEN, null);
        if (email == null || token == null || token.trim().isEmpty()) {
            return null;
        }
        return loadUsersMap().get(email);
    }

    @Override
    public boolean isSignedIn() {
        return getCurrentSession() != null;
    }

    @Override
    public void signOut() {
        prefs.edit()
                .remove(KEY_CURRENT_EMAIL)
                .remove(KEY_SESSION_TOKEN)
                .apply();
    }

    private void syncUserToLocalProfile(AuthUser user) {
        if (user.getRole() == UserRole.PATIENT) {
            UcareDatabaseHelper db = new UcareDatabaseHelper(appContext);
            db.updatePatientIdentityAndMetrics(
                    user.getFullName(),
                    user.getUid(),
                    user.getAge(),
                    user.getHeightCm(),
                    user.getWeightKg(),
                    user.getBmi()
            );
            UcareRepository.getInstance(appContext).reloadAll();
        }
    }

    private void persistSession(String email, String token) {
        prefs.edit()
                .putString(KEY_CURRENT_EMAIL, email)
                .putString(KEY_SESSION_TOKEN, token)
                .apply();
    }

    private Map<String, AuthUser> loadUsersMap() {
        String json = prefs.getString(KEY_USERS_JSON, null);
        if (json == null || json.trim().isEmpty()) {
            return new LinkedHashMap<>();
        }
        Type type = new TypeToken<LinkedHashMap<String, AuthUser>>() {}.getType();
        Map<String, AuthUser> parsed = gson.fromJson(json, type);
        return parsed == null ? new LinkedHashMap<>() : parsed;
    }

    private void saveUsersMap(Map<String, AuthUser> users) {
        prefs.edit().putString(KEY_USERS_JSON, gson.toJson(users)).apply();
    }

    private static String normalizeEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.US);
    }

    private static String hashPassword(String raw) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(("ucare_salt_" + raw).getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : digest) {
                hex.append(String.format(Locale.US, "%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            return String.valueOf(raw.hashCode());
        }
    }
}
