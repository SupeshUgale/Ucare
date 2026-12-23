package com.example.ucare;

import com.example.ucare.domain.TriageRiskCalculator;
import com.example.ucare.model.ManagedPatient;
import com.example.ucare.model.TriageRiskLevel;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;

/**
 * Unit tests verifying Doctor Module color-coded triage risk classification and auto-sorting.
 */
public class TriageRiskCalculatorTest {

    @Test
    public void classifyRisk_handlesCriticalWarningAndNormalThresholds() {
        assertEquals(TriageRiskLevel.CRITICAL, TriageRiskCalculator.classifyRisk(49, 0, false));
        assertEquals(TriageRiskLevel.CRITICAL, TriageRiskCalculator.classifyRisk(85, 2, false));
        assertEquals(TriageRiskLevel.CRITICAL, TriageRiskCalculator.classifyRisk(95, 0, true));

        assertEquals(TriageRiskLevel.WARNING, TriageRiskCalculator.classifyRisk(50, 0, false));
        assertEquals(TriageRiskLevel.WARNING, TriageRiskCalculator.classifyRisk(79, 1, false));

        assertEquals(TriageRiskLevel.NORMAL, TriageRiskCalculator.classifyRisk(80, 0, false));
        assertEquals(TriageRiskLevel.NORMAL, TriageRiskCalculator.classifyRisk(96, 1, false));
    }

    @Test
    public void sortPatientsByTriage_pinsCriticalAtTopWithSosFirst() {
        ManagedPatient normal = new ManagedPatient(
                "UC-1", "Grace", 70, "Female", "AB+", 22.9, "111", "Lipid",
                92, 0, false, "Med", "BP", "", TriageRiskLevel.NORMAL);
        ManagedPatient warning = new ManagedPatient(
                "UC-2", "Robert", 64, "Male", "B+", 27.4, "222", "HTN",
                65, 1, false, "Med", "BP", "", TriageRiskLevel.WARNING);
        ManagedPatient criticalLowAdh = new ManagedPatient(
                "UC-3", "Arthur", 68, "Male", "O+", 24.7, "333", "DM",
                25, 0, false, "Med", "BP", "", TriageRiskLevel.CRITICAL);
        ManagedPatient criticalSos = new ManagedPatient(
                "UC-4", "Eleanor", 74, "Female", "A+", 26.8, "444", "AFib",
                33, 2, true, "Med", "BP", "", TriageRiskLevel.CRITICAL);

        List<ManagedPatient> sorted = TriageRiskCalculator.sortPatientsByTriage(
                Arrays.asList(normal, warning, criticalLowAdh, criticalSos)
        );

        assertEquals("UC-4", sorted.get(0).getPatientId());
        assertEquals("UC-3", sorted.get(1).getPatientId());
        assertEquals("UC-2", sorted.get(2).getPatientId());
        assertEquals("UC-1", sorted.get(3).getPatientId());
    }
}
