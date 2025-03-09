package com.example.javaproject;

import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.layout.Background;
import javafx.scene.text.Font;
import org.bson.Document;

public class regularstudentSignUp {

    public static Parent build(SceneNavigator nav, Font dyslexicFont) {
        VBox layout = new VBox(20);
        layout.setAlignment(Pos.CENTER);
        layout.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        Background bg = UIHelper.getBackground("bg7.jpg");
        if (bg != null) {
            layout.setBackground(bg);
        }
        Label label = new Label("Student Sign Up");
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
            Document newUser = new Document("email", mailField.getText())
                    .append("username", usernameField.getText())
                    .append("password", passwordField.getText());
            AuthenticationService.addUser("regularstudent", newUser);
            System.out.println("Student Sign Up: " + mailField.getText() + ", " + usernameField.getText());
            EmailSender.sendEmail(mailField.getText(), "Welcome to EquiLearn!", "Congratulations on signing up! We're excited to have you with us.");
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Sign Up Successful");
            alert.setHeaderText(null);
            alert.setContentText("You have successfully signed up!");
            alert.showAndWait();

            // Navigate to Student Login Page
            nav.setRoot(LoginScene.build(nav, dyslexicFont, "Student"));
        });
        layout.getChildren().addAll(label, mailField, usernameField, passwordField, confirmPasswordField, signUpButton);
        StackPane root = UIHelper.addParticleEffect(layout);
        root.getChildren().add(UIHelper.createBackButton(nav));
        return root;
    }
}