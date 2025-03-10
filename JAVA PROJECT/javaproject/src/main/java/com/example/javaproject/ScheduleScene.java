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
import java.io.*;
import java.util.Scanner;

/**
 * A dynamic schedule scene that allows adding/removing rows and columns,
 * persists table contents (and size) in "schedule.txt", and now also stores
 * the schedule in the DataManager when a grade is submitted.
 */
public class ScheduleScene {

    // The file where we store both the table dimensions and cell data
    private static final String SCHEDULE_FILE = "schedule.txt";

    // Current row/col counts, initialized to 6×6.
    private static int rowCount = 6;
    private static int colCount = 6;

    // 2D array of TextFields representing the schedule cells
    private static TextField[][] scheduleFields;

    public static Parent build(SceneNavigator nav, Font dyslexicFont) {
        // Main container
        BorderPane borderPane = new BorderPane();
        borderPane.setPadding(new Insets(20));

        // Set background image "bg10.jpg"
        Background bg = UIHelper.getBackground("bg10.jpg");
        if (bg != null) {
            borderPane.setBackground(bg);
        }

        // ----- TOP BAR -----
        // We'll place the row/col buttons on the left.
        HBox topBar = new HBox(10);
        topBar.setPadding(new Insets(10));
        topBar.setAlignment(Pos.CENTER_LEFT);

        // Buttons for adding/deleting rows and columns (light blue color)
        Button addRowBtn = new Button("Add Row");
        styleLightBlue(addRowBtn, dyslexicFont);

        Button delRowBtn = new Button("Delete Row");
        styleLightBlue(delRowBtn, dyslexicFont);

        Button addColBtn = new Button("Add Column");
        styleLightBlue(addColBtn, dyslexicFont);

        Button delColBtn = new Button("Delete Column");
        styleLightBlue(delColBtn, dyslexicFont);

        // (Submit button removed here)

        topBar.getChildren().addAll(addRowBtn, delRowBtn, addColBtn, delColBtn);
        borderPane.setTop(topBar);

        // ----- CENTER: The editable schedule grid -----
        GridPane grid = new GridPane();
        grid.setHgap(5);
        grid.setVgap(5);
        grid.setAlignment(Pos.CENTER);
        borderPane.setCenter(grid);

        // Build or rebuild the grid with the current rowCount/colCount
        scheduleFields = new TextField[rowCount][colCount];
        buildGrid(grid, dyslexicFont);

        // Load any previously saved data (including table size)
        loadSchedule(grid, dyslexicFont);

        // --- Button Actions ---
        // Add Row
        addRowBtn.setOnAction(e -> {
            rowCount++;
            rebuildGrid(grid, dyslexicFont);
        });

        // Delete Row
        delRowBtn.setOnAction(e -> {
            if (rowCount > 1) {
                rowCount--;
                rebuildGrid(grid, dyslexicFont);
            }
        });

        // Add Column
        addColBtn.setOnAction(e -> {
            colCount++;
            rebuildGrid(grid, dyslexicFont);
        });

        // Delete Column
        delColBtn.setOnAction(e -> {
            if (colCount > 1) {
                colCount--;
                rebuildGrid(grid, dyslexicFont);
            }
        });

        // ----- NEW: At the bottom, a space to "Enter Grade" and a "Submit Grade" Button -----
        HBox bottomBox = new HBox(10);
        bottomBox.setAlignment(Pos.CENTER);
        bottomBox.setPadding(new Insets(10));
        TextField gradeEntryField = new TextField();
        gradeEntryField.setPromptText("Enter Grade (e.g., Grade 5)");
        gradeEntryField.setPrefWidth(150);
        Button gradeSubmitButton = new Button("Submit Grade");
        gradeSubmitButton.setFont(dyslexicFont);
        bottomBox.getChildren().addAll(gradeEntryField, gradeSubmitButton);
        borderPane.setBottom(bottomBox);

        // When the teacher clicks the "Submit Grade" button, store the current schedule in DataManager,
        // then clear the schedule grid and navigate back.
        gradeSubmitButton.setOnAction(e -> {
            String grade = gradeEntryField.getText().trim();
            if (grade.isEmpty()) {
                Alert alert = new Alert(Alert.AlertType.ERROR, "Please enter a grade.");
                alert.showAndWait();
            } else {
                String scheduleData = getScheduleData();
                DataManager.getInstance().setSchedule(grade, scheduleData);
                Alert alert = new Alert(Alert.AlertType.INFORMATION, "Schedule for " + grade + " stored in the system!");
                alert.showAndWait();
                gradeEntryField.clear();
                clearScheduleGrid();
                nav.popCurrentRoot();
            }
        });

        // Wrap everything in a StackPane so we can add a back button in the corner
        StackPane stackPane = new StackPane(borderPane);
        Node backButton = UIHelper.createBackButton(nav);
        StackPane.setAlignment(backButton, Pos.TOP_LEFT);
        StackPane.setMargin(backButton, new Insets(10, 0, 0, 10));
        stackPane.getChildren().add(backButton);

        return stackPane;
    }

