package com.example.javaproject;

import javafx.geometry.Insets;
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

public class ResetPasswordScene {

    public static Parent build(SceneNavigator nav, Font dyslexicFont, String role, String email) {
        VBox layout = new VBox(20);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(20));
        layout.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);

        // Optionally set a scoreboard-themed background
        Background bg = UIHelper.getBackground("bg17.jpg"); // adjust filename if needed
        if (bg != null) {
            layout.setBackground(bg);
        }
        Label label = new Label("Reset Password");
        label.setFont(dyslexicFont);
        label.setStyle("-fx-text-fill: #333333;");

        TextField otpField = new TextField();
        otpField.setPromptText("Enter OTP");
        otpField.setMaxWidth(250);

        PasswordField newPasswordField = new PasswordField();
        newPasswordField.setPromptText("New Password");
        newPasswordField.setMaxWidth(250);

        PasswordField confirmNewPasswordField = new PasswordField();
        confirmNewPasswordField.setPromptText("Confirm New Password");
        confirmNewPasswordField.setMaxWidth(250);

        Button resetPasswordButton = new Button("Reset Password");
        resetPasswordButton.setFont(dyslexicFont);
        resetPasswordButton.setOnAction(e -> {
            String enteredOtp = otpField.getText();

            // 1) Verify OTP
            if (OTPService.verifyOTP(email, enteredOtp)) {
                // 2) Check password match
                if (newPasswordField.getText().equals(confirmNewPasswordField.getText())) {

                    // Determine collection
                    String collectionName = role.equalsIgnoreCase("Student")
                            ? "regularstudent"
                            : role.toLowerCase() + "s";

                    // 3) Update password by email
                    AuthenticationService.updatePasswordByEmail(collectionName, email, newPasswordField.getText());

                    // 4) Show success
                    Alert alert = new Alert(Alert.AlertType.INFORMATION);
                    alert.setTitle("Password Reset Successful");
                    alert.setHeaderText(null);
                    alert.setContentText("Your password has been reset successfully!");
                    alert.showAndWait();

                    // 5) Back to role-specific login
                    nav.setRoot(LoginScene.build(nav, dyslexicFont, role));
                } else {
                    Alert alert = new Alert(Alert.AlertType.ERROR);
                    alert.setTitle("Password Reset Failed");
                    alert.setHeaderText(null);
                    alert.setContentText("Passwords do not match.");
                    alert.showAndWait();
                }
            } else {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Invalid OTP");
                alert.setHeaderText(null);
                alert.setContentText("The OTP you entered is incorrect.");
                alert.showAndWait();
            }
        });

        layout.getChildren().addAll(label, otpField, newPasswordField, confirmNewPasswordField, resetPasswordButton);

        StackPane root = new StackPane(layout);
        StackPane.setAlignment(layout, Pos.CENTER);
        StackPane.setMargin(layout, new Insets(20));

        return root;
    }
}
