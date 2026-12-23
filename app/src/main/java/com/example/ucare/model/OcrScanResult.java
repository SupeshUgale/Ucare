package com.example.ucare.model;

import java.util.Collections;
import java.util.List;

/**
 * Structured extraction produced by the OCR Scanner from medical bills or prescriptions.
 */
public class OcrScanResult {

    public static class ExtractedMedicine {
        private final String name;
        private final String dosage;
        private final String timing;
        private final String instruction;
        private final String lineCost;

        public ExtractedMedicine(String name, String dosage, String timing, String instruction, String lineCost) {
            this.name = name;
            this.dosage = dosage;
            this.timing = timing;
            this.instruction = instruction;
            this.lineCost = lineCost;
        }

        public String getName() {
            return name;
        }

        public String getDosage() {
            return dosage;
        }

        public String getTiming() {
            return timing;
        }

        public String getInstruction() {
            return instruction;
        }

        public String getLineCost() {
            return lineCost;
        }
    }

    private final String sourceLabel;
    private final String pharmacyOrClinic;
    private final String totalCost;
    private final List<ExtractedMedicine> medicines;
    private final String rawText;

    public OcrScanResult(String sourceLabel, String pharmacyOrClinic, String totalCost,
                         List<ExtractedMedicine> medicines, String rawText) {
        this.sourceLabel = sourceLabel;
        this.pharmacyOrClinic = pharmacyOrClinic;
        this.totalCost = totalCost;
        this.medicines = medicines == null ? Collections.emptyList() : Collections.unmodifiableList(medicines);
        this.rawText = rawText;
    }

    public String getSourceLabel() {
        return sourceLabel;
    }

    public String getPharmacyOrClinic() {
        return pharmacyOrClinic;
    }

    public String getTotalCost() {
        return totalCost;
    }

    public List<ExtractedMedicine> getMedicines() {
        return medicines;
    }

    public String getRawText() {
        return rawText;
    }
}
