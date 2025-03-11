package com.example.javaproject;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class ViewRoutineScene {

    public static Parent build(SceneNavigator nav, Font dyslexicFont) {
        // Derive a bigger font for buttons and input fields.
        Font bigFont = Font.font(dyslexicFont.getFamily(), dyslexicFont.getSize() + 12);
        // Derive a big bold font for the title.
        Font titleFont = Font.font(dyslexicFont.getFamily(), FontWeight.BOLD, dyslexicFont.getSize() + 20);

        // Main layout pane.
        BorderPane routinePane = new BorderPane();
        routinePane.setPadding(new Insets(20));

        // Set the background to bg18.jpg.
        routinePane.setBackground(UIHelper.getBackground("bg18.jpg"));

        // Add the title at the top middle.
        Label titleLabel = new Label("EquiLearn: Empowering every learner with inclusive education");
        titleLabel.setFont(titleFont);
        titleLabel.setStyle("-fx-text-fill: #333333;");
        titleLabel.setAlignment(Pos.CENTER);
        routinePane.setTop(titleLabel);
        BorderPane.setAlignment(titleLabel, Pos.CENTER);

        // Wrap with particle effect.
        StackPane rootStack = UIHelper.addParticleEffect(routinePane);

        // Back Button (unchanged; only one back button is added).
        Node backButton = UIHelper.createBackButton(nav);
        if (backButton instanceof Button) {
            ((Button) backButton).setOnAction(e -> nav.popCurrentRoot());
        }
        StackPane.setAlignment(backButton, Pos.TOP_LEFT);
        StackPane.setMargin(backButton, new Insets(10, 0, 0, 10));
        rootStack.getChildren().add(backButton);

        // Create a VBox for grade input and submit button at the center.
        VBox centerBox = new VBox(20);
        centerBox.setAlignment(Pos.CENTER);
        centerBox.setPadding(new Insets(10));

        // Make the grade field bigger.
        TextField gradeField = new TextField();
        gradeField.setPromptText("Enter Grade (e.g., Grade 5)");
        gradeField.setPrefWidth(300);
        gradeField.setFont(bigFont);
        gradeField.setStyle("-fx-font-size: 24px;");

        // Make the submit button bigger, with centered text and rounded corners.
        Button submitButton = new Button("Submit");
        submitButton.setFont(bigFont);
        submitButton.setPrefWidth(300);
        submitButton.setPrefHeight(80);
        submitButton.setAlignment(Pos.CENTER);
        submitButton.setStyle("-fx-font-size: 24px; -fx-background-radius: 15px; -fx-text-fill: #333333;");

        centerBox.getChildren().addAll(gradeField, submitButton);
        routinePane.setCenter(centerBox);

        // When the submit button is clicked, check if a schedule exists for the grade.
        submitButton.setOnAction(e -> {
            String grade = gradeField.getText().trim();
            if (grade.isEmpty()) {
                Alert alert = new Alert(Alert.AlertType.ERROR, "Please enter a grade.");
                alert.showAndWait();
            } else if (DataManager.getInstance().hasSchedule(grade)) {
                // Navigate to the ScheduleViewScene that displays the stored schedule.
                nav.pushCurrentRoot();
                nav.setRoot(ScheduleViewScene.build(nav, dyslexicFont, grade));
            } else {
                Alert alert = new Alert(Alert.AlertType.WARNING, "The Class Schedule of this Grade has not been created yet.");
                alert.showAndWait();
            }
        });

        return rootStack;
    }
}
