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
import org.bson.Document;

public class TeacherSignUpScene {

    public static Parent build(SceneNavigator nav, Font dyslexicFont) {
        VBox layout = new VBox(20);
        layout.setAlignment(Pos.CENTER);
        layout.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        Background bg = UIHelper.getBackground("bg7.jpg");
        if (bg != null) {
            layout.setBackground(bg);
        }
        Label label = new Label("Teacher Sign Up");
        label.setFont(dyslexicFont);
        label.setStyle("-fx-text-fill: #333333;");
        TextField mailField = new TextField();
        mailField.setPromptText("Email");
        TextField usernameField = new TextField();
        usernameField.setPromptText("Username");
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");
        PasswordField confirmPasswordField = new PasswordField();
        confirmPasswordField.setPromptText("Confirm Password");
        mailField.setMaxWidth(250);
        usernameField.setMaxWidth(250);
        passwordField.setMaxWidth(250);
        confirmPasswordField.setMaxWidth(250);
        Button signUpButton = new Button("Sign Up");
        signUpButton.setFont(dyslexicFont);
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
        layout.getChildren().addAll(label, mailField, usernameField, passwordField, confirmPasswordField, signUpButton);
        StackPane root = UIHelper.addParticleEffect(layout);
        root.getChildren().add(UIHelper.createBackButton(nav));
        return root;
    }
}