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

    public static Parent build(SceneNavigator nav, Font dyslexicFont) {
        // Main layout using a VBox with spacing and centered alignment
        VBox layout = new VBox(20);
        layout.setAlignment(Pos.CENTER);
        layout.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);

        // Set a background image if available (change filename as needed)
        Background bg = UIHelper.getBackground("bg8.jpg");
        if (bg != null) {
            layout.setBackground(bg);
        }

        // Title for the scene
        Label titleLabel = new Label("Student Sign Up");
        titleLabel.setFont(dyslexicFont);
        titleLabel.setStyle("-fx-text-fill: #333333;");

        // Create a toggle group for student type selection
        ToggleGroup studentTypeGroup = new ToggleGroup();
        RadioButton blindRadio = new RadioButton("Blind");
        blindRadio.setFont(dyslexicFont);
        blindRadio.setToggleGroup(studentTypeGroup);
        // Dyslexic student radio button (default selection)
        RadioButton dyslexicRadio = new RadioButton("Dyslexic");
        dyslexicRadio.setFont(dyslexicFont);
        dyslexicRadio.setToggleGroup(studentTypeGroup);
        dyslexicRadio.setSelected(true); // default to Dyslexic

        // (Optional) Regular student radio button – if you plan to implement a regular sign-up later
        RadioButton regularRadio = new RadioButton("Regular");
        regularRadio.setFont(dyslexicFont);
        regularRadio.setToggleGroup(studentTypeGroup);
        regularRadio.setSelected(true);

        // Sign Up button that checks the selected option
        Button signUpButton = new Button("Sign Up");
        signUpButton.setFont(dyslexicFont);
        signUpButton.setOnAction(e -> {
            if (dyslexicRadio.isSelected()) {
                // Navigate to the Dyslexic student sign-up scene
                nav.navigateTo(DyslexicstudentSignUp.build(nav, dyslexicFont));
            } else if (regularRadio.isSelected()) {
        nav.navigateTo(regularstudentSignUp.build(nav, dyslexicFont));
            }
            else if (blindRadio.isSelected()) {
                // If you have a RegularStudentSignUpScene, navigate there.
                // For now, we print a message or you can implement navigation.
                System.out.println("Blind Student Sign Up not implemented yet.");
                // Example (if implemented):
                // nav.navigateTo(RegularStudentSignUpScene.build(nav, dyslexicFont));
            }
        });

        // Add all UI elements to the layout
        layout.getChildren().addAll(titleLabel,blindRadio, dyslexicRadio, regularRadio, signUpButton);

        // Wrap the layout in a StackPane so that we can add a particle effect and a back button
        StackPane root = UIHelper.addParticleEffect(layout);
        root.getChildren().add(UIHelper.createBackButton(nav));

        return root;
    }
}
