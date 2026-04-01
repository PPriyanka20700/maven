package com.airline.service;

import com.airline.model.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Singleton facade holding flights and managers for the demo.
 */
public class AirlineReservationSystem {
    private static AirlineReservationSystem instance;

    private final List<Flight> flights = new ArrayList<>();
    private final List<com.airline.model.Booking> bookings = new ArrayList<>();
    private final List<com.airline.model.Refund> refunds = new ArrayList<>();
    private final BookingManager bookingManager;
    private final PaymentProcessor paymentProcessor;
    private final EmailService emailService;

    private AirlineReservationSystem() {
        this.bookingManager = new BookingManager(this);
        this.paymentProcessor = new PaymentProcessor();
        this.emailService = new EmailService();
        seedSampleData();
    }

    public static synchronized AirlineReservationSystem getInstance() {
        if (instance == null) instance = new AirlineReservationSystem();
        return instance;
    }

    public List<Flight> getFlights() { return flights; }
    public BookingManager getBookingManager() { return bookingManager; }
    public PaymentProcessor getPaymentProcessor() { return paymentProcessor; }
    public EmailService getEmailService() { return emailService; }
    public java.util.List<com.airline.model.Booking> getBookings() { return bookings; }
    public void addBooking(com.airline.model.Booking booking) { bookings.add(booking); }
    public java.util.List<com.airline.model.Refund> getRefunds() { return refunds; }
    public void addRefund(com.airline.model.Refund refund) { refunds.add(refund); }

    public List<Flight> findFlights(String origin, String destination) {
        return flights.stream()
                .filter(f -> f.getOrigin().equalsIgnoreCase(origin.trim()) && f.getDestination().equalsIgnoreCase(destination.trim()))
                .collect(Collectors.toList());
    }

