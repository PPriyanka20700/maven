package com.airline.ui;

import com.airline.model.Booking;
import com.airline.model.Payment;
import com.airline.service.AirlineReservationSystem;
import com.airline.service.PaymentProcessor.PaymentRequest;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * Enhanced payment screen with real card processing, validation, and professional UI.
 */
public class PaymentView {
    public static Scene createScene(Stage stage, AirlineReservationSystem system) {
        VBox root = new VBox(8);
        root.setPadding(new Insets(12));
        Label lbl = new Label("Open Payment page from a booking flow.");
        Button back = new Button("Search Flights");
        back.setOnAction(e -> stage.setScene(FlightSearchView.createScene(stage, system)));
        root.getChildren().addAll(lbl, back);
        return new Scene(root, 500, 300);
    }

    public static Scene createScene(Stage stage, AirlineReservationSystem system, Booking booking) {
        VBox root = new VBox(15);
        root.setPadding(new Insets(20));
        root.setAlignment(Pos.CENTER);

        // Header
        Label title = new Label("Payment Details");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #1f2937;");
        
        Label details = new Label(String.format("Flight: %s | Passenger: %s | Amount: $%.2f", 
            booking.getFlight().getId(), booking.getPassenger().getName(), booking.getAmount()));
        details.setStyle("-fx-text-fill: #6b7280;");

        // Payment Method Selection
        ToggleGroup paymentGroup = new ToggleGroup();
        RadioButton cardRadio = new RadioButton("Credit/Debit Card");
        RadioButton paypalRadio = new RadioButton("PayPal");
        RadioButton tokenRadio = new RadioButton("Payment Token");
        
        cardRadio.setToggleGroup(paymentGroup);
        paypalRadio.setToggleGroup(paymentGroup);
        tokenRadio.setToggleGroup(paymentGroup);
        cardRadio.setSelected(true);
        
        HBox paymentMethods = new HBox(15, cardRadio, paypalRadio, tokenRadio);
        paymentMethods.setAlignment(Pos.CENTER);

        // Card Details Form
        VBox cardForm = createCardForm();
        
        // PayPal Form
        VBox paypalForm = createPayPalForm();
        
        // Token Form
        VBox tokenForm = createTokenForm();
        
        // Show/hide forms based on selection
        cardRadio.setOnAction(e -> {
            cardForm.setVisible(true);
            cardForm.setManaged(true);
            paypalForm.setVisible(false);
            paypalForm.setManaged(false);
            tokenForm.setVisible(false);
            tokenForm.setManaged(false);
        });
        
        paypalRadio.setOnAction(e -> {
            cardForm.setVisible(false);
            cardForm.setManaged(false);
            paypalForm.setVisible(true);
            paypalForm.setManaged(true);
            tokenForm.setVisible(false);
            tokenForm.setManaged(false);
        });
        
        tokenRadio.setOnAction(e -> {
            cardForm.setVisible(false);
            cardForm.setManaged(false);
            paypalForm.setVisible(false);
            paypalForm.setManaged(false);
            tokenForm.setVisible(true);
            tokenForm.setManaged(true);
        });

        // Processing indicator
        ProgressIndicator progressIndicator = new ProgressIndicator();
        progressIndicator.setVisible(false);
        Label processingLabel = new Label("Processing payment...");
        processingLabel.setVisible(false);

        // Action Buttons
        Button payBtn = new Button("Pay Now");
        payBtn.setStyle("-fx-background-color: #10b981; -fx-text-fill: white; -fx-padding: 12 30; -fx-font-size: 14px; -fx-font-weight: bold;");
        
        Button cancelBtn = new Button("Cancel Booking");
        cancelBtn.setStyle("-fx-background-color: #ef4444; -fx-text-fill: white; -fx-padding: 12 30; -fx-font-size: 14px;");
        
        HBox buttonBox = new HBox(15, payBtn, cancelBtn);
        buttonBox.setAlignment(Pos.CENTER);

        // Payment processing
        payBtn.setOnAction(e -> {
            PaymentRequest request = new PaymentRequest();
            request.setAmount(booking.getAmount());
            
            if (cardRadio.isSelected()) {
                request.setMethod("CARD");
                request.setCardNumber(getText(((TextField) cardForm.getChildren().get(1))));
                request.setCvv(getText(((TextField) cardForm.getChildren().get(3))));
                request.setExpiry(getText(((TextField) cardForm.getChildren().get(5))));
                request.setCardholderName(getText(((TextField) cardForm.getChildren().get(7))));
            } else if (paypalRadio.isSelected()) {
                request.setMethod("PAYPAL");
                request.setEmail(getText(((TextField) paypalForm.getChildren().get(1))));
            } else {
                request.setMethod("TOKEN");
                request.setCardNumber(getText(((TextField) tokenForm.getChildren().get(1))));
            }
            
            // Show processing state
            payBtn.setDisable(true);
            progressIndicator.setVisible(true);
            processingLabel.setVisible(true);
            
            // Process payment asynchronously
            system.getPaymentProcessor().processPaymentAsync(booking, request)
                .thenAccept(payment -> {
                    Platform.runLater(() -> {
                        progressIndicator.setVisible(false);
                        processingLabel.setVisible(false);
                        payBtn.setDisable(false);
                        
                        if (payment.isSuccess()) {
                            system.getBookingManager().confirmBooking(booking, payment);
                            Alert successAlert = new Alert(Alert.AlertType.INFORMATION);
                            successAlert.setTitle("Payment Successful");
                            successAlert.setHeaderText("Payment Completed Successfully");
                            successAlert.setContentText(String.format(
                                "Transaction ID: %s\nGateway: %s\nAmount: $%.2f\n%s\n\nBooking confirmed! Sending email confirmation...",
                                payment.getTransactionId(),
                                payment.getGateway(),
                                payment.getAmount(),
                                payment.getCardLastFour() != null ? "Card: " + payment.getCardLastFour() : ""
                            ));
                            successAlert.showAndWait();
                            
                            // Allow a brief moment for email to be sent in background
                            try { Thread.sleep(600); } catch (InterruptedException ie) { }
                            stage.setScene(FlightSearchView.createScene(stage, system));
                        } else {
                            Alert errorAlert = new Alert(Alert.AlertType.ERROR);
                            errorAlert.setTitle("Payment Failed");
                            errorAlert.setHeaderText("Payment Processing Failed");
                            errorAlert.setContentText("Error: " + payment.getErrorMessage());
                            errorAlert.showAndWait();
                        }
                    });
                })
                .exceptionally(throwable -> {
                    Platform.runLater(() -> {
                        progressIndicator.setVisible(false);
                        processingLabel.setVisible(false);
                        payBtn.setDisable(false);
                        
                        Alert errorAlert = new Alert(Alert.AlertType.ERROR);
                        errorAlert.setTitle("Payment Error");
                        errorAlert.setHeaderText("Payment Processing Error");
                        errorAlert.setContentText("An error occurred while processing your payment. Please try again.");
                        errorAlert.showAndWait();
                    });
                    return null;
                });
        });
        
        cancelBtn.setOnAction(e -> {
            ButtonType result = new Alert(Alert.AlertType.CONFIRMATION, 
                "Are you sure you want to cancel this booking? You may be eligible for a refund based on cancellation timing.")
                .showAndWait().orElse(ButtonType.CANCEL);
            if (result == ButtonType.OK) {
                com.airline.model.Refund refund = system.getBookingManager().cancelBooking(booking);
                new Alert(Alert.AlertType.INFORMATION, String.format("Booking cancelled. Refund: $%.2f (%.0f%%)", 
                    refund.getAmount(), refund.getRefundPercentage())).showAndWait();
                stage.setScene(FlightSearchView.createScene(stage, system));
            }
        });

        root.getChildren().addAll(title, details, paymentMethods, cardForm, paypalForm, tokenForm, 
                                 progressIndicator, processingLabel, buttonBox);
        
        // Initially hide non-card forms
        paypalForm.setVisible(false);
        paypalForm.setManaged(false);
        tokenForm.setVisible(false);
        tokenForm.setManaged(false);
        
        return new Scene(root, 650, 500);
    }
    
