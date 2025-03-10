package com.example.javaproject;

import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.VBox;
import javafx.scene.layout.Background;
import javafx.scene.text.Font;

public class RoleSelectionScene {

    // Build method now accepts SceneNavigator, Font, and SpeechService
    public static Parent build(SceneNavigator nav, Font dyslexicFont, SpeechService speechService) {
        VBox roleSelectionLayout = new VBox(20);
        roleSelectionLayout.setAlignment(Pos.CENTER);
        roleSelectionLayout.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        Background bg = UIHelper.getBackground("bg1.jpg");
        if (bg != null) {
            roleSelectionLayout.setBackground(bg);
        }

        Label welcomeLabel = new Label("Welcome to your learning platform!");
        welcomeLabel.setFont(Font.loadFont(RoleSelectionScene.class.getResourceAsStream("/fonts/FuzzyBubbles-Bold.ttf"), 48));
        welcomeLabel.setStyle("-fx-text-fill: #333333;");
        Label roleLabel = new Label("Please select your role:");
        roleLabel.setFont(dyslexicFont);
        roleLabel.setStyle("-fx-text-fill: #333333;");

        Button studentButton = new Button("Student");
        Button peerButton = new Button("Peer");
        Button teacherButton = new Button("Teacher");
        studentButton.setFont(dyslexicFont);
        studentButton.setStyle("-fx-text-fill: #333333;");
        peerButton.setFont(dyslexicFont);
        peerButton.setStyle("-fx-text-fill: #333333;");
        teacherButton.setFont(dyslexicFont);
        teacherButton.setStyle("-fx-text-fill: #333333;");

        // Navigation actions using the passed nav
        studentButton.setOnAction(e -> {
            nav.pushCurrentRoot();
            // Pass the speechService parameter here
            nav.setRoot(StudentLoginOptionsScene.build(nav, dyslexicFont, speechService));
        });
        peerButton.setOnAction(e -> {
            nav.pushCurrentRoot();
            nav.setRoot(LoginScene.build(nav, dyslexicFont, "Peer"));
        });
        teacherButton.setOnAction(e -> {
            nav.pushCurrentRoot();
            nav.setRoot(LoginScene.build(nav, dyslexicFont, "Teacher"));
        });

        // Create a TTS button to read the welcome message.
        Button ttsButton = new Button("🔊 Read Welcome Message");
        ttsButton.setOnAction(e -> {
            String textToRead = "Welcome to your learning platform! Please select your role: Student, Peer, or Teacher.";
            speechService.speakText(textToRead);
        });

        roleSelectionLayout.getChildren().addAll(welcomeLabel, roleLabel, studentButton, peerButton, teacherButton, ttsButton);

        // Initialize voice commands so that saying "student", "peer", or "teacher" triggers the respective action.
        initializeVoiceCommands(nav, dyslexicFont, speechService);

        // Add a key event handler to listen for the space bar.
        roleSelectionLayout.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.SPACE) {
                String textToRead = "Welcome to your learning platform! Please select your role: Student, Peer, or Teacher.";
                speechService.speakText(textToRead);
            }
        });

        // Ensure the layout receives focus for key events.
        roleSelectionLayout.setFocusTraversable(true);
        roleSelectionLayout.requestFocus();

        return UIHelper.addParticleEffect(roleSelectionLayout);
    }

    // This method starts speech recognition and triggers navigation based on the recognized command.
    private static void initializeVoiceCommands(SceneNavigator nav, Font dyslexicFont, SpeechService speechService) {
        speechService.startSpeechToText(recognizedText -> {
            String command = recognizedText.toLowerCase().trim();
            System.out.println("Voice command recognized: " + command);
            // Check for keywords and trigger button actions accordingly
            if (command.contains("student")) {
                Platform.runLater(() -> {
                    nav.pushCurrentRoot();
                    nav.setRoot(StudentLoginOptionsScene.build(nav, dyslexicFont, speechService));
                });
            } else if (command.contains("peer")) {
                Platform.runLater(() -> {
                    nav.pushCurrentRoot();
                    nav.setRoot(LoginScene.build(nav, dyslexicFont, "Peer"));
                });
            } else if (command.contains("teacher")) {
                Platform.runLater(() -> {
                    nav.pushCurrentRoot();
                    nav.setRoot(LoginScene.build(nav, dyslexicFont, "Teacher"));
                });
            }
        });
    }
}
