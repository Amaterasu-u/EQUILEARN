package com.example.javaproject;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.Background;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.text.Font;
import javafx.util.Duration;

public class TicTacToeScene {

    private static final int SIZE = 3; // 3x3 board

    public static Parent build(SceneNavigator nav, Font dyslexicFont, int breakDurationInMinutes) {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(20));

        // Set background to bg18
        Background bg = UIHelper.getBackground("bg18.jpg");
        if (bg != null) {
            root.setBackground(bg);
        }

        // --- Top bar: Timer and Back Button ---
        Label timerLabel = new Label("00:00");
        timerLabel.setFont(dyslexicFont);
        HBox timerBox = new HBox(timerLabel);
        timerBox.setAlignment(Pos.TOP_LEFT);
        timerBox.setPadding(new Insets(10));

        Node backButton = UIHelper.createBackButton(nav);
        // Override back button action to return to the dashboard
        if (backButton instanceof Button) {
            ((Button) backButton).setOnAction(e -> nav.setRoot(StudentDashboardScene.build(nav, dyslexicFont)));
        }

        BorderPane topPane = new BorderPane();
        topPane.setLeft(timerBox);
        topPane.setRight(backButton);
        root.setTop(topPane);

        // --- Center: Tic Tac Toe Game Board ---
        GridPane boardGrid = new GridPane();
        boardGrid.setAlignment(Pos.CENTER);
        boardGrid.setHgap(10);
        boardGrid.setVgap(10);

        Button[][] board = new Button[SIZE][SIZE];
        // Flag to disable board after game round ends
        final boolean[] gameOver = {false};

        // Create board buttons and add them to the grid
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                Button cell = new Button();
                cell.setFont(dyslexicFont);
                cell.setPrefSize(100, 100);
                final int r = row;
                final int c = col;
                cell.setOnAction(e -> {
                    // If cell is empty and game is not over, process user's move.
                    if (cell.getText().isEmpty() && !gameOver[0]) {
                        // User move: mark as "X"
                        cell.setText("X");
                        // Check if user wins
                        if (checkWinner(board, "X")) {
                            gameOver[0] = true;
                            Alert winAlert = new Alert(Alert.AlertType.INFORMATION);
                            winAlert.setTitle("Game Over");
                            winAlert.setHeaderText(null);
                            winAlert.setContentText("You win!");
                            winAlert.showAndWait();
                            resetGame(board, gameOver);
                            return;
                        } else if (isBoardFull(board)) {
                            gameOver[0] = true;
                            Alert drawAlert = new Alert(Alert.AlertType.INFORMATION);
                            drawAlert.setTitle("Game Over");
                            drawAlert.setHeaderText(null);
                            drawAlert.setContentText("It's a draw!");
                            drawAlert.showAndWait();
                            resetGame(board, gameOver);
                            return;
                        }
                        // Software move: choose the first available empty cell and mark it as "O"
                        boolean moveMade = false;
                        for (int i = 0; i < SIZE && !moveMade; i++) {
                            for (int j = 0; j < SIZE; j++) {
                                if (board[i][j].getText().isEmpty()) {
                                    board[i][j].setText("O");
                                    moveMade = true;
                                    break;
                                }
                            }
                        }
                        // Check if computer wins
                        if (checkWinner(board, "O")) {
                            gameOver[0] = true;
                            Alert compAlert = new Alert(Alert.AlertType.INFORMATION);
                            compAlert.setTitle("Game Over");
                            compAlert.setHeaderText(null);
                            compAlert.setContentText("Computer wins!");
                            compAlert.showAndWait();
                            resetGame(board, gameOver);
                            return;
                        } else if (isBoardFull(board)) {
                            gameOver[0] = true;
                            Alert drawAlert = new Alert(Alert.AlertType.INFORMATION);
                            drawAlert.setTitle("Game Over");
                            drawAlert.setHeaderText(null);
                            drawAlert.setContentText("It's a draw!");
                            drawAlert.showAndWait();
                            resetGame(board, gameOver);
                            return;
                        }
                    }
                });
                board[row][col] = cell;
                boardGrid.add(cell, col, row);
            }
        }
        root.setCenter(boardGrid);

        // --- Timer logic ---
        int totalSeconds = breakDurationInMinutes * 60;
        final int[] elapsedSeconds = {0};
        final boolean[] warningShown = {false};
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
            // When break duration is reached, return to StudentDashboardScene
            if (elapsedSeconds[0] >= totalSeconds) {
                timelineRef[0].stop();
                nav.setRoot(StudentDashboardScene.build(nav, dyslexicFont));
            }
        }));
        timelineRef[0].setCycleCount(Animation.INDEFINITE);
        timelineRef[0].play();

        return root;
    }

    // Check all rows, columns, and diagonals for a win condition.
    private static boolean checkWinner(Button[][] board, String player) {
        // Check rows
        for (int i = 0; i < SIZE; i++) {
            if (board[i][0].getText().equals(player) &&
                    board[i][1].getText().equals(player) &&
                    board[i][2].getText().equals(player)) {
                return true;
            }
        }
        // Check columns
        for (int j = 0; j < SIZE; j++) {
            if (board[0][j].getText().equals(player) &&
                    board[1][j].getText().equals(player) &&
                    board[2][j].getText().equals(player)) {
                return true;
            }
        }
        // Check diagonals
        if (board[0][0].getText().equals(player) &&
                board[1][1].getText().equals(player) &&
                board[2][2].getText().equals(player)) {
            return true;
        }
        if (board[0][2].getText().equals(player) &&
                board[1][1].getText().equals(player) &&
                board[2][0].getText().equals(player)) {
            return true;
        }
        return false;
    }

    // Returns true if every cell is filled.
    private static boolean isBoardFull(Button[][] board) {
        for (int i = 0; i < SIZE; i++) {
            for (int j = 0; j < SIZE; j++) {
                if (board[i][j].getText().isEmpty()) {
                    return false;
                }
            }
        }
        return true;
    }

    // Resets the board for a new round while keeping the timer running.
    private static void resetGame(Button[][] board, boolean[] gameOver) {
        for (int i = 0; i < SIZE; i++) {
            for (int j = 0; j < SIZE; j++) {
                board[i][j].setText("");
                board[i][j].setDisable(false);
            }
        }
        gameOver[0] = false;
    }
}
