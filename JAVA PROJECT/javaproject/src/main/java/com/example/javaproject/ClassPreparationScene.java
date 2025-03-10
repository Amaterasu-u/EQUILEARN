package com.example.javaproject;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.Background;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;

public class ClassPreparationScene {

    public static Parent build(SceneNavigator nav, Font dyslexicFont) {
        // Main layout with padding and background bg17
        BorderPane mainPane = new BorderPane();
        mainPane.setPadding(new Insets(20));
        Background bg = UIHelper.getBackground("bg17.jpg");
        if (bg != null) {
            mainPane.setBackground(bg);
        }

        // Title at the top
        Label titleLabel = new Label("Class Preparation");
        titleLabel.setFont(dyslexicFont);
        mainPane.setTop(titleLabel);
        BorderPane.setAlignment(titleLabel, Pos.CENTER);

        // Center content: VBox with two large buttons
        VBox buttonBox = new VBox(30);
        buttonBox.setAlignment(Pos.CENTER);

        // Flashcards Button (light orange)
        Button flashcardsButton = new Button("Flashcards");
        flashcardsButton.setFont(dyslexicFont);
        flashcardsButton.setPrefSize(250, 100);
        String flashcardsStyle = "-fx-background-color: #FFDAB9; -fx-text-fill: #333333; -fx-font-size: 16px;";
        flashcardsButton.setStyle(flashcardsStyle);
        addHoverEffect(flashcardsButton, flashcardsStyle);
        flashcardsButton.setOnAction(e -> {
            nav.pushCurrentRoot();
            nav.setRoot(FlashcardsScene.build(nav, dyslexicFont));
        });

        // Mind Mapping Button (light pink)
        Button mindMappingButton = new Button("Mind Mapping");
        mindMappingButton.setFont(dyslexicFont);
        mindMappingButton.setPrefSize(250, 100);
        String mindMappingStyle = "-fx-background-color: #FFB6C1; -fx-text-fill: #333333; -fx-font-size: 16px;";
        mindMappingButton.setStyle(mindMappingStyle);
        addHoverEffect(mindMappingButton, mindMappingStyle);
        mindMappingButton.setOnAction(e -> {
            nav.pushCurrentRoot();
            nav.setRoot(MindMappingScene.build(nav, dyslexicFont));
        });

        buttonBox.getChildren().addAll(flashcardsButton, mindMappingButton);
        mainPane.setCenter(buttonBox);

        // Wrap with particle effect and add the back button (same as in TeacherDashboardScene)
        StackPane rootStack = UIHelper.addParticleEffect(mainPane);
        Node backButton = UIHelper.createBackButton(nav);
        StackPane.setAlignment(backButton, Pos.TOP_LEFT);
        StackPane.setMargin(backButton, new Insets(10, 0, 0, 10));
        rootStack.getChildren().add(backButton);

        return rootStack;
    }

    // Helper method to add hover effect to buttons.
    private static void addHoverEffect(Button btn, String baseStyle) {
        btn.setOnMouseEntered(e -> btn.setStyle(baseStyle + " -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 10, 0, 0, 0);"));
        btn.setOnMouseExited(e -> btn.setStyle(baseStyle));
    }
}
