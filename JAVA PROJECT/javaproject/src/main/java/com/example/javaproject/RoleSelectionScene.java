package com.example.javaproject;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.VBox;
import javafx.scene.layout.Background;
import javafx.scene.text.Font;
import javafx.util.Duration;

public class RoleSelectionScene {

    // Flags to track if the welcome message has been spoken and voice commands are activated.
    private static boolean welcomeSpoken = false;
    private static boolean voiceActivated = false;
    // Timeline for handling delayed space bar activation.
    private static Timeline spaceDelay;
    // Timeline for the one-shot recognition timeout.
    private static Timeline timeoutDelay;

    // Build method accepts SceneNavigator, Font, and SpeechService.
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

        // Navigation actions.
        studentButton.setOnAction(e -> {
            nav.pushCurrentRoot();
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

        Button ttsButton = new Button("🔊 Read Welcome Message");
        ttsButton.setOnAction(e -> {
            String textToRead = "Welcome to your learning platform! Please select your role: Student, Peer, or Teacher.";
            speechService.speakText(textToRead);
            welcomeSpoken = true;
        });

        // Toggle button for activating/deactivating voice commands.
        Button toggleVoiceButton = new Button();
        updateToggleVoiceButtonText(toggleVoiceButton);
        toggleVoiceButton.setOnAction(e -> {
            if (voiceActivated) {
                // Deactivate voice commands.
                speechService.stopSpeechToText();
                voiceActivated = false;
                speechService.speakText("Voice commands deactivated.");
                updateToggleVoiceButtonText(toggleVoiceButton);
            } else {
                // Activate voice commands.
                initializeVoiceCommands(nav, dyslexicFont, speechService);
                voiceActivated = true;
                speechService.speakText("Voice commands activated.");
                updateToggleVoiceButtonText(toggleVoiceButton);
            }
        });

        roleSelectionLayout.getChildren().addAll(welcomeLabel, roleLabel, studentButton, peerButton, teacherButton, ttsButton, toggleVoiceButton);

        // Speak the initial activation prompt.


        // Key event handling: if the user presses the space bar and voice commands aren't activated,
        // speak the combined prompt and then wait 5 seconds before invoking one-shot recognition.
        roleSelectionLayout.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.SPACE) {
                if (!voiceActivated) {
                    String combinedPrompt = "Welcome to your learning platform! Please select your role: Student, Peer, or Teacher. Do you want to activate voice commands? Answer yes or no.";
                    speechService.speakText(combinedPrompt);
                    if (spaceDelay != null) {
                        spaceDelay.stop();
                    }
                    spaceDelay = new Timeline(new KeyFrame(Duration.seconds(5), e -> {
                        askToActivateVoiceCommand(nav, dyslexicFont, speechService);
                    }));
                    spaceDelay.play();
                } else {
                    String repeatText = "Welcome to your learning platform! Please select your role: Student, Peer, or Teacher.";
                    speechService.speakText(repeatText);
                }
            }
        });

        roleSelectionLayout.setFocusTraversable(true);
        roleSelectionLayout.requestFocus();

        return UIHelper.addParticleEffect(roleSelectionLayout);
    }

    // Updates the toggle button text based on the activation state.
    private static void updateToggleVoiceButtonText(Button btn) {
        if (voiceActivated) {
            btn.setText("Deactivate Voice Commands");
        } else {
            btn.setText("Activate Voice Commands");
        }
    }

    // Listen for a one-shot verbal answer regarding activation.
    private static void askToActivateVoiceCommand(SceneNavigator nav, Font dyslexicFont, SpeechService speechService) {
        speechService.startSpeechToText(recognizedText -> {
            String answer = recognizedText.toLowerCase().trim();
            System.out.println("Activation answer recognized: " + answer);
            if (timeoutDelay != null) {
                timeoutDelay.stop();
            }
            if (answer.contains("yes")) {
                Platform.runLater(() -> {
                    if (!voiceActivated) {
                        initializeVoiceCommands(nav, dyslexicFont, speechService);
                        voiceActivated = true;
                        speechService.speakText("Voice commands activated.");
                    }
                });
            } else {
                Platform.runLater(() -> {
                    speechService.speakText("Voice commands remain deactivated.");
                });
            }
            speechService.stopSpeechToText();
        });

        // Timeout: if no answer is received within 10 seconds, assume "no."
        timeoutDelay = new Timeline(new KeyFrame(Duration.seconds(10), e -> {
            Platform.runLater(() -> {
                speechService.speakText("No response detected. Voice commands remain deactivated.");
            });
            speechService.stopSpeechToText();
        }));
        timeoutDelay.play();
    }

    // Starts continuous voice recognition for navigation commands.
    private static void initializeVoiceCommands(SceneNavigator nav, Font dyslexicFont, SpeechService speechService) {
        speechService.startSpeechToText(recognizedText -> {
            String command = recognizedText.toLowerCase().trim();
            System.out.println("Continuous voice command recognized: " + command);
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
