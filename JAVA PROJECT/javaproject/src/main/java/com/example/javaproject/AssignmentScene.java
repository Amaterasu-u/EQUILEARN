package com.example.javaproject;

import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.stage.FileChooser;
import javafx.util.Duration;

import java.io.File;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class AssignmentScene {

    // This list holds the files selected during the current session.
    private static List<File> selectedFiles = new ArrayList<>();

    public static Parent build(SceneNavigator nav, Font dyslexicFont) {
        BorderPane assignmentPane = new BorderPane();
        assignmentPane.setPadding(new Insets(20));

        // Set background
        Background bg = UIHelper.getBackground("bg5.jpg");
        if (bg != null) {
            assignmentPane.setBackground(bg);
        }

        // Top Bar with Back Button
        HBox topBar = new HBox();
        topBar.setAlignment(Pos.TOP_LEFT);
        Node backButton = UIHelper.createBackButton(nav);
        topBar.getChildren().add(backButton);
        assignmentPane.setTop(topBar);

        // Form Container
        VBox formContainer = new VBox(15);
        formContainer.setAlignment(Pos.CENTER);
        formContainer.setPadding(new Insets(20));
        formContainer.setMaxWidth(400);
        formContainer.setStyle("-fx-background-color: rgba(255,255,255,0.8); -fx-background-radius: 10;");

        Label titleLabel = new Label("Give Assignment");
        titleLabel.setFont(dyslexicFont);

        TextArea assignmentArea = new TextArea();
        assignmentArea.setPromptText("Provide Assignment");
        assignmentArea.setFont(dyslexicFont);
        assignmentArea.setWrapText(true);
        assignmentArea.setPrefRowCount(5);

        // Grade Input Field
        Label gradeLabel = new Label("Enter Class/Grade:");
        gradeLabel.setFont(dyslexicFont);
        TextField gradeField = new TextField();
        gradeField.setPromptText("e.g., Grade 5, Class 10");
        gradeField.setFont(dyslexicFont);

        // Deadline Selection (DatePicker)
        Label deadlineLabel = new Label("Select Deadline:");
        deadlineLabel.setFont(dyslexicFont);
        DatePicker deadlinePicker = new DatePicker();
        deadlinePicker.setPromptText("Select Deadline");

        // File Upload Button & File List Container
        Button fileUploadButton = new Button("Select PDFs");
        VBox fileListContainer = new VBox(5);

        fileUploadButton.setOnAction(e -> {
            FileChooser fileChooser = new FileChooser();
            fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF Files", "*.pdf"));
            List<File> files = fileChooser.showOpenMultipleDialog(null);
            if (files != null) {
                selectedFiles.addAll(files);
                updateFileList(fileListContainer);
            }
        });

        // Submit Button
        Button submitButton = new Button("Submit");
        submitButton.setOnAction(e -> {
            String assignment = assignmentArea.getText();
            String grade = gradeField.getText();
            LocalDate deadline = deadlinePicker.getValue();
            if (assignment.isEmpty() || grade.isEmpty() || selectedFiles.isEmpty() || deadline == null) {
                Alert alert = new Alert(Alert.AlertType.ERROR, "Please fill all fields, select at least one PDF, and choose a deadline!");
                alert.showAndWait();
            } else {
                DataManager.getInstance().setAssignment(grade, assignment, selectedFiles, deadline);
                Alert alert = new Alert(Alert.AlertType.INFORMATION, "Assignment Submitted!");
                alert.showAndWait();

                // Clear all fields and file selections
                assignmentArea.clear();
                gradeField.clear();
                deadlinePicker.setValue(null);
                selectedFiles.clear();
                fileListContainer.getChildren().clear();
            }
        });

        formContainer.getChildren().addAll(titleLabel, assignmentArea, gradeLabel, gradeField,
                deadlineLabel, deadlinePicker, fileUploadButton, fileListContainer, submitButton);
        assignmentPane.setCenter(formContainer);

        // Animation for form entry
        TranslateTransition transition = new TranslateTransition(Duration.millis(300), formContainer);
        transition.setFromY(50);
        transition.setToY(0);
        transition.play();

        return assignmentPane;
    }

    private static void updateFileList(VBox fileListContainer) {
        fileListContainer.getChildren().clear();
        for (File file : selectedFiles) {
            HBox fileEntry = new HBox(10);
            Label fileName = new Label(file.getName());
            Button viewButton = new Button("View");
            Button removeButton = new Button("Remove");

            viewButton.setOnAction(e -> {
                try {
                    java.awt.Desktop.getDesktop().open(file);
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            });

            removeButton.setOnAction(e -> {
                selectedFiles.remove(file);
                updateFileList(fileListContainer);
            });

            fileEntry.getChildren().addAll(fileName, viewButton, removeButton);
            fileListContainer.getChildren().add(fileEntry);
        }
    }
}
