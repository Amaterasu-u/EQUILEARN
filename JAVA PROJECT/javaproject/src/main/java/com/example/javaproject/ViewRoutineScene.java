package com.example.javaproject;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.layout.*;
import javafx.scene.text.Font;

public class ViewRoutineScene {

    public static Parent build(SceneNavigator nav, Font dyslexicFont) {
        // Main layout pane
        BorderPane routinePane = new BorderPane();
        routinePane.setPadding(new Insets(20));

        // Set the background to bg18.jpg
        routinePane.setBackground(UIHelper.getBackground("bg18.jpg"));

        // Wrap with particle effect
        StackPane rootStack = UIHelper.addParticleEffect(routinePane);

        // Back Button
        Node backButton = UIHelper.createBackButton(nav);
        if (backButton instanceof Button) {
            ((Button) backButton).setOnAction(e -> nav.popCurrentRoot());
        }
        StackPane.setAlignment(backButton, Pos.TOP_LEFT);
        StackPane.setMargin(backButton, new Insets(10, 0, 0, 10));
        rootStack.getChildren().add(backButton);

        // NEW: Create a VBox for grade input and submit button at the center
        VBox centerBox = new VBox(20);
        centerBox.setAlignment(Pos.CENTER);
        centerBox.setPadding(new Insets(10));

        // Make the grade field bigger
        TextField gradeField = new TextField();
        gradeField.setPromptText("Enter Grade (e.g., Grade 5)");
        gradeField.setPrefWidth(300);
        gradeField.setStyle("-fx-font-size: 18px;");

        // Make the submit button bigger
        Button submitButton = new Button("Submit");
        submitButton.setFont(dyslexicFont);
        submitButton.setPrefWidth(150);
        submitButton.setStyle("-fx-font-size: 18px;");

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
