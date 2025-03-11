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
import javafx.scene.text.FontWeight;
import javafx.stage.FileChooser;
import javafx.util.Duration;

import java.awt.Desktop;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class StudentSubmitWorkScene {

    private static List<File> selectedFiles = new ArrayList<>();

    public static Parent build(SceneNavigator nav, Font dyslexicFont) {
        // Derive a larger font for buttons and inputs (increase size by 12 points).
        Font bigFont = Font.font(dyslexicFont.getFamily(), dyslexicFont.getSize() + 12);
        // Derive a big bold font for the title (increase size by 20 points).
        Font titleFont = Font.font(dyslexicFont.getFamily(), FontWeight.BOLD, dyslexicFont.getSize() + 20);

        BorderPane pane = new BorderPane();
        pane.setPadding(new Insets(20));
        // Set background (using bg5.jpg).
        Background bg = UIHelper.getBackground("bg5.jpg");
        if (bg != null) {
            pane.setBackground(bg);
        }

        // Set title at the top middle.
        Label titleLabel = new Label("EquiLearn: Empowering every learner with inclusive education");
        titleLabel.setFont(titleFont);
        titleLabel.setStyle("-fx-text-fill: #333333;");
        titleLabel.setAlignment(Pos.CENTER);
        pane.setTop(titleLabel);
        BorderPane.setAlignment(titleLabel, Pos.CENTER);

        // Main form container.
        VBox formContainer = new VBox(15);
        formContainer.setAlignment(Pos.CENTER);
        formContainer.setPadding(new Insets(20));
        formContainer.setMaxWidth(400);
        formContainer.setStyle("-fx-background-color: rgba(255,255,255,0.8); -fx-background-radius: 10;");

        // Input for student's class/grade.
        TextField gradeField = new TextField();
        gradeField.setPromptText("Enter your Class/Grade (e.g., Grade 5)");
        gradeField.setFont(bigFont);
        gradeField.setStyle("-fx-font-size: 24px; -fx-pref-height: 50px;");

        // File selection button.
        Button fileUploadButton = new Button("Select PDFs");
        fileUploadButton.setFont(bigFont);
        fileUploadButton.setPrefSize(300, 80);
        fileUploadButton.setAlignment(Pos.CENTER);
        // Rounded corners with larger font size.
        fileUploadButton.setStyle("-fx-font-size: 24px; -fx-background-radius: 15px; -fx-text-fill: #333333;");
        VBox fileListContainer = new VBox(5);

        fileUploadButton.setOnAction(e -> {
            FileChooser fileChooser = new FileChooser();
            fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF Files", "*.pdf"));
            List<File> files = fileChooser.showOpenMultipleDialog(null);
            if (files != null) {
                selectedFiles.addAll(files);
                updateFileList(fileListContainer, bigFont);
            }
        });

        // Submit button for student work.
        Button submitButton = new Button("Submit Work");
        submitButton.setFont(bigFont);
        submitButton.setPrefSize(300, 80);
        submitButton.setAlignment(Pos.CENTER);
        submitButton.setStyle("-fx-font-size: 24px; -fx-background-radius: 15px; -fx-text-fill: #333333;");
        submitButton.setOnAction(e -> {
            String grade = gradeField.getText().trim();
            if (grade.isEmpty() || selectedFiles.isEmpty()) {
                Alert alert = new Alert(Alert.AlertType.ERROR, "Please enter your grade and select at least one PDF.");
                alert.showAndWait();
            } else {
                // Store the student's submissions in DataManager.
                DataManager.getInstance().setStudentSubmissions(grade, selectedFiles);
                Alert alert = new Alert(Alert.AlertType.INFORMATION, "Your work has been submitted!");
                alert.showAndWait();
                // Clear inputs.
                gradeField.clear();
                selectedFiles.clear();
                fileListContainer.getChildren().clear();
            }
        });

        formContainer.getChildren().addAll(gradeField, fileUploadButton, fileListContainer, submitButton);
        pane.setCenter(formContainer);

        TranslateTransition transition = new TranslateTransition(Duration.millis(300), formContainer);
        transition.setFromY(50);
        transition.setToY(0);
        transition.play();

        // Use a single back button.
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
            viewButton.setAlignment(Pos.CENTER);
            viewButton.setStyle("-fx-background-radius: 15px; -fx-font-size: 24px; -fx-text-fill: #333333;");
            viewButton.setOnAction(e -> {
                try {
                    Desktop.getDesktop().open(file);
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            });
            Button removeButton = new Button("Remove");
            removeButton.setFont(font);
            removeButton.setAlignment(Pos.CENTER);
            removeButton.setStyle("-fx-background-radius: 15px; -fx-font-size: 24px; -fx-text-fill: #333333;");
            removeButton.setOnAction(e -> {
                selectedFiles.remove(file);
                updateFileList(fileListContainer, font);
            });
            fileEntry.getChildren().addAll(fileLabel, viewButton, removeButton);
            fileListContainer.getChildren().add(fileEntry);
        }
    }
}