    private static VBox createCardForm() {
        VBox form = new VBox(10);
        form.setPadding(new Insets(15));
        form.setStyle("-fx-background-color: #f9fafb; -fx-border-color: #e5e7eb; -fx-border-radius: 5; -fx-background-radius: 5;");
        
        form.getChildren().addAll(
            new Label("Card Number:"),
            createTextField("1234 5678 9012 3456", 20),
            new Label("CVV:"),
            createTextField("123", 5),
            new Label("Expiry (MM/YY):"),
            createTextField("12/24", 7),
            new Label("Cardholder Name:"),
            createTextField("John Doe", 30)
        );
        
        return form;
    }
    
    private static VBox createPayPalForm() {
        VBox form = new VBox(10);
        form.setPadding(new Insets(15));
        form.setStyle("-fx-background-color: #f9fafb; -fx-border-color: #e5e7eb; -fx-border-radius: 5; -fx-background-radius: 5;");
        
        form.getChildren().addAll(
            new Label("PayPal Email:"),
            createTextField("your-email@example.com", 30),
            new Label("You will be redirected to PayPal to complete the payment.")
        );
        
        return form;
    }
    
    private static VBox createTokenForm() {
        VBox form = new VBox(10);
        form.setPadding(new Insets(15));
        form.setStyle("-fx-background-color: #f9fafb; -fx-border-color: #e5e7eb; -fx-border-radius: 5; -fx-background-radius: 5;");
        
        form.getChildren().addAll(
            new Label("Payment Token:"),
            createTextField("1234567890123456", 20),
            new Label("Enter your saved payment token.")
        );
        
        return form;
    }
    
    private static TextField createTextField(String prompt, int prefWidth) {
        TextField field = new TextField();
        field.setPromptText(prompt);
        field.setPrefWidth(prefWidth);
        return field;
    }
    
    private static String getText(TextField field) {
        return field.getText() != null ? field.getText().trim() : "";
    }
}
