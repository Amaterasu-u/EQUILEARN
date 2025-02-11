package com.example.javaproject;

import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.layout.Background;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.text.Font;

public class StudentSignUpScene {

    public static Parent build(SceneNavigator nav, Font dyslexicFont) {
        VBox layout = new VBox(20);
        layout.setAlignment(Pos.CENTER);
        layout.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        Background bg = UIHelper.getBackground("bg1.jpg");
        if (bg != null) {
            layout.setBackground(bg);
        }
        Label label = new Label("Student Sign Up");
        label.setFont(dyslexicFont);
        label.setStyle("-fx-text-fill: #333333;");
        Button dyslexicButton = new Button("Visually Impaired");
        Button blindButton = new Button("Dyslexic");
        Button regularButton = new Button("Regular");
        dyslexicButton.setFont(dyslexicFont);
        blindButton.setFont(dyslexicFont);
        regularButton.setFont(dyslexicFont);
        // Count ENTER presses on the “Blind” button.
        final int[] enterCount = {0};
        blindButton.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                enterCount[0]++;
                if (enterCount[0] >= 5) {
                    System.out.println("Blind student sign up selected.");
                    enterCount[0] = 0;
                }
            }
        });
        dyslexicButton.setOnAction(e -> System.out.println("Dyslexic student sign up selected."));
        regularButton.setOnAction(e -> System.out.println("Regular student sign up selected."));
        HBox buttonBox = new HBox(20, dyslexicButton, blindButton, regularButton);
        buttonBox.setAlignment(Pos.CENTER);
        layout.getChildren().addAll(label, buttonBox);
        StackPane root = UIHelper.addParticleEffect(layout);
        root.getChildren().add(UIHelper.createBackButton(nav));
        return root;
    }
}
