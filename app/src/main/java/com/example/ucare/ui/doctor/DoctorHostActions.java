package com.example.ucare.ui.doctor;

/**
 * Host navigation callbacks implemented by DoctorMainActivity.
 */
public interface DoctorHostActions {
    void navigateToDoctorTab(int menuId, boolean filterCriticalOnly);

    void openPrescribeForPatient(String patientId);
}
