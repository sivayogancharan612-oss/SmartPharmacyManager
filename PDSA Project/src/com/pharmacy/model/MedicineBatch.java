package com.pharmacy.model;

/**
 * Represents a single inventory batch of a medicine with FEFO risk scoring.
 */
public class MedicineBatch {
    private String batchId;
    private String drugName;
    private String activeIngredient;
    private String rackLocation;
    private double unitPrice;
    private int stockQty;
    private int daysUntilExpiry;
    private double riskScore;

    public MedicineBatch(
            String batchId,
            String drugName,
            String activeIngredient,
            String rackLocation,
            double unitPrice,
            int stockQty,
            int daysUntilExpiry) {
        this.batchId = batchId;
        this.drugName = drugName;
        this.activeIngredient = activeIngredient;
        this.rackLocation = rackLocation;
        this.unitPrice = unitPrice;
        this.stockQty = stockQty;
        this.daysUntilExpiry = daysUntilExpiry;
        recomputeRiskScore();
    }

    /**
     * Computes FEFO priority riskScore:
     * (500.0 / (max(0, daysUntilExpiry) + 1)) + (stockQty * 1.5) + (unitPrice * 0.2)
     */
    public final void recomputeRiskScore() {
        this.riskScore = (500.0 / (Math.max(0, daysUntilExpiry) + 1))
                + (stockQty * 1.5)
                + (unitPrice * 0.2);
    }

    public String getBatchId() {
        return batchId;
    }

    public void setBatchId(String batchId) {
        this.batchId = batchId;
    }

    public String getDrugName() {
        return drugName;
    }

    public void setDrugName(String drugName) {
        this.drugName = drugName;
    }

    public String getActiveIngredient() {
        return activeIngredient;
    }

    public void setActiveIngredient(String activeIngredient) {
        this.activeIngredient = activeIngredient;
    }

    public String getRackLocation() {
        return rackLocation;
    }

    public void setRackLocation(String rackLocation) {
        this.rackLocation = rackLocation;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(double unitPrice) {
        this.unitPrice = unitPrice;
        recomputeRiskScore();
    }

    public int getStockQty() {
        return stockQty;
    }

    public void setStockQty(int stockQty) {
        this.stockQty = stockQty;
        recomputeRiskScore();
    }

    public int getDaysUntilExpiry() {
        return daysUntilExpiry;
    }

    public void setDaysUntilExpiry(int daysUntilExpiry) {
        this.daysUntilExpiry = daysUntilExpiry;
        recomputeRiskScore();
    }

    public double getRiskScore() {
        return riskScore;
    }

    @Override
    public String toString() {
        return batchId + " - " + drugName + " (" + activeIngredient + ")";
    }
}
