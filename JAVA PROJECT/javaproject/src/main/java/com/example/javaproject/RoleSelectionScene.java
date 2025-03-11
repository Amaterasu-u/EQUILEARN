package com.example.javaproject;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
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

        // Title at the top in big bold fonts.
        Label topTitle = new Label("EquiLearn: Empowering every learner with inclusive education");
        topTitle.setFont(Font.font(dyslexicFont.getFamily(), FontWeight.BOLD, 35));
        topTitle.setStyle("-fx-text-fill: #333333;");

        // Smaller label for role instructions.
        Label roleLabel = new Label("Please select your role:");
        roleLabel.setFont(dyslexicFont);
        roleLabel.setStyle("-fx-text-fill: #333333;");

        // Create a new larger font for buttons.
        Font bigButtonFont = Font.font(dyslexicFont.getFamily(), dyslexicFont.getSize() + 12);

        // First button: Student (light pink, large)
        String studentStyle = "-fx-background-color: lightpink; -fx-text-fill: #333333;";
        Button studentButton = new Button("Student");
        studentButton.setFont(bigButtonFont);
        studentButton.setStyle(studentStyle);
        studentButton.setPrefSize(300, 100);
        studentButton.setAlignment(Pos.CENTER);
        studentButton.setOnAction(e -> {
            nav.pushCurrentRoot();
            nav.setRoot(StudentLoginOptionsScene.build(nav, dyslexicFont, speechService));
        });
        addHoverEffect(studentButton, studentStyle);

        // Second button: Peer (light blue, large)
        String peerStyle = "-fx-background-color: lightblue; -fx-text-fill: #333333;";
        Button peerButton = new Button("Peer");
        peerButton.setFont(bigButtonFont);
        peerButton.setStyle(peerStyle);
        peerButton.setPrefSize(300, 100);
        peerButton.setAlignment(Pos.CENTER);
        peerButton.setOnAction(e -> {
            nav.pushCurrentRoot();
            nav.setRoot(LoginScene.build(nav, dyslexicFont, "Peer"));
        });
        addHoverEffect(peerButton, peerStyle);

        // Third button: Teacher (light green, large)
        String teacherStyle = "-fx-background-color: lightgreen; -fx-text-fill: #333333;";
        Button teacherButton = new Button("Teacher");
        teacherButton.setFont(bigButtonFont);
        teacherButton.setStyle(teacherStyle);
        teacherButton.setPrefSize(300, 100);
        teacherButton.setAlignment(Pos.CENTER);
        teacherButton.setOnAction(e -> {
            nav.pushCurrentRoot();
            nav.setRoot(LoginScene.build(nav, dyslexicFont, "Teacher"));
        });
        addHoverEffect(teacherButton, teacherStyle);

        // Fourth button: Read Welcome Message (light purple, smaller)
        String ttsStyle = "-fx-background-color: turquoise; -fx-text-fill: #333333; -fx-font-size: " + bigButtonFont.getSize() + "px;";
        Button ttsButton = new Button("🔊 Read Welcome Message");
        ttsButton.setFont(bigButtonFont);
        ttsButton.setStyle(ttsStyle);
      //  ttsButton.setPrefSize(200, 70);
        ttsButton.setAlignment(Pos.CENTER);
        ttsButton.setOnAction(e -> {
            String textToRead = "Welcome to your learning platform! Please select your role: Student, Peer, or Teacher.";
            speechService.speakText(textToRead);
            welcomeSpoken = true;
        });
        addHoverEffect(ttsButton, ttsStyle);

        // Fifth button: Toggle Voice Commands (light purple, smaller)
        String toggleStyle = "-fx-background-color: turquoise; -fx-text-fill: #333333; -fx-font-size: " + bigButtonFont.getSize() + "px;";
        Button toggleVoiceButton = new Button();
        updateToggleVoiceButtonText(toggleVoiceButton);
        toggleVoiceButton.setFont(bigButtonFont);
        toggleVoiceButton.setStyle(toggleStyle);
       // toggleVoiceButton.setPrefSize(200, 70);
        toggleVoiceButton.setAlignment(Pos.CENTER);
        toggleVoiceButton.setOnAction(e -> {
            if (voiceActivated) {
                speechService.stopSpeechToText();
                voiceActivated = false;
                speechService.speakText("Voice commands deactivated.");
                updateToggleVoiceButtonText(toggleVoiceButton);
            } else {
                initializeVoiceCommands(nav, dyslexicFont, speechService);
                voiceActivated = true;
                speechService.speakText("Voice commands activated.");
                updateToggleVoiceButtonText(toggleVoiceButton);
            }
        });
        addHoverEffect(toggleVoiceButton, toggleStyle);

        roleSelectionLayout.getChildren().addAll(
                topTitle,
                roleLabel,
                studentButton,
                peerButton,
                teacherButton,
                ttsButton,
                toggleVoiceButton
        );

        // Key event handling.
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

    private static void updateToggleVoiceButtonText(Button btn) {
        if (voiceActivated) {
            btn.setText("Deactivate Voice Commands");
        } else {
            btn.setText("Activate Voice Commands");
        }
    }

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

    private static void addHoverEffect(Button btn, String originalStyle) {
        btn.setOnMouseEntered(e -> btn.setStyle(originalStyle + " -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 10, 0, 0, 0);"));
        btn.setOnMouseExited(e -> btn.setStyle(originalStyle));
    }
}
