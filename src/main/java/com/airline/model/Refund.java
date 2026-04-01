package com.airline.model;

import java.time.LocalDateTime;
import java.util.UUID;

/** Represents a refund for a cancelled booking. */
public class Refund {
    private final String id;
    private final String bookingId;
    private final double amount;
    private final double refundPercentage;
    private final String reason;
    private final LocalDateTime processedAt;

    public Refund(String bookingId, double originalAmount, double refundPercentage, String reason) {
        this.id = UUID.randomUUID().toString();
        this.bookingId = bookingId;
        this.amount = originalAmount * (refundPercentage / 100.0);
        this.refundPercentage = refundPercentage;
        this.reason = reason;
        this.processedAt = LocalDateTime.now();
    }

    public String getId() { return id; }
    public String getBookingId() { return bookingId; }
    public double getAmount() { return amount; }
    public double getRefundPercentage() { return refundPercentage; }
    public String getReason() { return reason; }
    public LocalDateTime getProcessedAt() { return processedAt; }

    @Override
    public String toString() {
        return String.format("Refund %s: $%.2f (%d%%) for booking %s", id, amount, (int)refundPercentage, bookingId);
    }
}