    private static void buildGrid(GridPane grid, Font font) {
        grid.getChildren().clear();
        for (int row = 0; row < rowCount; row++) {
            for (int col = 0; col < colCount; col++) {
                TextField cell = new TextField();
                cell.setFont(font);
                cell.setPrefWidth(100);
                cell.setPrefHeight(30);
                scheduleFields[row][col] = cell;
                grid.add(cell, col, row);
            }
        }
    }

    private static void rebuildGrid(GridPane grid, Font font) {
        TextField[][] newFields = new TextField[rowCount][colCount];
        int minRows = Math.min(scheduleFields.length, rowCount);
        int minCols = Math.min(scheduleFields[0].length, colCount);

        for (int r = 0; r < minRows; r++) {
            for (int c = 0; c < minCols; c++) {
                newFields[r][c] = scheduleFields[r][c];
            }
        }
        for (int r = 0; r < rowCount; r++) {
            for (int c = 0; c < colCount; c++) {
                if (newFields[r][c] == null) {
                    newFields[r][c] = new TextField();
                    newFields[r][c].setFont(font);
                    newFields[r][c].setPrefWidth(100);
                    newFields[r][c].setPrefHeight(30);
                }
            }
        }
        scheduleFields = newFields;
        grid.getChildren().clear();
        for (int r = 0; r < rowCount; r++) {
            for (int c = 0; c < colCount; c++) {
                grid.add(scheduleFields[r][c], c, r);
            }
        }
    }

    private static void saveSchedule() {
        File file = new File(SCHEDULE_FILE);
        try (PrintWriter writer = new PrintWriter(new FileWriter(file))) {
            writer.println(rowCount + "\t" + colCount);
            for (int row = 0; row < rowCount; row++) {
                for (int col = 0; col < colCount; col++) {
                    String text = scheduleFields[row][col].getText().replace("\t", " ");
                    writer.print(text);
                    if (col < colCount - 1) {
                        writer.print("\t");
                    }
                }
                writer.println();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void loadSchedule(GridPane grid, Font font) {
        File file = new File(SCHEDULE_FILE);
        if (!file.exists()) {
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String dimensionLine = reader.readLine();
            if (dimensionLine != null) {
                String[] dims = dimensionLine.split("\t");
                if (dims.length == 2) {
                    rowCount = Integer.parseInt(dims[0]);
                    colCount = Integer.parseInt(dims[1]);
                }
            }
            scheduleFields = new TextField[rowCount][colCount];
            buildGrid(grid, font);
            for (int r = 0; r < rowCount; r++) {
                String line = reader.readLine();
                if (line == null) break;
                String[] parts = line.split("\t", -1);
                for (int c = 0; c < colCount && c < parts.length; c++) {
                    scheduleFields[r][c].setText(parts[c]);
                }
            }
        } catch (IOException | NumberFormatException e) {
            e.printStackTrace();
        }
    }

    private static String getScheduleData() {
        StringBuilder sb = new StringBuilder();
        sb.append("Rows: ").append(rowCount).append(", Cols: ").append(colCount).append("\n");
        for (int row = 0; row < rowCount; row++) {
            for (int col = 0; col < colCount; col++) {
                sb.append(scheduleFields[row][col].getText());
                if (col < colCount - 1) {
                    sb.append("\t");
                }
            }
            sb.append("\n");
        }
        return sb.toString();
    }

    // Clears all text in the schedule grid.
    private static void clearScheduleGrid() {
        for (int row = 0; row < rowCount; row++) {
            for (int col = 0; col < colCount; col++) {
                scheduleFields[row][col].clear();
            }
        }
    }

    private static void styleLightBlue(Button btn, Font font) {
        btn.setFont(font);
        btn.setStyle("-fx-background-color: lightblue; -fx-text-fill: #333333;");
    }
}
