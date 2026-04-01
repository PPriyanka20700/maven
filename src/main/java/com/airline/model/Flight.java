package com.airline.model;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Represents a flight with seat availability and pricing per seat type.
 */
public class Flight {
    private final String id;
    private String origin;
    private String destination;
    private LocalDateTime departure;
    private int durationMinutes;
    private FlightStatus status;
    private String airline;
    private String aircraft;

    // Available seats per seat type
    private final Map<SeatType, Integer> seatAvailability = new HashMap<>();
    // Price per seat type
    private final Map<SeatType, Double> pricePerSeat = new HashMap<>();

    public Flight(String id, String origin, String destination, LocalDateTime departure, int durationMinutes) {
        this(id, origin, destination, departure, durationMinutes, "Global Airways", "Boeing 737");
    }

    public Flight(String id, String origin, String destination, LocalDateTime departure, int durationMinutes, String airline, String aircraft) {
        this.id = id;
        this.origin = origin;
        this.destination = destination;
        this.departure = departure;
        this.durationMinutes = durationMinutes;
        this.airline = airline;
        this.aircraft = aircraft;
        this.status = FlightStatus.SCHEDULED;
    }

    public String getId() { return id; }
    public String getOrigin() { return origin; }
    public String getDestination() { return destination; }
    public LocalDateTime getDeparture() { return departure; }
    public int getDurationMinutes() { return durationMinutes; }
    public FlightStatus getStatus() { return status; }
    public void setStatus(FlightStatus status) { this.status = status; }
    public String getAirline() { return airline; }
    public void setAirline(String airline) { this.airline = airline; }
    public String getAircraft() { return aircraft; }
    public void setAircraft(String aircraft) { this.aircraft = aircraft; }

    public void setSeatAvailability(SeatType type, int count) { seatAvailability.put(type, count); }
    public int getSeatAvailability(SeatType type) { return seatAvailability.getOrDefault(type, 0); }
    public void setPrice(SeatType type, double price) { pricePerSeat.put(type, price); }
    public double getPrice(SeatType type) { return pricePerSeat.getOrDefault(type, 0.0); }

    /** Decrease available seats for the type by one; return true if successful. */
    public synchronized boolean reserveSeat(SeatType type) {
        int available = getSeatAvailability(type);
        if (available <= 0) return false;
        seatAvailability.put(type, available - 1);
        return true;
    }

    /** Increase seats for the type by one (used on cancellation). */
    public synchronized void releaseSeat(SeatType type) {
        seatAvailability.put(type, getSeatAvailability(type) + 1);
    }

    public Map<SeatType, Integer> getSeatAvailabilityMap() { return Collections.unmodifiableMap(seatAvailability); }
    public Map<SeatType, Double> getPriceMap() { return Collections.unmodifiableMap(pricePerSeat); }

    @Override
    public String toString() {
        return id + " — " + origin + " → " + destination + " @ " + departure;
    }
}
