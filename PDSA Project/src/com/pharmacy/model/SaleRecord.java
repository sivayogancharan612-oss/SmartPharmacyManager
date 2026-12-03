package com.pharmacy.model;

/**
 * Represents a completed pharmacy checkout transaction for audit history.
 */
public class SaleRecord {
    private final String invoiceId;
    private final String patientName;
    private final String drugsSummary;
    private final double totalAmount;
    private final String timestamp;

    public SaleRecord(String invoiceId, String patientName, String drugsSummary, double totalAmount, String timestamp) {
        this.invoiceId = invoiceId;
        this.patientName = patientName;
        this.drugsSummary = drugsSummary;
        this.totalAmount = totalAmount;
        this.timestamp = timestamp;
    }

    public String getInvoiceId() {
        return invoiceId;
    }

    public String getPatientName() {
        return patientName;
    }

    public String getDrugsSummary() {
        return drugsSummary;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public String getTimestamp() {
        return timestamp;
    }
}
