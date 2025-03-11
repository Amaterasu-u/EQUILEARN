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
import javafx.scene.text.FontWeight;

public class ClassPreparationScene {

    public static Parent build(SceneNavigator nav, Font dyslexicFont) {
        // Main layout with padding and background bg17
        BorderPane mainPane = new BorderPane();
        mainPane.setPadding(new Insets(20));
        Background bg = UIHelper.getBackground("bg17.jpg");
        if (bg != null) {
            mainPane.setBackground(bg);
        }

        // Derive a bigger font for all UI elements (except back button)
        Font bigFont = Font.font(dyslexicFont.getFamily(), dyslexicFont.getSize() + 6);
        // Derive a big bold font for the title.
        Font titleFont = Font.font(dyslexicFont.getFamily(), FontWeight.BOLD, dyslexicFont.getSize() + 12);

        // Title at the top with new text in big bold fonts
        Label titleLabel = new Label("EquiLearn: Empowering every learner with inclusive education");
        titleLabel.setFont(titleFont);
        mainPane.setTop(titleLabel);
        BorderPane.setAlignment(titleLabel, Pos.CENTER);

        // Center content: VBox with two large buttons
        VBox buttonBox = new VBox(30);
        buttonBox.setAlignment(Pos.CENTER);

        // Flashcards Button (light orange) with rounded corners
        Button flashcardsButton = new Button("Flashcards");
        flashcardsButton.setFont(bigFont);
        flashcardsButton.setPrefSize(250, 100);
        // Rounded corners added via -fx-background-radius property
        String flashcardsStyle = "-fx-background-color: #FFDAB9; -fx-text-fill: #333333; -fx-font-size: 16px; -fx-background-radius: 15px;";
        flashcardsButton.setStyle(flashcardsStyle);
        flashcardsButton.setAlignment(Pos.CENTER);
        addHoverEffect(flashcardsButton, flashcardsStyle);
        flashcardsButton.setOnAction(e -> {
            nav.pushCurrentRoot();
            nav.setRoot(FlashcardsScene.build(nav, dyslexicFont));
        });

        // Mind Mapping Button (light pink) with rounded corners
        Button mindMappingButton = new Button("Mind Mapping");
        mindMappingButton.setFont(bigFont);
        mindMappingButton.setPrefSize(250, 100);
        String mindMappingStyle = "-fx-background-color: #FFB6C1; -fx-text-fill: #333333; -fx-font-size: 16px; -fx-background-radius: 15px;";
        mindMappingButton.setStyle(mindMappingStyle);
        mindMappingButton.setAlignment(Pos.CENTER);
        addHoverEffect(mindMappingButton, mindMappingStyle);
        mindMappingButton.setOnAction(e -> {
            nav.pushCurrentRoot();
            nav.setRoot(MindMappingScene.build(nav, dyslexicFont));
        });

        buttonBox.getChildren().addAll(flashcardsButton, mindMappingButton);
        mainPane.setCenter(buttonBox);

        // Wrap with particle effect and add the back button (only one back button is added; its font remains unchanged)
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
