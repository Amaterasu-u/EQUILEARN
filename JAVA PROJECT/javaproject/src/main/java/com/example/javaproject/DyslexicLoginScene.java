package com.example.javaproject;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.Background;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import org.bson.Document;

public class DyslexicLoginScene {

    public static Parent build(SceneNavigator nav, Font dyslexicFont) {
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
        Label question1Label = new Label("What is the name of your first pet?");
        question1Label.setFont(dyslexicFont);
        question1Label.setStyle("-fx-text-fill: #333333;");
        TextField answer1Field = new TextField();
        answer1Field.setPromptText("Enter your answer");
        answer1Field.setMaxWidth(200);
        answer1Field.setStyle("-fx-font-size: 18px; -fx-pref-height: 40px;");
        Label question2Label = new Label("What is your favorite color?");
        question2Label.setFont(dyslexicFont);
        question2Label.setStyle("-fx-text-fill: #333333;");
        TextField answer2Field = new TextField();
        answer2Field.setPromptText("Enter your answer");
        answer2Field.setMaxWidth(200);
        answer2Field.setStyle("-fx-font-size: 18px; -fx-pref-height: 40px;");
        Label question3Label = new Label("What is your mother's maiden name?");
        question3Label.setFont(dyslexicFont);
        question3Label.setStyle("-fx-text-fill: #333333;");
        TextField answer3Field = new TextField();
        answer3Field.setPromptText("Enter your answer");
        answer3Field.setMaxWidth(200);
        Label question4Label = new Label("What is your favourite subject in school?");
        question4Label.setFont(dyslexicFont);
        question4Label.setStyle("-fx-text-fill: #333333;");
        TextField answer4Field = new TextField();
        answer4Field.setPromptText("Enter your answer");
        answer4Field.setMaxWidth(200);
        Label question5Label = new Label("What is the name of your best friend?");
        question5Label.setFont(dyslexicFont);
        question5Label.setStyle("-fx-text-fill: #333333;");
        TextField answer5Field = new TextField();
        answer5Field.setPromptText("Enter your answer");
        answer5Field.setMaxWidth(200);
        answer5Field.setStyle("-fx-font-size: 18px; -fx-pref-height: 40px;");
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

                // Navigate to Dyslexic Student Dashboard
                //Yeaser implement this later
                //nav.setRoot(DyslexicStudentDashboardScene.build(nav, dyslexicFont));
            } else {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Login Failed");
                alert.setHeaderText(null);
                alert.setContentText("Invalid username or answers to security questions.");
                alert.showAndWait();
            }
        });
        layout.getChildren().addAll(loginLabel, usernameLabel, usernameField, question1Label, answer1Field,
                question2Label, answer2Field, question3Label, answer3Field, question4Label, answer4Field, question5Label, answer5Field, submitButton);
        StackPane root = UIHelper.addParticleEffect(layout);
        root.getChildren().add(UIHelper.createBackButton(nav));
        Button signUp = UIHelper.createSignUpButton("Student", nav, dyslexicFont);
        StackPane.setAlignment(signUp, Pos.TOP_RIGHT);
        StackPane.setMargin(signUp, new Insets(10));
        root.getChildren().add(signUp);
        return root;
    }
}