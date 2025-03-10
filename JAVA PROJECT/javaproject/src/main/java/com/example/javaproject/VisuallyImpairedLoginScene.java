package com.example.javaproject;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Background;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;

public class VisuallyImpairedLoginScene {
    public static Parent build(SceneNavigator nav, Font font, SpeechService speechService) {
        VBox layout = new VBox(20);
        layout.setAlignment(Pos.CENTER);
        layout.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        Background bg = UIHelper.getBackground("bg11.jpg"); // Use a theme-appropriate image.
        if(bg != null) {
            layout.setBackground(bg);
        }
        Label titleLabel = new Label("Visually Impaired Student Login");
        titleLabel.setFont(font);
        titleLabel.setStyle("-fx-text-fill: #333333;");

        TextField usernameField = new TextField();
        usernameField.setPromptText("Username");
        usernameField.setMaxWidth(250);
        usernameField.setStyle("-fx-font-size: 18px; -fx-pref-height: 40px;");

        TextField passwordField = new TextField(); // Ideally use a PasswordField.
        passwordField.setPromptText("Password");
        passwordField.setMaxWidth(250);
        passwordField.setStyle("-fx-font-size: 18px; -fx-pref-height: 40px;");

        Button loginButton = new Button("Login");
        loginButton.setFont(font);
        loginButton.setOnAction(e -> {
            // Perform authentication here.
            nav.pushCurrentRoot();
            nav.setRoot(StudentDashboardScene.build(nav, font));
        });

        // Voice activation toggle button.
        Button voiceActivation = VoiceActivationButton.create(speechService);

        // TTS instructions button.
        Button ttsButton = new Button("🔊 Read Instructions");
        ttsButton.setFont(font);
        ttsButton.setOnAction(e -> {
            String instructions = "Please enter your username and password, then click Login. " +
                    "Use the voice activation button to enable voice commands if you prefer.";
            speechService.speakText(instructions);
        });

        layout.getChildren().addAll(titleLabel, usernameField, passwordField, loginButton, voiceActivation, ttsButton);

        layout.setOnKeyPressed(event -> {
            if(event.getCode() == KeyCode.SPACE) {
                String instructions = "Please enter your username and password, then click Login.";
                speechService.speakText(instructions);
            }
        });
        layout.setFocusTraversable(true);
        layout.requestFocus();

        StackPane root = UIHelper.addParticleEffect(layout);
        root.getChildren().add(UIHelper.createBackButton(nav));
        return root;
    }
}
