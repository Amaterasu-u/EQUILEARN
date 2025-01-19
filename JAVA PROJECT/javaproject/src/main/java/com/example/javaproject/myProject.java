package com.example.javaproject;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class myProject extends Application {
    @Override
    public void start(Stage primaryStage) {
        // Create UI elements
        Label messageLabel = new Label("Click the button to see a message!");
        Button helloButton = new Button("Say Hello");

        // Set button action (method reference avoids the unused parameter warning)
        helloButton.setOnAction(e -> messageLabel.setText("Hello, JavaFX!"));

        // Create layout and add elements
        VBox layout = new VBox(10, messageLabel, helloButton);
        layout.setStyle("-fx-alignment: center; -fx-padding: 20;");

        // Create and set scene
        Scene scene = new Scene(layout, 300, 200);

        // Configure stage
        primaryStage.setTitle("Simple JavaFX App");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
System.out.println("asd");
    }
}
