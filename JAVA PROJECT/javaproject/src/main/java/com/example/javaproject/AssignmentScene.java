package com.example.javaproject;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.DateCell;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import javafx.util.Callback;
import javafx.util.Duration;
import javafx.animation.TranslateTransition;
import java.time.LocalDate;

public class AssignmentScene {

    // In a real application, you would persist these per-user. Here we use static variables as a stub.
    private static String submittedAssignment = "";
    private static String studentNameStored = "";
    private static String studentEmailStored = "";
    private static LocalDate deadlineStored = null;

    public static Parent build(SceneNavigator nav, Font dyslexicFont) {
        BorderPane assignmentPane = new BorderPane();
        assignmentPane.setPadding(new Insets(20));

        // Set background to bg5
        Background bg = UIHelper.getBackground("bg5.jpg");
        if (bg != null) {
            assignmentPane.setBackground(bg);
        }

        // Top Bar with Back Button (same as before)
        HBox topBar = new HBox();
        topBar.setAlignment(Pos.TOP_LEFT);
        Node backButton = UIHelper.createBackButton(nav);
        topBar.getChildren().add(backButton);
        assignmentPane.setTop(topBar);

        // Center form for giving assignments
        VBox formContainer = new VBox(15);
        formContainer.setAlignment(Pos.CENTER);
        formContainer.setPadding(new Insets(20));
        formContainer.setMaxWidth(400);
        formContainer.setStyle("-fx-background-color: rgba(255,255,255,0.8); -fx-background-radius: 10;");

        Label titleLabel = new Label("Give Assignment");
        titleLabel.setFont(dyslexicFont);

        TextField studentNameField = new TextField();
        studentNameField.setPromptText("Student's Name");
        studentNameField.setFont(dyslexicFont);
        if (!studentNameStored.isEmpty()) {
            studentNameField.setText(studentNameStored);
        }

        TextField studentEmailField = new TextField();
        studentEmailField.setPromptText("Student's Email");
        studentEmailField.setFont(dyslexicFont);
        if (!studentEmailStored.isEmpty()) {
            studentEmailField.setText(studentEmailStored);
        }

        TextArea assignmentArea = new TextArea();
        assignmentArea.setPromptText("Provide Assignment");
        assignmentArea.setFont(dyslexicFont);
        assignmentArea.setWrapText(true);
        assignmentArea.setPrefRowCount(5);
        if (!submittedAssignment.isEmpty()) {
            assignmentArea.setText(submittedAssignment);
        }

        // DatePicker restricted to the months of 2025
        DatePicker deadlinePicker = new DatePicker();
        deadlinePicker.setPromptText("Set a Deadline (2025)");
        deadlinePicker.setEditable(false);
        // Restrict selectable dates to 2025
        final Callback<DatePicker, DateCell> dayCellFactory = new Callback<>() {
            @Override
            public DateCell call(final DatePicker datePicker) {
                return new DateCell() {
                    @Override
                    public void updateItem(LocalDate item, boolean empty) {
                        super.updateItem(item, empty);
                        if (item != null) {
                            if (item.getYear() != 2025) {
                                setDisable(true);
                                setStyle("-fx-background-color: #ffc0cb;"); // light pink to indicate disabled
                            }
                        }
                    }
                };
            }
        };
        deadlinePicker.setDayCellFactory(dayCellFactory);
        if (deadlineStored != null) {
            deadlinePicker.setValue(deadlineStored);
        }

        // Buttons: Submit (light green) and Edit (light purple)
        HBox buttonContainer = new HBox(20);
        buttonContainer.setAlignment(Pos.CENTER);

        Button submitButton = new Button("Submit");
        submitButton.setFont(dyslexicFont);
        submitButton.setStyle("-fx-background-color: lightgreen; -fx-text-fill: #333333;");
        submitButton.setOnAction(e -> {
            // Save assignment details persistently (stub)
            studentNameStored = studentNameField.getText();
            studentEmailStored = studentEmailField.getText();
            submittedAssignment = assignmentArea.getText();
            deadlineStored = deadlinePicker.getValue();
            Alert alert = new Alert(Alert.AlertType.INFORMATION, "Assignment Submitted Successfully!");
            alert.showAndWait();
        });

        Button editButton = new Button("Edit");
        editButton.setFont(dyslexicFont);
        editButton.setStyle("-fx-background-color: lightpurple; -fx-text-fill: #333333;");
        editButton.setOnAction(e -> {
            // Allow editing the assignment message (for simplicity, we just allow editing the text area)
            assignmentArea.setEditable(true);
            Alert alert = new Alert(Alert.AlertType.INFORMATION, "You can now edit the assignment.");
            alert.showAndWait();
        });

        buttonContainer.getChildren().addAll(submitButton, editButton);

        formContainer.getChildren().addAll(titleLabel, studentNameField, studentEmailField, assignmentArea, deadlinePicker, buttonContainer);
        assignmentPane.setCenter(formContainer);

        // Optionally add a slight animation for the form entering (similar to particle effect)
        TranslateTransition transition = new TranslateTransition(Duration.millis(300), formContainer);
        transition.setFromY(50);
        transition.setToY(0);
        transition.play();

        // Wrap in a StackPane if needed (to add other effects)
        StackPane rootStack = new StackPane(assignmentPane);
        return rootStack;
    }
}
