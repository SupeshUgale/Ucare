package com.example.ucare.data;

import android.content.Context;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.ucare.data.local.UcareDatabaseHelper;
import com.example.ucare.data.local.UcarePreferences;
import com.example.ucare.data.remote.MockableBackendSyncAdapter;
import com.example.ucare.data.remote.UcareApiService;
import com.example.ucare.domain.WellnessScoreCalculator;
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

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Single source of truth for all patient data, exposing reactive LiveData streams
 * backed by SQLite persistence and modular backend sync hooks.
 */
public class UcareRepository {

    private static volatile UcareRepository instance;

    private final UcareDatabaseHelper db;
    private final UcarePreferences prefs;
    private final UcareApiService apiService;

    private final MutableLiveData<PatientProfile> patientProfileLive = new MutableLiveData<>();
    private final MutableLiveData<List<Medication>> medicationsLive = new MutableLiveData<>();
    private final MutableLiveData<List<ExerciseTask>> exercisesLive = new MutableLiveData<>();
    private final MutableLiveData<List<DayExerciseSummary>> weeklyExercisesLive = new MutableLiveData<>();
    private final MutableLiveData<DailyWellnessState> wellnessStateLive = new MutableLiveData<>();
    private final MutableLiveData<List<VitalRecord>> vitalsLive = new MutableLiveData<>();
    private final MutableLiveData<List<NotificationItem>> notificationsLive = new MutableLiveData<>();
    private final MutableLiveData<Integer> unreadNotificationsCountLive = new MutableLiveData<>(0);
    private final MutableLiveData<List<ChatMessage>> aiMessagesLive = new MutableLiveData<>();
    private final MutableLiveData<List<ChatMessage>> doctorMessagesLive = new MutableLiveData<>();
    private final MutableLiveData<List<EmergencyAlertLog>> sosLogsLive = new MutableLiveData<>();
    private final MutableLiveData<Boolean> voiceModeLive = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> largeTextLive = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> reducedMotionLive = new MutableLiveData<>(false);
    private final MutableLiveData<String> activeSpeakingKeyLive = new MutableLiveData<>(null);
    private final MutableLiveData<String> lastSyncPayloadLive = new MutableLiveData<>("");
    private final MutableLiveData<List<ManagedPatient>> managedPatientsLive = new MutableLiveData<>();
    private final MutableLiveData<List<AppointmentSlot>> appointmentsLive = new MutableLiveData<>();
    private final MutableLiveData<List<OcrBillRecord>> ocrBillsLive = new MutableLiveData<>();

    private UcareRepository(Context context) {
        Context appContext = context.getApplicationContext();
        this.db = new UcareDatabaseHelper(appContext);
        this.prefs = new UcarePreferences(appContext);
        this.apiService = new MockableBackendSyncAdapter();
        reloadAll();
    }

    public static UcareRepository getInstance(Context context) {
        if (instance == null) {
            synchronized (UcareRepository.class) {
                if (instance == null) {
                    instance = new UcareRepository(context);
                }
            }
        }
        return instance;
    }

    public void reloadAll() {
        voiceModeLive.setValue(prefs.isVoiceModeEnabled());
        largeTextLive.setValue(prefs.isLargeTextEnabled());
        reducedMotionLive.setValue(prefs.isReducedMotionEnabled());
        patientProfileLive.setValue(db.getPatientProfile());
        refreshMedicationsAndWellness();
        refreshExercisesAndWeeklyChart();
        vitalsLive.setValue(db.getAllVitals());
        refreshNotifications();
        aiMessagesLive.setValue(db.getChatMessages(ChatMessage.Channel.AI_ASSISTANT));
        doctorMessagesLive.setValue(db.getChatMessages(ChatMessage.Channel.DOCTOR));
        sosLogsLive.setValue(db.getSosLogs());
        appointmentsLive.setValue(db.getAllAppointments());
        ocrBillsLive.setValue(db.getOcrBills(null));
        syncPrimaryPatientIntoTriage();
    }

    public LiveData<PatientProfile> getPatientProfile() {
        return patientProfileLive;
    }

    public LiveData<List<Medication>> getMedications() {
        return medicationsLive;
    }

