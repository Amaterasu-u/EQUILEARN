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
        // Create main layout and set background to bg12
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(20));
        Background bg = UIHelper.getBackground("bg12.jpg");
        if (bg != null) {
            root.setBackground(bg);
        }

        // Derive a larger font for UI elements (except the back button)
        Font bigFont = Font.font(dyslexicFont.getFamily(), dyslexicFont.getSize() + 6);
        // Derive a big bold font for the top title.
        Font titleFont = Font.font(dyslexicFont.getFamily(), FontWeight.BOLD, dyslexicFont.getSize() + 12);

        // Top title: set at the top middle with new text in big bold fonts.
        Label title = new Label("EquiLearn: Empowering every learner with inclusive education");
        title.setFont(titleFont);
        title.setStyle("-fx-text-fill: #333333;");
        root.setTop(title);
        BorderPane.setAlignment(title, Pos.CENTER);

        // Center content: VBox for the instrument selection buttons
        VBox content = new VBox(20);
        content.setAlignment(Pos.CENTER);
        content.setPadding(new Insets(20));

        // Instrument Buttons with bigger font, centered text, and rounded corners
        Button guitarButton = new Button("Guitar");
        guitarButton.setFont(bigFont);
        guitarButton.setPrefWidth(200);
        guitarButton.setStyle("-fx-background-radius: 15px;");
        guitarButton.setAlignment(Pos.CENTER);
        guitarButton.setOnAction(e -> {
            nav.pushCurrentRoot();
            nav.setRoot(GuitarLessonsScene.build(nav, dyslexicFont));
        });

        Button pianoButton = new Button("Piano");
        pianoButton.setFont(bigFont);
        pianoButton.setPrefWidth(200);
        pianoButton.setStyle("-fx-background-radius: 15px;");
        pianoButton.setAlignment(Pos.CENTER);
        pianoButton.setOnAction(e -> {
            nav.pushCurrentRoot();
            nav.setRoot(PianoLessonsScene.build(nav, dyslexicFont));
        });

        Button violonButton = new Button("Violon");
        violonButton.setFont(bigFont);
        violonButton.setPrefWidth(200);
        violonButton.setStyle("-fx-background-radius: 15px;");
        violonButton.setAlignment(Pos.CENTER);
        violonButton.setOnAction(e -> {
            nav.pushCurrentRoot();
            nav.setRoot(ViolinLessonsScene.build(nav, dyslexicFont));
        });

        // Add the components to the content VBox
        content.getChildren().addAll(title, guitarButton, pianoButton, violonButton);
        root.setCenter(content);

        // Wrap with particle effect and add a single back button (unchanged)
        StackPane particleRoot = UIHelper.addParticleEffect(root);
        Node backButton = UIHelper.createBackButton(nav);
        StackPane.setAlignment(backButton, Pos.TOP_LEFT);
        StackPane.setMargin(backButton, new Insets(10));
        particleRoot.getChildren().add(backButton);

        return particleRoot;
    }
}
