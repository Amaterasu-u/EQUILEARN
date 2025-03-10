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

public class StudentSignUpScene {

    // Updated build method to accept SceneNavigator, Font, and SpeechService.
    public static Parent build(SceneNavigator nav, Font dyslexicFont, SpeechService speechService) {
        VBox layout = new VBox(20);
        layout.setAlignment(Pos.CENTER);
        layout.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        Background bg = UIHelper.getBackground("bg8.jpg");
        if (bg != null) {
            layout.setBackground(bg);
        }

        Label titleLabel = new Label("Student Sign Up");
        titleLabel.setFont(dyslexicFont);
        titleLabel.setStyle("-fx-text-fill: #333333;");

        ToggleGroup studentTypeGroup = new ToggleGroup();
        RadioButton visuallyImpairedRadio = new RadioButton("Visually Impaired");
        visuallyImpairedRadio.setFont(dyslexicFont);
        visuallyImpairedRadio.setToggleGroup(studentTypeGroup);
        RadioButton dyslexicRadio = new RadioButton("Dyslexic");
        dyslexicRadio.setFont(dyslexicFont);
        dyslexicRadio.setToggleGroup(studentTypeGroup);
        dyslexicRadio.setSelected(true);
        RadioButton regularRadio = new RadioButton("Regular");
        regularRadio.setFont(dyslexicFont);
        regularRadio.setToggleGroup(studentTypeGroup);
        regularRadio.setSelected(true);

        Button signUpButton = new Button("Sign Up");
        signUpButton.setFont(dyslexicFont);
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
        root.getChildren().add(UIHelper.createBackButton(nav));

        return root;
    }
}
