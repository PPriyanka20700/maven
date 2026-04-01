# Global Airways - Professional Airline Reservation System

A modern, production-grade airline reservation system built with JavaFX demonstrating real-world features including flight search, booking management, payment processing, email confirmations, and smart refund handling.

## ✨ Features

### ✈️ Flight Management
- 10+ pre-loaded flights with real airlines, aircraft, and pricing
- Multiple seat classes: Economy, Premium Economy, Business, First
- Real-time seat availability and dynamic pricing
- Flight status tracking (Scheduled, On Time, Delayed, Cancelled)

### 🔍 Advanced Search & Filtering
- Filter by origin/destination airport codes
- Price range filtering
- Detailed flight info: airline, aircraft, duration, available seats, lowest fares

### 📋 Booking System
- Multi-step flow: Search → Enter Details → Payment → Confirmation
- My Bookings dashboard with full history
- Easy cancellation with automatic refund calculation

### 💳 Payment & Validation
- Secure payment methods: CARD, PAYPAL, numeric tokens
- Email validation (RFC compliant)
- Phone validation (exactly 10 digits)
- Real-time validation feedback

### 📧 Email Confirmations
- Automatic booking confirmation emails with full details
- Cancellation & refund notification emails
- Simulated email delivery visible in console
- Background thread processing (500ms delay)

### 🔄 Smart Refund Management
- Full refund (100%) if cancelled < 24 hours before departure
- Partial refund (50%) if cancelled < 7 days
- Non-refundable after 7 days
- Automatic refund notifications

## 🚀 Quick Start

```bash
cd "d:\aikr line system"
mvn clean javafx:run
```

## 📖 Usage Guide

### Search Flights
1. Open **Flight Search** tab
2. Enter origin (SFO) and destination (LAX)
3. Set maximum price (optional)
4. Click **Search**

### Book a Flight
1. Select a flight → Click **Book Selected Flight**
2. Enter passenger details:
   - Name: John Doe
   - Email: john@example.com (must be valid format)
   - Phone: 2125552671 (exactly 10 digits)
3. Choose seat class (Economy/Premium/Business/First)
4. Click **Create Booking & Pay**

### Process Payment
1. Enter payment method: `CARD`, `PAYPAL`, or `123456789012`
2. Click **Pay Now**
3. See confirmation in console within 1 second

### Manage Bookings
1. Click **Booking** tab
2. View all your bookings in table
3. Select a booking and manage it
4. Cancel to receive automatic refund

## 📚 Sample Flights
- **AA-100**: American Airlines, SFO→LAX, 90 min, from $79.99
- **DL-200**: Delta Airlines, SFO→JFK, 330 min, from $299
- **BA-300**: British Airways, SFO→LHR, 660 min, from $749
- **NW-500**: Northwest Airlines, LAX→NRT, 720 min, from $899

## 🏗️ System Architecture

```
src/main/java/com/airline/
├── model/              Booking, Flight, Passenger, Payment, Refund entities
├── service/            ReservationSystem, BookingManager, EmailService, 
│                       PaymentProcessor, ValidationUtil
└── ui/                 MainApp, FlightSearchView, BookingView, PaymentView
```

## 🛠️ Technology Stack
- **Language**: Java 11+
- **UI Framework**: JavaFX
- **Build Tool**: Maven
- **Styling**: Professional CSS (modern, responsive)
- **Threading**: Background email processing with Thread pool

## 📋 Project Structure
Java sources: `src/main/java/com/airline`
Resources: `src/main/resources/`
Build output: `target/`

## 📧 Email Output Example
```
==================================================
📧 EMAIL CONFIRMATION SENT
==================================================
To: john@example.com
Subject: ✈ Booking Confirmed — AA-100
--------------------------------------------------
Dear John Doe,

Your flight booking has been confirmed!

BOOKING DETAILS:
Booking ID: abc-123-def
Flight: AA-100 (SFO → LAX)
Airline: American Airlines | Aircraft: Boeing 737
Departure: Feb 01 09:30
Seat Type: BUSINESS
Amount Paid: $249.99
Payment Method: CARD

Please arrive 2 hours before departure.
==================================================
```

## 🔧 Commands
Build: `mvn clean package`
Run: `mvn javafx:run`
Run JAR: `java -cp "target/classes;target/dependency/*" com.airline.ui.MainApp`

---

**Enjoy booking with Global Airways! ✈️**
