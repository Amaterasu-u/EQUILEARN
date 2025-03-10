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

public class InstrumentLearningScene {

    public static Parent build(SceneNavigator nav, Font dyslexicFont) {
        // Create main layout and set background to bg12
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(20));
        Background bg = UIHelper.getBackground("bg12.jpg");
        if (bg != null) {
            root.setBackground(bg);
        }

        // Center content: Label and instrument selection buttons
        VBox content = new VBox(20);
        content.setAlignment(Pos.CENTER);
        content.setPadding(new Insets(20));

        Label title = new Label("Select an Instrument to Learn");
        title.setFont(dyslexicFont);

        // Create instrument buttons
        Button guitarButton = new Button("Guitar");
        guitarButton.setFont(dyslexicFont);
        guitarButton.setPrefWidth(200);
        // Navigate to GuitarLessonsScene when Guitar is clicked
        guitarButton.setOnAction(e -> {
            nav.pushCurrentRoot();
            nav.setRoot(GuitarLessonsScene.build(nav, dyslexicFont));
        });

        Button pianoButton = new Button("Piano");
        pianoButton.setFont(dyslexicFont);
        pianoButton.setPrefWidth(200);
        // Navigate to PianoLessonsScene when Piano is clicked
        pianoButton.setOnAction(e -> {
            nav.pushCurrentRoot();
            nav.setRoot(PianoLessonsScene.build(nav, dyslexicFont));
        });

        Button violonButton = new Button("Violon");
        violonButton.setFont(dyslexicFont);
        violonButton.setPrefWidth(200);
        // Navigate to ViolinLessonsScene when Violon is clicked
        violonButton.setOnAction(e -> {
            nav.pushCurrentRoot();
            nav.setRoot(ViolinLessonsScene.build(nav, dyslexicFont));
        });

        // Add the components to the content VBox
        content.getChildren().addAll(title, guitarButton, pianoButton, violonButton);
        root.setCenter(content);

        // Apply particle effect to the entire root (with the bg12 background) and add the back button
        StackPane particleRoot = UIHelper.addParticleEffect(root);
        particleRoot.getChildren().add(UIHelper.createBackButton(nav));

        return particleRoot;
    }
}
