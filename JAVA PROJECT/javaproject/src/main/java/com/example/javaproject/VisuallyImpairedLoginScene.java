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
import javafx.scene.text.FontWeight;

public class VisuallyImpairedLoginScene {
    public static Parent build(SceneNavigator nav, Font font, SpeechService speechService) {
        VBox layout = new VBox(20);
        layout.setAlignment(Pos.CENTER);
        layout.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        Background bg = UIHelper.getBackground("bg11.jpg"); // Use a theme-appropriate image.
        if(bg != null) {
            layout.setBackground(bg);
        }

        // Title in big bold fonts at the top center.
        Font titleFont = Font.font(font.getFamily(), FontWeight.BOLD, font.getSize() + 20);
        Label titleLabel = new Label("EquiLearn: Empowering every learner with inclusive education");
        titleLabel.setFont(titleFont);
        titleLabel.setStyle("-fx-text-fill: #333333;");

        TextField usernameField = new TextField();
        usernameField.setPromptText("Username");
        usernameField.setMaxWidth(250);
        usernameField.setStyle("-fx-font-size: 18px; -fx-pref-height: 40px;");

        TextField passwordField = new TextField(); // Ideally use a PasswordField.
        passwordField.setPromptText("Password");
        passwordField.setMaxWidth(250);
        passwordField.setStyle("-fx-font-size: 18px; -fx-pref-height: 40px;");

        // Create a larger font for buttons.
        Font buttonFont = Font.font(font.getFamily(), font.getSize() + 12);

        Button loginButton = new Button("Login");
        loginButton.setFont(buttonFont);
        loginButton.setPrefSize(300, 80);
        loginButton.setAlignment(Pos.CENTER);
        // Round the corners of the square button.
        loginButton.setStyle("-fx-background-radius: 15px; -fx-text-fill: #333333;");
        loginButton.setOnAction(e -> {
            // Perform authentication here.
            nav.pushCurrentRoot();
            nav.setRoot(StudentDashboardScene.build(nav, font));
        });

        // Voice activation toggle button.
        Button voiceActivation = VoiceActivationButton.create(speechService);
        voiceActivation.setFont(buttonFont);
        voiceActivation.setPrefSize(300, 80);
        voiceActivation.setAlignment(Pos.CENTER);
        voiceActivation.setStyle("-fx-background-radius: 15px; -fx-text-fill: #333333;");

        // TTS instructions button.
        Button ttsButton = new Button("🔊 Read Instructions");
        ttsButton.setFont(buttonFont);
        ttsButton.setPrefSize(300, 80);
        ttsButton.setAlignment(Pos.CENTER);
        ttsButton.setStyle("-fx-background-radius: 15px; -fx-text-fill: #333333;");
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
        // Add only one back button (unchanged).
        root.getChildren().add(UIHelper.createBackButton(nav));
        return root;
    }
}