    public LiveData<List<ExerciseTask>> getExercises() {
        return exercisesLive;
    }

    public LiveData<List<DayExerciseSummary>> getWeeklyExercises() {
        return weeklyExercisesLive;
    }

    public LiveData<DailyWellnessState> getWellnessState() {
        return wellnessStateLive;
    }

    public LiveData<List<VitalRecord>> getVitals() {
        return vitalsLive;
    }

    public LiveData<List<NotificationItem>> getNotifications() {
        return notificationsLive;
    }

    public LiveData<Integer> getUnreadNotificationsCount() {
        return unreadNotificationsCountLive;
    }

    public LiveData<List<ChatMessage>> getAiMessages() {
        return aiMessagesLive;
    }

    public LiveData<List<ChatMessage>> getDoctorMessages() {
        return doctorMessagesLive;
    }

    public LiveData<List<EmergencyAlertLog>> getSosLogs() {
        return sosLogsLive;
    }

    public LiveData<Boolean> getVoiceModeEnabled() {
        return voiceModeLive;
    }

    public LiveData<Boolean> getLargeTextEnabled() {
        return largeTextLive;
    }

    public LiveData<Boolean> getReducedMotionEnabled() {
        return reducedMotionLive;
    }

    public LiveData<String> getActiveSpeakingKey() {
        return activeSpeakingKeyLive;
    }

    public LiveData<String> getLastSyncPayload() {
        return lastSyncPayloadLive;
    }

    public LiveData<List<ManagedPatient>> getManagedPatients() {
        return managedPatientsLive;
    }

    public LiveData<List<AppointmentSlot>> getAppointments() {
        return appointmentsLive;
    }

    public LiveData<List<OcrBillRecord>> getOcrBills() {
        return ocrBillsLive;
    }

    public List<OcrBillRecord> getOcrBillsForPatient(String patientId) {
        return db.getOcrBills(patientId);
    }

    public void setVoiceModeEnabled(boolean enabled) {
        prefs.setVoiceModeEnabled(enabled);
        voiceModeLive.setValue(enabled);
    }

    public void setLargeTextEnabled(boolean enabled) {
        prefs.setLargeTextEnabled(enabled);
        largeTextLive.setValue(enabled);
    }

    public void setReducedMotionEnabled(boolean enabled) {
        prefs.setReducedMotionEnabled(enabled);
        reducedMotionLive.setValue(enabled);
    }

    public void setActiveSpeakingKey(String key) {
        activeSpeakingKeyLive.setValue(key);
    }

    public void updateMedicationStatus(long medicationId, Medication.Status newStatus) {
        db.updateMedicationStatus(medicationId, newStatus);
        if (newStatus == Medication.Status.TAKEN && prefs.getConsecutiveMissedDays() >= 2) {
            // Taking a dose revives the tree from the 2-day decay state
            prefs.setConsecutiveMissedDays(0);
        }
        refreshMedicationsAndWellness();
    }

    public void toggleExerciseCompleted(long exerciseId, boolean completed) {
        db.updateExerciseCompleted(exerciseId, completed);
        refreshExercisesAndWeeklyChart();
        refreshWellnessOnly();
    }

    public void markNextPendingExerciseDone() {
        List<ExerciseTask> tasks = db.getAllExercises();
        for (ExerciseTask task : tasks) {
            if (!task.isCompleted()) {
                toggleExerciseCompleted(task.getId(), true);
                return;
            }
        }
        // If all were done, toggle the first one or keep completed
        if (!tasks.isEmpty()) {
            refreshExercisesAndWeeklyChart();
            refreshWellnessOnly();
        }
    }

    public void recordBreathingSessionCompleted() {
        int current = prefs.getBreathingSessionsToday();
        prefs.setBreathingSessionsToday(current + 1);
        db.insertNotification(
                "Breathing Session Completed",
                "Mindfulness breathing updated your Daily Score and nourished your Virtual Tree.",
                currentTimeLabel(),
                NotificationItem.Category.WELLNESS
        );
        refreshNotifications();
        refreshWellnessOnly();
    }

