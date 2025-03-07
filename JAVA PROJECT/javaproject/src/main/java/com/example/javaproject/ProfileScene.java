package com.example.javaproject;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.Background;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;

public class ProfileScene {

    public static Parent build(SceneNavigator nav, Font dyslexicFont) {
        BorderPane root = new BorderPane();
        // Set background using bg12 image.
        Background bg = UIHelper.getBackground("bg12.jpg");
        if (bg != null) {
            root.setBackground(bg);
        }

        // Title at the top
        Label title = new Label("Profile");
        title.setFont(Font.font(dyslexicFont.getFamily(), 24));
        title.setStyle("-fx-text-fill: darkgreen;");
        root.setTop(title);
        BorderPane.setAlignment(title, Pos.CENTER);

        // VBox for profile details (dummy data for now; to be connected to DB later)
        VBox profileBox = new VBox(15);
        profileBox.setPadding(new Insets(20));
        profileBox.setAlignment(Pos.CENTER_LEFT);

        Label nameLabel = new Label("Name: John Doe");
        nameLabel.setFont(dyslexicFont);
        nameLabel.setStyle("-fx-text-fill: darkgreen;");

        Label emailLabel = new Label("Email: john.doe@example.com");
        emailLabel.setFont(dyslexicFont);
        emailLabel.setStyle("-fx-text-fill: darkgreen;");

        Label roleLabel = new Label("Role: Teacher");
        roleLabel.setFont(dyslexicFont);
        roleLabel.setStyle("-fx-text-fill: darkgreen;");

        Label activityHistoryLabel = new Label("Activity History:\n- Logged in\n- Reviewed assignments\n- Sent feedback");
        activityHistoryLabel.setFont(dyslexicFont);
        activityHistoryLabel.setStyle("-fx-text-fill: darkgreen;");

        profileBox.getChildren().addAll(nameLabel, emailLabel, roleLabel, activityHistoryLabel);
        root.setCenter(profileBox);

        // Back button to return to TeacherDashboardScene
        Button backButton = new Button("Back");
        backButton.setFont(dyslexicFont);
        backButton.setOnAction(e -> nav.popCurrentRoot());
        root.setBottom(backButton);
        BorderPane.setAlignment(backButton, Pos.CENTER);
        BorderPane.setMargin(backButton, new Insets(10));

        return root;
    }
}