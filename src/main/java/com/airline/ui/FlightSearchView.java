package com.airline.ui;

import com.airline.model.Flight;
import com.airline.service.AirlineReservationSystem;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Flight search view with filters and detailed flight information.
 */
public class FlightSearchView {
    public static Scene createScene(Stage stage, AirlineReservationSystem system) {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(16));
        root.setStyle("-fx-font-family: 'Segoe UI', 'Helvetica Neue'; -fx-font-size: 12;");

        // Search and filter controls
        VBox controls = new VBox(12);
        controls.setStyle("-fx-border-color: #e0e0e0; -fx-border-radius: 4; -fx-padding: 16;");

        Label searchTitle = new Label("Find Flights");
        searchTitle.setStyle("-fx-font-size: 16; -fx-font-weight: bold; -fx-text-fill: #1e40af;");

        HBox searchRow = new HBox(12);
        TextField originFld = new TextField();
        originFld.setPromptText("Origin (e.g. SFO)");
        originFld.setPrefWidth(120);
        TextField destFld = new TextField();
        destFld.setPromptText("Destination (e.g. LAX)");
        destFld.setPrefWidth(120);
        
        Spinner<Double> maxPriceSpinner = new Spinner<>(0, 10000, 10000, 100);
        maxPriceSpinner.setPrefWidth(120);
        Label priceLabel = new Label("Max Price: $");
        
        Button searchBtn = new Button("Search");
        searchBtn.setStyle("-fx-padding: 8 20; -fx-font-size: 12; -fx-font-weight: bold;");
        searchRow.getChildren().addAll(originFld, destFld, priceLabel, maxPriceSpinner, searchBtn);

        controls.getChildren().addAll(searchTitle, searchRow);
        root.setTop(controls);

        // Flights table
        TableView<Flight> table = new TableView<>();
        TableColumn<Flight, String> idCol = new TableColumn<>("Flight");
        idCol.setPrefWidth(80);
        idCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getId()));

        TableColumn<Flight, String> airlineCol = new TableColumn<>("Airline");
        airlineCol.setPrefWidth(140);
        airlineCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getAirline()));

        TableColumn<Flight, String> routeCol = new TableColumn<>("Route");
        routeCol.setPrefWidth(100);
        routeCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getOrigin() + "→" + data.getValue().getDestination()));

        TableColumn<Flight, String> departCol = new TableColumn<>("Departure");
        departCol.setPrefWidth(150);
        departCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getDeparture().format(DateTimeFormatter.ofPattern("MMM dd HH:mm"))));

        TableColumn<Flight, String> durationCol = new TableColumn<>("Duration");
        durationCol.setPrefWidth(80);
        durationCol.setCellValueFactory(data -> {
            int mins = data.getValue().getDurationMinutes();
            return new javafx.beans.property.SimpleStringProperty((mins / 60) + "h " + (mins % 60) + "m");
        });

        TableColumn<Flight, String> priceCol = new TableColumn<>("Lowest Price");
        priceCol.setPrefWidth(100);
        priceCol.setCellValueFactory(data -> {
            double lowest = data.getValue().getPriceMap().values().stream().mapToDouble(p -> p).min().orElse(0);
            return new javafx.beans.property.SimpleStringProperty(String.format("$%.0f", lowest));
        });

        TableColumn<Flight, String> seatsCol = new TableColumn<>("Seats Available");
        seatsCol.setPrefWidth(120);
        seatsCol.setCellValueFactory(data -> {
            int total = data.getValue().getSeatAvailabilityMap().values().stream().mapToInt(i -> i).sum();
            return new javafx.beans.property.SimpleStringProperty(total + " seats");
        });

        TableColumn<Flight, String> statusCol = new TableColumn<>("Status");
        statusCol.setPrefWidth(90);
        statusCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getStatus().name()));

        table.getColumns().addAll(idCol, airlineCol, routeCol, departCol, durationCol, priceCol, seatsCol, statusCol);

        ObservableList<Flight> rows = FXCollections.observableArrayList(system.getFlights());
        table.setItems(rows);

        // Action buttons
        HBox actions = new HBox(10);
        actions.setPadding(new Insets(12, 0, 0, 0));

        Button bookBtn = new Button("Book Selected Flight");
        bookBtn.setStyle("-fx-padding: 10 30; -fx-font-size: 12; -fx-font-weight: bold; -fx-text-fill: white; -fx-background-color: #16a34a;");
        bookBtn.setOnAction(e -> {
            Flight sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) {
                new Alert(Alert.AlertType.WARNING, "Select a flight first").showAndWait();
                return;
            }
            stage.setScene(BookingView.createScene(stage, system, sel));
        });

        searchBtn.setOnAction(e -> {
            String origin = originFld.getText();
            String dest = destFld.getText();
            double maxPrice = maxPriceSpinner.getValue();
            if (origin == null || origin.isBlank() || dest == null || dest.isBlank()) {
                rows.setAll(system.getFlights());
            } else {
                List<Flight> found = system.findFlights(origin, dest);
                found = found.stream().filter(f -> f.getPriceMap().values().stream().anyMatch(p -> p <= maxPrice)).collect(java.util.stream.Collectors.toList());
                rows.setAll(found);
            }
        });

        actions.getChildren().add(bookBtn);
        root.setBottom(actions);
        root.setCenter(table);

        return new Scene(root, 1200, 700);
    }
}
