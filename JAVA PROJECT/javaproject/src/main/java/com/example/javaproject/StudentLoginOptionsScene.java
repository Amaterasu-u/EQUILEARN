package com.example.javaproject;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Background;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class StudentLoginOptionsScene {

    public static Parent build(SceneNavigator nav, Font dyslexicFont, SpeechService speechService) {
        // Derive a larger font for buttons and radio buttons (increase size by 12 points).
        Font bigFont = Font.font(dyslexicFont.getFamily(), dyslexicFont.getSize() + 12);
        // Derive a big bold font for the title (increase size by 20 points).
        Font titleFont = Font.font(dyslexicFont.getFamily(), FontWeight.BOLD, dyslexicFont.getSize() + 20);

        VBox layout = new VBox(20);
        layout.setAlignment(Pos.CENTER);
        layout.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        Background bg = UIHelper.getBackground("bg2.jpg");
        if (bg != null) {
            layout.setBackground(bg);
        }

        // New Title at the top middle.
        Label titleLabel = new Label("EquiLearn: Empowering every learner with inclusive education");
        titleLabel.setFont(titleFont);
        titleLabel.setStyle("-fx-text-fill: #333333;");
        titleLabel.setAlignment(Pos.CENTER);

        // Remove the old "Select Login Option" label and use the new title.
        // Create radio buttons with larger font.
        ToggleGroup studentTypeGroup = new ToggleGroup();
        RadioButton visuallyImpairedRadio = new RadioButton("Visually Impaired");
        visuallyImpairedRadio.setFont(bigFont);
        visuallyImpairedRadio.setToggleGroup(studentTypeGroup);
        RadioButton dyslexicRadio = new RadioButton("Dyslexic Student login");
        dyslexicRadio.setFont(bigFont);
        dyslexicRadio.setToggleGroup(studentTypeGroup);
        dyslexicRadio.setSelected(true);
        RadioButton regularRadio = new RadioButton("Regular login");
        regularRadio.setFont(bigFont);
        regularRadio.setToggleGroup(studentTypeGroup);
        regularRadio.setSelected(false);

        // Round the corners and center-align the button text.
        Button dyslexicButton = new Button("Dyslexic Student login");
        dyslexicButton.setFont(bigFont);
        dyslexicButton.setPrefSize(300, 80);
        dyslexicButton.setAlignment(Pos.CENTER);
        dyslexicButton.setStyle("-fx-background-radius: 15px; -fx-text-fill: #333333; -fx-font-size: " + (bigFont.getSize() + 4) + "px;");

        Button conventionalButton = new Button("Regular login");
        conventionalButton.setFont(bigFont);
        conventionalButton.setPrefSize(300, 80);
        conventionalButton.setAlignment(Pos.CENTER);
        conventionalButton.setStyle("-fx-background-radius: 15px; -fx-text-fill: #333333; -fx-font-size: " + (bigFont.getSize() + 4) + "px;");

        dyslexicButton.setOnAction(e -> {
            nav.pushCurrentRoot();
            nav.setRoot(DyslexicLoginScene.build(nav, dyslexicFont, speechService));
        });
        conventionalButton.setOnAction(e -> {
            nav.pushCurrentRoot();
            nav.setRoot(LoginScene.build(nav, dyslexicFont, "Student"));
        });

        layout.getChildren().addAll(titleLabel, dyslexicButton, conventionalButton);

        StackPane root = UIHelper.addParticleEffect(layout);
        // Add only one back button (unchanged).
        root.getChildren().add(UIHelper.createBackButton(nav));
        // Enlarge the Sign Up button as well.
        Button signUp = UIHelper.createSignUpButton("Student", nav, bigFont);
        signUp.setPrefSize(300, 80);
        signUp.setAlignment(Pos.CENTER);
        // Optionally, add rounded corners to the sign up button.
        signUp.setStyle("-fx-background-radius: 15px; -fx-font-size: " + (bigFont.getSize() + 4) + "px; -fx-text-fill: #333333;");
        StackPane.setAlignment(signUp, Pos.TOP_RIGHT);
        StackPane.setMargin(signUp, new Insets(10));
        root.getChildren().add(signUp);

        // Key event handling: press space to read options aloud.
        layout.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.SPACE) {
                String textToRead = "Select Login Option. Press Dyslexic Student Authentication for specialized login, or Conventional Username and Password for traditional login.";
                speechService.speakText(textToRead);
            }
        });
        layout.setFocusTraversable(true);
        layout.requestFocus();

        initializeVoiceCommands(nav, dyslexicFont, speechService);

        return root;
    }

    private static void initializeVoiceCommands(SceneNavigator nav, Font dyslexicFont, SpeechService speechService) {
        speechService.startSpeechToText(recognizedText -> {
            String command = recognizedText.toLowerCase().trim();
            System.out.println("Voice command recognized: " + command);
            if (command.contains("dyslexic")) {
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
