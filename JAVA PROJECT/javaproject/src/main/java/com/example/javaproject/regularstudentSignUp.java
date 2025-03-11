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
import javafx.scene.text.FontWeight;
import org.bson.Document;

public class regularstudentSignUp {

    public static Parent build(SceneNavigator nav, Font dyslexicFont) {
        // Derive a larger font for UI elements (increase by 12 points)
        Font bigFont = Font.font(dyslexicFont.getFamily(), dyslexicFont.getSize() + 12);
        // Derive a big bold font for the title (increase by 20 points)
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
        titleLabel.setAlignment(Pos.CENTER);

        // Input fields with larger fonts.
        TextField mailField = new TextField();
        mailField.setPromptText("Email");
        mailField.setMaxWidth(250);
        mailField.setFont(bigFont);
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

        // Sign Up button with larger font, bigger size, centered text, and rounded corners.
        Button signUpButton = new Button("Sign Up");
        signUpButton.setFont(bigFont);
        signUpButton.setPrefSize(300, 80);
        signUpButton.setAlignment(Pos.CENTER);
        signUpButton.setStyle("-fx-background-radius: 15px; -fx-text-fill: #333333; -fx-font-size: 24px;");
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

        layout.getChildren().addAll(titleLabel, mailField, usernameField, passwordField, confirmPasswordField, signUpButton);
        StackPane root = UIHelper.addParticleEffect(layout);
        // Add only one back button (unchanged).
        root.getChildren().add(UIHelper.createBackButton(nav));
        return root;
    }
}
