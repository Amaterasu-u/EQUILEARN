package com.example.javaproject;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.layout.Background;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class LoginScene {

    public static Parent build(SceneNavigator nav, Font dyslexicFont, String role) {
        VBox loginLayout = new VBox(20);
        loginLayout.setAlignment(Pos.CENTER);
        loginLayout.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);

        Background bg = UIHelper.getBackground("bg7.jpg");
        if (bg != null) {
            loginLayout.setBackground(bg);
        }

        // Derive larger fonts
        Font bigFont = Font.font(dyslexicFont.getFamily(), dyslexicFont.getSize() + 6);
        Font titleFont = Font.font(dyslexicFont.getFamily(), FontWeight.BOLD, dyslexicFont.getSize() + 12);

        // Title
        Label topTitleLabel = new Label("EquiLearn: Empowering every learner with inclusive education");
        topTitleLabel.setFont(titleFont);
        topTitleLabel.setStyle("-fx-text-fill: #333333;");

        // Username
        Label usernameLabel = new Label("Username:");
        usernameLabel.setFont(bigFont);
        usernameLabel.setStyle("-fx-text-fill: #333333;");
        TextField usernameField = new TextField();
        usernameField.setMaxWidth(200);
        usernameField.setStyle("-fx-font-size: " + bigFont.getSize() + "px; -fx-pref-height: 40px;");

        // Password
        Label passwordLabel = new Label("Password:");
        passwordLabel.setFont(bigFont);
        passwordLabel.setStyle("-fx-text-fill: #333333;");
        PasswordField passwordField = new PasswordField();
        passwordField.setMaxWidth(200);
        passwordField.setStyle("-fx-font-size: " + bigFont.getSize() + "px; -fx-pref-height: 40px;");

        // Optional: visible password field
        TextField visiblePasswordField = new TextField();
        visiblePasswordField.setMaxWidth(200);
        visiblePasswordField.setStyle("-fx-font-size: " + bigFont.getSize() + "px; -fx-pref-height: 40px; -fx-text-fill: #333333;");
        visiblePasswordField.setManaged(false);
        visiblePasswordField.setVisible(false);
        visiblePasswordField.textProperty().bindBidirectional(passwordField.textProperty());

        // Show Password checkbox
        CheckBox showPasswordCheckBox = new CheckBox("Show Password");
        showPasswordCheckBox.setFont(bigFont);
        showPasswordCheckBox.setStyle("-fx-text-fill: #333333;");
        showPasswordCheckBox.setOnAction(e -> {
            if (showPasswordCheckBox.isSelected()) {
                passwordField.setManaged(false);
                passwordField.setVisible(false);
                visiblePasswordField.setManaged(true);
                visiblePasswordField.setVisible(true);
            } else {
                visiblePasswordField.setManaged(false);
                visiblePasswordField.setVisible(false);
                passwordField.setManaged(true);
                passwordField.setVisible(true);
            }
        });

        // Determine Mongo collection name based on role
        String collectionName = role.equalsIgnoreCase("Student")
                ? "regularstudent"
                : role.toLowerCase() + "s";

        // Login button
        Button submitButton = new Button("Login");
        submitButton.setFont(bigFont);
        submitButton.setStyle("-fx-text-fill: #333333; -fx-background-radius: 15px; -fx-font-size: " + bigFont.getSize() + "px;");
        submitButton.setAlignment(Pos.CENTER);
        submitButton.setOnAction(e -> {
            boolean isAuthenticated = AuthenticationService.authenticateUser(
                    collectionName,
                    usernameField.getText(),
                    passwordField.getText()
            );

            if (isAuthenticated) {
                System.out.println("Login successful for user: " + usernameField.getText());
                nav.pushCurrentRoot();
                SessionManager.setCurrentUser(usernameField.getText());

                // Navigate to different dashboards based on role
                if (role.equalsIgnoreCase("Peer")) {
                    nav.setRoot(PeerDashboardScene.build(nav, dyslexicFont));
                } else if (role.equalsIgnoreCase("Teacher")) {
                    nav.setRoot(TeacherDashboardScene.build(nav, dyslexicFont));
                } else { // Default: Student
                    nav.setRoot(StudentDashboardScene.build(nav, dyslexicFont));
                }
            } else {
                System.out.println("Login failed for user: " + usernameField.getText());

                // If username doesn't exist
                if (!AuthenticationService.isUsernameValid(collectionName, usernameField.getText())) {
                    usernameField.setStyle("-fx-border-color: red; -fx-font-size: " + bigFont.getSize() + "px; -fx-pref-height: 40px;");
                } else {
                    usernameField.setStyle("-fx-font-size: " + bigFont.getSize() + "px; -fx-pref-height: 40px;");
                }
                // If password is invalid
                if (!AuthenticationService.isPasswordValid(collectionName, usernameField.getText(), passwordField.getText())) {
                    passwordField.setStyle("-fx-border-color: red; -fx-font-size: " + bigFont.getSize() + "px; -fx-pref-height: 40px;");
                    visiblePasswordField.setStyle("-fx-border-color: red; -fx-font-size: " + bigFont.getSize() + "px; -fx-pref-height: 40px; -fx-text-fill: #333333;");
                } else {
                    passwordField.setStyle("-fx-font-size: " + bigFont.getSize() + "px; -fx-pref-height: 40px;");
                    visiblePasswordField.setStyle("-fx-font-size: " + bigFont.getSize() + "px; -fx-pref-height: 40px; -fx-text-fill: #333333;");
                }

                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Login Failed");
                alert.setHeaderText(null);
                alert.setContentText("Invalid username or password");
                alert.showAndWait();
            }
        });

        // Forgot Password
        Button forgotPasswordButton = new Button("Forgot Password");
        forgotPasswordButton.setFont(bigFont);
        forgotPasswordButton.setStyle("-fx-text-fill: #333333; -fx-background-radius: 15px; -fx-font-size: " + bigFont.getSize() + "px;");
        forgotPasswordButton.setAlignment(Pos.CENTER);
        forgotPasswordButton.setOnAction(e -> {
            // 1) Get the username
            String username = usernameField.getText();

            // 2) Fetch the email from DB
            String email = AuthenticationService.getEmailByUsername(collectionName, username);

            // 3) If user/email not found
            if (email == null) {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("User Not Found");
                alert.setHeaderText(null);
                alert.setContentText("No user found with that username. Please try again.");
                alert.showAndWait();
                return;
            }

            // 4) Send OTP
            OTPService.sendOTP(email);
            System.out.println("OTP sent to: " + email);

            // 5) Navigate to ResetPasswordScene
            nav.setRoot(ResetPasswordScene.build(nav, dyslexicFont, role, email));
        });

        // Add nodes to layout
        loginLayout.getChildren().addAll(
                topTitleLabel,
                usernameLabel,
                usernameField,
                passwordLabel,
                passwordField,
                visiblePasswordField,
                showPasswordCheckBox,
                submitButton,
                forgotPasswordButton
        );

        // Wrap in a StackPane for particle effects, back button, etc.
        StackPane root = UIHelper.addParticleEffect(loginLayout);
        root.getChildren().add(UIHelper.createBackButton(nav));

        // Sign Up button (optional)
        Button signUp = UIHelper.createSignUpButton(role, nav, dyslexicFont);
        signUp.setFont(bigFont);
        signUp.setStyle(signUp.getStyle() + " -fx-background-radius: 15px; -fx-font-size: " + bigFont.getSize() + "px;");
        signUp.setAlignment(Pos.CENTER);
        StackPane.setAlignment(signUp, Pos.TOP_RIGHT);
        StackPane.setMargin(signUp, new Insets(10));
        root.getChildren().add(signUp);

        return root;
    }
}
