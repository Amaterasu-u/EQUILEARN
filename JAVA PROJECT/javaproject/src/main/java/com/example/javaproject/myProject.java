package com.example.javaproject;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class myProject extends Application {
    @Override
    public void start(Stage primaryStage) {
     
        Label messageLabel = new Label("Click the button to see a message!");
        TextField inputField = new TextField();
        inputField.setPromptText("Enter your custom message...");
        Button helloButton = new Button("Say Hello");
        Button clearButton = new Button("Clear");

     
        helloButton.setOnAction(e -> {
            String input = inputField.getText().trim();
            if (!input.isEmpty()) {
                messageLabel.setText(input);
            } else {
                messageLabel.setText("Hello, JavaFX!");
            }
        });

        clearButton.setOnAction(e -> {
            messageLabel.setText("");
            inputField.clear();
        });

     
        VBox layout = new VBox(10, inputField, helloButton, clearButton, messageLabel);
        layout.setStyle("-fx-alignment: center; -fx-padding: 20;");

  
        Scene scene = new Scene(layout, 300, 250);


        primaryStage.setTitle("Enhanced JavaFX App");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}

