package com.airline.model;

/** Simple seat representation. For this demo we mostly track type and number. */
public class Seat {
    private final String seatNumber;
    private final SeatType type;
    private boolean occupied;

    public Seat(String seatNumber, SeatType type) {
        this.seatNumber = seatNumber;
        this.type = type;
        this.occupied = false;
    }

    public String getSeatNumber() { return seatNumber; }
    public SeatType getType() { return type; }
    public boolean isOccupied() { return occupied; }
    public void setOccupied(boolean occupied) { this.occupied = occupied; }
}
