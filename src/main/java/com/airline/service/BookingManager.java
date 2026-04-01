package com.airline.service;

import com.airline.model.*;

/**
 * Handles booking creation, confirmation, cancellation and refunds.
 * This is an in-memory, thread-safe minimal manager for demo purposes.
 */
public class BookingManager {
    private final AirlineReservationSystem system;

    public BookingManager(AirlineReservationSystem system) {
        this.system = system;
    }

    /**
     * Attempt to create a booking by reserving a seat. Returns a Booking on success, or null if no seat.
     */
    public Booking createBooking(Flight flight, Passenger passenger, SeatType seatType) {
        // check availability and reserve seat atomically inside Flight
        boolean reserved = flight.reserveSeat(seatType);
        if (!reserved) return null;

        double amount = flight.getPrice(seatType);
        Booking booking = new Booking(flight, passenger, seatType, amount);
        // persist booking in system (remains PENDING until payment confirms)
        system.addBooking(booking);
        return booking;
    }

    public void confirmBooking(Booking booking, Payment payment) {
        booking.setStatus(BookingStatus.CONFIRMED);
        // send confirmation email asynchronously (simulated delivery after 1 second)
        try {
            system.getEmailService().sendBookingConfirmationAsync(booking, payment);
        } catch (Exception ex) {
            System.err.println("Failed to schedule confirmation email: " + ex.getMessage());
        }
    }

    /**
     * Cancel a booking and process a refund based on cancellation timing.
     * Full refund if < 24 hours from departure; 50% if < 7 days; 0% otherwise.
     */
    public Refund cancelBooking(Booking booking) {
        booking.setStatus(BookingStatus.CANCELLED);
        booking.getFlight().releaseSeat(booking.getSeatType());

        double refundPercentage = 0.0;
        long hoursUntilDeparture = java.time.temporal.ChronoUnit.HOURS.between(java.time.LocalDateTime.now(), booking.getFlight().getDeparture());
        
        if (hoursUntilDeparture > 24 * 7) {
            refundPercentage = 0.0;  // Non-refundable
        } else if (hoursUntilDeparture > 24) {
            refundPercentage = 50.0;  // Partial refund
        } else {
            refundPercentage = 100.0;  // Full refund
        }

        Refund refund = new Refund(booking.getId(), booking.getAmount(), refundPercentage, "User cancellation");
        system.addRefund(refund);
        
        // Send cancellation email
        try {
            system.getEmailService().sendCancellationEmail(booking, refund);
        } catch (Exception ex) {
            System.err.println("Failed to send cancellation email: " + ex.getMessage());
        }

        return refund;
    }
}
