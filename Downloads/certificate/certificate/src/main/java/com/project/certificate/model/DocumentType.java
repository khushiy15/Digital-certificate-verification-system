package com.project.certificate.model;

import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

public enum DocumentType {
    PASSPORT(
            Pattern.compile("\\b[A-Z][0-9]{7}\\b"),
            List.of("republic of india", "passport", "india")
    ),
    AADHAAR(
            Pattern.compile("\\b\\d{4}\\s?\\d{4}\\s?\\d{4}\\b"),
            List.of("government of india", "uidai", "aadhaar", "unique identification")
    ),
    VOTER_ID(
            Pattern.compile("\\b[A-Z]{3}[0-9]{7}\\b"),
            List.of("election commission", "elector photo", "identity card", "india")
    ),
    PAN_CARD(
            Pattern.compile("[A-Z]{5}[0-9]{4}[A-Z]{1}"),
            List.of("income tax", "permanent account", "department", "india")
    ),
    DRIVING_LICENSE(
            Pattern.compile("\\b[A-Z]{2}[0-9]{13}\\b"),
            List.of("driving licence", "republic of india", "transport", "india")
    ),
    UNIVERSITY_RESULT(
            Pattern.compile("\\bLNCDBTC\\d{5}\\b", Pattern.CASE_INSENSITIVE),
            List.of("lnct university", "enrollment no", "semester", "examination")
    );

    private final Pattern idPattern;
    private final List<String> requiredKeywords;

    DocumentType(Pattern idPattern, List<String> requiredKeywords) {
        this.idPattern = idPattern;
        this.requiredKeywords = requiredKeywords;
    }

    public Pattern getIdPattern() {
        return idPattern;
    }

    public List<String> getRequiredKeywords() {
        return requiredKeywords;
    }

    public static DocumentType fromStoredValue(String value) {
        if (value == null) return null;
        String normalized = value.trim().toLowerCase(Locale.ROOT);
        return switch (normalized) {
            case "passport" -> PASSPORT;
            case "aadhaar", "aadhaar card", "aadhar" -> AADHAAR;
            case "voter", "voter id", "epic" -> VOTER_ID;
            case "pan", "pan card" -> PAN_CARD;
            case "dl", "driving license", "driving licence" -> DRIVING_LICENSE;
            case "result", "university result", "results" -> UNIVERSITY_RESULT;
            default -> null;
        };
    }
}
