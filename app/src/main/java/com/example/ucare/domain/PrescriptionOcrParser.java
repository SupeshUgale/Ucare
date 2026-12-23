package com.example.ucare.domain;

import com.example.ucare.model.OcrScanResult;
import com.example.ucare.model.OcrScanResult.ExtractedMedicine;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Extracts medicine names, dosages, timings, and total bill cost from raw OCR prescription/bill text.
 */
public final class PrescriptionOcrParser {

    private static final Pattern DOSAGE_PATTERN = Pattern.compile(
            "(\\d+(?:\\.\\d+)?\\s*(?:mg|mcg|g|ml|IU|units?|tabs?|tablets?|caps?|capsules?))",
            Pattern.CASE_INSENSITIVE
    );

    private static final Pattern COST_PATTERN = Pattern.compile(
            "([₹$£€]\\s*\\d+(?:,\\d{3})*(?:\\.\\d{1,2})?|\\b(?:Rs\\.?|INR|USD)\\s*\\d+(?:\\.\\d{1,2})?)",
            Pattern.CASE_INSENSITIVE
    );

    private static final Pattern TOTAL_LINE_PATTERN = Pattern.compile(
            "(?:grand\\s*total|net\\s*amount|total\\s*payable|amount\\s*due|total)\\s*[:\\-]?\\s*([₹$£€]?\\s*(?:Rs\\.?|INR|USD)?\\s*\\d+(?:,\\d{3})*(?:\\.\\d{1,2})?)",
            Pattern.CASE_INSENSITIVE
    );

    private PrescriptionOcrParser() {
    }

    public static OcrScanResult parse(String sourceLabel, String rawText) {
        if (rawText == null || rawText.trim().isEmpty()) {
            return new OcrScanResult(sourceLabel, "Unknown Pharmacy", "Not detected", new ArrayList<>(), "");
        }

        String[] lines = rawText.split("\\r?\\n");
        String pharmacyOrClinic = detectClinicHeader(lines);
        String totalCost = detectTotalCost(lines);
        List<ExtractedMedicine> extracted = new ArrayList<>();

        for (String rawLine : lines) {
            String line = rawLine.trim();
            if (line.isEmpty() || isSummaryLine(line)) {
                continue;
            }
            Matcher dosageMatcher = DOSAGE_PATTERN.matcher(line);
            if (!dosageMatcher.find()) {
                continue;
            }

            String dosage = dosageMatcher.group(1).trim();
            int dosageStart = dosageMatcher.start();
            String rawName = line.substring(0, dosageStart)
                    .replaceAll("^\\s*(?:\\d+[.)]|[-•*]|Rx)\\s*", "")
                    .replaceAll("[,:\\-]+$", "")
                    .trim();

            if (rawName.length() < 2) {
                continue;
            }

            String remainder = line.substring(dosageMatcher.end()).trim();
            String lineCost = extractFirstCost(remainder);
            String timing = inferTiming(remainder);
            String instruction = inferInstruction(remainder);

            extracted.add(new ExtractedMedicine(
                    capitalizeWords(rawName),
                    dosage,
                    timing,
                    instruction,
                    lineCost
            ));
        }

        return new OcrScanResult(sourceLabel, pharmacyOrClinic, totalCost, extracted, rawText);
    }

    private static String detectClinicHeader(String[] lines) {
        for (String rawLine : lines) {
            String line = rawLine.trim();
            String lower = line.toLowerCase(Locale.US);
            if (lower.contains("pharmacy") || lower.contains("clinic") || lower.contains("hospital")
                    || lower.contains("medical") || lower.contains("care")) {
                return line;
            }
        }
        for (String rawLine : lines) {
            String line = rawLine.trim();
            if (line.length() > 3) {
                return line;
            }
        }
        return "Scanned Medical Document";
    }

    private static String detectTotalCost(String[] lines) {
        for (int i = lines.length - 1; i >= 0; i--) {
            String line = lines[i].trim();
            Matcher totalMatcher = TOTAL_LINE_PATTERN.matcher(line);
            if (totalMatcher.find()) {
                String value = totalMatcher.group(1).trim();
                if (!value.matches("^[₹$£€].*") && !value.toLowerCase(Locale.US).startsWith("rs")) {
                    return "₹" + value;
                }
                return value;
            }
        }
        String fallbackCost = "Not detected";
        for (String line : lines) {
            String candidate = extractFirstCost(line);
            if (!candidate.isEmpty()) {
                fallbackCost = candidate;
            }
        }
        return fallbackCost;
    }

    private static boolean isSummaryLine(String line) {
        String lower = line.toLowerCase(Locale.US);
        return lower.contains("total") || lower.contains("subtotal") || lower.contains("tax")
                || lower.contains("gst") || lower.contains("discount") || lower.contains("invoice")
                || lower.contains("receipt") || lower.contains("patient") || lower.contains("doctor");
    }

    private static String extractFirstCost(String text) {
        Matcher matcher = COST_PATTERN.matcher(text);
        if (matcher.find()) {
            return matcher.group(1).trim();
        }
        return "";
    }

    private static String inferTiming(String text) {
        String lower = text.toLowerCase(Locale.US);
        if (lower.contains("morning") || lower.contains("breakfast") || lower.contains("08:00") || lower.contains("od")) {
            return "08:00 AM";
        }
        if (lower.contains("afternoon") || lower.contains("lunch") || lower.contains("01:00")) {
            return "01:00 PM";
        }
        if (lower.contains("evening") || lower.contains("06:00")) {
            return "06:30 PM";
        }
        if (lower.contains("night") || lower.contains("bedtime") || lower.contains("dinner") || lower.contains("hs")) {
            return "09:00 PM";
        }
        if (lower.contains("bd") || lower.contains("twice")) {
            return "08:00 AM & 08:00 PM";
        }
        return "09:00 AM";
    }

    private static String inferInstruction(String text) {
        String lower = text.toLowerCase(Locale.US);
        if (lower.contains("after meal") || lower.contains("after food") || lower.contains("after breakfast") || lower.contains("pc")) {
            return "After meal";
        }
        if (lower.contains("before meal") || lower.contains("before breakfast") || lower.contains("empty stomach") || lower.contains("ac")) {
            return "Before meal";
        }
        if (lower.contains("bedtime") || lower.contains("sleep")) {
            return "Before sleep";
        }
        return "With a glass of water";
    }

    private static String capitalizeWords(String input) {
        String[] parts = input.split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (String part : parts) {
            if (part.isEmpty()) {
                continue;
            }
            if (sb.length() > 0) {
                sb.append(' ');
            }
            sb.append(Character.toUpperCase(part.charAt(0)));
            if (part.length() > 1) {
                sb.append(part.substring(1));
            }
        }
        return sb.toString();
    }
}
