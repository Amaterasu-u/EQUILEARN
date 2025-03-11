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
import javafx.scene.text.FontWeight;
import org.bson.Document;

public class DyslexicLoginScene {

    public static Parent build(SceneNavigator nav, Font dyslexicFont, SpeechService speechService) {
        // Derive a bigger font for UI elements (except the back button)
        Font bigFont = Font.font(dyslexicFont.getFamily(), dyslexicFont.getSize() + 6);
        // Derive a big bold font for the top title.
        Font titleFont = Font.font(dyslexicFont.getFamily(), FontWeight.BOLD, dyslexicFont.getSize() + 12);

        VBox layout = new VBox(20);
        layout.setAlignment(Pos.CENTER);
        layout.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        Background bg = UIHelper.getBackground("bg6.jpg");
        if (bg != null) {
            layout.setBackground(bg);
        }

        // Update the top title to the new text with big bold font.
        Label loginLabel = new Label("EquiLearn: Empowering every learner with inclusive education");
        loginLabel.setFont(titleFont);
        loginLabel.setStyle("-fx-text-fill: #333333;");

        // Update remaining labels to use bigFont.
        Label usernameLabel = new Label("Username:");
        usernameLabel.setFont(bigFont);
        usernameLabel.setStyle("-fx-text-fill: #333333;");
        TextField usernameField = new TextField();
        usernameField.setPromptText("Enter your username");
        usernameField.setMaxWidth(200);
        // Increase text field font via inline style.
        usernameField.setStyle("-fx-font-size: 24px; -fx-pref-height: 40px;");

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

        // Create the Submit button with rounded corners and centered text.
        Button submitButton = new Button("Submit");
        submitButton.setFont(bigFont);
        // Update style to include text color and round the corners.
        submitButton.setStyle("-fx-text-fill: #333333; -fx-background-radius: 15px;");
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
        // Center the text inside the button.
        submitButton.setAlignment(Pos.CENTER);

        layout.getChildren().addAll(
                loginLabel,
                usernameLabel, usernameField,
                question1Label, answer1Field,
                question2Label, answer2Field,
                question3Label, answer3Field,
                question4Label, answer4Field,
                question5Label, answer5Field,
                submitButton
        );

        StackPane root = UIHelper.addParticleEffect(layout);
        // Only one back button is added (its font remains unchanged).
        root.getChildren().add(UIHelper.createBackButton(nav));

        // Adjust the sign-up button as well to have bigger font, centered text, and rounded corners.
        Button signUp = UIHelper.createSignUpButton("Student", nav, dyslexicFont);
        signUp.setFont(bigFont);
        signUp.setStyle(signUp.getStyle() + " -fx-background-radius: 15px;");
        signUp.setAlignment(Pos.CENTER);
        StackPane.setAlignment(signUp, Pos.TOP_RIGHT);
        StackPane.setMargin(signUp, new Insets(10));
        root.getChildren().add(signUp);

        layout.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.SPACE) {
                String instruction = "Please fill in your username and answer the security questions.";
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
        field.setMaxWidth(200);
        // Increase the font size for answer fields.
        field.setStyle("-fx-font-size: 24px; -fx-pref-height: 40px;");
        return field;
    }
}