    public void addScannedOcrResult(OcrScanResult result) {
        if (result == null) {
            return;
        }
        addScannedMedicines(result.getMedicines());
        PatientProfile profile = patientProfileLive.getValue();
        String pid = profile != null ? profile.getPatientId() : "UC-20489";
        StringBuilder medsSummary = new StringBuilder();
        for (OcrScanResult.ExtractedMedicine m : result.getMedicines()) {
            if (medsSummary.length() > 0) medsSummary.append(", ");
            medsSummary.append(m.getName()).append(" ").append(m.getDosage());
            if (!m.getLineCost().isEmpty()) {
                medsSummary.append(" (").append(m.getLineCost()).append(")");
            }
        }
        db.insertOcrBill(pid, result.getPharmacyOrClinic(), result.getTotalCost(),
                medsSummary.toString(), "Today, " + currentTimeLabel());
        ocrBillsLive.setValue(db.getOcrBills(null));
    }

    public void sendDoctorNudge(String patientId, String patientName) {
        String now = currentTimeLabel();
        db.updateManagedPatientNudge(patientId, "Nudged at " + now);
        db.insertNotification(
                "Medication Nudge from Dr. Sarah Jenkins",
                "Friendly reminder for " + patientName + " (" + patientId + "): please take your pending scheduled dose today.",
                now,
                NotificationItem.Category.DOCTOR
        );
        refreshNotifications();
        managedPatientsLive.setValue(db.getAllManagedPatients());
    }

    public void assignDoctorPrescriptionAndRoutine(
            String targetPatientId,
            String medicineName,
            String dosage,
            String timingDisplay,
            String instruction,
            String exerciseTitle,
            int exerciseMinutes,
            String exerciseNotes) {

        PatientProfile profile = patientProfileLive.getValue();
        String primaryId = profile != null ? profile.getPatientId() : "UC-20489";

        boolean hasMed = medicineName != null && !medicineName.trim().isEmpty();
        boolean hasEx = exerciseTitle != null && !exerciseTitle.trim().isEmpty();

        if (primaryId.equals(targetPatientId)) {
            if (hasMed) {
                db.insertMedication(
                        medicineName.trim(),
                        dosage == null || dosage.trim().isEmpty() ? "1 Tablet" : dosage.trim(),
                        timingDisplay == null || timingDisplay.trim().isEmpty() ? "08:00 AM" : timingDisplay.trim(),
                        instruction == null || instruction.trim().isEmpty() ? "As prescribed by Dr. Sarah Jenkins" : instruction.trim()
                );
            }
            if (hasEx) {
                db.insertExercise(
                        exerciseTitle.trim(),
                        exerciseNotes == null || exerciseNotes.trim().isEmpty() ? "Assigned by Doctor" : exerciseNotes.trim(),
                        Math.max(5, exerciseMinutes)
                );
            }
            refreshMedicationsAndWellness();
            refreshExercisesAndWeeklyChart();
        } else if (hasMed) {
            db.appendMedSummaryToManagedPatient(targetPatientId, medicineName.trim() + " " + (dosage == null ? "" : dosage.trim()));
        }

        StringBuilder msg = new StringBuilder("Dr. Sarah Jenkins synced ");
        if (hasMed) {
            msg.append(medicineName.trim()).append(" (").append(timingDisplay).append(")");
        }
        if (hasMed && hasEx) msg.append(" & ");
        if (hasEx) {
            msg.append(exerciseTitle.trim()).append(" (").append(exerciseMinutes).append(" mins)");
        }
        msg.append(" to patient app (").append(targetPatientId).append(").");

        db.insertNotification("New Care Plan Synced", msg.toString(), currentTimeLabel(), NotificationItem.Category.DOCTOR);
        db.insertChatMessage(ChatMessage.Channel.DOCTOR, ChatMessage.Sender.ASSISTANT_OR_DOCTOR,
                "Dr. Sarah Jenkins", msg.toString(), currentTimeLabel());
        doctorMessagesLive.setValue(db.getChatMessages(ChatMessage.Channel.DOCTOR));
        refreshNotifications();
        syncPrimaryPatientIntoTriage();
    }

