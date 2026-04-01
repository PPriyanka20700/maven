package com.airline.ui;

import com.airline.service.AirlineReservationSystem;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

/**
 * Entry point for the JavaFX application. Provides basic navigation between screens.
 */
public class MainApp extends Application {
    private Stage primaryStage;
    private final AirlineReservationSystem system = AirlineReservationSystem.getInstance();

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        stage.setTitle("Airline Reservation System");

        BorderPane root = new BorderPane();
        HBox topBar = new HBox(8);

        Button searchBtn = new Button("Flight Search");
        Button bookingBtn = new Button("Booking");
        Button paymentBtn = new Button("Payment");

        searchBtn.setOnAction(e -> primaryStage.setScene(FlightSearchView.createScene(primaryStage, system)));
        bookingBtn.setOnAction(e -> primaryStage.setScene(BookingView.createScene(primaryStage, system)));
        paymentBtn.setOnAction(e -> primaryStage.setScene(PaymentView.createScene(primaryStage, system)));

        topBar.getChildren().addAll(searchBtn, bookingBtn, paymentBtn);
        root.setTop(topBar);

        // default scene: flight search
        Scene scene = FlightSearchView.createScene(primaryStage, system);
        scene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());

        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