    private void seedSampleData() {
        // Short domestic hops
        Flight f1 = new Flight("AA-100", "SFO", "LAX", LocalDateTime.now().plusDays(1).withHour(9).withMinute(30), 90, "American Airlines", "Boeing 737");
        f1.setSeatAvailability(SeatType.ECONOMY, 50);
        f1.setSeatAvailability(SeatType.PREMIUM_ECONOMY, 10);
        f1.setSeatAvailability(SeatType.BUSINESS, 8);
        f1.setPrice(SeatType.ECONOMY, 79.99);
        f1.setPrice(SeatType.PREMIUM_ECONOMY, 149.99);
        f1.setPrice(SeatType.BUSINESS, 249.99);

        Flight f2 = new Flight("UA-110", "SFO", "SEA", LocalDateTime.now().plusDays(1).withHour(12).withMinute(15), 120, "United Airlines", "Airbus A320");
        f2.setSeatAvailability(SeatType.ECONOMY, 80);
        f2.setSeatAvailability(SeatType.PREMIUM_ECONOMY, 12);
        f2.setPrice(SeatType.ECONOMY, 99.0);
        f2.setPrice(SeatType.PREMIUM_ECONOMY, 179.0);
        f2.setStatus(FlightStatus.ON_TIME);

        // Transcontinental
        Flight f3 = new Flight("DL-200", "SFO", "JFK", LocalDateTime.now().plusDays(2).withHour(7).withMinute(0), 330, "Delta Airlines", "Boeing 767");
        f3.setSeatAvailability(SeatType.ECONOMY, 120);
        f3.setSeatAvailability(SeatType.PREMIUM_ECONOMY, 20);
        f3.setSeatAvailability(SeatType.BUSINESS, 12);
        f3.setSeatAvailability(SeatType.FIRST, 4);
        f3.setPrice(SeatType.ECONOMY, 299.0);
        f3.setPrice(SeatType.PREMIUM_ECONOMY, 549.0);
        f3.setPrice(SeatType.BUSINESS, 999.0);
        f3.setPrice(SeatType.FIRST, 1999.0);

        Flight f4 = new Flight("SW-210", "LAX", "ORD", LocalDateTime.now().plusDays(3).withHour(14).withMinute(10), 240, "Southwest Airlines", "Boeing 737");
        f4.setSeatAvailability(SeatType.ECONOMY, 150);
        f4.setSeatAvailability(SeatType.BUSINESS, 16);
        f4.setPrice(SeatType.ECONOMY, 189.0);
        f4.setPrice(SeatType.BUSINESS, 699.0);

        // International long-haul
        Flight f5 = new Flight("BA-300", "SFO", "LHR", LocalDateTime.now().plusDays(5).withHour(17).withMinute(45), 660, "British Airways", "Boeing 777");
        f5.setSeatAvailability(SeatType.ECONOMY, 220);
        f5.setSeatAvailability(SeatType.PREMIUM_ECONOMY, 40);
        f5.setSeatAvailability(SeatType.BUSINESS, 40);
        f5.setSeatAvailability(SeatType.FIRST, 8);
        f5.setPrice(SeatType.ECONOMY, 749.0);
        f5.setPrice(SeatType.PREMIUM_ECONOMY, 1299.0);
        f5.setPrice(SeatType.BUSINESS, 3499.0);
        f5.setPrice(SeatType.FIRST, 6999.0);

        Flight f6 = new Flight("BA-310", "JFK", "LHR", LocalDateTime.now().plusDays(4).withHour(20).withMinute(0), 420, "British Airways", "Airbus A350");
        f6.setSeatAvailability(SeatType.ECONOMY, 200);
        f6.setSeatAvailability(SeatType.BUSINESS, 30);
        f6.setPrice(SeatType.ECONOMY, 599.0);
        f6.setPrice(SeatType.BUSINESS, 2999.0);
        f6.setStatus(FlightStatus.DELAYED);

        // Regional / hub routes
        Flight f7 = new Flight("US-400", "MIA", "ATL", LocalDateTime.now().plusDays(1).withHour(8).withMinute(0), 90, "US Airways", "Airbus A319");
        f7.setSeatAvailability(SeatType.ECONOMY, 140);
        f7.setPrice(SeatType.ECONOMY, 129.0);

        Flight f8 = new Flight("AA-410", "ORD", "DFW", LocalDateTime.now().plusDays(2).withHour(11).withMinute(30), 150, "American Airlines", "Boeing 737");
        f8.setSeatAvailability(SeatType.ECONOMY, 160);
        f8.setSeatAvailability(SeatType.BUSINESS, 10);
        f8.setPrice(SeatType.ECONOMY, 159.0);
        f8.setPrice(SeatType.BUSINESS, 499.0);

        // Pacific routes
        Flight f9 = new Flight("NW-500", "LAX", "NRT", LocalDateTime.now().plusDays(7).withHour(13).withMinute(20), 720, "Northwest Airlines", "Boeing 787");
        f9.setSeatAvailability(SeatType.ECONOMY, 250);
        f9.setSeatAvailability(SeatType.BUSINESS, 50);
        f9.setSeatAvailability(SeatType.FIRST, 6);
        f9.setPrice(SeatType.ECONOMY, 899.0);
        f9.setPrice(SeatType.BUSINESS, 4599.0);
        f9.setPrice(SeatType.FIRST, 8999.0);

        Flight f10 = new Flight("UA-600", "SFO", "LAS", LocalDateTime.now().plusHours(20).withMinute(0), 75, "United Airlines", "Airbus A320");
        f10.setSeatAvailability(SeatType.ECONOMY, 100);
        f10.setPrice(SeatType.ECONOMY, 69.0);
        f10.setStatus(FlightStatus.CANCELLED);

        flights.add(f1);
        flights.add(f2);
        flights.add(f3);
        flights.add(f4);
        flights.add(f5);
        flights.add(f6);
        flights.add(f7);
        flights.add(f8);
        flights.add(f9);
        flights.add(f10);
    }
}