    public void addScannedMedicines(List<OcrScanResult.ExtractedMedicine> medicines) {
        if (medicines == null || medicines.isEmpty()) {
            return;
        }
        for (OcrScanResult.ExtractedMedicine item : medicines) {
            db.insertMedication(item.getName(), item.getDosage(), item.getTiming(), item.getInstruction());
        }
        db.insertNotification(
                "Prescription Imported via OCR",
                "Added " + medicines.size() + " medicine(s) to today's medication schedule.",
                currentTimeLabel(),
                NotificationItem.Category.MEDICATION
        );
        refreshNotifications();
        refreshMedicationsAndWellness();
    }

    public void saveVitalRecord(int systolic, int diastolic, int bloodSugar, String sugarContext,
                                String dateTimeDisplay, long timestampMillis, String notes) {
        long rowId = db.insertVital(systolic, diastolic, bloodSugar, sugarContext, dateTimeDisplay, timestampMillis, notes);
        List<VitalRecord> updated = db.getAllVitals();
        vitalsLive.setValue(updated);

        VitalRecord newlySaved = new VitalRecord(rowId, systolic, diastolic, bloodSugar,
                sugarContext, dateTimeDisplay, timestampMillis, notes);
        PatientProfile profile = patientProfileLive.getValue();
        if (profile != null) {
            apiService.uploadVitalRecord(profile, newlySaved, (ok, msg, json) -> lastSyncPayloadLive.setValue(json));
        }
        if (newlySaved.isElevated()) {
            db.insertNotification(
                    "Elevated Vitals Logged",
                    "Recorded " + newlySaved.getBpFormatted() + " / " + newlySaved.getSugarFormatted()
                            + ". Consider messaging Dr. " + (profile != null ? profile.getDoctorName() : "your doctor") + ".",
                    currentTimeLabel(),
                    NotificationItem.Category.DOCTOR
            );
            refreshNotifications();
        }
    }

    public void sendPatientMessage(ChatMessage.Channel channel, String messageText) {
        String trimmed = messageText == null ? "" : messageText.trim();
        if (trimmed.isEmpty()) {
            return;
        }
        PatientProfile profile = patientProfileLive.getValue();
        String patientName = profile != null ? profile.getFirstName() : "Patient";
        String now = currentTimeLabel();

        db.insertChatMessage(channel, ChatMessage.Sender.PATIENT, patientName, trimmed, now);

        if (channel == ChatMessage.Channel.AI_ASSISTANT) {
            String aiReply = generateContextualAiReply(trimmed);
            db.insertChatMessage(channel, ChatMessage.Sender.ASSISTANT_OR_DOCTOR, "UCARE AI Assistant", aiReply, now);
            aiMessagesLive.setValue(db.getChatMessages(ChatMessage.Channel.AI_ASSISTANT));
        } else {
            String doctorName = profile != null ? profile.getDoctorName() : "Dr. Sarah Jenkins";
            String doctorAck = "Received by " + doctorName + "'s care team (" + now
                    + "). We have attached your current adherence ("
                    + getSafeWellness().getMedicationPercent() + "%) and latest vitals. Start Video Consultation anytime for urgent questions.";
            db.insertChatMessage(channel, ChatMessage.Sender.ASSISTANT_OR_DOCTOR, doctorName, doctorAck, now);
            doctorMessagesLive.setValue(db.getChatMessages(ChatMessage.Channel.DOCTOR));
        }
    }

