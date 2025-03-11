package com.example.javaproject;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class HandWritingHelpScene {

    public static Parent build(SceneNavigator nav, Font dyslexicFont) {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(20));

        // Use bg9.jpg as background
        Background bg = UIHelper.getBackground("bg9.jpg");
        if (bg != null) {
            root.setBackground(bg);
        }

        // Derive a bigger font for UI elements (except back button)
        Font bigFont = Font.font(dyslexicFont.getFamily(), dyslexicFont.getSize() + 8);
        // Derive a big bold font for the top title
        Font titleFont = Font.font(dyslexicFont.getFamily(), FontWeight.BOLD, dyslexicFont.getSize() + 12);

        // Title at the top, centered, with new text in big bold fonts
        Label titleLabel = new Label("EquiLearn: Empowering every learner with inclusive education");
        titleLabel.setFont(titleFont);
        titleLabel.setStyle("-fx-text-fill: #333333;");
        root.setTop(titleLabel);
        BorderPane.setAlignment(titleLabel, Pos.CENTER);

        // Center area with two buttons
        VBox centerBox = new VBox(20);
        centerBox.setAlignment(Pos.CENTER);

        // Create bigger buttons with rounded corners
        Button oldProjectBtn = new Button("Old Project");
        oldProjectBtn.setFont(bigFont);
        oldProjectBtn.setPrefSize(250, 80);
        oldProjectBtn.setStyle("-fx-background-radius: 15px;");
        oldProjectBtn.setAlignment(Pos.CENTER);

        Button newProjectBtn = new Button("Create New Project");
        newProjectBtn.setFont(bigFont);
        newProjectBtn.setPrefSize(250, 80);
        newProjectBtn.setStyle("-fx-background-radius: 15px;");
        newProjectBtn.setAlignment(Pos.CENTER);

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

        // Add a single back button in the top-left corner
        StackPane stack = new StackPane(root);
        Node backButton = UIHelper.createBackButton(nav);
        StackPane.setAlignment(backButton, Pos.TOP_LEFT);
        StackPane.setMargin(backButton, new Insets(10));
        stack.getChildren().add(backButton);

        return stack;
    }
}
