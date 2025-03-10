package com.example.javaproject;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Background;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import org.bson.Document;

public class DyslexicLoginScene {

    // Updated build method now accepts SpeechService as well.
    public static Parent build(SceneNavigator nav, Font dyslexicFont, SpeechService speechService) {
        VBox layout = new VBox(20);
        layout.setAlignment(Pos.CENTER);
        layout.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        Background bg = UIHelper.getBackground("bg6.jpg");
        if (bg != null) {
            layout.setBackground(bg);
        }

        Label loginLabel = new Label("Dyslexic Student Login");
        loginLabel.setFont(dyslexicFont);
        loginLabel.setStyle("-fx-text-fill: #333333;");

        Label usernameLabel = new Label("Username:");
        usernameLabel.setFont(dyslexicFont);
        usernameLabel.setStyle("-fx-text-fill: #333333;");
        TextField usernameField = new TextField();
        usernameField.setPromptText("Enter your username");
        usernameField.setMaxWidth(200);
        usernameField.setStyle("-fx-font-size: 18px; -fx-pref-height: 40px;");

        // For each question, we create a label, a text field, and a mic button to fill the field via speech.
        Label question1Label = new Label("What is the name of your first pet?");
        question1Label.setFont(dyslexicFont);
        question1Label.setStyle("-fx-text-fill: #333333;");
        TextField answer1Field = createAnswerField("Enter your answer", dyslexicFont);
        HBox answer1Box = createAnswerBox(answer1Field, speechService, dyslexicFont);

        Label question2Label = new Label("What is your favorite color?");
        question2Label.setFont(dyslexicFont);
        question2Label.setStyle("-fx-text-fill: #333333;");
        TextField answer2Field = createAnswerField("Enter your answer", dyslexicFont);
        HBox answer2Box = createAnswerBox(answer2Field, speechService, dyslexicFont);

        Label question3Label = new Label("What is your mother's maiden name?");
        question3Label.setFont(dyslexicFont);
        question3Label.setStyle("-fx-text-fill: #333333;");
        TextField answer3Field = createAnswerField("Enter your answer", dyslexicFont);
        HBox answer3Box = createAnswerBox(answer3Field, speechService, dyslexicFont);

        Label question4Label = new Label("What is your favourite subject in school?");
        question4Label.setFont(dyslexicFont);
        question4Label.setStyle("-fx-text-fill: #333333;");
        TextField answer4Field = createAnswerField("Enter your answer", dyslexicFont);
        HBox answer4Box = createAnswerBox(answer4Field, speechService, dyslexicFont);

        Label question5Label = new Label("What is the name of your best friend?");
        question5Label.setFont(dyslexicFont);
        question5Label.setStyle("-fx-text-fill: #333333;");
        TextField answer5Field = createAnswerField("Enter your answer", dyslexicFont);
        HBox answer5Box = createAnswerBox(answer5Field, speechService, dyslexicFont);

        Button submitButton = new Button("Submit");
        submitButton.setFont(dyslexicFont);
        submitButton.setStyle("-fx-text-fill: #333333;");
        submitButton.setOnAction(e -> {
            String username = usernameField.getText();
            String answer1 = answer1Field.getText();
            String answer2 = answer2Field.getText();
            String answer3 = answer3Field.getText();
            String answer4 = answer4Field.getText();
            String answer5 = answer5Field.getText();

            Document query = new Document("username", username)
                    .append("answer1", answer1)
                    .append("answer2", answer2)
                    .append("answer3", answer3)
                    .append("answer4", answer4)
                    .append("answer5", answer5);

            boolean isAuthenticated = AuthenticationService.authenticateUser("dyslexicstudent", query);
            if (isAuthenticated) {
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Login Successful");
                alert.setHeaderText(null);
                alert.setContentText("You have successfully logged in!");
                alert.showAndWait();

                // Navigate to the Student Dashboard Scene
                nav.pushCurrentRoot();
                nav.setRoot(StudentDashboardScene.build(nav, dyslexicFont));
            } else {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Login Failed");
                alert.setHeaderText(null);
                alert.setContentText("Invalid username or answers to security questions.");
                alert.showAndWait();
            }
        });

        layout.getChildren().addAll(
                loginLabel,
                usernameLabel, usernameField,
                question1Label, answer1Box,
                question2Label, answer2Box,
                question3Label, answer3Box,
                question4Label, answer4Box,
                question5Label, answer5Box,
                submitButton
        );

        // Wrap layout in a particle effect (if needed) and add common navigation buttons.
        StackPane root = UIHelper.addParticleEffect(layout);
        root.getChildren().add(UIHelper.createBackButton(nav));
        Button signUp = UIHelper.createSignUpButton("Student", nav, dyslexicFont);
        StackPane.setAlignment(signUp, Pos.TOP_RIGHT);
        StackPane.setMargin(signUp, new Insets(10));
        root.getChildren().add(signUp);

        // Optionally, add a global key handler (for example, to read instructions on space bar press)
        layout.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.SPACE) {
                String instruction = "Please fill in your username and answer the security questions. You can click the mic button next to each answer field to use voice input.";
                speechService.speakText(instruction);
            }
        });
        layout.setFocusTraversable(true);
        layout.requestFocus();

        return root;
    }

    // Helper method to create a TextField with prompt and styling.
    private static TextField createAnswerField(String prompt, Font font) {
        TextField field = new TextField();
        field.setPromptText(prompt);
        field.setMaxWidth(200);
        field.setStyle("-fx-font-size: 18px; -fx-pref-height: 40px;");
        return field;
    }

    // Helper method to create an HBox containing the answer TextField and a mic button.
    private static HBox createAnswerBox(TextField field, SpeechService speechService, Font font) {
        HBox box = new HBox(10);
        box.setAlignment(Pos.CENTER);
        Button micButton = new Button("🎤");
        micButton.setFont(font);
        micButton.setOnAction(e -> {
            // Start speech recognition and fill the associated field.
            speechService.startSpeechToText(recognizedText -> {
                field.setText(recognizedText);
            });
        });
        box.getChildren().addAll(field, micButton);
        return box;
    }
}
