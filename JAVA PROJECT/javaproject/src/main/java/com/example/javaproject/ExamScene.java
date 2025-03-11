package com.example.javaproject;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.stage.FileChooser;
import javafx.scene.Node;
import java.awt.Desktop;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.List;

public class ExamScene {

    public static Parent build(SceneNavigator nav, Font dyslexicFont) {
        BorderPane examPane = new BorderPane();
        examPane.setPadding(new Insets(20));

        // Background & Particle Effect
        Background bg = UIHelper.getBackground("bg5.jpg");
        if (bg != null) {
            examPane.setBackground(bg);
        }
        StackPane rootStack = UIHelper.addParticleEffect(examPane);

        // Back Button (only one, unchanged)
        Node backButton = UIHelper.createBackButton(nav);
        StackPane.setAlignment(backButton, Pos.TOP_LEFT);
        StackPane.setMargin(backButton, new Insets(10, 0, 0, 10));

        // Derive a larger font for UI elements (except back button)
        Font bigFont = Font.font(dyslexicFont.getFamily(), dyslexicFont.getSize() + 6);
        // Derive a big bold font for the top title.
        Font titleFont = Font.font(dyslexicFont.getFamily(), javafx.scene.text.FontWeight.BOLD, dyslexicFont.getSize() + 12);

        // Top Title: set at the top middle with new text and big bold fonts.
        Label topTitle = new Label("EquiLearn: Empowering every learner with inclusive education");
        topTitle.setFont(titleFont);
        topTitle.setStyle("-fx-text-fill: #333333;");
        examPane.setTop(topTitle);
        BorderPane.setAlignment(topTitle, Pos.CENTER);

        VBox formContainer = new VBox(15);
        formContainer.setAlignment(Pos.CENTER);
        formContainer.setPadding(new Insets(20));
        formContainer.setMaxWidth(400);
        formContainer.setStyle("-fx-background-color: rgba(255,255,255,0.8); -fx-background-radius: 10;");

        // Instead of the old title label, we now use the top title.
        // Grade Field
        TextField gradeField = new TextField();
        gradeField.setPromptText("e.g., Grade 5");
        gradeField.setFont(bigFont);

        // Button to check assignment (with rounded corners and centered text)
        Button submitButton = new Button("Check Assignment");
        submitButton.setFont(bigFont);
        submitButton.setStyle("-fx-background-radius: 15px;");
        submitButton.setAlignment(Pos.CENTER);

        Label assignmentLabel = new Label();
        assignmentLabel.setFont(bigFont);

        VBox pdfList = new VBox(5);
        pdfList.setAlignment(Pos.CENTER_LEFT);

        Button checkButton = new Button("CHECK");
        checkButton.setFont(bigFont);
        checkButton.setStyle("-fx-background-radius: 15px;");
        checkButton.setAlignment(Pos.CENTER);
        checkButton.setDisable(true); // Initially disabled

        submitButton.setOnAction(e -> {
            String grade = gradeField.getText();
            if (DataManager.getInstance().hasAssignment(grade)) {
                // Show deadline alert only if assignment exists
                LocalDate deadline = DataManager.getInstance().getAssignmentDeadline(grade);
                if (deadline != null) {
                    Alert deadlineAlert = new Alert(Alert.AlertType.INFORMATION, "Assignment Deadline: " + deadline);
                    deadlineAlert.showAndWait();
                }
                assignmentLabel.setText(DataManager.getInstance().getAssignment(grade));
                pdfList.getChildren().clear();
                List<File> examFiles = DataManager.getInstance().getExamFiles(grade);

                for (File file : examFiles) {
                    HBox fileBox = new HBox(10);
                    fileBox.setAlignment(Pos.CENTER_LEFT);

                    Label fileName = new Label(file.getName());
                    fileName.setFont(bigFont);

                    Button openButton = new Button("Open");
                    openButton.setFont(bigFont);
                    openButton.setStyle("-fx-background-radius: 15px;");
                    openButton.setAlignment(Pos.CENTER);
                    Button downloadButton = new Button("Download");
                    downloadButton.setFont(bigFont);
                    downloadButton.setStyle("-fx-background-radius: 15px;");
                    downloadButton.setAlignment(Pos.CENTER);

                    // Open File
                    openButton.setOnAction(ev -> openFile(file));

                    // Download File
                    downloadButton.setOnAction(ev -> {
                        downloadFile(file);
                        downloadButton.setDisable(true); // Disable after downloading
                        checkAllDownloads(pdfList, checkButton);
                    });

                    fileBox.getChildren().addAll(fileName, openButton, downloadButton);
                    pdfList.getChildren().add(fileBox);
                }
            } else {
                Alert noAssignAlert = new Alert(Alert.AlertType.INFORMATION, "You don't have any assignments.");
                noAssignAlert.showAndWait();
                assignmentLabel.setText("No assignments available.");
                pdfList.getChildren().clear();
            }
        });

        // "CHECK" Button - Clears Assignment
        checkButton.setOnAction(e -> {
            String grade = gradeField.getText();
            if (DataManager.getInstance().hasAssignment(grade)) {
                DataManager.getInstance().setAssignment(grade, "", List.of()); // Clear data
                assignmentLabel.setText("Assignment Cleared!");
                pdfList.getChildren().clear();
                checkButton.setDisable(true);
                Alert alert = new Alert(Alert.AlertType.INFORMATION, "Assignment Cleared!");
                alert.showAndWait();
            }
        });

        formContainer.getChildren().addAll(gradeField, submitButton, assignmentLabel, pdfList, checkButton);
        examPane.setCenter(formContainer);
        rootStack.getChildren().add(backButton);

        return rootStack;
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

    private static void checkAllDownloads(VBox pdfList, Button checkButton) {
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
            checkButton.setDisable(false);
        }
    }
}
