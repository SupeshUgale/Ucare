package com.example.ucare.model;

/**
 * Persisted pharmacy receipt or prescription scanned via the OCR Scanner.
 */
public class OcrBillRecord {

    private final long id;
    private final String patientId;
    private final String pharmacyOrClinic;
    private final String totalCost;
    private final String extractedMedicinesSummary;
    private final String scannedAtLabel;

    public OcrBillRecord(long id, String patientId, String pharmacyOrClinic, String totalCost,
                         String extractedMedicinesSummary, String scannedAtLabel) {
        this.id = id;
        this.patientId = patientId;
        this.pharmacyOrClinic = pharmacyOrClinic;
        this.totalCost = totalCost;
        this.extractedMedicinesSummary = extractedMedicinesSummary;
        this.scannedAtLabel = scannedAtLabel;
    }

    public long getId() {
        return id;
    }

    public String getPatientId() {
        return patientId;
    }

    public String getPharmacyOrClinic() {
        return pharmacyOrClinic;
    }

    public String getTotalCost() {
        return totalCost;
    }

    public String getExtractedMedicinesSummary() {
        return extractedMedicinesSummary;
    }

    public String getScannedAtLabel() {
        return scannedAtLabel;
    }
}
