package com.example.ucare.data.local;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.ucare.domain.TriageRiskCalculator;
import com.example.ucare.model.AppointmentSlot;
import com.example.ucare.model.ChatMessage;
import com.example.ucare.model.DayExerciseSummary;
import com.example.ucare.model.EmergencyAlertLog;
import com.example.ucare.model.ExerciseTask;
import com.example.ucare.model.ManagedPatient;
import com.example.ucare.model.Medication;
import com.example.ucare.model.NotificationItem;
import com.example.ucare.model.OcrBillRecord;
import com.example.ucare.model.PatientProfile;
import com.example.ucare.model.TriageRiskLevel;
import com.example.ucare.model.VitalRecord;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

/**
 * Local SQLite database storing patient medications, exercises, weekly chart history,
 * vitals logs, chat threads, notifications, SOS emergency audit logs, OCR bills,
 * Doctor triage patients, and video appointments.
 */
public class UcareDatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "ucare_patient.db";
    private static final int DATABASE_VERSION = 3;

    public UcareDatabaseHelper(Context context) {
        super(context.getApplicationContext(), DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE medications (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "name TEXT NOT NULL," +
                "dosage TEXT NOT NULL," +
                "timing_display TEXT NOT NULL," +
                "instruction TEXT NOT NULL," +
                "sort_order INTEGER NOT NULL," +
                "status TEXT NOT NULL," +
                "updated_at INTEGER NOT NULL)");

        db.execSQL("CREATE TABLE exercises (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "title TEXT NOT NULL," +
                "subtitle TEXT NOT NULL," +
                "duration_minutes INTEGER NOT NULL," +
                "completed INTEGER NOT NULL)");

        db.execSQL("CREATE TABLE weekly_exercise_history (" +
                "day_index INTEGER PRIMARY KEY," +
                "day_label TEXT NOT NULL," +
                "completion_percent INTEGER NOT NULL)");

        db.execSQL("CREATE TABLE vitals (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "systolic INTEGER NOT NULL," +
                "diastolic INTEGER NOT NULL," +
                "blood_sugar INTEGER NOT NULL," +
                "sugar_context TEXT NOT NULL," +
                "recorded_datetime TEXT NOT NULL," +
                "timestamp_millis INTEGER NOT NULL," +
                "notes TEXT)");

        db.execSQL("CREATE TABLE notifications (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "title TEXT NOT NULL," +
                "message TEXT NOT NULL," +
                "time_label TEXT NOT NULL," +
                "category TEXT NOT NULL," +
                "is_read INTEGER NOT NULL)");

        db.execSQL("CREATE TABLE chat_messages (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "channel TEXT NOT NULL," +
                "sender TEXT NOT NULL," +
                "sender_name TEXT NOT NULL," +
                "content TEXT NOT NULL," +
                "time_label TEXT NOT NULL)");

        db.execSQL("CREATE TABLE sos_logs (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "patient_id TEXT NOT NULL," +
                "emergency_number TEXT NOT NULL," +
                "doctor_recipient TEXT NOT NULL," +
                "caregiver_recipient TEXT NOT NULL," +
                "status_summary TEXT NOT NULL," +
                "timestamp_label TEXT NOT NULL)");

        db.execSQL("CREATE TABLE patient_profile (" +
                "id INTEGER PRIMARY KEY," +
                "full_name TEXT NOT NULL," +
                "patient_id TEXT NOT NULL," +
                "age INTEGER NOT NULL," +
                "blood_group TEXT NOT NULL," +
                "primary_condition TEXT NOT NULL," +
                "doctor_name TEXT NOT NULL," +
                "doctor_specialty TEXT NOT NULL," +
                "doctor_phone TEXT NOT NULL," +
                "caregiver_name TEXT NOT NULL," +
                "caregiver_relation TEXT NOT NULL," +
                "caregiver_phone TEXT NOT NULL," +
                "emergency_number TEXT NOT NULL," +
                "height_cm REAL NOT NULL DEFAULT 172.0," +
                "weight_kg REAL NOT NULL DEFAULT 73.0," +
                "bmi REAL NOT NULL DEFAULT 24.7)");

        db.execSQL("CREATE TABLE managed_patients (" +
                "patient_id TEXT PRIMARY KEY," +
                "full_name TEXT NOT NULL," +
                "age INTEGER NOT NULL," +
                "gender TEXT NOT NULL," +
                "blood_group TEXT NOT NULL," +
                "bmi REAL NOT NULL," +
                "phone TEXT NOT NULL," +
                "primary_condition TEXT NOT NULL," +
                "adherence_percent INTEGER NOT NULL," +
                "consecutive_missed_days INTEGER NOT NULL," +
                "sos_triggered INTEGER NOT NULL," +
                "active_med_summary TEXT NOT NULL," +
                "latest_vitals_summary TEXT NOT NULL," +
                "last_nudged_label TEXT)");

        db.execSQL("CREATE TABLE appointments (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "patient_id TEXT NOT NULL," +
                "patient_name TEXT NOT NULL," +
                "time_slot TEXT NOT NULL," +
                "reason TEXT NOT NULL," +
                "status TEXT NOT NULL," +
                "risk_level TEXT NOT NULL," +
                "caregiver_joined INTEGER NOT NULL)");

        db.execSQL("CREATE TABLE ocr_bills (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "patient_id TEXT NOT NULL," +
                "pharmacy_or_clinic TEXT NOT NULL," +
                "total_cost TEXT NOT NULL," +
                "medicines_summary TEXT NOT NULL," +
                "scanned_at_label TEXT NOT NULL)");

        seedInitialData(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS medications");
        db.execSQL("DROP TABLE IF EXISTS exercises");
        db.execSQL("DROP TABLE IF EXISTS weekly_exercise_history");
        db.execSQL("DROP TABLE IF EXISTS vitals");
        db.execSQL("DROP TABLE IF EXISTS notifications");
        db.execSQL("DROP TABLE IF EXISTS chat_messages");
        db.execSQL("DROP TABLE IF EXISTS sos_logs");
        db.execSQL("DROP TABLE IF EXISTS patient_profile");
        db.execSQL("DROP TABLE IF EXISTS managed_patients");
        db.execSQL("DROP TABLE IF EXISTS appointments");
        db.execSQL("DROP TABLE IF EXISTS ocr_bills");
        onCreate(db);
    }

    private void seedInitialData(SQLiteDatabase db) {
        long now = System.currentTimeMillis();

        insertMedicationInternal(db, "Metformin", "500 mg • 1 Tablet", "08:00 AM",
                "After breakfast", 1, Medication.Status.TAKEN, now - 3600_000L);
        insertMedicationInternal(db, "Amlodipine", "5 mg • 1 Tablet", "09:00 AM",
                "With a full glass of water", 2, Medication.Status.PENDING, now);
        insertMedicationInternal(db, "Atorvastatin", "20 mg • 1 Tablet", "01:30 PM",
                "After lunch", 3, Medication.Status.PENDING, now);
        insertMedicationInternal(db, "Glimepiride", "2 mg • 1 Tablet", "08:30 PM",
                "Before dinner", 4, Medication.Status.PENDING, now);

        insertExerciseInternal(db, "Gentle Morning Walk", "Flat indoor or garden pace", 15, true);
        insertExerciseInternal(db, "Seated Joint Mobility", "Shoulder rolls & ankle circles", 10, false);
        insertExerciseInternal(db, "Evening Stretch & Balance", "Supported chair stand routine", 10, false);

        String[] dayLabels = {"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"};
        int[] basePercents = {70, 100, 67, 100, 85, 67, 33};
        for (int i = 0; i < dayLabels.length; i++) {
            ContentValues cv = new ContentValues();
            cv.put("day_index", i);
            cv.put("day_label", dayLabels[i]);
            cv.put("completion_percent", basePercents[i]);
            db.insert("weekly_exercise_history", null, cv);
        }

        insertVitalInternal(db, 126, 80, 118, "Fasting", "Today, 07:45 AM", now - 7200_000L, "Morning check before breakfast");
        insertVitalInternal(db, 132, 84, 146, "Post-Meal", "Yesterday, 07:30 PM", now - 86400_000L, "2 hrs after dinner");

        insertNotificationInternal(db,
                "Morning Dose Pending",
                "Amlodipine 5 mg is scheduled for 09:00 AM. Tap Home to mark taken.",
                "09:00 AM",
                NotificationItem.Category.MEDICATION,
                false);
        insertNotificationInternal(db,
                "3-Day Streak Bonus Active!",
                "You earned +10 Daily Score points toward your Virtual Mindfulness Tree.",
                "08:05 AM",
                NotificationItem.Category.WELLNESS,
                false);
        insertNotificationInternal(db,
                "Dr. Sarah Jenkins",
                "Your blood pressure trend this week looks steady. Keep logging vitals!",
                "Yesterday",
                NotificationItem.Category.DOCTOR,
                true);

        insertChatInternal(db, ChatMessage.Channel.AI_ASSISTANT, ChatMessage.Sender.ASSISTANT_OR_DOCTOR,
                "UCARE AI Assistant",
                "Hello Arthur! I track your medicines, vitals, and breathing sessions. Ask me about side effects, timing, or today's wellness score.",
                "08:00 AM");
        insertChatInternal(db, ChatMessage.Channel.DOCTOR, ChatMessage.Sender.ASSISTANT_OR_DOCTOR,
                "Dr. Sarah Jenkins",
                "Good morning Arthur. Please continue Metformin and Amlodipine as prescribed and log your morning blood pressure before lunch.",
                "08:30 AM");

        ContentValues profile = new ContentValues();
        profile.put("id", 1);
        profile.put("full_name", "Arthur Vance");
        profile.put("patient_id", "UC-20489");
        profile.put("age", 68);
        profile.put("blood_group", "O+");
        profile.put("primary_condition", "Type 2 Diabetes & Hypertension");
        profile.put("doctor_name", "Dr. Sarah Jenkins");
        profile.put("doctor_specialty", "Cardiology & Geriatrics");
        profile.put("doctor_phone", "+1-555-0148");
        profile.put("caregiver_name", "Maya Vance");
        profile.put("caregiver_relation", "Daughter (Primary Caregiver)");
        profile.put("caregiver_phone", "+1-555-0192");
        profile.put("emergency_number", "102");
        profile.put("height_cm", 172.0);
        profile.put("weight_kg", 73.0);
        profile.put("bmi", 24.7);
        db.insert("patient_profile", null, profile);

        insertManagedPatientInternal(db, "UC-20489", "Arthur Vance", 68, "Male", "O+", 24.7,
                "+1-555-0104", "Type 2 Diabetes & Hypertension", 25, 0, false,
                "Metformin 500mg, Amlodipine 5mg, Atorvastatin 20mg, Glimepiride 2mg",
                "BP 126/80 mmHg • Sugar 118 mg/dL", "");
        insertManagedPatientInternal(db, "UC-20514", "Eleanor Brooks", 74, "Female", "A+", 26.8,
                "+1-555-0129", "Atrial Fibrillation & Osteoporosis", 33, 2, true,
                "Apixaban 5mg, Vitamin D3 1000 IU, Bisoprolol 2.5mg",
                "BP 148/92 mmHg • Sugar 164 mg/dL", "");
        insertManagedPatientInternal(db, "UC-20391", "Robert Miller", 64, "Male", "B+", 27.4,
                "+1-555-0166", "Stage 1 Hypertension", 65, 1, false,
                "Losartan 50mg, Aspirin 75mg",
                "BP 134/86 mmHg • Sugar 112 mg/dL", "");
        insertManagedPatientInternal(db, "UC-20602", "Grace Lin", 71, "Female", "AB+", 22.9,
                "+1-555-0183", "Hyperlipidemia & Mild Arthritis", 92, 0, false,
                "Rosuvastatin 10mg, Calcium Citrate 500mg",
                "BP 118/76 mmHg • Sugar 98 mg/dL", "");
        insertManagedPatientInternal(db, "UC-20445", "Samuel Carter", 69, "Male", "O-", 24.1,
                "+1-555-0171", "Post-Stent Cardiac Rehab", 88, 0, false,
                "Clopidogrel 75mg, Metoprolol 25mg, Atorvastatin 40mg",
                "BP 122/78 mmHg • Sugar 106 mg/dL", "");

        insertAppointmentInternal(db, "UC-20514", "Eleanor Brooks", "09:30 AM",
                "Urgent Red-Alert Follow-Up (2 Missed Days)", "Urgent Follow-Up", TriageRiskLevel.CRITICAL, true);
        insertAppointmentInternal(db, "UC-20489", "Arthur Vance", "11:00 AM",
                "BP & Morning Dose Adherence Review", "Confirmed", TriageRiskLevel.CRITICAL, true);
        insertAppointmentInternal(db, "UC-20391", "Robert Miller", "02:30 PM",
                "Routine Hypertension Check-In", "Confirmed", TriageRiskLevel.WARNING, false);
        insertAppointmentInternal(db, "UC-20602", "Grace Lin", "04:15 PM",
                "Monthly Wellness & Lipid Panel Review", "Scheduled", TriageRiskLevel.NORMAL, false);

        insertOcrBillInternal(db, "UC-20489", "CityCare Medical Pharmacy & Clinic", "₹485.00",
                "Vitamin D3 1000 IU (₹160), Clopidogrel 75 mg (₹210), Pantoprazole 40 mg (₹115)",
                "Yesterday, 06:15 PM");
        insertOcrBillInternal(db, "UC-20514", "GreenCross Senior Pharmacy", "₹740.00",
                "Apixaban 5 mg (₹520), Bisoprolol 2.5 mg (₹220)",
                "2 days ago");
    }

    private void insertManagedPatientInternal(SQLiteDatabase db, String patientId, String fullName, int age,
                                              String gender, String bloodGroup, double bmi, String phone,
                                              String condition, int adherence, int missedDays, boolean sos,
                                              String medSummary, String vitalsSummary, String lastNudged) {
        ContentValues cv = new ContentValues();
        cv.put("patient_id", patientId);
        cv.put("full_name", fullName);
        cv.put("age", age);
        cv.put("gender", gender);
        cv.put("blood_group", bloodGroup);
        cv.put("bmi", bmi);
        cv.put("phone", phone);
        cv.put("primary_condition", condition);
        cv.put("adherence_percent", adherence);
        cv.put("consecutive_missed_days", missedDays);
        cv.put("sos_triggered", sos ? 1 : 0);
        cv.put("active_med_summary", medSummary);
        cv.put("latest_vitals_summary", vitalsSummary);
        cv.put("last_nudged_label", lastNudged);
        db.insert("managed_patients", null, cv);
    }

    private void insertAppointmentInternal(SQLiteDatabase db, String patientId, String patientName,
                                           String timeSlot, String reason, String status,
                                           TriageRiskLevel riskLevel, boolean caregiverJoined) {
        ContentValues cv = new ContentValues();
        cv.put("patient_id", patientId);
        cv.put("patient_name", patientName);
        cv.put("time_slot", timeSlot);
        cv.put("reason", reason);
        cv.put("status", status);
        cv.put("risk_level", riskLevel.name());
        cv.put("caregiver_joined", caregiverJoined ? 1 : 0);
        db.insert("appointments", null, cv);
    }

    private void insertOcrBillInternal(SQLiteDatabase db, String patientId, String clinic,
                                       String totalCost, String medsSummary, String scannedAt) {
        ContentValues cv = new ContentValues();
        cv.put("patient_id", patientId);
        cv.put("pharmacy_or_clinic", clinic);
        cv.put("total_cost", totalCost);
        cv.put("medicines_summary", medsSummary);
        cv.put("scanned_at_label", scannedAt);
        db.insert("ocr_bills", null, cv);
    }

    private void insertMedicationInternal(SQLiteDatabase db, String name, String dosage, String timing,
                                          String instruction, int sortOrder, Medication.Status status, long updatedAt) {
        ContentValues cv = new ContentValues();
        cv.put("name", name);
        cv.put("dosage", dosage);
        cv.put("timing_display", timing);
        cv.put("instruction", instruction);
        cv.put("sort_order", sortOrder);
        cv.put("status", status.name());
        cv.put("updated_at", updatedAt);
        db.insert("medications", null, cv);
    }

    private void insertExerciseInternal(SQLiteDatabase db, String title, String subtitle, int duration, boolean completed) {
        ContentValues cv = new ContentValues();
        cv.put("title", title);
        cv.put("subtitle", subtitle);
        cv.put("duration_minutes", duration);
        cv.put("completed", completed ? 1 : 0);
        db.insert("exercises", null, cv);
    }

    private void insertVitalInternal(SQLiteDatabase db, int systolic, int diastolic, int sugar,
                                     String context, String dateTime, long ts, String notes) {
        ContentValues cv = new ContentValues();
        cv.put("systolic", systolic);
        cv.put("diastolic", diastolic);
        cv.put("blood_sugar", sugar);
        cv.put("sugar_context", context);
        cv.put("recorded_datetime", dateTime);
        cv.put("timestamp_millis", ts);
        cv.put("notes", notes);
        db.insert("vitals", null, cv);
    }

    private void insertNotificationInternal(SQLiteDatabase db, String title, String msg, String time,
                                            NotificationItem.Category cat, boolean read) {
        ContentValues cv = new ContentValues();
        cv.put("title", title);
        cv.put("message", msg);
        cv.put("time_label", time);
        cv.put("category", cat.name());
        cv.put("is_read", read ? 1 : 0);
        db.insert("notifications", null, cv);
    }

    private void insertChatInternal(SQLiteDatabase db, ChatMessage.Channel channel, ChatMessage.Sender sender,
                                    String senderName, String content, String timeLabel) {
        ContentValues cv = new ContentValues();
        cv.put("channel", channel.name());
        cv.put("sender", sender.name());
        cv.put("sender_name", senderName);
        cv.put("content", content);
        cv.put("time_label", timeLabel);
        db.insert("chat_messages", null, cv);
    }

    public List<Medication> getAllMedications() {
        List<Medication> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.rawQuery("SELECT id, name, dosage, timing_display, instruction, sort_order, status, updated_at FROM medications ORDER BY sort_order ASC, id ASC", null)) {
            while (c.moveToNext()) {
                list.add(new Medication(
                        c.getLong(0),
                        c.getString(1),
                        c.getString(2),
                        c.getString(3),
                        c.getString(4),
                        c.getInt(5),
                        Medication.Status.valueOf(c.getString(6)),
                        c.getLong(7)
                ));
            }
        }
        return list;
    }

    public void updateMedicationStatus(long id, Medication.Status status) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("status", status.name());
        cv.put("updated_at", System.currentTimeMillis());
        db.update("medications", cv, "id = ?", new String[]{String.valueOf(id)});
    }

    public long insertMedication(String name, String dosage, String timingDisplay, String instruction) {
        SQLiteDatabase db = getWritableDatabase();
        int nextOrder = 10;
        try (Cursor c = db.rawQuery("SELECT COALESCE(MAX(sort_order), 0) + 1 FROM medications", null)) {
            if (c.moveToFirst()) {
                nextOrder = c.getInt(0);
            }
        }
        ContentValues cv = new ContentValues();
        cv.put("name", name);
        cv.put("dosage", dosage);
        cv.put("timing_display", timingDisplay);
        cv.put("instruction", instruction);
        cv.put("sort_order", nextOrder);
        cv.put("status", Medication.Status.PENDING.name());
        cv.put("updated_at", System.currentTimeMillis());
        return db.insert("medications", null, cv);
    }

    public List<ExerciseTask> getAllExercises() {
        List<ExerciseTask> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.rawQuery("SELECT id, title, subtitle, duration_minutes, completed FROM exercises ORDER BY id ASC", null)) {
            while (c.moveToNext()) {
                list.add(new ExerciseTask(
                        c.getLong(0),
                        c.getString(1),
                        c.getString(2),
                        c.getInt(3),
                        c.getInt(4) == 1
                ));
            }
        }
        return list;
    }

    public void updateExerciseCompleted(long id, boolean completed) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("completed", completed ? 1 : 0);
        db.update("exercises", cv, "id = ?", new String[]{String.valueOf(id)});
    }

    public void updateTodayExerciseHistory(int todayIndex, int completionPercent) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("completion_percent", Math.max(0, Math.min(100, completionPercent)));
        db.update("weekly_exercise_history", cv, "day_index = ?", new String[]{String.valueOf(todayIndex)});
    }

    public List<DayExerciseSummary> getWeeklyExerciseSummaries() {
        List<DayExerciseSummary> list = new ArrayList<>();
        int todayIdx = getTodayMonSunIndex();
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.rawQuery("SELECT day_index, day_label, completion_percent FROM weekly_exercise_history ORDER BY day_index ASC", null)) {
            while (c.moveToNext()) {
                int idx = c.getInt(0);
                list.add(new DayExerciseSummary(
                        idx,
                        c.getString(1),
                        c.getInt(2),
                        idx == todayIdx
                ));
            }
        }
        return list;
    }

    public static int getTodayMonSunIndex() {
        int calDay = Calendar.getInstance().get(Calendar.DAY_OF_WEEK);
        // Calendar.MONDAY = 2 ... Calendar.SUNDAY = 1
        return calDay == Calendar.SUNDAY ? 6 : calDay - Calendar.MONDAY;
    }

    public List<VitalRecord> getAllVitals() {
        List<VitalRecord> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.rawQuery("SELECT id, systolic, diastolic, blood_sugar, sugar_context, recorded_datetime, timestamp_millis, notes FROM vitals ORDER BY timestamp_millis DESC, id DESC", null)) {
            while (c.moveToNext()) {
                list.add(new VitalRecord(
                        c.getLong(0),
                        c.getInt(1),
                        c.getInt(2),
                        c.getInt(3),
                        c.getString(4),
                        c.getString(5),
                        c.getLong(6),
                        c.getString(7)
                ));
            }
        }
        return list;
    }

    public long insertVital(int systolic, int diastolic, int bloodSugar, String sugarContext,
                            String recordedDateTime, long timestampMillis, String notes) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("systolic", systolic);
        cv.put("diastolic", diastolic);
        cv.put("blood_sugar", bloodSugar);
        cv.put("sugar_context", sugarContext);
        cv.put("recorded_datetime", recordedDateTime);
        cv.put("timestamp_millis", timestampMillis);
        cv.put("notes", notes == null ? "" : notes);
        return db.insert("vitals", null, cv);
    }

    public List<NotificationItem> getAllNotifications() {
        List<NotificationItem> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.rawQuery("SELECT id, title, message, time_label, category, is_read FROM notifications ORDER BY id DESC", null)) {
            while (c.moveToNext()) {
                list.add(new NotificationItem(
                        c.getLong(0),
                        c.getString(1),
                        c.getString(2),
                        c.getString(3),
                        NotificationItem.Category.valueOf(c.getString(4)),
                        c.getInt(5) == 1
                ));
            }
        }
        return list;
    }

    public long insertNotification(String title, String message, String timeLabel, NotificationItem.Category category) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("title", title);
        cv.put("message", message);
        cv.put("time_label", timeLabel);
        cv.put("category", category.name());
        cv.put("is_read", 0);
        return db.insert("notifications", null, cv);
    }

    public void markAllNotificationsRead() {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("is_read", 1);
        db.update("notifications", cv, null, null);
    }

    public List<ChatMessage> getChatMessages(ChatMessage.Channel channel) {
        List<ChatMessage> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.rawQuery("SELECT id, channel, sender, sender_name, content, time_label FROM chat_messages WHERE channel = ? ORDER BY id ASC",
                new String[]{channel.name()})) {
            while (c.moveToNext()) {
                list.add(new ChatMessage(
                        c.getLong(0),
                        ChatMessage.Channel.valueOf(c.getString(1)),
                        ChatMessage.Sender.valueOf(c.getString(2)),
                        c.getString(3),
                        c.getString(4),
                        c.getString(5)
                ));
            }
        }
        return list;
    }

    public long insertChatMessage(ChatMessage.Channel channel, ChatMessage.Sender sender,
                                  String senderName, String content, String timeLabel) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("channel", channel.name());
        cv.put("sender", sender.name());
        cv.put("sender_name", senderName);
        cv.put("content", content);
        cv.put("time_label", timeLabel);
        return db.insert("chat_messages", null, cv);
    }

    public long insertSosLog(String patientId, String emergencyNumber, String doctorRecipient,
                             String caregiverRecipient, String statusSummary, String timestampLabel) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("patient_id", patientId);
        cv.put("emergency_number", emergencyNumber);
        cv.put("doctor_recipient", doctorRecipient);
        cv.put("caregiver_recipient", caregiverRecipient);
        cv.put("status_summary", statusSummary);
        cv.put("timestamp_label", timestampLabel);
        return db.insert("sos_logs", null, cv);
    }

    public List<EmergencyAlertLog> getSosLogs() {
        List<EmergencyAlertLog> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.rawQuery("SELECT id, patient_id, emergency_number, doctor_recipient, caregiver_recipient, status_summary, timestamp_label FROM sos_logs ORDER BY id DESC", null)) {
            while (c.moveToNext()) {
                list.add(new EmergencyAlertLog(
                        c.getLong(0),
                        c.getString(1),
                        c.getString(2),
                        c.getString(3),
                        c.getString(4),
                        c.getString(5),
                        c.getString(6)
                ));
            }
        }
        return list;
    }

    public void updatePatientIdentityAndMetrics(String fullName, String patientId, int age,
                                              double heightCm, double weightKg, double bmi) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        if (fullName != null && !fullName.trim().isEmpty()) {
            cv.put("full_name", fullName.trim());
        }
        if (patientId != null && !patientId.trim().isEmpty()) {
            cv.put("patient_id", patientId.trim());
        }
        if (age > 0) {
            cv.put("age", age);
        }
        if (heightCm > 0 && weightKg > 0 && bmi > 0) {
            cv.put("height_cm", heightCm);
            cv.put("weight_kg", weightKg);
            cv.put("bmi", bmi);
        }
        if (cv.size() > 0) {
            db.update("patient_profile", cv, "id = 1", null);
        }
    }

    public long insertExercise(String title, String subtitle, int durationMinutes) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("title", title);
        cv.put("subtitle", subtitle);
        cv.put("duration_minutes", durationMinutes);
        cv.put("completed", 0);
        return db.insert("exercises", null, cv);
    }

    public long insertOcrBill(String patientId, String clinic, String totalCost,
                              String medicinesSummary, String scannedAt) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("patient_id", patientId);
        cv.put("pharmacy_or_clinic", clinic);
        cv.put("total_cost", totalCost);
        cv.put("medicines_summary", medicinesSummary);
        cv.put("scanned_at_label", scannedAt);
        return db.insert("ocr_bills", null, cv);
    }

    public List<OcrBillRecord> getOcrBills(String patientId) {
        List<OcrBillRecord> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        String sql = patientId == null || patientId.isEmpty()
                ? "SELECT id, patient_id, pharmacy_or_clinic, total_cost, medicines_summary, scanned_at_label FROM ocr_bills ORDER BY id DESC"
                : "SELECT id, patient_id, pharmacy_or_clinic, total_cost, medicines_summary, scanned_at_label FROM ocr_bills WHERE patient_id = ? ORDER BY id DESC";
        String[] args = patientId == null || patientId.isEmpty() ? null : new String[]{patientId};
        try (Cursor c = db.rawQuery(sql, args)) {
            while (c.moveToNext()) {
                list.add(new OcrBillRecord(
                        c.getLong(0), c.getString(1), c.getString(2),
                        c.getString(3), c.getString(4), c.getString(5)
                ));
            }
        }
        return list;
    }

    public List<AppointmentSlot> getAllAppointments() {
        List<AppointmentSlot> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.rawQuery("SELECT id, patient_id, patient_name, time_slot, reason, status, risk_level, caregiver_joined FROM appointments ORDER BY id ASC", null)) {
            while (c.moveToNext()) {
                list.add(new AppointmentSlot(
                        c.getLong(0), c.getString(1), c.getString(2),
                        c.getString(3), c.getString(4), c.getString(5),
                        TriageRiskLevel.valueOf(c.getString(6)), c.getInt(7) == 1
                ));
            }
        }
        return list;
    }

    public List<ManagedPatient> getAllManagedPatients() {
        List<ManagedPatient> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.rawQuery("SELECT patient_id, full_name, age, gender, blood_group, bmi, phone, primary_condition, adherence_percent, consecutive_missed_days, sos_triggered, active_med_summary, latest_vitals_summary, last_nudged_label FROM managed_patients", null)) {
            while (c.moveToNext()) {
                int adherence = c.getInt(8);
                int missedDays = c.getInt(9);
                boolean sos = c.getInt(10) == 1;
                TriageRiskLevel risk = TriageRiskCalculator.classifyRisk(adherence, missedDays, sos);
                list.add(new ManagedPatient(
                        c.getString(0), c.getString(1), c.getInt(2), c.getString(3),
                        c.getString(4), c.getDouble(5), c.getString(6), c.getString(7),
                        adherence, missedDays, sos, c.getString(11), c.getString(12),
                        c.getString(13), risk
                ));
            }
        }
        return TriageRiskCalculator.sortPatientsByTriage(list);
    }

    public void updateManagedPatientMetrics(String patientId, String fullName, int age, double bmi,
                                            int adherencePercent, int missedDays, boolean sosTriggered,
                                            String medSummary, String vitalsSummary) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        if (fullName != null && !fullName.trim().isEmpty()) cv.put("full_name", fullName.trim());
        if (age > 0) cv.put("age", age);
        if (bmi > 0) cv.put("bmi", bmi);
        cv.put("adherence_percent", adherencePercent);
        cv.put("consecutive_missed_days", missedDays);
        cv.put("sos_triggered", sosTriggered ? 1 : 0);
        if (medSummary != null) cv.put("active_med_summary", medSummary);
        if (vitalsSummary != null) cv.put("latest_vitals_summary", vitalsSummary);
        db.update("managed_patients", cv, "patient_id = ?", new String[]{patientId});
    }

    public void updateManagedPatientNudge(String patientId, String timestampLabel) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("last_nudged_label", timestampLabel);
        db.update("managed_patients", cv, "patient_id = ?", new String[]{patientId});
    }

    public void appendMedSummaryToManagedPatient(String patientId, String addedMed) {
        SQLiteDatabase db = getWritableDatabase();
        String existing = "";
        try (Cursor c = db.rawQuery("SELECT active_med_summary FROM managed_patients WHERE patient_id = ?", new String[]{patientId})) {
            if (c.moveToFirst()) {
                existing = c.getString(0);
            }
        }
        ContentValues cv = new ContentValues();
        cv.put("active_med_summary", existing == null || existing.isEmpty() ? addedMed : existing + ", " + addedMed);
        db.update("managed_patients", cv, "patient_id = ?", new String[]{patientId});
    }

    public PatientProfile getPatientProfile() {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.rawQuery("SELECT full_name, patient_id, age, blood_group, primary_condition, doctor_name, doctor_specialty, doctor_phone, caregiver_name, caregiver_relation, caregiver_phone, emergency_number, height_cm, weight_kg, bmi FROM patient_profile WHERE id = 1", null)) {
            if (c.moveToFirst()) {
                return new PatientProfile(
                        c.getString(0),
                        c.getString(1),
                        c.getInt(2),
                        c.getString(3),
                        c.getString(4),
                        c.getString(5),
                        c.getString(6),
                        c.getString(7),
                        c.getString(8),
                        c.getString(9),
                        c.getString(10),
                        c.getString(11),
                        c.getDouble(12),
                        c.getDouble(13),
                        c.getDouble(14)
                );
            }
        }
        return new PatientProfile("Arthur Vance", "UC-20489", 68, "O+",
                "Type 2 Diabetes & Hypertension", "Dr. Sarah Jenkins", "Cardiology & Geriatrics",
                "+1-555-0148", "Maya Vance", "Daughter", "+1-555-0192", "102", 172.0, 73.0, 24.7);
    }
}
