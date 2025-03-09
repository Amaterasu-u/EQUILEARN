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

        // Title Label
        Label loginLabel = new Label("Login as " + role);
        loginLabel.setFont(dyslexicFont);
        loginLabel.setStyle("-fx-text-fill: #333333;");

        // Username Field
        Label usernameLabel = new Label("Username:");
        usernameLabel.setFont(dyslexicFont);
        usernameLabel.setStyle("-fx-text-fill: #333333;");
        TextField usernameField = new TextField();
        usernameField.setMaxWidth(200);
        usernameField.setStyle("-fx-font-size: 18px; -fx-pref-height: 40px;");

        // Password Field & Visible Password Field (for "Show Password")
        Label passwordLabel = new Label("Password:");
        passwordLabel.setFont(dyslexicFont);
        passwordLabel.setStyle("-fx-text-fill: #333333;");
        PasswordField passwordField = new PasswordField();
        passwordField.setMaxWidth(200);
        passwordField.setStyle("-fx-font-size: 18px; -fx-pref-height: 40px;");

        // Create a TextField for visible password and bind its text to the PasswordField
        TextField visiblePasswordField = new TextField();
        visiblePasswordField.setMaxWidth(200);
        visiblePasswordField.setStyle("-fx-font-size: 18px; -fx-pref-height: 40px; -fx-text-fill: #333333;");
        // Initially, only the PasswordField is visible:
        visiblePasswordField.setManaged(false);
        visiblePasswordField.setVisible(false);
        // Bind their text properties so they always match:
        visiblePasswordField.textProperty().bindBidirectional(passwordField.textProperty());

        // CheckBox to toggle password visibility
        CheckBox showPasswordCheckBox = new CheckBox("Show Password");
        showPasswordCheckBox.setFont(dyslexicFont);
        showPasswordCheckBox.setStyle("-fx-text-fill: #333333;");
        showPasswordCheckBox.setOnAction(e -> {
            if (showPasswordCheckBox.isSelected()) {
                // Hide the masked PasswordField and show the plain TextField
                passwordField.setManaged(false);
                passwordField.setVisible(false);
                visiblePasswordField.setManaged(true);
                visiblePasswordField.setVisible(true);
            } else {
                // Hide the plain TextField and show the masked PasswordField
                visiblePasswordField.setManaged(false);
                visiblePasswordField.setVisible(false);
                passwordField.setManaged(true);
                passwordField.setVisible(true);
            }
        });

        // Login Button with authentication
        Button submitButton = new Button("Login");
        submitButton.setFont(dyslexicFont);
        submitButton.setStyle("-fx-text-fill: #333333;");
        submitButton.setOnAction(e -> {
            String collectionName = role.equalsIgnoreCase("Student") ? "regularstudent" : role.toLowerCase() + "s"; // e.g., "teachers" or "peers"
            boolean isAuthenticated = AuthenticationService.authenticateUser(
                    collectionName,
                    usernameField.getText(),
                    passwordField.getText()
            );
            if (isAuthenticated) {
                System.out.println("Login successful for user: " + usernameField.getText());
                nav.pushCurrentRoot();
                if (role.equalsIgnoreCase("Teacher")) {
                    nav.setRoot(TeacherDashboardScene.build(nav, dyslexicFont));
                } else if (role.equalsIgnoreCase("Peer")) {
                    nav.setRoot(PeerDashboardScene.build(nav, dyslexicFont));
                } else if (role.equalsIgnoreCase("Student")) {
                    // working on it will implement it later
                    //nav.setRoot(StudentDashboardScene.build(nav, dyslexicFont));
                } else {
                    System.out.println("Login for " + role + " not implemented yet.");
                }
            } else {
                System.out.println("Login failed for user: " + usernameField.getText());
                // Highlight incorrect fields for user feedback
                if (!AuthenticationService.isUsernameValid(collectionName, usernameField.getText())) {
                    usernameField.setStyle("-fx-border-color: red; -fx-font-size: 18px; -fx-pref-height: 40px;");
                } else {
                    usernameField.setStyle("-fx-font-size: 18px; -fx-pref-height: 40px;");
                }
                if (!AuthenticationService.isPasswordValid(collectionName, usernameField.getText(), passwordField.getText())) {
                    passwordField.setStyle("-fx-border-color: red; -fx-font-size: 18px; -fx-pref-height: 40px;");
                    visiblePasswordField.setStyle("-fx-border-color: red; -fx-font-size: 18px; -fx-pref-height: 40px; -fx-text-fill: #333333;");
                } else {
                    passwordField.setStyle("-fx-font-size: 18px; -fx-pref-height: 40px;");
                    visiblePasswordField.setStyle("-fx-font-size: 18px; -fx-pref-height: 40px; -fx-text-fill: #333333;");
                }
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Login Failed");
                alert.setHeaderText(null);
                alert.setContentText("Invalid username or password");
                alert.showAndWait();
            }
        });

        // Forgot Password Button
        Button forgotPasswordButton = new Button("Forgot Password");
        forgotPasswordButton.setFont(dyslexicFont);
        forgotPasswordButton.setStyle("-fx-text-fill: #333333;");
        forgotPasswordButton.setOnAction(e -> {
            String email = usernameField.getText();
            OTPService.sendOTP(email);
            System.out.println("OTP sent to: " + email);

            // Navigate to Reset Password Scene
            nav.setRoot(ResetPasswordScene.build(nav, dyslexicFont, email));
        });

        // Add all nodes to the login layout
        // The order ensures that the appropriate password field is visible.
        loginLayout.getChildren().addAll(
                loginLabel,
                usernameLabel,
                usernameField,
                passwordLabel,
                passwordField,
                visiblePasswordField, // Will be hidden unless "Show Password" is checked
                showPasswordCheckBox,
                submitButton,
                forgotPasswordButton
        );

        // Wrap the layout in a StackPane to allow for additional UI elements (particle effects, back button, etc.)
        StackPane root = UIHelper.addParticleEffect(loginLayout);
        root.getChildren().add(UIHelper.createBackButton(nav));
        Button signUp = UIHelper.createSignUpButton(role, nav, dyslexicFont);
        StackPane.setAlignment(signUp, Pos.TOP_RIGHT);
        StackPane.setMargin(signUp, new Insets(10));
        root.getChildren().add(signUp);

        return root;
    }
}