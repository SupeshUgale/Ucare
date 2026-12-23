package com.example.ucare.data.remote;

import com.example.ucare.model.DailyWellnessState;
import com.example.ucare.model.EmergencyAlertLog;
import com.example.ucare.model.PatientProfile;
import com.example.ucare.model.VitalRecord;

/**
 * Clean REST API / Firebase Firestore adapter contract so local UCARE state
 * can synchronize seamlessly with a cloud healthcare backend.
 */
public interface UcareApiService {

    interface SyncCallback {
        void onSyncCompleted(boolean success, String statusMessage, String jsonPayloadPreview);
    }

    void syncDailyWellness(PatientProfile profile, DailyWellnessState state, SyncCallback callback);

    void uploadVitalRecord(PatientProfile profile, VitalRecord record, SyncCallback callback);

    void dispatchEmergencySos(EmergencyAlertLog alertLog, SyncCallback callback);
}
