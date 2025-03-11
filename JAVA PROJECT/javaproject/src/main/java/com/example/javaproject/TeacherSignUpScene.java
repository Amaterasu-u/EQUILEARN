package com.example.javaproject;

import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.Background;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import org.bson.Document;

public class TeacherSignUpScene {

    public static Parent build(SceneNavigator nav, Font dyslexicFont) {
        // Create a new font for general UI elements (increase size by 12 points).
        Font bigFont = Font.font(dyslexicFont.getFamily(), dyslexicFont.getSize() + 12);

        // Create a big bold font for the title (increase size by 20 points).
        Font titleFont = Font.font(dyslexicFont.getFamily(), FontWeight.BOLD, dyslexicFont.getSize() + 20);

        VBox layout = new VBox(20);
        layout.setAlignment(Pos.CENTER);
        layout.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        Background bg = UIHelper.getBackground("bg7.jpg");
        if (bg != null) {
            layout.setBackground(bg);
        }

        // Title at the top middle.
        Label titleLabel = new Label("EquiLearn: Empowering every learner with inclusive education");
        titleLabel.setFont(titleFont);
        titleLabel.setStyle("-fx-text-fill: #333333;");

        // Remove the old "Teacher Sign Up" label.
        // Instead, the title is shown at the top.

        TextField mailField = new TextField();
        mailField.setPromptText("Email");
        mailField.setMaxWidth(250);
        mailField.setFont(bigFont);
        // Increase style for better readability.
        mailField.setStyle("-fx-font-size: 24px; -fx-pref-height: 50px;");

        TextField usernameField = new TextField();
        usernameField.setPromptText("Username");
        usernameField.setMaxWidth(250);
        usernameField.setFont(bigFont);
        usernameField.setStyle("-fx-font-size: 24px; -fx-pref-height: 50px;");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");
        passwordField.setMaxWidth(250);
        passwordField.setFont(bigFont);
        passwordField.setStyle("-fx-font-size: 24px; -fx-pref-height: 50px;");

        PasswordField confirmPasswordField = new PasswordField();
        confirmPasswordField.setPromptText("Confirm Password");
        confirmPasswordField.setMaxWidth(250);
        confirmPasswordField.setFont(bigFont);
        confirmPasswordField.setStyle("-fx-font-size: 24px; -fx-pref-height: 50px;");

        // Create a Sign Up button with larger font, bigger size, centered text, and rounded corners.
        Button signUpButton = new Button("Sign Up");
        signUpButton.setFont(bigFont);
        signUpButton.setPrefWidth(300);
        signUpButton.setPrefHeight(80);
        signUpButton.setAlignment(Pos.CENTER);
        signUpButton.setStyle("-fx-font-size: 24px; -fx-background-radius: 15px; -fx-text-fill: #333333;");
        signUpButton.setOnAction(e -> {
            String email = mailField.getText();
            String username = usernameField.getText();
            String password = passwordField.getText();
            String confirmPassword = confirmPasswordField.getText();

            if (!password.equals(confirmPassword)) {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Sign Up Failed");
                alert.setHeaderText(null);
                alert.setContentText("Passwords do not match.");
                alert.showAndWait();
                return;
            }

            if (AuthenticationService.isUsernameValid("teachers", username)) {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Sign Up Failed");
                alert.setHeaderText(null);
                alert.setContentText("Username already exists.");
                alert.showAndWait();
                return;
            }

            Document newTeacher = new Document("email", email)
                    .append("username", username)
                    .append("password", password);
            AuthenticationService.addUser("teachers", newTeacher);

            EmailSender.sendEmail(email, "Welcome to Equileran", "Dear " + username + ",\n\nWelcome to Equileran! We are excited to have you on board. Please educate and inspire the children.\n\nBest regards,\nEquileran Team");

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Sign Up Successful");
            alert.setHeaderText(null);
            alert.setContentText("You have successfully signed up.");
            alert.showAndWait();

            nav.pushCurrentRoot();
            nav.setRoot(LoginScene.build(nav, dyslexicFont, "Teacher"));
        });

        // Add all components to the layout.
        layout.getChildren().addAll(titleLabel, mailField, usernameField, passwordField, confirmPasswordField, signUpButton);

        // Wrap with particle effect and add only one back button (back button remains unchanged).
        StackPane root = UIHelper.addParticleEffect(layout);
        root.getChildren().add(UIHelper.createBackButton(nav));
        return root;
    }
}
