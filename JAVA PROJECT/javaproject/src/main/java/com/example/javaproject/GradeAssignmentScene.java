package com.example.javaproject;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.stage.FileChooser;

import java.awt.Desktop;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.List;

public class GradeAssignmentScene {

    public static Parent build(SceneNavigator nav, Font dyslexicFont) {
        BorderPane pane = new BorderPane();
        pane.setPadding(new Insets(20));
        // Set background (choose an appropriate image)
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

        Label titleLabel = new Label("View Student Submissions");
        titleLabel.setFont(dyslexicFont);

        TextField gradeField = new TextField();
        gradeField.setPromptText("Enter Grade (e.g., Grade 5)");
        gradeField.setFont(dyslexicFont);

        Button checkButton = new Button("Check Submissions");
        checkButton.setFont(dyslexicFont);

        VBox pdfList = new VBox(5);

        // New: Clear Button, initially disabled.
        Button clearButton = new Button("Clear Submissions");
        clearButton.setFont(dyslexicFont);
        clearButton.setDisable(true);

        // Action for Check Button: display submissions if available.
        checkButton.setOnAction(e -> {
            String grade = gradeField.getText().trim();
            if (grade.isEmpty()) {
                Alert alert = new Alert(Alert.AlertType.ERROR, "Please enter a grade.");
                alert.showAndWait();
            } else if (DataManager.getInstance().hasStudentSubmissions(grade)) {
                pdfList.getChildren().clear();
                List<File> submissions = DataManager.getInstance().getStudentSubmissions(grade);
                for (File file : submissions) {
                    HBox fileBox = new HBox(10);
                    fileBox.setAlignment(Pos.CENTER_LEFT);
                    Label fileLabel = new Label(file.getName());
                    Button openButton = new Button("Open");
                    openButton.setOnAction(ev -> openFile(file));
                    Button downloadButton = new Button("Download");
                    downloadButton.setOnAction(ev -> {
                        downloadFile(file);
                        downloadButton.setDisable(true); // Disable after downloading
                        checkAllDownloads(pdfList, clearButton);
                    });
                    fileBox.getChildren().addAll(fileLabel, openButton, downloadButton);
                    pdfList.getChildren().add(fileBox);
                }
                // Initially disable clear button; it will be enabled by checkAllDownloads when ready.
                clearButton.setDisable(true);
            } else {
                Alert alert = new Alert(Alert.AlertType.INFORMATION, "No student submissions found for this grade.");
                alert.showAndWait();
                pdfList.getChildren().clear();
            }
        });

        // Action for Clear Button: clear submissions and navigate back.
        clearButton.setOnAction(e -> {
            String grade = gradeField.getText().trim();
            if (!grade.isEmpty() && DataManager.getInstance().hasStudentSubmissions(grade)) {
                // Clear submissions from DataManager
                DataManager.getInstance().setStudentSubmissions(grade, List.of());
                Alert alert = new Alert(Alert.AlertType.INFORMATION, "Submissions cleared!");
                alert.showAndWait();
                nav.popCurrentRoot();
            }
        });

        formContainer.getChildren().addAll(titleLabel, gradeField, checkButton, pdfList, clearButton);
        pane.setCenter(formContainer);

        StackPane root = new StackPane(pane);
        Node backBtn = UIHelper.createBackButton(nav);
        StackPane.setAlignment(backBtn, Pos.TOP_LEFT);
        StackPane.setMargin(backBtn, new Insets(10));
        root.getChildren().add(backBtn);

        return root;
    }

    private static void openFile(File file) {
        try {
            Desktop.getDesktop().open(file);
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    private static void downloadFile(File file) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setInitialFileName(file.getName());
        fileChooser.setTitle("Save PDF");
        File destination = fileChooser.showSaveDialog(null);
        if (destination != null) {
            try {
                Files.copy(file.toPath(), destination.toPath(), StandardCopyOption.REPLACE_EXISTING);
                Alert alert = new Alert(Alert.AlertType.INFORMATION, "Downloaded: " + destination.getAbsolutePath());
                alert.showAndWait();
            } catch (IOException ex) {
                ex.printStackTrace();
                Alert alert = new Alert(Alert.AlertType.ERROR, "Download failed!");
                alert.showAndWait();
            }
        }
    }

    // Checks if all download buttons in pdfList are disabled; if so, enables clearButton.
    private static void checkAllDownloads(VBox pdfList, Button clearButton) {
        boolean allDisabled = pdfList.getChildren().stream().allMatch(node -> {
            if (node instanceof HBox) {
                for (Node child : ((HBox) node).getChildren()) {
                    if (child instanceof Button && "Download".equals(((Button) child).getText()) && !child.isDisabled()) {
                        return false;
                    }
                }
            }
            return true;
        });
        if (allDisabled) {
            clearButton.setDisable(false);
        }
    }
}
