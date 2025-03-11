package com.example.javaproject;

import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.Background;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;

public class AnnouncementScene {

    public static Parent build(SceneNavigator nav, Font dyslexicFont) {
        // Derive a bigger font for all UI elements.
        Font bigFont = Font.font(dyslexicFont.getFamily(), dyslexicFont.getSize() + 6);
        // Derive a bigger bold font for the title.
        Font titleFont = Font.font(dyslexicFont.getFamily(), FontWeight.BOLD, dyslexicFont.getSize() + 12);

        // ----- Main Layout -----
        BorderPane layout = new BorderPane();
        layout.setPadding(new Insets(20));

        // Set background to bg9
        Background bg = UIHelper.getBackground("bg9.jpg");
        if (bg != null) {
            layout.setBackground(bg);
        }

        // ----- Top Bar -----
        BorderPane topBar = new BorderPane();
        topBar.setPadding(new Insets(10));

        // Top center title with new text and big bold fonts
        Label titleLabel = new Label("EquiLearn: Empowering every learner with inclusive education");
        titleLabel.setFont(titleFont);
        titleLabel.setStyle("-fx-text-fill: #333333;");
        topBar.setCenter(titleLabel);
        BorderPane.setAlignment(titleLabel, Pos.CENTER);

        // Logout Button on the right (same as in TeacherDashboardScene)
        Button logoutButton = new Button("Logout");
        logoutButton.setFont(bigFont);
        logoutButton.setStyle("-fx-background-color: lavender; -fx-text-fill: #333333;");
        logoutButton.setOnAction(e -> {
            SessionManager.clearSession();
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Logout");
            alert.setHeaderText(null);
            alert.setContentText("You have been logged out");
            alert.showAndWait();
            nav.pushCurrentRoot();
            nav.setRoot(LoginScene.build(nav, dyslexicFont, "Teacher"));
        });
        // Center the text in the logout button.
        logoutButton.setAlignment(Pos.CENTER);
        topBar.setRight(logoutButton);

        layout.setTop(topBar);

        // ----- Center Content -----
        VBox centerContent = new VBox(20);
        centerContent.setAlignment(Pos.CENTER);
        centerContent.setPadding(new Insets(20));

        // Text field for announcement content
        TextField announcementField = new TextField();
        announcementField.setPromptText("Write something...");
        announcementField.setFont(bigFont);

        // Text field for date of announcement
        TextField dateField = new TextField();
        dateField.setPromptText("Date of announcement");
        dateField.setFont(bigFont);

        // Submit button for the announcement
        Button submitButton = new Button("Submit Announcement");
        submitButton.setFont(bigFont);
        submitButton.setStyle("-fx-background-color: lightgreen; -fx-text-fill: #333333;");
        submitButton.setAlignment(Pos.CENTER);
        submitButton.setOnAction(e -> {
            String announcementText = announcementField.getText();
            String dateText = dateField.getText();
            // Save the announcement persistently
            AnnouncementPersistence.saveAnnouncement(announcementText, dateText);
            Alert confirmation = new Alert(Alert.AlertType.INFORMATION);
            confirmation.setTitle("Announcement Submitted");
            confirmation.setHeaderText(null);
            confirmation.setContentText("Announcement: " + announcementText + "\nDate: " + dateText);
            confirmation.showAndWait();
        });

        centerContent.getChildren().addAll(announcementField, dateField, submitButton);
        layout.setCenter(centerContent);

        // ----- Back Button & Particle Effect -----
        StackPane root = UIHelper.addParticleEffect(layout);
        Node backButton = UIHelper.createBackButton(nav);
        StackPane.setAlignment(backButton, Pos.TOP_LEFT);
        StackPane.setMargin(backButton, new Insets(10));
        root.getChildren().add(backButton);

        return root;
    }
}
