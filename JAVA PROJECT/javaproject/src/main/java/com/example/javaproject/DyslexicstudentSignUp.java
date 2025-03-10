package com.example.javaproject;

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

public class DyslexicstudentSignUp {

    public static Parent build(SceneNavigator nav, Font dyslexicFont, SpeechService speechService) {
        VBox layout = new VBox(20);
        layout.setAlignment(Pos.CENTER);
        layout.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);

        Background bg = UIHelper.getBackground("bg7.jpg");
        if (bg != null) {
            layout.setBackground(bg);
        }

        Label titleLabel = new Label("Dyslexic Student Sign Up");
        titleLabel.setFont(dyslexicFont);
        titleLabel.setStyle("-fx-text-fill: #333333;");

        TextField mailField = new TextField();
        mailField.setPromptText("Email");
        mailField.setMaxWidth(250);

        TextField usernameField = new TextField();
        usernameField.setPromptText("Username");
        usernameField.setMaxWidth(250);

        Label question1Label = new Label("What is the name of your first pet?");
        question1Label.setFont(dyslexicFont);
        question1Label.setStyle("-fx-text-fill: #333333;");
        TextField answer1Field = createAnswerField("Enter your answer", dyslexicFont);

        Label question2Label = new Label("What is your favorite color?");
        question2Label.setFont(dyslexicFont);
        question2Label.setStyle("-fx-text-fill: #333333;");
        TextField answer2Field = createAnswerField("Enter your answer", dyslexicFont);

        Label question3Label = new Label("What is your mother's maiden name?");
        question3Label.setFont(dyslexicFont);
        question3Label.setStyle("-fx-text-fill: #333333;");
        TextField answer3Field = createAnswerField("Enter your answer", dyslexicFont);

        Label question4Label = new Label("What is your favourite subject in school?");
        question4Label.setFont(dyslexicFont);
        question4Label.setStyle("-fx-text-fill: #333333;");
        TextField answer4Field = createAnswerField("Enter your answer", dyslexicFont);

        Label question5Label = new Label("What is the name of your best friend?");
        question5Label.setFont(dyslexicFont);
        question5Label.setStyle("-fx-text-fill: #333333;");
        TextField answer5Field = createAnswerField("Enter your answer", dyslexicFont);

        Button signUpButton = new Button("Submit");
        signUpButton.setFont(dyslexicFont);
        signUpButton.setOnAction(e -> {
            Document newUser = new Document("email", mailField.getText())
                    .append("username", usernameField.getText())
                    .append("answer1", answer1Field.getText())
                    .append("answer2", answer2Field.getText())
                    .append("answer3", answer3Field.getText())
                    .append("answer4", answer4Field.getText())
                    .append("answer5", answer5Field.getText());
            AuthenticationService.addUser("dyslexicstudent", newUser);
            System.out.println("Dyslexic Student Sign Up: " + mailField.getText() + ", " + usernameField.getText());
            EmailSender.sendEmail(mailField.getText(), "Welcome to EquiLearn!",
                    "Congratulations on signing up! We're excited to have you with us.");
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Sign Up Successful");
            alert.setHeaderText(null);
            alert.setContentText("You have successfully signed up!");
            alert.showAndWait();

            nav.setRoot(DyslexicLoginScene.build(nav, dyslexicFont, speechService));
        });

        layout.getChildren().addAll(
                titleLabel,
                mailField,
                usernameField,
                question1Label, answer1Field,
                question2Label, answer2Field,
                question3Label, answer3Field,
                question4Label, answer4Field,
                question5Label, answer5Field,
                signUpButton
        );

        StackPane root = UIHelper.addParticleEffect(layout);
        root.getChildren().add(UIHelper.createBackButton(nav));

        layout.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.SPACE) {
                String instruction = "Please enter your email, username, and answer all security questions.";
                speechService.speakText(instruction);
            }
        });
        layout.setFocusTraversable(true);
        layout.requestFocus();

        return root;
    }

    private static TextField createAnswerField(String prompt, Font font) {
        TextField field = new TextField();
        field.setPromptText(prompt);
        field.setMaxWidth(250);
        field.setStyle("-fx-font-size: 18px; -fx-pref-height: 40px;");
        return field;
    }
}