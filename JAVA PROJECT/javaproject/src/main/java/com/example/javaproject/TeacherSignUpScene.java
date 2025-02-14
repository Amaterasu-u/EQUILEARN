package com.example.javaproject;

import com.mongodb.client.MongoCollection;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.layout.Background;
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
            System.out.println("Teacher Sign Up: " + mailField.getText() + ", " + usernameField.getText());
            String email = mailField.getText();
            String username = usernameField.getText();
            String password = passwordField.getText();
            String confirmPassword = confirmPasswordField.getText();

            if (!password.equals(confirmPassword)) {
                System.out.println("Passwords do not match!");
                return;
            }

            MongoDBConnection dbConnection = new MongoDBConnection();
            MongoCollection<Document> collection = dbConnection.getCollection();

            Document newUser = new Document("email", email)
                    .append("username", username)
                    .append("password", password);

            collection.insertOne(newUser);
            dbConnection.close();

            System.out.println("User Sign Up: " + email + ", " + username);
        });
        layout.getChildren().addAll(label, mailField, usernameField, passwordField, confirmPasswordField, signUpButton);
        StackPane root = UIHelper.addParticleEffect(layout);
        root.getChildren().add(UIHelper.createBackButton(nav));
        return root;
    }
}
