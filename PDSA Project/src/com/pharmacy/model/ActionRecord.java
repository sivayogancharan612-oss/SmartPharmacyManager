package com.pharmacy.model;

/**
 * Represents a reversible POS cart action for Undo/Redo stack operations.
 */
public class ActionRecord {
    public static final String ADD_ITEM = "ADD_ITEM";
    public static final String REMOVE_ITEM = "REMOVE_ITEM";

    private final String actionType;
    private final String batchId;
    private final int quantity;

    public ActionRecord(String actionType, String batchId, int quantity) {
        this.actionType = actionType;
        this.batchId = batchId;
        this.quantity = quantity;
    }

    public String getActionType() {
        return actionType;
    }

    public String getBatchId() {
        return batchId;
    }

    public int getQuantity() {
        return quantity;
    }
}
