package com.pharmacy.model;

/**
 * Represents a clinical drug-to-drug interaction between two active ingredients.
 */
public class InteractionEdge {
    public static final String MILD = "MILD";
    public static final String MODERATE = "MODERATE";
    public static final String SEVERE = "SEVERE";

    private final String drugA;
    private final String drugB;
    private final String severity;
    private final String warningMessage;

    public InteractionEdge(String drugA, String drugB, String severity, String warningMessage) {
        this.drugA = drugA;
        this.drugB = drugB;
        this.severity = severity;
        this.warningMessage = warningMessage;
    }

    public String getDrugA() {
        return drugA;
    }

    public String getDrugB() {
        return drugB;
    }

    public String getSeverity() {
        return severity;
    }

    public String getWarningMessage() {
        return warningMessage;
    }
}
