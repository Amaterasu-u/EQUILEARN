package com.example.javaproject;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.*;
import javafx.scene.text.Font;

public class ProjectInfoScene {

    public static Parent build(SceneNavigator nav, Font dyslexicFont, boolean isNewProject) {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(20));

        // Same background (bg9) or any you prefer
        Background bg = UIHelper.getBackground("bg9.jpg");
        if (bg != null) {
            root.setBackground(bg);
        }

        VBox centerBox = new VBox(15);
        centerBox.setAlignment(Pos.CENTER);

        Label infoLabel = new Label(isNewProject ? "Create New Project" : "Load Old Project");
        infoLabel.setFont(dyslexicFont);

        TextField projectNameField = new TextField();
        projectNameField.setPromptText("Enter Project Name");
        projectNameField.setFont(dyslexicFont);

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Enter Project Password");
        passwordField.setFont(dyslexicFont);

        Button submitButton = new Button("Submit");
        submitButton.setFont(dyslexicFont);

        submitButton.setOnAction(e -> {
            String projName = projectNameField.getText().trim();
            String projPass = passwordField.getText().trim();
            // Navigate to WhiteboardScene, passing name, pass, and whether new or old
            nav.pushCurrentRoot();
            nav.setRoot(WhiteboardScene.build(nav, dyslexicFont, projName, projPass, isNewProject));
        });

        centerBox.getChildren().addAll(infoLabel, projectNameField, passwordField, submitButton);
        root.setCenter(centerBox);

        // Back button
        StackPane stack = new StackPane(root);
        Node backButton = UIHelper.createBackButton(nav);
        StackPane.setAlignment(backButton, Pos.TOP_LEFT);
        StackPane.setMargin(backButton, new Insets(10));
        stack.getChildren().add(backButton);

        return stack;
    }
}
