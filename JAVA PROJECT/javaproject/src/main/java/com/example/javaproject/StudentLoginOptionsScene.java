package com.example.javaproject;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.layout.Background;
import javafx.scene.text.Font;

public class StudentLoginOptionsScene {

    // Updated build method to accept SceneNavigator, Font, and SpeechService
    public static Parent build(SceneNavigator nav, Font dyslexicFont, SpeechService speechService) {
        VBox layout = new VBox(20);
        layout.setAlignment(Pos.CENTER);
        layout.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        Background bg = UIHelper.getBackground("bg2.jpg");
        if (bg != null) {
            layout.setBackground(bg);
        }
        Label loginOptionsLabel = new Label("Select Login Option");
        loginOptionsLabel.setFont(dyslexicFont);
        loginOptionsLabel.setStyle("-fx-text-fill: #333333;");
        Button speechToTextButton = new Button("Speech to Text Authentication");
        Button dyslexicButton = new Button("Dyslexic Student Authentication");
        Button conventionalButton = new Button("Conventional Username & Password");
        speechToTextButton.setFont(dyslexicFont);
        speechToTextButton.setStyle("-fx-text-fill: #333333;");
        dyslexicButton.setFont(dyslexicFont);
        dyslexicButton.setStyle("-fx-text-fill: #333333;");
        conventionalButton.setFont(dyslexicFont);
        conventionalButton.setStyle("-fx-text-fill: #333333;");

        speechToTextButton.setOnAction(e -> {
            nav.pushCurrentRoot();
            nav.setRoot(SpeechToTextScene.build(nav, dyslexicFont));
        });
        dyslexicButton.setOnAction(e -> {
            nav.pushCurrentRoot();
            // Now passing the SpeechService as a parameter
            nav.setRoot(DyslexicLoginScene.build(nav, dyslexicFont, speechService));
        });
        conventionalButton.setOnAction(e -> {
            nav.pushCurrentRoot();
            nav.setRoot(LoginScene.build(nav, dyslexicFont, "Student"));
        });

        layout.getChildren().addAll(loginOptionsLabel, speechToTextButton, dyslexicButton, conventionalButton);
        StackPane root = UIHelper.addParticleEffect(layout);
        root.getChildren().add(UIHelper.createBackButton(nav));
        Button signUp = UIHelper.createSignUpButton("Student", nav, dyslexicFont);
        StackPane.setAlignment(signUp, Pos.TOP_RIGHT);
        StackPane.setMargin(signUp, new Insets(10));
        root.getChildren().add(signUp);

        // Key event handling: Press space to read options aloud.
        layout.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.SPACE) {
                String textToRead = "Select Login Option. Press Speech to Text Authentication for voice based login, Dyslexic Student Authentication for specialized login, or Conventional Username and Password for traditional login.";
                speechService.speakText(textToRead);
            }
        });
        layout.setFocusTraversable(true);
        layout.requestFocus();

        // Initialize voice commands: if user speaks commands like "speech", "dyslexic", or "conventional"
        initializeVoiceCommands(nav, dyslexicFont, speechService);

        return root;
    }

    // Method to start speech recognition and navigate based on voice commands
    private static void initializeVoiceCommands(SceneNavigator nav, Font dyslexicFont, SpeechService speechService) {
        speechService.startSpeechToText(recognizedText -> {
            String command = recognizedText.toLowerCase().trim();
            System.out.println("Voice command recognized: " + command);
            if (command.contains("speech")) {
                Platform.runLater(() -> {
                    nav.pushCurrentRoot();
                    nav.setRoot(SpeechToTextScene.build(nav, dyslexicFont));
                });
            } else if (command.contains("dyslexic")) {
                Platform.runLater(() -> {
                    nav.pushCurrentRoot();
                    nav.setRoot(DyslexicLoginScene.build(nav, dyslexicFont, speechService));
                });
            } else if (command.contains("conventional") || command.contains("username")) {
                Platform.runLater(() -> {
                    nav.pushCurrentRoot();
                    nav.setRoot(LoginScene.build(nav, dyslexicFont, "Student"));
                });
            }
        });
    }
}
