package com.example.javaproject;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.layout.Background;
import javafx.scene.text.Font;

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
        Button submitButton = new Button("Login");
        submitButton.setFont(dyslexicFont);
        submitButton.setStyle("-fx-text-fill: #333333;");
        submitButton.setOnAction(e -> {
            String collectionName = role.toLowerCase() + "s";
            boolean isAuthenticated = AuthenticationService.authenticateUser(collectionName, usernameField.getText(), passwordField.getText());
            if (isAuthenticated) {
                nav.pushCurrentRoot();
                if (role.equalsIgnoreCase("Teacher")) {
                    nav.setRoot(TeacherDashboardScene.build(nav, dyslexicFont));
                } else if (role.equalsIgnoreCase("Peer")) {
                    nav.setRoot(PeerDashboardScene.build(nav, dyslexicFont));
                } else {
                    System.out.println("Login for " + role + " not implemented yet.");
                }
            } else {
                if (!AuthenticationService.isUsernameValid(collectionName, usernameField.getText())) {
                    usernameField.setStyle("-fx-border-color: red;");
                } else {
                    usernameField.setStyle("");
                }
                if (!AuthenticationService.isPasswordValid(collectionName, usernameField.getText(), passwordField.getText())) {
                    passwordField.setStyle("-fx-border-color: red;");
                } else {
                    passwordField.setStyle("");
                }
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Login Failed");
                alert.setHeaderText(null);
                alert.setContentText("Invalid username or password");
                alert.showAndWait();
            }
        });
        loginLayout.getChildren().addAll(loginLabel, usernameLabel, usernameField, passwordLabel, passwordField, showPasswordCheckBox, submitButton);
        StackPane root = UIHelper.addParticleEffect(loginLayout);
        root.getChildren().add(UIHelper.createBackButton(nav));
        Button signUp = UIHelper.createSignUpButton(role, nav, dyslexicFont);
        StackPane.setAlignment(signUp, Pos.TOP_RIGHT);
        StackPane.setMargin(signUp, new Insets(10));
        root.getChildren().add(signUp);
        return root;
    }
}