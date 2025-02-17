package com.example.javaproject;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.Background;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;

public class StudentLoginOptionsScene {

    public static Parent build(SceneNavigator nav, Font dyslexicFont) {
        VBox layout = new VBox(20);
        layout.setAlignment(Pos.CENTER);
        layout.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        Background bg = UIHelper.getBackground("bg2.jpg");
        if (bg != null) {
            layout.setBackground(bg);
        }
        Label loginOptionsLabel = new Label("Select Login Option");
        loginOptionsLabel.setFont(dyslexicFont);
        loginOptionsLabel.setStyle("-fx-text-fill: #333333;");
        Button speechToTextButton = new Button("Speech to Text Authentication");
        Button dyslexicButton = new Button("Dyslexic Student Authentication");
        Button conventionalButton = new Button("Conventional Username & Password");
        speechToTextButton.setFont(dyslexicFont);
        speechToTextButton.setStyle("-fx-text-fill: #333333;");
        dyslexicButton.setFont(dyslexicFont);
        dyslexicButton.setStyle("-fx-text-fill: #333333;");
        conventionalButton.setFont(dyslexicFont);
        conventionalButton.setStyle("-fx-text-fill: #333333;");
        speechToTextButton.setOnAction(e -> {
            nav.pushCurrentRoot();
            nav.setRoot(SpeechToTextScene.build(nav, dyslexicFont));
        });
        dyslexicButton.setOnAction(e -> {
            nav.pushCurrentRoot();
            nav.setRoot(DyslexicLoginScene.build(nav, dyslexicFont));
        });
        conventionalButton.setOnAction(e -> {
            nav.pushCurrentRoot();
            nav.setRoot(LoginScene.build(nav, dyslexicFont, "Student"));
        });
        layout.getChildren().addAll(loginOptionsLabel, speechToTextButton, dyslexicButton, conventionalButton);

        StackPane root = UIHelper.addParticleEffect(layout);
        root.getChildren().add(UIHelper.createBackButton(nav));

        Button signUp = UIHelper.createSignUpButton("Student", nav, dyslexicFont);
        StackPane.setAlignment(signUp, Pos.TOP_RIGHT);
        StackPane.setMargin(signUp, new Insets(10));
        root.getChildren().add(signUp);

        // Load and display the announcement (if available) as a notification at the top right.
        String[] announcement = AnnouncementPersistence.loadAnnouncement();
        if (announcement != null) {
            // Create a container for the announcement and the "Acknowledged" button
            VBox announcementBox = new VBox(5);
            announcementBox.setAlignment(Pos.TOP_RIGHT);

            Label announcementNotification = new Label("Announcement: " + announcement[0] + " on " + announcement[1]);
            announcementNotification.setFont(dyslexicFont);
            announcementNotification.setStyle("-fx-background-color: yellow; -fx-text-fill: #333333; -fx-padding: 5;");

            Button acknowledgedButton = new Button("Acknowledged");
            acknowledgedButton.setFont(dyslexicFont);
            acknowledgedButton.setStyle("-fx-background-color: orange; -fx-text-fill: white;");
            acknowledgedButton.setOnAction(e -> {
                // Remove the announcement box from the view for this user
                root.getChildren().remove(announcementBox);
            });

            announcementBox.getChildren().addAll(announcementNotification, acknowledgedButton);
            StackPane.setAlignment(announcementBox, Pos.TOP_RIGHT);
            StackPane.setMargin(announcementBox, new Insets(50, 10, 0, 0));
            root.getChildren().add(announcementBox);
        }
        return root;
    }
}
