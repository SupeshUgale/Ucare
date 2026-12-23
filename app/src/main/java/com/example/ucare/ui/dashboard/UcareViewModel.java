package com.example.ucare.ui.dashboard;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.ucare.data.UcareRepository;
import com.example.ucare.model.AppointmentSlot;
import com.example.ucare.model.ChatMessage;
import com.example.ucare.model.DailyWellnessState;
import com.example.ucare.model.DayExerciseSummary;
import com.example.ucare.model.EmergencyAlertLog;
import com.example.ucare.model.ExerciseTask;
import com.example.ucare.model.ManagedPatient;
import com.example.ucare.model.Medication;
import com.example.ucare.model.NotificationItem;
import com.example.ucare.model.OcrBillRecord;
import com.example.ucare.model.OcrScanResult;
import com.example.ucare.model.PatientProfile;
import com.example.ucare.model.VitalRecord;

import java.util.List;

/**
 * Shared ViewModel connecting all 5 UCARE tabs and modal dialogs to the reactive repository.
 */
public class UcareViewModel extends AndroidViewModel {

    private final UcareRepository repository;

    public UcareViewModel(@NonNull Application application) {
        super(application);
        this.repository = UcareRepository.getInstance(application);
    }

    public LiveData<PatientProfile> getPatientProfile() {
        return repository.getPatientProfile();
    }

    public LiveData<List<Medication>> getMedications() {
        return repository.getMedications();
    }

    public LiveData<List<ExerciseTask>> getExercises() {
        return repository.getExercises();
    }

    public LiveData<List<DayExerciseSummary>> getWeeklyExercises() {
        return repository.getWeeklyExercises();
    }

    public LiveData<DailyWellnessState> getWellnessState() {
        return repository.getWellnessState();
    }

    public LiveData<List<VitalRecord>> getVitals() {
        return repository.getVitals();
    }

    public LiveData<List<NotificationItem>> getNotifications() {
        return repository.getNotifications();
    }

    public LiveData<Integer> getUnreadNotificationsCount() {
        return repository.getUnreadNotificationsCount();
    }

    public LiveData<List<ChatMessage>> getAiMessages() {
        return repository.getAiMessages();
    }

    public LiveData<List<ChatMessage>> getDoctorMessages() {
        return repository.getDoctorMessages();
    }

    public LiveData<List<EmergencyAlertLog>> getSosLogs() {
        return repository.getSosLogs();
    }

    public LiveData<Boolean> getVoiceModeEnabled() {
        return repository.getVoiceModeEnabled();
    }

    public LiveData<Boolean> getLargeTextEnabled() {
        return repository.getLargeTextEnabled();
    }

    public LiveData<Boolean> getReducedMotionEnabled() {
        return repository.getReducedMotionEnabled();
    }

    public LiveData<String> getActiveSpeakingKey() {
        return repository.getActiveSpeakingKey();
    }

    public LiveData<String> getLastSyncPayload() {
        return repository.getLastSyncPayload();
    }

    public LiveData<List<ManagedPatient>> getManagedPatients() {
        return repository.getManagedPatients();
    }

    public LiveData<List<AppointmentSlot>> getAppointments() {
        return repository.getAppointments();
    }

    public LiveData<List<OcrBillRecord>> getOcrBills() {
        return repository.getOcrBills();
    }

    public List<OcrBillRecord> getOcrBillsForPatient(String patientId) {
        return repository.getOcrBillsForPatient(patientId);
    }

    public void addScannedOcrResult(OcrScanResult result) {
        repository.addScannedOcrResult(result);
    }

    public void sendDoctorNudge(String patientId, String patientName) {
        repository.sendDoctorNudge(patientId, patientName);
    }

    public void assignDoctorPrescriptionAndRoutine(
            String targetPatientId, String medicineName, String dosage,
            String timingDisplay, String instruction, String exerciseTitle,
            int exerciseMinutes, String exerciseNotes) {
        repository.assignDoctorPrescriptionAndRoutine(
                targetPatientId, medicineName, dosage, timingDisplay,
                instruction, exerciseTitle, exerciseMinutes, exerciseNotes);
    }

    public void setVoiceModeEnabled(boolean enabled) {
        repository.setVoiceModeEnabled(enabled);
    }

    public void setLargeTextEnabled(boolean enabled) {
        repository.setLargeTextEnabled(enabled);
    }

    public void setReducedMotionEnabled(boolean enabled) {
        repository.setReducedMotionEnabled(enabled);
    }

    public void setActiveSpeakingKey(String key) {
        repository.setActiveSpeakingKey(key);
    }

    public void updateMedicationStatus(long id, Medication.Status status) {
        repository.updateMedicationStatus(id, status);
    }

    public void toggleExerciseCompleted(long id, boolean completed) {
        repository.toggleExerciseCompleted(id, completed);
    }

    public void markNextPendingExerciseDone() {
        repository.markNextPendingExerciseDone();
    }

    public void recordBreathingSessionCompleted() {
        repository.recordBreathingSessionCompleted();
    }

    public void addScannedMedicines(List<OcrScanResult.ExtractedMedicine> medicines) {
        repository.addScannedMedicines(medicines);
    }

    public void saveVitalRecord(int systolic, int diastolic, int bloodSugar, String sugarContext,
                                String dateTimeDisplay, long timestampMillis, String notes) {
        repository.saveVitalRecord(systolic, diastolic, bloodSugar, sugarContext, dateTimeDisplay, timestampMillis, notes);
    }

    public void sendPatientMessage(ChatMessage.Channel channel, String messageText) {
        repository.sendPatientMessage(channel, messageText);
    }

    public EmergencyAlertLog dispatchEmergencySos() {
        return repository.dispatchEmergencySos();
    }

    public void markAllNotificationsRead() {
        repository.markAllNotificationsRead();
    }

    public void setStreakDaysForDemo(int days) {
        repository.setStreakDaysForDemo(days);
    }

    public void setConsecutiveMissedDaysForDemo(int missedDays) {
        repository.setConsecutiveMissedDaysForDemo(missedDays);
    }

    public void syncNow() {
        repository.syncNow();
    }
}
