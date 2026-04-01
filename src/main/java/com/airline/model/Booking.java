package com.airline.model;

import java.time.LocalDateTime;
import java.util.UUID;

/** Represents a booking for a passenger on a flight. */
public class Booking {
    private final String id;
    private final Flight flight;
    private final Passenger passenger;
    private final SeatType seatType;
    private BookingStatus status;
    private final double amount;
    private final LocalDateTime createdAt;

    public Booking(Flight flight, Passenger passenger, SeatType seatType, double amount) {
        this.id = UUID.randomUUID().toString();
        this.flight = flight;
        this.passenger = passenger;
        this.seatType = seatType;
        this.amount = amount;
        this.status = BookingStatus.PENDING;
        this.createdAt = LocalDateTime.now();
    }

    public String getId() { return id; }
    public Flight getFlight() { return flight; }
    public Passenger getPassenger() { return passenger; }
    public SeatType getSeatType() { return seatType; }
    public BookingStatus getStatus() { return status; }
    public void setStatus(BookingStatus status) { this.status = status; }
    public double getAmount() { return amount; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
