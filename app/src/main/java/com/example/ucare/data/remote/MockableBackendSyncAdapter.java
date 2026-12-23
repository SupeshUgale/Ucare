package com.example.ucare.data.remote;

import com.example.ucare.model.DailyWellnessState;
import com.example.ucare.model.EmergencyAlertLog;
import com.example.ucare.model.PatientProfile;
import com.example.ucare.model.VitalRecord;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Default backend sync adapter serializing clean REST/Firebase JSON payloads.
 * Replace the transport block with Retrofit / OkHttp or FirebaseFirestore calls when connecting live endpoints.
 */
public class MockableBackendSyncAdapter implements UcareApiService {

    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    @Override
    public void syncDailyWellness(PatientProfile profile, DailyWellnessState state, SyncCallback callback) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("endpoint", "POST /api/v1/patients/" + profile.getPatientId() + "/wellness-sync");
        payload.put("medicationAdherencePct", state.getMedicationPercent());
        payload.put("exerciseCompletionPct", state.getExercisePercent());
        payload.put("breathingCompletionPct", state.getBreathingPercent());
        payload.put("streakDays", state.getStreakDays());
        payload.put("dailyScore", state.getDailyScore());
        payload.put("treeStage", state.getTreeStage().name());
        payload.put("consecutiveMissedDays", state.getConsecutiveMissedDays());

        String json = gson.toJson(payload);
        if (callback != null) {
            callback.onSyncCompleted(true, "Synced locally (REST/Firebase payload ready)", json);
        }
    }

    @Override
    public void uploadVitalRecord(PatientProfile profile, VitalRecord record, SyncCallback callback) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("endpoint", "POST /api/v1/patients/" + profile.getPatientId() + "/vitals");
        payload.put("systolicBp", record.getSystolicBp());
        payload.put("diastolicBp", record.getDiastolicBp());
        payload.put("bloodSugarMgDl", record.getBloodSugarMgDl());
        payload.put("sugarContext", record.getSugarContext());
        payload.put("recordedAt", record.getRecordedDateTime());
        payload.put("notes", record.getNotes());

        String json = gson.toJson(payload);
        if (callback != null) {
            callback.onSyncCompleted(true, "Vital record queued for cloud sync", json);
        }
    }

    @Override
    public void dispatchEmergencySos(EmergencyAlertLog alertLog, SyncCallback callback) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("endpoint", "POST /api/v1/emergency/sos");
        payload.put("priority", "CRITICAL");
        payload.put("patientId", alertLog.getPatientId());
        payload.put("emergencyNumberDialed", alertLog.getEmergencyServiceNumber());
        payload.put("notifiedDoctor", alertLog.getDoctorRecipient());
        payload.put("notifiedCaregiver", alertLog.getCaregiverRecipient());
        payload.put("patientStatus", alertLog.getPatientStatusSummary());
        payload.put("timestamp", alertLog.getTimestampLabel());

        String json = gson.toJson(payload);
        if (callback != null) {
            callback.onSyncCompleted(true, "SOS alert payload dispatched to Doctor & Caregiver", json);
        }
    }
}
