package com.example.javaproject;

import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.Background;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class StudentSignUpScene {

    // Updated build method to accept SceneNavigator, Font, and SpeechService.
    public static Parent build(SceneNavigator nav, Font dyslexicFont, SpeechService speechService) {
        // Derive a larger font for buttons and radio buttons (increase size by 12 points).
        Font bigFont = Font.font(dyslexicFont.getFamily(), dyslexicFont.getSize() + 12);
        // Derive a big bold font for the title (increase size by 20 points).
        Font titleFont = Font.font(dyslexicFont.getFamily(), FontWeight.BOLD, dyslexicFont.getSize() + 20);

        VBox layout = new VBox(20);
        layout.setAlignment(Pos.CENTER);
        layout.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        Background bg = UIHelper.getBackground("bg8.jpg");
        if (bg != null) {
            layout.setBackground(bg);
        }

        // New title at the top middle.
        Label titleLabel = new Label("EquiLearn: Empowering every learner with inclusive education");
        titleLabel.setFont(titleFont);
        titleLabel.setStyle("-fx-text-fill: #333333;");
        titleLabel.setAlignment(Pos.CENTER);

        ToggleGroup studentTypeGroup = new ToggleGroup();
        RadioButton visuallyImpairedRadio = new RadioButton("Visually Impaired");
        visuallyImpairedRadio.setFont(bigFont);
        visuallyImpairedRadio.setToggleGroup(studentTypeGroup);
        RadioButton dyslexicRadio = new RadioButton("Dyslexic");
        dyslexicRadio.setFont(bigFont);
        dyslexicRadio.setToggleGroup(studentTypeGroup);
        dyslexicRadio.setSelected(true);
        RadioButton regularRadio = new RadioButton("Regular");
        regularRadio.setFont(bigFont);
        regularRadio.setToggleGroup(studentTypeGroup);
        // (Original code set both dyslexic and regular to selected; keeping that behavior.)
        regularRadio.setSelected(true);

        // Sign Up button with larger font, bigger size, centered text, and rounded corners.
        Button signUpButton = new Button("Sign Up");
        signUpButton.setFont(bigFont);
        signUpButton.setPrefSize(300, 80);
        signUpButton.setAlignment(Pos.CENTER);
        // Use a style that rounds the corners.
        signUpButton.setStyle("-fx-background-radius: 15px; -fx-text-fill: #333333; -fx-font-size: " + (bigFont.getSize() + 8) + "px;");
        signUpButton.setOnAction(e -> {
            if (visuallyImpairedRadio.isSelected()) {
                nav.navigateTo(VisuallyImpairedSignUpScene.build(nav, dyslexicFont, speechService));
            } else if (dyslexicRadio.isSelected()) {
                nav.navigateTo(DyslexicstudentSignUp.build(nav, dyslexicFont, speechService));
            } else if (regularRadio.isSelected()) {
                nav.navigateTo(regularstudentSignUp.build(nav, dyslexicFont));
            }
        });

        layout.getChildren().addAll(titleLabel, visuallyImpairedRadio, dyslexicRadio, regularRadio, signUpButton);
        StackPane root = UIHelper.addParticleEffect(layout);
        // Add only one back button (back button remains unchanged).
        root.getChildren().add(UIHelper.createBackButton(nav));

        return root;
    }
}
