package com.example.javaproject;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.layout.*;
import javafx.scene.text.Font;

public class HandWritingHelpScene {

    public static Parent build(SceneNavigator nav, Font dyslexicFont) {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(20));

        // Use bg9.jpg as background
        Background bg = UIHelper.getBackground("bg9.jpg");
        if (bg != null) {
            root.setBackground(bg);
        }

        // Center area with two buttons
        VBox centerBox = new VBox(20);
        centerBox.setAlignment(Pos.CENTER);

        Button oldProjectBtn = new Button("Old Project");
        oldProjectBtn.setFont(dyslexicFont);

        Button newProjectBtn = new Button("Create New Project");
        newProjectBtn.setFont(dyslexicFont);

        // Button actions
        oldProjectBtn.setOnAction(e -> {
            nav.pushCurrentRoot();
            // false => we are loading an existing project
            nav.setRoot(ProjectInfoScene.build(nav, dyslexicFont, false));
        });
        newProjectBtn.setOnAction(e -> {
            nav.pushCurrentRoot();
            // true => we are creating a new project
            nav.setRoot(ProjectInfoScene.build(nav, dyslexicFont, true));
        });

        centerBox.getChildren().addAll(oldProjectBtn, newProjectBtn);
        root.setCenter(centerBox);

        // Add a back button in the top-left corner
        StackPane stack = new StackPane(root);
        Node backButton = UIHelper.createBackButton(nav);
        StackPane.setAlignment(backButton, Pos.TOP_LEFT);
        StackPane.setMargin(backButton, new Insets(10));
        stack.getChildren().add(backButton);

        return stack;
    }
}
