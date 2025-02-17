package com.example.javaproject;

import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.layout.Background;
import javafx.scene.text.Font;

public class RoleSelectionScene {

    public static Parent build(SceneNavigator nav, Font dyslexicFont) {
        VBox roleSelectionLayout = new VBox(20);
        roleSelectionLayout.setAlignment(Pos.CENTER);
        roleSelectionLayout.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        Background bg = UIHelper.getBackground("bg1.jpg");
        if (bg != null) {
            roleSelectionLayout.setBackground(bg);
        }
        Label welcomeLabel = new Label("Welcome to your learning platform!");
        welcomeLabel.setFont(Font.loadFont(RoleSelectionScene.class.getResourceAsStream("/fonts/FuzzyBubbles-Bold.ttf"), 48));
        welcomeLabel.setStyle("-fx-text-fill: #333333;");
        Label roleLabel = new Label("Please select your role:");
        roleLabel.setFont(dyslexicFont);
        roleLabel.setStyle("-fx-text-fill: #333333;");
        Button studentButton = new Button("Student");
        Button peerButton = new Button("Peer");
        Button teacherButton = new Button("Teacher");
        studentButton.setFont(dyslexicFont);
        studentButton.setStyle("-fx-text-fill: #333333;");
        peerButton.setFont(dyslexicFont);
        peerButton.setStyle("-fx-text-fill: #333333;");
        teacherButton.setFont(dyslexicFont);
        teacherButton.setStyle("-fx-text-fill: #333333;");

        studentButton.setOnAction(e -> {
            nav.pushCurrentRoot();
            nav.setRoot(StudentLoginOptionsScene.build(nav, dyslexicFont));
        });
        peerButton.setOnAction(e -> {
            nav.pushCurrentRoot();
            nav.setRoot(LoginScene.build(nav, dyslexicFont, "Peer"));
        });
        teacherButton.setOnAction(e -> {
            nav.pushCurrentRoot();
            nav.setRoot(LoginScene.build(nav, dyslexicFont, "Teacher"));
        });
        roleSelectionLayout.getChildren().addAll(welcomeLabel, roleLabel, studentButton, peerButton, teacherButton);
        return UIHelper.addParticleEffect(roleSelectionLayout);
    }
}