    public EmergencyAlertLog dispatchEmergencySos() {
        PatientProfile profile = patientProfileLive.getValue();
        if (profile == null) {
            profile = db.getPatientProfile();
        }
        DailyWellnessState wellness = getSafeWellness();
        List<VitalRecord> vitals = vitalsLive.getValue();
        VitalRecord latestVital = (vitals != null && !vitals.isEmpty()) ? vitals.get(0) : null;

        StringBuilder summary = new StringBuilder();
        summary.append(profile.getFullName())
                .append(" (").append(profile.getPatientId()).append(")")
                .append(" | Med Adherence: ").append(wellness.getMedicationPercent()).append("%")
                .append(" (").append(wellness.getTakenMedications()).append("/").append(wellness.getTotalMedications()).append(" taken)");
        if (latestVital != null) {
            summary.append(" | Latest Vitals: ").append(latestVital.getBpFormatted())
                    .append(", Sugar ").append(latestVital.getBloodSugarMgDl()).append(" mg/dL");
        }

        String nowLabel = new SimpleDateFormat("MMM d, hh:mm:ss a", Locale.getDefault()).format(new Date());
        String doctorTarget = profile.getDoctorName() + " (" + profile.getDoctorPhone() + ")";
        String caregiverTarget = profile.getCaregiverName() + " (" + profile.getCaregiverPhone() + ")";

        long logId = db.insertSosLog(
                profile.getPatientId(),
                profile.getEmergencyNumber(),
                doctorTarget,
                caregiverTarget,
                summary.toString(),
                nowLabel
        );

        EmergencyAlertLog log = new EmergencyAlertLog(
                logId,
                profile.getPatientId(),
                profile.getEmergencyNumber(),
                doctorTarget,
                caregiverTarget,
                summary.toString(),
                nowLabel
        );

        db.insertNotification(
                "SOS Emergency Alert Sent",
                "Dialed " + profile.getEmergencyNumber() + " and alerted " + profile.getDoctorName()
                        + " & " + profile.getCaregiverName() + " with live patient status.",
                currentTimeLabel(),
                NotificationItem.Category.SOS_ALERT
        );

        apiService.dispatchEmergencySos(log, (ok, msg, json) -> lastSyncPayloadLive.setValue(json));
        sosLogsLive.setValue(db.getSosLogs());
        refreshNotifications();
        syncPrimaryPatientIntoTriage();
        return log;
    }

    public void markAllNotificationsRead() {
        db.markAllNotificationsRead();
        refreshNotifications();
    }

    public void setStreakDaysForDemo(int days) {
        prefs.setStreakDays(days);
        refreshWellnessOnly();
    }

    public void setConsecutiveMissedDaysForDemo(int missedDays) {
        prefs.setConsecutiveMissedDays(missedDays);
        refreshWellnessOnly();
    }

    public void syncNow() {
        PatientProfile profile = patientProfileLive.getValue();
        if (profile == null) {
            profile = db.getPatientProfile();
        }
        apiService.syncDailyWellness(profile, getSafeWellness(), (ok, msg, json) -> {
            prefs.setLastSyncTime(currentTimeLabel());
            lastSyncPayloadLive.setValue(json);
        });
    }

    private void refreshMedicationsAndWellness() {
        List<Medication> meds = db.getAllMedications();
        medicationsLive.setValue(meds);
        refreshWellnessOnly();
        syncPrimaryPatientIntoTriage();
    }

    private void refreshExercisesAndWeeklyChart() {
        List<ExerciseTask> tasks = db.getAllExercises();
        exercisesLive.setValue(tasks);

        int completedCount = 0;
        for (ExerciseTask t : tasks) {
            if (t.isCompleted()) {
                completedCount++;
            }
        }
        int todayPct = tasks.isEmpty() ? 0 : (int) Math.round((completedCount * 100.0) / tasks.size());
        db.updateTodayExerciseHistory(UcareDatabaseHelper.getTodayMonSunIndex(), todayPct);
        weeklyExercisesLive.setValue(db.getWeeklyExerciseSummaries());
    }

    private void syncPrimaryPatientIntoTriage() {
        PatientProfile profile = patientProfileLive.getValue();
        if (profile == null) {
            profile = db.getPatientProfile();
        }
        DailyWellnessState wellness = getSafeWellness();
        List<Medication> meds = medicationsLive.getValue();
        List<VitalRecord> vitals = vitalsLive.getValue();
        List<EmergencyAlertLog> sosLogs = sosLogsLive.getValue();

        StringBuilder medNames = new StringBuilder();
        if (meds != null) {
            for (Medication m : meds) {
                if (medNames.length() > 0) medNames.append(", ");
                medNames.append(m.getName()).append(" ").append(m.getDosage().split("•")[0].trim());
            }
        }
        String vitalsSummary = "BP 126/80 mmHg • Sugar 118 mg/dL";
        if (vitals != null && !vitals.isEmpty()) {
            VitalRecord latest = vitals.get(0);
            vitalsSummary = "BP " + latest.getBpFormatted() + " • Sugar " + latest.getBloodSugarMgDl() + " mg/dL";
        }
        boolean hasSos = sosLogs != null && !sosLogs.isEmpty();

        db.updateManagedPatientMetrics(
                profile.getPatientId(),
                profile.getFullName(),
                profile.getAge(),
                profile.getBmi(),
                wellness.getMedicationPercent(),
                wellness.getConsecutiveMissedDays(),
                hasSos,
                medNames.toString(),
                vitalsSummary
        );
        managedPatientsLive.setValue(db.getAllManagedPatients());
    }

