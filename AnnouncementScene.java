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
import javafx.util.Duration;

public class AnnouncementScene {

    public static Parent build(SceneNavigator nav, Font dyslexicFont) {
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

        // Top center message
        Label topMessage = new Label("Announce something to your class");
        topMessage.setFont(dyslexicFont);
        topMessage.setStyle("-fx-text-fill: #333333;");
        topBar.setCenter(topMessage);

        // Logout Button on the right (same as in TeacherDashboardScene)
        Button logoutButton = new Button("Logout");
        logoutButton.setFont(dyslexicFont);
        logoutButton.setStyle("-fx-background-color: lavender; -fx-text-fill: #333333; -fx-font-size: 14px;");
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
        topBar.setRight(logoutButton);

        layout.setTop(topBar);

        // ----- Center Content -----
        VBox centerContent = new VBox(20);
        centerContent.setAlignment(Pos.CENTER);
        centerContent.setPadding(new Insets(20));

        // Text field for announcement content
        TextField announcementField = new TextField();
        announcementField.setPromptText("Write something...");
        announcementField.setFont(dyslexicFont);

        // Text field for date of announcement
        TextField dateField = new TextField();
        dateField.setPromptText("Date of announcement");
        dateField.setFont(dyslexicFont);

        // Submit button for the announcement
        Button submitButton = new Button("Submit Announcement");
        submitButton.setFont(dyslexicFont);
        submitButton.setStyle("-fx-background-color: lightgreen; -fx-text-fill: #333333;");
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
