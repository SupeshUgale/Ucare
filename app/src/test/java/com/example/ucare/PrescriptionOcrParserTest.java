package com.example.ucare;

import com.example.ucare.domain.PrescriptionOcrParser;
import com.example.ucare.model.OcrScanResult;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests verifying OCR extraction of medicine names, dosages, timings, and total bill cost.
 */
public class PrescriptionOcrParserTest {

    @Test
    public void parse_extractsMedicinesDosagesAndTotalCost() {
        String billText = "Apollo Wellness Pharmacy\n"
                + "1. Metformin 500 mg Morning After Breakfast ₹145.00\n"
                + "2. Atorvastatin 20 mg Night Before Sleep ₹240.00\n"
                + "Grand Total: ₹385.00";

        OcrScanResult result = PrescriptionOcrParser.parse("Camera", billText);

        assertEquals("Apollo Wellness Pharmacy", result.getPharmacyOrClinic());
        assertEquals("₹385.00", result.getTotalCost());
        assertEquals(2, result.getMedicines().size());

        assertEquals("Metformin", result.getMedicines().get(0).getName());
        assertEquals("500 mg", result.getMedicines().get(0).getDosage());
        assertEquals("08:00 AM", result.getMedicines().get(0).getTiming());

        assertEquals("Atorvastatin", result.getMedicines().get(1).getName());
        assertEquals("20 mg", result.getMedicines().get(1).getDosage());
        assertEquals("09:00 PM", result.getMedicines().get(1).getTiming());
    }

    @Test
    public void parse_handlesEmptyInputSafely() {
        OcrScanResult result = PrescriptionOcrParser.parse("Gallery", "   ");
        assertTrue(result.getMedicines().isEmpty());
        assertEquals("Not detected", result.getTotalCost());
    }
}