    private void refreshWellnessOnly() {
        List<Medication> meds = medicationsLive.getValue();
        if (meds == null) {
            meds = db.getAllMedications();
        }
        List<ExerciseTask> exercises = exercisesLive.getValue();
        if (exercises == null) {
            exercises = db.getAllExercises();
        }

        DailyWellnessState state = WellnessScoreCalculator.compute(
                meds,
                exercises,
                prefs.getBreathingSessionsToday(),
                1,
                prefs.getStreakDays(),
                prefs.getConsecutiveMissedDays()
        );
        wellnessStateLive.setValue(state);
    }

    private void refreshNotifications() {
        List<NotificationItem> list = db.getAllNotifications();
        notificationsLive.setValue(list);
        int unread = 0;
        for (NotificationItem item : list) {
            if (!item.isRead()) {
                unread++;
            }
        }
        unreadNotificationsCountLive.setValue(unread);
    }

    private DailyWellnessState getSafeWellness() {
        DailyWellnessState current = wellnessStateLive.getValue();
        if (current != null) {
            return current;
        }
        refreshWellnessOnly();
        return wellnessStateLive.getValue();
    }

    private String generateContextualAiReply(String query) {
        String lower = query.toLowerCase(Locale.US);
        DailyWellnessState state = getSafeWellness();
        List<VitalRecord> vitals = vitalsLive.getValue();
        VitalRecord latestVital = (vitals != null && !vitals.isEmpty()) ? vitals.get(0) : null;

        if (lower.contains("score") || lower.contains("tree") || lower.contains("wellness")) {
            return String.format(Locale.US,
                    "Your Daily Score is %d%% (Tree Stage: %s). Breakdown: 50%% Meds (%d%%), 30%% Exercise (%d%%), 20%% Breathing (%d%%), plus +%d streak bonus.",
                    state.getDailyScore(), state.getTreeStage().getTitle(),
                    state.getMedicationPercent(), state.getExercisePercent(),
                    state.getBreathingPercent(), state.getStreakBonus());
        }
        if (lower.contains("medicine") || lower.contains("dose") || lower.contains("pill") || lower.contains("metformin")) {
            return "You have taken " + state.getTakenMedications() + " of " + state.getTotalMedications()
                    + " doses today (" + state.getMedicationPercent() + "%). Always take Metformin after meals to prevent stomach upset, and tap the speaker icon on any medicine card to hear instructions aloud.";
        }
        if (lower.contains("bp") || lower.contains("pressure") || lower.contains("sugar") || lower.contains("vital")) {
            if (latestVital != null) {
                return "Your latest recorded vitals (" + latestVital.getRecordedDateTime() + ") are BP "
                        + latestVital.getBpFormatted() + " and Blood Sugar " + latestVital.getSugarFormatted()
                        + ". You can log a fresh reading anytime via Log Vitals on the Home tab.";
            }
            return "No vitals are logged yet today. Tap Log Vitals on the Home dashboard to record your blood pressure and blood sugar.";
        }
        if (lower.contains("dizzy") || lower.contains("chest") || lower.contains("pain") || lower.contains("emergency")) {
            return "If you feel dizzy, breathless, or have chest pain, please tap the red SOS button at the bottom right immediately to dial 102 and alert Dr. Sarah Jenkins and Maya.";
        }
        return "I'm here to help with your daily schedule! Today your medication adherence is "
                + state.getMedicationPercent() + "% and your exercise completion is "
                + state.getExercisePercent() + "%. Ask about your medicines, vitals, breathing exercises, or Virtual Tree score.";
    }

    private static String currentTimeLabel() {
        return new SimpleDateFormat("hh:mm a", Locale.getDefault()).format(new Date());
    }
}
