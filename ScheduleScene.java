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

/**
 * A dynamic schedule scene that allows adding/removing rows and columns,
 * persists table contents (and size) in "schedule.txt".
 */
public class ScheduleScene {

    // The file where we store both the table dimensions and cell data
    private static final String SCHEDULE_FILE = "schedule.txt";

    // Current row/col counts, initialized to 6×6 (can be changed via buttons).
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
        // We'll place the row/col buttons on the left, the "Submit" button on the right.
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

        // Spacer to push "Submit" button to the right
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // "Submit" button at the top-right
        Button submitButton = new Button("Submit");
        submitButton.setFont(dyslexicFont);

        // Add all buttons to topBar
        topBar.getChildren().addAll(addRowBtn, delRowBtn, addColBtn, delColBtn, spacer, submitButton);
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

        // Save the schedule when user clicks "Submit"
        submitButton.setOnAction(e -> {
            saveSchedule();
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Schedule Saved");
            alert.setHeaderText(null);
            alert.setContentText("Your schedule has been saved successfully!");
            alert.showAndWait();
        });

        // Wrap everything in a StackPane so we can add a back button in the corner
        StackPane stackPane = new StackPane(borderPane);

        // Add the back button (reuse your UIHelper method)
        Node backButton = UIHelper.createBackButton(nav);
        StackPane.setAlignment(backButton, Pos.TOP_LEFT);
        StackPane.setMargin(backButton, new Insets(10));
        stackPane.getChildren().add(backButton);

        return stackPane;
    }

    /**
     * Builds (or rebuilds) the grid using current rowCount and colCount,
     * creating new TextField objects and adding them to the provided GridPane.
     */
    private static void buildGrid(GridPane grid, Font font) {
        grid.getChildren().clear();  // Clear existing cells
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

    /**
     * Rebuilds the scheduleFields array to the new row/col size, copying
     * over existing data (if any), then rebuilds the grid.
     */
    private static void rebuildGrid(GridPane grid, Font font) {
        // Create a temporary new array of the new size
        TextField[][] newFields = new TextField[rowCount][colCount];

        // Copy data from the old array (within bounds)
        int minRows = Math.min(scheduleFields.length, rowCount);
        int minCols = Math.min(scheduleFields[0].length, colCount);

        for (int r = 0; r < minRows; r++) {
            for (int c = 0; c < minCols; c++) {
                newFields[r][c] = scheduleFields[r][c];
            }
        }
        // If newly added rows/columns exist, create new TextFields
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

        // Now rebuild the actual GridPane
        grid.getChildren().clear();
        for (int r = 0; r < rowCount; r++) {
            for (int c = 0; c < colCount; c++) {
                grid.add(scheduleFields[r][c], c, r);
            }
        }
    }

    /**
     * Saves the schedule to SCHEDULE_FILE. The first line contains the row/col
     * counts, then each subsequent line is one row of cell data (tab-separated).
     */
    private static void saveSchedule() {
        File file = new File(SCHEDULE_FILE);
        try (PrintWriter writer = new PrintWriter(new FileWriter(file))) {
            // First line: rowCount \t colCount
            writer.println(rowCount + "\t" + colCount);

            // Then each row's data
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

    /**
     * Loads schedule (including dimensions) from SCHEDULE_FILE, if it exists,
     * and updates the grid accordingly.
     */
    private static void loadSchedule(GridPane grid, Font font) {
        File file = new File(SCHEDULE_FILE);
        if (!file.exists()) {
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            // Read first line for rowCount & colCount
            String dimensionLine = reader.readLine();
            if (dimensionLine != null) {
                String[] dims = dimensionLine.split("\t");
                if (dims.length == 2) {
                    rowCount = Integer.parseInt(dims[0]);
                    colCount = Integer.parseInt(dims[1]);
                }
            }

            // Create the scheduleFields array with new dimension
            scheduleFields = new TextField[rowCount][colCount];

            // Build the grid with blank fields
            buildGrid(grid, font);

            // Read each row of data
            for (int r = 0; r < rowCount; r++) {
                String line = reader.readLine();
                if (line == null) break; // No more lines
                String[] parts = line.split("\t", -1);
                for (int c = 0; c < colCount && c < parts.length; c++) {
                    scheduleFields[r][c].setText(parts[c]);
                }
            }
        } catch (IOException | NumberFormatException e) {
            e.printStackTrace();
        }
    }

    /**
     * Utility method to style the row/column buttons in light blue.
     */
    private static void styleLightBlue(Button btn, Font font) {
        btn.setFont(font);
        btn.setStyle("-fx-background-color: lightblue; -fx-text-fill: #333333;");
    }
}
