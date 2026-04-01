package com.airline.ui;

import com.airline.model.Booking;
import com.airline.model.Flight;
import com.airline.model.Passenger;
import com.airline.model.SeatType;
import com.airline.service.AirlineReservationSystem;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * Booking form. Collects passenger details and seat class and creates a booking through BookingManager.
 */
public class BookingView {
    public static Scene createScene(Stage stage, AirlineReservationSystem system) {
        // if called without flight selection, show user's bookings
        return createScene(stage, system, null);
    }

    public static Scene createScene(Stage stage, AirlineReservationSystem system, Flight selectedFlight) {
        VBox root = new VBox(10);
        root.setPadding(new Insets(12));

        if (selectedFlight == null) {
            Label header = new Label("My Bookings");

            TableView<Booking> table = new TableView<>();
            TableColumn<Booking, String> idCol = new TableColumn<>("Booking ID");
            idCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getId()));
            TableColumn<Booking, String> flightCol = new TableColumn<>("Flight");
            flightCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getFlight().getId()));
            TableColumn<Booking, String> paxCol = new TableColumn<>("Passenger");
            paxCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getPassenger().getName()));
            TableColumn<Booking, String> seatCol = new TableColumn<>("Seat");
            seatCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getSeatType().name()));
            TableColumn<Booking, String> statusCol = new TableColumn<>("Status");
            statusCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getStatus().name()));
            TableColumn<Booking, String> amountCol = new TableColumn<>("Amount");
            amountCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(String.format("$%.2f", data.getValue().getAmount())));

            table.getColumns().addAll(idCol, flightCol, paxCol, seatCol, statusCol, amountCol);
            table.getItems().setAll(system.getBookings());

            Button viewBtn = new Button("View / Manage");
            viewBtn.setOnAction(e -> {
                Booking sel = table.getSelectionModel().getSelectedItem();
                if (sel == null) { new Alert(Alert.AlertType.WARNING, "Select a booking first").showAndWait(); return; }
                stage.setScene(PaymentView.createScene(stage, system, sel));
            });

            Button back = new Button("Search Flights");
            back.setOnAction(e -> stage.setScene(FlightSearchView.createScene(stage, system)));

            root.getChildren().addAll(header, table, viewBtn, back);
            return new Scene(root, 800, 480);
        }

        Label header = new Label("Booking — " + selectedFlight.getId());

        GridPane form = new GridPane();
        form.setHgap(8);
        form.setVgap(8);

        TextField nameFld = new TextField();
        TextField emailFld = new TextField();
        TextField phoneFld = new TextField();

        ComboBox<SeatType> seatTypeBox = new ComboBox<>();
        seatTypeBox.getItems().addAll(SeatType.values());
        seatTypeBox.getSelectionModel().select(SeatType.ECONOMY);

        form.addRow(0, new Label("Name:"), nameFld);
        form.addRow(1, new Label("Email:"), emailFld);
        form.addRow(2, new Label("Phone:"), phoneFld);
        form.addRow(3, new Label("Seat Type:"), seatTypeBox);

        Button createBtn = new Button("Create Booking & Pay");
        createBtn.setOnAction(e -> {
            String name = nameFld.getText();
            String email = emailFld.getText();
            String phone = phoneFld.getText();
            if (name == null || name.isBlank()) { new Alert(Alert.AlertType.WARNING, "Enter passenger name").showAndWait(); return; }
            if (!com.airline.service.ValidationUtil.isValidEmail(email)) { new Alert(Alert.AlertType.WARNING, "Enter a valid email address (e.g., user@example.com)").showAndWait(); return; }
            if (!com.airline.service.ValidationUtil.isValidPhone(phone)) { new Alert(Alert.AlertType.WARNING, "Enter a valid 10-digit phone number (e.g., 2125552671)").showAndWait(); return; }

            Passenger passenger = new Passenger(java.util.UUID.randomUUID().toString(), name, email, phone);
            SeatType seatType = seatTypeBox.getValue();

            Booking booking = system.getBookingManager().createBooking(selectedFlight, passenger, seatType);
            if (booking == null) {
                new Alert(Alert.AlertType.ERROR, "No seats available for selected class").showAndWait();
                return;
            }

            // Move to payment screen with the created booking
            stage.setScene(PaymentView.createScene(stage, system, booking));
        });

        Button backBtn = new Button("Back");
        backBtn.setOnAction(e -> stage.setScene(FlightSearchView.createScene(stage, system)));

        root.getChildren().addAll(header, form, createBtn, backBtn);
        return new Scene(root, 600, 420);
    }
}
