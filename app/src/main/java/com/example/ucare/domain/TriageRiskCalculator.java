package com.example.ucare.domain;

import com.example.ucare.model.ManagedPatient;
import com.example.ucare.model.TriageRiskLevel;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Pure domain triage classifier and auto-sorter for Doctor Patient Triage lists:
 * - Red (Critical): Adherence < 50%, 2+ consecutive missed days, or SOS Triggered (pinned at top)
 * - Yellow (Warning): Adherence 50-79%
 * - Green (Normal): Adherence >= 80%
 */
public final class TriageRiskCalculator {

    private TriageRiskCalculator() {
    }

    public static TriageRiskLevel classifyRisk(int adherencePercent, int consecutiveMissedDays, boolean sosTriggered) {
        if (sosTriggered || consecutiveMissedDays >= 2 || adherencePercent < 50) {
            return TriageRiskLevel.CRITICAL;
        }
        if (adherencePercent < 80) {
            return TriageRiskLevel.WARNING;
        }
        return TriageRiskLevel.NORMAL;
    }

    public static List<ManagedPatient> sortPatientsByTriage(List<ManagedPatient> input) {
        if (input == null) {
            return new ArrayList<>();
        }
        List<ManagedPatient> sorted = new ArrayList<>(input);
        Collections.sort(sorted, new Comparator<ManagedPatient>() {
            @Override
            public int compare(ManagedPatient a, ManagedPatient b) {
                int pCmp = Integer.compare(a.getRiskLevel().getSortPriority(), b.getRiskLevel().getSortPriority());
                if (pCmp != 0) {
                    return pCmp;
                }
                if (a.isSosTriggered() != b.isSosTriggered()) {
                    return a.isSosTriggered() ? -1 : 1;
                }
                return Integer.compare(a.getAdherencePercent(), b.getAdherencePercent());
            }
        });
        return sorted;
    }
}
