package com.example.javaproject;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.Background;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;

public class DyslexicstudentSignUp {

    public static Parent build(SceneNavigator nav, Font dyslexicFont) {
        // Create and configure the main layout
        VBox layout = new VBox(20);
        layout.setAlignment(Pos.CENTER);
        layout.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);

        // Set the background image if available
        Background bg = UIHelper.getBackground("bg7.jpg");
        if (bg != null) {
            layout.setBackground(bg);
        }

        // Create UI components
        Label titleLabel = new Label("Dyslexic Student Sign Up");
        titleLabel.setFont(dyslexicFont);
        titleLabel.setStyle("-fx-text-fill: #333333;");

        TextField mailField = new TextField();
        mailField.setPromptText("Email");
        mailField.setMaxWidth(250);

        TextField usernameField = new TextField();
        usernameField.setPromptText("Username");
        usernameField.setMaxWidth(250);

        // Security Question 1
        Label question1Label = new Label("What is the name of your first pet?");
        question1Label.setFont(dyslexicFont);
        question1Label.setStyle("-fx-text-fill: #333333;");
        TextField answer1Field = new TextField();
        answer1Field.setPromptText("Enter your answer");
        answer1Field.setMaxWidth(250);
        answer1Field.setStyle("-fx-font-size: 18px; -fx-pref-height: 40px;");

        // Security Question 2
        Label question2Label = new Label("What is your favorite color?");
        question2Label.setFont(dyslexicFont);
        question2Label.setStyle("-fx-text-fill: #333333;");
        TextField answer2Field = new TextField();
        answer2Field.setPromptText("Enter your answer");
        answer2Field.setMaxWidth(250);
        answer2Field.setStyle("-fx-font-size: 18px; -fx-pref-height: 40px;");

        // Security Question 3
        Label question3Label = new Label("What is your mother's maiden name?");
        question3Label.setFont(dyslexicFont);
        question3Label.setStyle("-fx-text-fill: #333333;");
        TextField answer3Field = new TextField();
        answer3Field.setPromptText("Enter your answer");
        answer3Field.setMaxWidth(250);
        answer3Field.setStyle("-fx-font-size: 18px; -fx-pref-height: 40px;");

        // Security Question 4
        Label question4Label = new Label("What is your favourite subject in school?");
        question4Label.setFont(dyslexicFont);
        question4Label.setStyle("-fx-text-fill: #333333;");
        TextField answer4Field = new TextField();
        answer4Field.setPromptText("Enter your answer");
        answer4Field.setMaxWidth(250);
        answer4Field.setStyle("-fx-font-size: 18px; -fx-pref-height: 40px;");

        // Security Question 5
        Label question5Label = new Label("What is the name of your best friend?");
        question5Label.setFont(dyslexicFont);
        question5Label.setStyle("-fx-text-fill: #333333;");
        TextField answer5Field = new TextField();
        answer5Field.setPromptText("Enter your answer");
        answer5Field.setMaxWidth(250);
        answer5Field.setStyle("-fx-font-size: 18px; -fx-pref-height: 40px;");

        Button signUpButton = new Button("Submit");
        signUpButton.setFont(dyslexicFont);
        signUpButton.setOnAction(e -> {
            // For demonstration purposes, print the entered values.
            System.out.println("Dyslexic Student Sign Up:");
            System.out.println("Email: " + mailField.getText());
            System.out.println("Username: " + usernameField.getText());
            System.out.println("Answer 1: " + answer1Field.getText());
            System.out.println("Answer 2: " + answer2Field.getText());
            System.out.println("Answer 3: " + answer3Field.getText());
            System.out.println("Answer 4: " + answer4Field.getText());
            System.out.println("Answer 5: " + answer5Field.getText());
        });

        // Add all components to the VBox layout
        layout.getChildren().addAll(
                titleLabel,
                mailField,
                usernameField,
                question1Label,
                answer1Field,
                question2Label,
                answer2Field,
                question3Label,
                answer3Field,
                question4Label,
                answer4Field,
                question5Label,
                answer5Field,
                signUpButton
        );

        // Now wrap the fully built layout in the particle-effect StackPane
        StackPane root = UIHelper.addParticleEffect(layout);
        // Finally, add the back button on top

        root.getChildren().add(UIHelper.createBackButton(nav));

        return root;
    }
}
