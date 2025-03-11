package com.example.javaproject;

import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Background;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import org.bson.Document;

public class DyslexicstudentSignUp {

    public static Parent build(SceneNavigator nav, Font dyslexicFont, SpeechService speechService) {
        // Derive a slightly smaller font for all UI elements (except the back button)
        Font bigFont = Font.font(dyslexicFont.getFamily(), dyslexicFont.getSize() + 4);
        // Derive a slightly smaller big bold font for the top title.
        Font titleFont = Font.font(dyslexicFont.getFamily(), FontWeight.BOLD, dyslexicFont.getSize() + 10);

        VBox layout = new VBox(20);
        layout.setAlignment(Pos.CENTER);
        layout.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);

        Background bg = UIHelper.getBackground("bg7.jpg");
        if (bg != null) {
            layout.setBackground(bg);
        }

        // Updated title at the top with the new text and big bold font.
        Label titleLabel = new Label("EquiLearn: Empowering every learner with inclusive education");
        titleLabel.setFont(titleFont);
        titleLabel.setStyle("-fx-text-fill: #333333;");

        TextField mailField = new TextField();
        mailField.setPromptText("Email");
        mailField.setMaxWidth(250);
        mailField.setFont(bigFont);
        // Slightly smaller font and preferred height.
        mailField.setStyle("-fx-font-size: 22px; -fx-pref-height: 38px;");

        TextField usernameField = new TextField();
        usernameField.setPromptText("Username");
        usernameField.setMaxWidth(250);
        usernameField.setFont(bigFont);
        usernameField.setStyle("-fx-font-size: 22px; -fx-pref-height: 38px;");

        Label question1Label = new Label("What is the name of your first pet?");
        question1Label.setFont(bigFont);
        question1Label.setStyle("-fx-text-fill: #333333;");
        TextField answer1Field = createAnswerField("Enter your answer", bigFont);

        Label question2Label = new Label("What is your favorite color?");
        question2Label.setFont(bigFont);
        question2Label.setStyle("-fx-text-fill: #333333;");
        TextField answer2Field = createAnswerField("Enter your answer", bigFont);

        Label question3Label = new Label("What is your mother's maiden name?");
        question3Label.setFont(bigFont);
        question3Label.setStyle("-fx-text-fill: #333333;");
        TextField answer3Field = createAnswerField("Enter your answer", bigFont);

        Label question4Label = new Label("What is your favourite subject in school?");
        question4Label.setFont(bigFont);
        question4Label.setStyle("-fx-text-fill: #333333;");
        TextField answer4Field = createAnswerField("Enter your answer", bigFont);

        Label question5Label = new Label("What is the name of your best friend?");
        question5Label.setFont(bigFont);
        question5Label.setStyle("-fx-text-fill: #333333;");
        TextField answer5Field = createAnswerField("Enter your answer", bigFont);

        // Sign up button with slightly smaller font, centered text and rounded corners.
        Button signUpButton = new Button("Submit");
        signUpButton.setFont(bigFont);
        signUpButton.setStyle("-fx-background-radius: 15px; -fx-font-size: 22px; -fx-pref-height: 38px;");
        signUpButton.setAlignment(Pos.CENTER);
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
        // Add only one back button (its styling remains unchanged).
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
        // Update style to reflect a slightly smaller font.
        field.setStyle("-fx-font-size: 22px; -fx-pref-height: 38px;");
        return field;
    }
}
