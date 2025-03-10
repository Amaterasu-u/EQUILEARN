package com.example.javaproject;

import javafx.animation.TranslateTransition;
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
import javafx.stage.FileChooser;
import javafx.util.Duration;

import java.awt.Desktop;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class StudentSubmitWorkScene {

    private static List<File> selectedFiles = new ArrayList<>();

    public static Parent build(SceneNavigator nav, Font dyslexicFont) {
        BorderPane pane = new BorderPane();
        pane.setPadding(new Insets(20));
        // Set background if desired (e.g., same as Student Dashboard)
        Background bg = UIHelper.getBackground("bg5.jpg");
        if (bg != null) {
            pane.setBackground(bg);
        }
        // Top Bar with Back Button
        HBox topBar = new HBox();
        topBar.setAlignment(Pos.TOP_LEFT);
        Node backButton = UIHelper.createBackButton(nav);
        topBar.getChildren().add(backButton);
        pane.setTop(topBar);

        // Main form container
        VBox formContainer = new VBox(15);
        formContainer.setAlignment(Pos.CENTER);
        formContainer.setPadding(new Insets(20));
        formContainer.setMaxWidth(400);
        formContainer.setStyle("-fx-background-color: rgba(255,255,255,0.8); -fx-background-radius: 10;");

        Label titleLabel = new Label("Submit Your Work");
        titleLabel.setFont(dyslexicFont);

        // Input for student's class/grade
        TextField gradeField = new TextField();
        gradeField.setPromptText("Enter your Class/Grade (e.g., Grade 5)");
        gradeField.setFont(dyslexicFont);

        // File selection button and container
        Button fileUploadButton = new Button("Select PDFs");
        fileUploadButton.setFont(dyslexicFont);
        VBox fileListContainer = new VBox(5);

        fileUploadButton.setOnAction(e -> {
            FileChooser fileChooser = new FileChooser();
            fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF Files", "*.pdf"));
            List<File> files = fileChooser.showOpenMultipleDialog(null);
            if (files != null) {
                selectedFiles.addAll(files);
                updateFileList(fileListContainer, dyslexicFont);
            }
        });

        // Submit button for student work
        Button submitButton = new Button("Submit Work");
        submitButton.setFont(dyslexicFont);
        submitButton.setOnAction(e -> {
            String grade = gradeField.getText().trim();
            if (grade.isEmpty() || selectedFiles.isEmpty()) {
                Alert alert = new Alert(Alert.AlertType.ERROR, "Please enter your grade and select at least one PDF.");
                alert.showAndWait();
            } else {
                // Store the student's submissions in DataManager
                DataManager.getInstance().setStudentSubmissions(grade, selectedFiles);
                Alert alert = new Alert(Alert.AlertType.INFORMATION, "Your work has been submitted!");
                alert.showAndWait();
                // Clear inputs
                gradeField.clear();
                selectedFiles.clear();
                fileListContainer.getChildren().clear();
            }
        });

        formContainer.getChildren().addAll(titleLabel, gradeField, fileUploadButton, fileListContainer, submitButton);
        pane.setCenter(formContainer);

        TranslateTransition transition = new TranslateTransition(Duration.millis(300), formContainer);
        transition.setFromY(50);
        transition.setToY(0);
        transition.play();

        StackPane root = new StackPane(pane);
        Node backBtn = UIHelper.createBackButton(nav);
        StackPane.setAlignment(backBtn, Pos.TOP_LEFT);
        StackPane.setMargin(backBtn, new Insets(10));
        root.getChildren().add(backBtn);

        return root;
    }

    private static void updateFileList(VBox fileListContainer, Font font) {
        fileListContainer.getChildren().clear();
        for (File file : selectedFiles) {
            HBox fileEntry = new HBox(10);
            fileEntry.setAlignment(Pos.CENTER_LEFT);
            Label fileLabel = new Label(file.getName());
            fileLabel.setFont(font);
            Button viewButton = new Button("View");
            viewButton.setFont(font);
            viewButton.setOnAction(e -> {
                try {
                    Desktop.getDesktop().open(file);
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            });
            Button removeButton = new Button("Remove");
            removeButton.setFont(font);
            removeButton.setOnAction(e -> {
                selectedFiles.remove(file);
                updateFileList(fileListContainer, font);
            });
            fileEntry.getChildren().addAll(fileLabel, viewButton, removeButton);
            fileListContainer.getChildren().add(fileEntry);
        }
    }
}
