package com.pharmacy.model;

/**
 * Represents a patient prescription ticket waiting in the FIFO queue.
 */
public class PatientTicket {
    private final String ticketNumber;
    private final String patientName;
    private final String[] requestedBatchIds;

    public PatientTicket(String ticketNumber, String patientName, String[] requestedBatchIds) {
        this.ticketNumber = ticketNumber;
        this.patientName = patientName;
        this.requestedBatchIds = requestedBatchIds != null ? requestedBatchIds : new String[0];
    }

    public String getTicketNumber() {
        return ticketNumber;
    }

    public String getPatientName() {
        return patientName;
    }

    public String[] getRequestedBatchIds() {
        return requestedBatchIds;
    }

    @Override
    public String toString() {
        return ticketNumber + " - " + patientName;
    }
}
