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

public class InstrumentLearningScene {

    public static Parent build(SceneNavigator nav, Font dyslexicFont) {
        // Main layout with padding and background.
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(20));
        Background bg = UIHelper.getBackground("bg12.jpg");
        if (bg != null) {
            root.setBackground(bg);
        }

        // Derive a larger font for UI elements (increase by 6 points).
        Font bigFont = Font.font(dyslexicFont.getFamily(), dyslexicFont.getSize() + 6);
        // Derive a big bold font for the title (increase by 12 points, bold).
        Font titleFont = Font.font(dyslexicFont.getFamily(), FontWeight.BOLD, dyslexicFont.getSize() + 12);

        // Top title: centered at the top with new text in big bold fonts.
        Label title = new Label("EquiLearn: Empowering every learner with inclusive education");
        title.setFont(titleFont);
        title.setStyle("-fx-text-fill: #333333;");
        root.setTop(title);
        BorderPane.setAlignment(title, Pos.CENTER);

        // Center content: VBox for the instrument selection buttons.
        VBox content = new VBox(20);
        content.setAlignment(Pos.CENTER);
        content.setPadding(new Insets(20));

        // Instrument Buttons with bigger size, bigger font, centered text, and rounded corners.
        // Three different pastel colors (excluding pastel yellow):
        // Guitar: Pastel Blue (#ADD8E6)
        Button guitarButton = new Button("Guitar");
        guitarButton.setFont(bigFont);
        guitarButton.setPrefSize(300, 100);
        guitarButton.setAlignment(Pos.CENTER);
        guitarButton.setStyle("-fx-background-color: #ADD8E6; -fx-background-radius: 15px; -fx-font-size: 24px; -fx-text-fill: #333333;");
        guitarButton.setOnAction(e -> {
            nav.pushCurrentRoot();
            nav.setRoot(GuitarLessonsScene.build(nav, dyslexicFont));
        });

        // Piano: Pastel Pink (#FFB6C1)
        Button pianoButton = new Button("Piano");
        pianoButton.setFont(bigFont);
        pianoButton.setPrefSize(300, 100);
        pianoButton.setAlignment(Pos.CENTER);
        pianoButton.setStyle("-fx-background-color: #FFB6C1; -fx-background-radius: 15px; -fx-font-size: 24px; -fx-text-fill: #333333;");
        pianoButton.setOnAction(e -> {
            nav.pushCurrentRoot();
            nav.setRoot(PianoLessonsScene.build(nav, dyslexicFont));
        });

        // Violon: Pastel Green (#77DD77)
        Button violonButton = new Button("Violon");
        violonButton.setFont(bigFont);
        violonButton.setPrefSize(300, 100);
        violonButton.setAlignment(Pos.CENTER);
        violonButton.setStyle("-fx-background-color: #77DD77; -fx-background-radius: 15px; -fx-font-size: 24px; -fx-text-fill: #333333;");
        violonButton.setOnAction(e -> {
            nav.pushCurrentRoot();
            nav.setRoot(ViolinLessonsScene.build(nav, dyslexicFont));
        });

        // Add only the instrument buttons to the center content.
        content.getChildren().addAll(guitarButton, pianoButton, violonButton);
        root.setCenter(content);

        // Wrap with particle effect and add a single back button (unchanged).
        StackPane particleRoot = UIHelper.addParticleEffect(root);
        Node backButton = UIHelper.createBackButton(nav);
        StackPane.setAlignment(backButton, Pos.TOP_LEFT);
        StackPane.setMargin(backButton, new Insets(10));
        particleRoot.getChildren().add(backButton);

        return particleRoot;
    }
}
