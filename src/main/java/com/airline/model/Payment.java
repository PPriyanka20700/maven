package com.airline.model;

import java.time.LocalDateTime;
import java.util.UUID;

/** Payment record for a booking with real payment processing capabilities. */
public class Payment {
    private final String id;
    private final String bookingId;
    private final double amount;
    private final String method;
    private final LocalDateTime timestamp;
    private boolean success;
    private String transactionId;
    private String errorMessage;
    private PaymentStatus status;
    private String cardLastFour;
    private String gateway;

    public Payment(String bookingId, double amount, String method) {
        this.id = UUID.randomUUID().toString();
        this.bookingId = bookingId;
        this.amount = amount;
        this.method = method;
        this.timestamp = LocalDateTime.now();
        this.success = false;
        this.status = PaymentStatus.PENDING;
    }

    public String getId() { return id; }
    public String getBookingId() { return bookingId; }
    public double getAmount() { return amount; }
    public String getMethod() { return method; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }
    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }
    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
    public PaymentStatus getStatus() { return status; }
    public void setStatus(PaymentStatus status) { this.status = status; }
    public String getCardLastFour() { return cardLastFour; }
    public void setCardLastFour(String cardLastFour) { this.cardLastFour = cardLastFour; }
    public String getGateway() { return gateway; }
    public void setGateway(String gateway) { this.gateway = gateway; }

    public enum PaymentStatus {
        PENDING, PROCESSING, COMPLETED, FAILED, REFUNDED
    }
}
