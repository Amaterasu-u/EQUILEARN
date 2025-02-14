package com.example.javaproject;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.layout.Background;
import javafx.scene.text.Font;
import com.mongodb.client.MongoCollection;
import org.bson.Document;

public class LoginScene {

    public static Parent build(SceneNavigator nav, Font dyslexicFont, String role) {
        VBox loginLayout = new VBox(20);
        loginLayout.setAlignment(Pos.CENTER);
        loginLayout.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        Background bg = UIHelper.getBackground("bg7.jpg");
        if (bg != null) {
            loginLayout.setBackground(bg);
        }
        Label loginLabel = new Label("Login as " + role);
        loginLabel.setFont(dyslexicFont);
        loginLabel.setStyle("-fx-text-fill: #333333;");
        Label usernameLabel = new Label("Username:");
        usernameLabel.setFont(dyslexicFont);
        usernameLabel.setStyle("-fx-text-fill: #333333;");
        TextField usernameField = new TextField();
        usernameField.setMaxWidth(200);
        usernameField.setStyle("-fx-font-size: 18px; -fx-pref-height: 40px;");
        Label passwordLabel = new Label("Password:");
        passwordLabel.setFont(dyslexicFont);
        passwordLabel.setStyle("-fx-text-fill: #333333;");
        PasswordField passwordField = new PasswordField();
        passwordField.setMaxWidth(200);
        passwordField.setStyle("-fx-font-size: 18px; -fx-pref-height: 40px;");
        CheckBox showPasswordCheckBox = new CheckBox("Show Password");
        showPasswordCheckBox.setFont(dyslexicFont);
        showPasswordCheckBox.setStyle("-fx-text-fill: #333333;");
        showPasswordCheckBox.setOnAction(e -> {
            if (showPasswordCheckBox.isSelected()) {
                passwordField.setVisible(false);
                TextField visiblePasswordField = new TextField(passwordField.getText());
                visiblePasswordField.setMaxWidth(200);
                visiblePasswordField.setStyle("-fx-font-size: 18px; -fx-pref-height: 40px; -fx-text-fill: #333333;");
                loginLayout.getChildren().set(4, visiblePasswordField);
            } else {
                passwordField.setVisible(true);
                loginLayout.getChildren().set(4, passwordField);
            }
        });
        Label errorMessage = new Label();
        errorMessage.setFont(dyslexicFont);
        errorMessage.setStyle("-fx-text-fill: red;");
        Button loginFailedButton = new Button("Login Failed");
        loginFailedButton.setFont(dyslexicFont);
        loginFailedButton.setStyle("-fx-background-color: red; -fx-text-fill: white;");
        loginFailedButton.setVisible(false);
        Button tryAgainButton = new Button("Try Again");
        tryAgainButton.setFont(dyslexicFont);
        tryAgainButton.setStyle("-fx-background-color: orange; -fx-text-fill: white;");
        tryAgainButton.setVisible(false);
        tryAgainButton.setOnAction(e -> {
            errorMessage.setText("");
            loginFailedButton.setVisible(false);
            tryAgainButton.setVisible(false);
        });
        Button submitButton = new Button("Login");
        submitButton.setFont(dyslexicFont);
        submitButton.setStyle("-fx-text-fill: #333333;");
        submitButton.setOnAction(e -> {
            String username = usernameField.getText();
            String password = passwordField.getText();

            MongoDBConnection dbConnection = new MongoDBConnection();
            MongoCollection<Document> collection = dbConnection.getCollection();

            Document query = new Document("username", username);
            Document user = collection.find(query).first();

            if (user != null) {
                String storedPassword = user.getString("password");
                if (storedPassword.equals(password)) {
                    System.out.println("Login successful for: " + username);
                    nav.pushCurrentRoot();
                    if (role.equalsIgnoreCase("Teacher")) {
                        nav.setRoot(TeacherDashboardScene.build(nav, dyslexicFont, username));
                    } else if (role.equalsIgnoreCase("Peer")) {
                        nav.setRoot(PeerDashboardScene.build(nav, dyslexicFont, username));
                    } else if (role.equalsIgnoreCase("Student")) {
                        nav.setRoot(StudentLoginOptionsScene.build(nav, dyslexicFont));
                    } else {
                        System.out.println("Login for " + role + " not implemented yet.");
                    }
                } else {
                    errorMessage.setText("Incorrect password!");
                    loginFailedButton.setVisible(true);
                    tryAgainButton.setVisible(true);
                }
            } else {
                errorMessage.setText("Username not found!");
                loginFailedButton.setVisible(true);
                tryAgainButton.setVisible(true);
            }

            dbConnection.close();
        });
        loginLayout.getChildren().addAll(loginLabel, usernameLabel, usernameField, passwordLabel, passwordField, showPasswordCheckBox, submitButton, errorMessage, loginFailedButton, tryAgainButton);
        StackPane root = UIHelper.addParticleEffect(loginLayout);
        root.getChildren().add(UIHelper.createBackButton(nav));
        Button signUp = UIHelper.createSignUpButton(role, nav, dyslexicFont);
        StackPane.setAlignment(signUp, Pos.TOP_RIGHT);
        StackPane.setMargin(signUp, new Insets(10));
        root.getChildren().add(signUp);
        return root;
    }
}