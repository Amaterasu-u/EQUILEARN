package com.example.javaproject;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.layout.Background;
import javafx.scene.text.Font;

public class PasswordResetScene {

    public static Parent build(SceneNavigator nav, Font dyslexicFont, String role, String username) {
        VBox resetLayout = new VBox(20);
        resetLayout.setAlignment(Pos.CENTER);
        resetLayout.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        Background bg = UIHelper.getBackground("bg7.jpg");
        if (bg != null) {
            resetLayout.setBackground(bg);
        }
        Label resetLabel = new Label("Reset Password for " + role);
        resetLabel.setFont(dyslexicFont);
        resetLabel.setStyle("-fx-text-fill: #333333;");
        Label otpLabel = new Label("Enter OTP:");
        otpLabel.setFont(dyslexicFont);
        otpLabel.setStyle("-fx-text-fill: #333333;");
        TextField otpField = new TextField();
        otpField.setMaxWidth(200);
        otpField.setStyle("-fx-font-size: 18px; -fx-pref-height: 40px;");
        Label newPasswordLabel = new Label("New Password:");
        newPasswordLabel.setFont(dyslexicFont);
        newPasswordLabel.setStyle("-fx-text-fill: #333333;");
        PasswordField newPasswordField = new PasswordField();
        newPasswordField.setMaxWidth(200);
        newPasswordField.setStyle("-fx-font-size: 18px; -fx-pref-height: 40px;");
        Button resetButton = new Button("Reset Password");
        resetButton.setFont(dyslexicFont);
        resetButton.setStyle("-fx-text-fill: #333333;");
        resetButton.setOnAction(e -> {
            String enteredOtp = otpField.getText();
            String newPassword = newPasswordField.getText();
            if (OTPService.verifyOTP(username, enteredOtp)) {
                AuthenticationService.updatePassword(role.toLowerCase() + "s", username, newPassword);
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Password Reset");
                alert.setHeaderText(null);
                alert.setContentText("Password has been successfully reset.");
                alert.showAndWait();
                nav.pushCurrentRoot();
                nav.setRoot(LoginScene.build(nav, dyslexicFont, role));
            } else {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Invalid OTP");
                alert.setHeaderText(null);
                alert.setContentText("The OTP you entered is incorrect. Please try again.");
                alert.showAndWait();
            }
        });
        resetLayout.getChildren().addAll(resetLabel, otpLabel, otpField, newPasswordLabel, newPasswordField, resetButton);
        StackPane root = UIHelper.addParticleEffect(resetLayout);
        root.getChildren().add(UIHelper.createBackButton(nav));
        return root;
    }
}