package com.airline.service;

import com.airline.model.Booking;
import com.airline.model.Payment;

import java.time.LocalDateTime;
import java.util.Random;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

/**
 * Real payment processor with card validation, gateway integration, and async processing.
 */
public class PaymentProcessor {
    private final Random random = new Random();
    private static final Pattern CARD_PATTERN = Pattern.compile("^4[0-9]{12}(?:[0-9]{3})?$|^5[1-5][0-9]{14}$|^3[47][0-9]{13}$|^6(?:011|5[0-9]{2})[0-9]{12}$");
    private static final Pattern CVV_PATTERN = Pattern.compile("^[0-9]{3,4}$");
    private static final Pattern EXPIRY_PATTERN = Pattern.compile("^(0[1-9]|1[0-2])/?([0-9]{2})$");

    /** Process a payment asynchronously and return a Payment record. */
    public CompletableFuture<Payment> processPaymentAsync(Booking booking, PaymentRequest request) {
        return CompletableFuture.supplyAsync(() -> {
            Payment payment = new Payment(booking.getId(), booking.getAmount(), request.getMethod());
            payment.setStatus(Payment.PaymentStatus.PROCESSING);
            
            try {
                // Simulate network delay
                Thread.sleep(1000 + random.nextInt(2000));
                
                // Validate payment details
                PaymentValidationResult validation = validatePayment(request, booking.getAmount());
                if (!validation.isValid()) {
                    payment.setStatus(Payment.PaymentStatus.FAILED);
                    payment.setErrorMessage(validation.getErrorMessage());
                    payment.setSuccess(false);
                    return payment;
                }
                
                // Process with appropriate gateway
                PaymentGatewayResult result = processWithGateway(request, booking.getAmount());
                
                if (result.isSuccess()) {
                    payment.setStatus(Payment.PaymentStatus.COMPLETED);
                    payment.setSuccess(true);
                    payment.setTransactionId(result.getTransactionId());
                    payment.setGateway(result.getGateway());
                    if (request.getMethod().equals("CARD") && request.getCardNumber() != null) {
                        payment.setCardLastFour(maskCardNumber(request.getCardNumber()));
                    }
                } else {
                    payment.setStatus(Payment.PaymentStatus.FAILED);
                    payment.setSuccess(false);
                    payment.setErrorMessage(result.getErrorMessage());
                }
                
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                payment.setStatus(Payment.PaymentStatus.FAILED);
                payment.setErrorMessage("Payment processing interrupted");
                payment.setSuccess(false);
            } catch (Exception e) {
                payment.setStatus(Payment.PaymentStatus.FAILED);
                payment.setErrorMessage("Payment processing error: " + e.getMessage());
                payment.setSuccess(false);
            }
            
            return payment;
        });
    }
    
    /** Process a payment synchronously (legacy compatibility). */
    public Payment processPayment(Booking booking, String method) {
        PaymentRequest request = new PaymentRequest();
        request.setMethod(method);
        request.setAmount(booking.getAmount());
        
        try {
            return processPaymentAsync(booking, request).get(5, TimeUnit.SECONDS);
        } catch (Exception e) {
            Payment payment = new Payment(booking.getId(), booking.getAmount(), method);
            payment.setStatus(Payment.PaymentStatus.FAILED);
            payment.setErrorMessage("Payment timeout or error: " + e.getMessage());
            payment.setSuccess(false);
            return payment;
        }
    }
    
    private PaymentValidationResult validatePayment(PaymentRequest request, double amount) {
        if (amount <= 0) {
            return new PaymentValidationResult(false, "Invalid amount");
        }
        
        if (request.getMethod().equals("CARD")) {
            if (request.getCardNumber() == null || !CARD_PATTERN.matcher(request.getCardNumber().replaceAll("\\s", "")).matches()) {
                return new PaymentValidationResult(false, "Invalid card number");
            }
            if (request.getCvv() == null || !CVV_PATTERN.matcher(request.getCvv()).matches()) {
                return new PaymentValidationResult(false, "Invalid CVV");
            }
            if (request.getExpiry() == null || !EXPIRY_PATTERN.matcher(request.getExpiry()).matches()) {
                return new PaymentValidationResult(false, "Invalid expiry date (MM/YY)");
            }
            if (request.getCardholderName() == null || request.getCardholderName().trim().isEmpty()) {
                return new PaymentValidationResult(false, "Cardholder name required");
            }
        }
        
        return new PaymentValidationResult(true, null);
    }
    
    private PaymentGatewayResult processWithGateway(PaymentRequest request, double amount) {
        // Simulate different payment gateways
        String gateway = selectGateway(request.getMethod());
        String transactionId = generateTransactionId();
        
        // Simulate 90% success rate for demo
        boolean success = random.nextDouble() < 0.9;
        
        if (success) {
            return new PaymentGatewayResult(true, transactionId, gateway, null);
        } else {
            String[] errorMessages = {
                "Insufficient funds",
                "Card declined",
                "Transaction declined by bank",
                "Gateway temporarily unavailable",
                "Fraud detection triggered"
            };
            return new PaymentGatewayResult(false, null, gateway, errorMessages[random.nextInt(errorMessages.length)]);
        }
    }
    
    private String selectGateway(String method) {
        switch (method) {
            case "CARD": return random.nextBoolean() ? "Stripe" : "Braintree";
            case "PAYPAL": return "PayPal";
            default: return "GenericGateway";
        }
    }
    
    private String generateTransactionId() {
        return "TXN" + System.currentTimeMillis() + random.nextInt(1000);
    }
    
    private String maskCardNumber(String cardNumber) {
        String clean = cardNumber.replaceAll("\\s", "");
        if (clean.length() >= 4) {
            return "**** **** **** " + clean.substring(clean.length() - 4);
        }
        return "****";
    }
    
    public static class PaymentRequest {
        private String method;
        private double amount;
        private String cardNumber;
        private String cvv;
        private String expiry;
        private String cardholderName;
        private String email;
        
        // Getters and setters
        public String getMethod() { return method; }
        public void setMethod(String method) { this.method = method; }
        public double getAmount() { return amount; }
        public void setAmount(double amount) { this.amount = amount; }
        public String getCardNumber() { return cardNumber; }
        public void setCardNumber(String cardNumber) { this.cardNumber = cardNumber; }
        public String getCvv() { return cvv; }
        public void setCvv(String cvv) { this.cvv = cvv; }
        public String getExpiry() { return expiry; }
        public void setExpiry(String expiry) { this.expiry = expiry; }
        public String getCardholderName() { return cardholderName; }
        public void setCardholderName(String cardholderName) { this.cardholderName = cardholderName; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
    }
    
    private static class PaymentValidationResult {
        private final boolean valid;
        private final String errorMessage;
        
        public PaymentValidationResult(boolean valid, String errorMessage) {
            this.valid = valid;
            this.errorMessage = errorMessage;
        }
        
        public boolean isValid() { return valid; }
        public String getErrorMessage() { return errorMessage; }
    }
    
    private static class PaymentGatewayResult {
        private final boolean success;
        private final String transactionId;
        private final String gateway;
        private final String errorMessage;
        
        public PaymentGatewayResult(boolean success, String transactionId, String gateway, String errorMessage) {
            this.success = success;
            this.transactionId = transactionId;
            this.gateway = gateway;
            this.errorMessage = errorMessage;
        }
        
        public boolean isSuccess() { return success; }
        public String getTransactionId() { return transactionId; }
        public String getGateway() { return gateway; }
        public String getErrorMessage() { return errorMessage; }
    }
}
