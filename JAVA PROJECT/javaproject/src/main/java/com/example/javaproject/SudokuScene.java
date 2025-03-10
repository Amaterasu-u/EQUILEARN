package com.example.javaproject;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.Background;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.util.Duration;

public class SudokuScene {

    // The initial puzzle. 0 represents an empty cell.
    private static final int[][] INITIAL_PUZZLE = {
            {5, 3, 0, 0, 7, 0, 0, 0, 0},
            {6, 0, 0, 1, 9, 5, 0, 0, 0},
            {0, 9, 8, 0, 0, 0, 0, 6, 0},

            {8, 0, 0, 0, 6, 0, 0, 0, 3},
            {4, 0, 0, 8, 0, 3, 0, 0, 1},
            {7, 0, 0, 0, 2, 0, 0, 0, 6},

            {0, 6, 0, 0, 0, 0, 2, 8, 0},
            {0, 0, 0, 4, 1, 9, 0, 0, 5},
            {0, 0, 0, 0, 8, 0, 0, 7, 9}
    };

    public static Parent build(SceneNavigator nav, Font dyslexicFont, int breakDurationInMinutes) {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(20));

        // Set background to bg18
        if (UIHelper.getBackground("bg18.jpg") != null) {
            root.setBackground(UIHelper.getBackground("bg18.jpg"));
        }

        // --- Top bar: Timer and Back Button ---
        Label timerLabel = new Label("00:00");
        timerLabel.setFont(dyslexicFont);
        HBox timerBox = new HBox(timerLabel);
        timerBox.setAlignment(Pos.TOP_LEFT);
        timerBox.setPadding(new Insets(10));

        Node backButton = UIHelper.createBackButton(nav);
        if (backButton instanceof Button) {
            ((Button) backButton).setOnAction(e -> nav.setRoot(StudentDashboardScene.build(nav, dyslexicFont)));
        }

        BorderPane topPane = new BorderPane();
        topPane.setLeft(timerBox);
        topPane.setRight(backButton);
        root.setTop(topPane);

        // --- Center: Sudoku Grid and Check Button ---
        GridPane grid = new GridPane();
        grid.setAlignment(Pos.CENTER);
        grid.setHgap(5);
        grid.setVgap(5);

        // Create a 9x9 array of TextFields for the Sudoku board.
        TextField[][] cells = new TextField[9][9];
        // Load the initial puzzle into the board.
        initializeBoard(cells, grid, dyslexicFont);

        // "Check Solution" button to validate the Sudoku.
        Button checkButton = new Button("Check Solution");
        checkButton.setFont(dyslexicFont);
        checkButton.setOnAction(e -> {
            if (isValidSolution(cells)) {
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Sudoku");
                alert.setHeaderText(null);
                alert.setContentText("Congratulations! You solved the puzzle.");
                alert.showAndWait();
                // After the alert is dismissed, reset the board for a new round.
                initializeBoard(cells, grid, dyslexicFont);
            } else {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Sudoku");
                alert.setHeaderText(null);
                alert.setContentText("The solution is not valid. Please try again.");
                alert.show();
            }
        });

        VBox centerBox = new VBox(10, grid, checkButton);
        centerBox.setAlignment(Pos.CENTER);
        root.setCenter(centerBox);

        // --- Timer Logic ---
        int totalSeconds = breakDurationInMinutes * 60;
        final int[] elapsedSeconds = {0};
        final boolean[] warningShown = {false};
        // Wrap the Timeline in an array so it can be referenced within the lambda.
        final Timeline[] timelineRef = new Timeline[1];
        timelineRef[0] = new Timeline(new KeyFrame(Duration.seconds(1), event -> {
            elapsedSeconds[0]++;
            int minutes = elapsedSeconds[0] / 60;
            int seconds = elapsedSeconds[0] % 60;
            timerLabel.setText(String.format("%02d:%02d", minutes, seconds));

            if (!warningShown[0] && elapsedSeconds[0] == 5 * 60) {
                warningShown[0] = true;
                Alert warning = new Alert(Alert.AlertType.WARNING, "You have 5 minutes left till your break ends");
                warning.setHeaderText(null);
                warning.show();
            }

            // When break duration is reached, return to StudentDashboardScene.
            if (elapsedSeconds[0] >= totalSeconds) {
                timelineRef[0].stop();
                nav.setRoot(StudentDashboardScene.build(nav, dyslexicFont));
            }
        }));
        timelineRef[0].setCycleCount(Timeline.INDEFINITE);
        timelineRef[0].play();

        return root;
    }

    // Initializes or resets the Sudoku board.
    private static void initializeBoard(TextField[][] cells, GridPane grid, Font dyslexicFont) {
        // Clear the grid first.
        grid.getChildren().clear();
        // For each cell, set the initial puzzle value.
        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                TextField cell = new TextField();
                cell.setPrefSize(40, 40);
                cell.setAlignment(Pos.CENTER);
                cell.setFont(dyslexicFont);
                int value = INITIAL_PUZZLE[row][col];
                if (value != 0) {
                    cell.setText(String.valueOf(value));
                    cell.setEditable(false); // Pre-filled cells are not editable.
                } else {
                    cell.setText("");
                    cell.setEditable(true);
                }
                cells[row][col] = cell;
                grid.add(cell, col, row);
            }
        }
    }

    // Validate the current Sudoku solution.
    private static boolean isValidSolution(TextField[][] cells) {
        int[][] board = new int[9][9];

        // Parse numbers from the TextFields.
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                String text = cells[i][j].getText().trim();
                try {
                    int num = Integer.parseInt(text);
                    board[i][j] = num;
                } catch (NumberFormatException e) {
                    return false; // If any cell is empty or not a valid number, the solution is invalid.
                }
            }
        }

        // Check rows.
        for (int i = 0; i < 9; i++) {
            boolean[] seen = new boolean[10];
            for (int j = 0; j < 9; j++) {
                int num = board[i][j];
                if (num < 1 || num > 9 || seen[num])
                    return false;
                seen[num] = true;
            }
        }

        // Check columns.
        for (int j = 0; j < 9; j++) {
            boolean[] seen = new boolean[10];
            for (int i = 0; i < 9; i++) {
                int num = board[i][j];
                if (num < 1 || num > 9 || seen[num])
                    return false;
                seen[num] = true;
            }
        }

        // Check 3x3 sub-grids.
        for (int block = 0; block < 9; block++) {
            boolean[] seen = new boolean[10];
            int startRow = (block / 3) * 3;
            int startCol = (block % 3) * 3;
            for (int i = startRow; i < startRow + 3; i++) {
                for (int j = startCol; j < startCol + 3; j++) {
                    int num = board[i][j];
                    if (num < 1 || num > 9 || seen[num])
                        return false;
                    seen[num] = true;
                }
            }
        }

        return true;
    }
}
