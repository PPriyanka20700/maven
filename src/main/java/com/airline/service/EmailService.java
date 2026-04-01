package com.airline.service;

import com.airline.model.Booking;
import com.airline.model.Payment;
import com.airline.model.Refund;

/**
 * Simple email sending simulation for demo purposes.
 * Sends confirmation and cancellation emails asynchronously with a brief delay.
 */
public class EmailService {
    /**
     * Schedule and send a booking confirmation email asynchronously after 500ms.
     */
    public void sendBookingConfirmationAsync(Booking booking, Payment payment) {
        new Thread(() -> {
            try {
                Thread.sleep(500);  // Brief delay to ensure console is visible
                sendBookingConfirmation(booking, payment);
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
            }
        }, "EmailService-Confirmation").start();
    }

    /**
     * Immediately send (simulate) the booking confirmation email.
     */
    public boolean sendBookingConfirmation(Booking booking, Payment payment) {
        if (booking == null || booking.getPassenger() == null || booking.getPassenger().getEmail() == null) {
            System.err.println("[EMAIL] ERROR: Invalid booking or passenger email");
            return false;
        }
        
        String to = booking.getPassenger().getEmail();
        String subject = "✈ Booking Confirmed — " + booking.getFlight().getId();
        String body = String.format(
            "Dear %s,\n\n" +
            "Your flight booking has been confirmed!\n\n" +
            "BOOKING DETAILS:\n" +
            "Booking ID: %s\n" +
            "Flight: %s (%s → %s)\n" +
            "Airline: %s | Aircraft: %s\n" +
            "Departure: %s\n" +
            "Seat Type: %s\n" +
            "Amount Paid: $%.2f\n" +
            "Payment Method: %s\n\n" +
            "Please arrive at the airport 2 hours before departure.\n" +
            "Have a great flight!\n\n" +
            "Best regards,\nGlobal Airways",
            booking.getPassenger().getName(), 
            booking.getId(), 
            booking.getFlight().getId(),
            booking.getFlight().getOrigin(),
            booking.getFlight().getDestination(),
            booking.getFlight().getAirline(),
            booking.getFlight().getAircraft(),
            booking.getFlight().getDeparture(),
            booking.getSeatType().name(),
            booking.getAmount(),
            payment != null ? payment.getMethod() : "N/A"
        );

        System.out.println("\n" + "=".repeat(50));
        System.out.println("📧 EMAIL CONFIRMATION SENT");
        System.out.println("=".repeat(50));
        System.out.println("To: " + to);
        System.out.println("Subject: " + subject);
        System.out.println("-".repeat(50));
        System.out.println(body);
        System.out.println("=".repeat(50) + "\n");
        return true;
    }

    /**
     * Send a cancellation and refund email.
     */
    public boolean sendCancellationEmail(Booking booking, Refund refund) {
        if (booking == null || booking.getPassenger() == null || booking.getPassenger().getEmail() == null) {
            System.err.println("[EMAIL] ERROR: Invalid booking or passenger email");
            return false;
        }
        
        String to = booking.getPassenger().getEmail();
        String subject = "✗ Booking Cancelled — Refund Processed";
        String body = String.format(
            "Dear %s,\n\n" +
            "Your flight booking has been cancelled.\n\n" +
            "CANCELLATION DETAILS:\n" +
            "Booking ID: %s\n" +
            "Flight: %s (%s → %s)\n" +
            "Original Amount: $%.2f\n" +
            "Refund Percentage: %.0f%%\n" +
            "Refund Amount: $%.2f\n" +
            "Refund Reason: %s\n\n" +
            "The refund will be processed to your original payment method within 5-7 business days.\n\n" +
            "Thank you for your understanding.\n\n" +
            "Best regards,\nGlobal Airways",
            booking.getPassenger().getName(), 
            booking.getId(), 
            booking.getFlight().getId(),
            booking.getFlight().getOrigin(),
            booking.getFlight().getDestination(),
            booking.getAmount(),
            refund.getRefundPercentage(),
            refund.getAmount(),
            refund.getReason()
        );

        System.out.println("\n" + "=".repeat(50));
        System.out.println("📧 CANCELLATION & REFUND EMAIL SENT");
        System.out.println("=".repeat(50));
        System.out.println("To: " + to);
        System.out.println("Subject: " + subject);
        System.out.println("-".repeat(50));
        System.out.println(body);
        System.out.println("=".repeat(50) + "\n");
        return true;
    }
}

