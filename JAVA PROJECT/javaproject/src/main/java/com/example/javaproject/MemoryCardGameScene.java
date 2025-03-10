package com.example.javaproject;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.PauseTransition;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.text.Font;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MemoryCardGameScene {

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

        // --- Center: Memory Card Game Board ---
        GridPane boardGrid = new GridPane();
        boardGrid.setAlignment(Pos.CENTER);
        boardGrid.setHgap(10);
        boardGrid.setVgap(10);

        final int rows = 4;
        final int cols = 4;
        final int totalCards = rows * cols; // 16 cards => 8 pairs

        // Prepare a list of card values (8 pairs)
        List<Integer> cardValues = new ArrayList<>();
        for (int i = 1; i <= totalCards / 2; i++) {
            cardValues.add(i);
            cardValues.add(i);
        }
        // Shuffle the cards
        Collections.shuffle(cardValues);

        // Create a 2D array to hold the buttons
        Button[][] cards = new Button[rows][cols];

        // Variables to hold first and second selected cards and the matched pairs count.
        final Button[] firstSelected = {null};
        final Button[] secondSelected = {null};
        final int[] matchedPairs = {0};

        // Create board buttons and assign card values
        int index = 0;
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                Button card = new Button();
                card.setFont(dyslexicFont);
                card.setPrefSize(80, 80);
                // Store card value in userData
                card.setUserData(cardValues.get(index));
                card.setText(""); // Initially face down
                card.setOnAction(e -> {
                    // Ignore if this card is already revealed or if a pair is already being compared
                    if (!card.getText().isEmpty() || secondSelected[0] != null) {
                        return;
                    }

                    // Reveal this card
                    card.setText(card.getUserData().toString());

                    // First selection
                    if (firstSelected[0] == null) {
                        firstSelected[0] = card;
                    } else {
                        // Second card selected
                        secondSelected[0] = card;
                        int firstValue = (Integer) firstSelected[0].getUserData();
                        int secondValue = (Integer) secondSelected[0].getUserData();

                        if (firstValue == secondValue) {
                            // Match found: disable the buttons so they remain revealed
                            firstSelected[0].setDisable(true);
                            secondSelected[0].setDisable(true);
                            matchedPairs[0]++;

                            // Reset selections
                            firstSelected[0] = null;
                            secondSelected[0] = null;

                            // If all pairs are matched, show win alert and then reset the board.
                            if (matchedPairs[0] == totalCards / 2) {
                                Alert winAlert = new Alert(Alert.AlertType.INFORMATION);
                                winAlert.setTitle("Game Over");
                                winAlert.setHeaderText(null);
                                winAlert.setContentText("Congratulations! You matched all pairs.");
                                winAlert.showAndWait();
                                resetGame(cards, rows, cols, totalCards, matchedPairs, firstSelected, secondSelected);
                            }
                        } else {
                            // Not a match: flip the cards back after a short delay.
                            PauseTransition pause = new PauseTransition(Duration.seconds(1));
                            pause.setOnFinished(event -> {
                                firstSelected[0].setText("");
                                secondSelected[0].setText("");
                                firstSelected[0] = null;
                                secondSelected[0] = null;
                            });
                            pause.play();
                        }
                    }
                });

                cards[r][c] = card;
                boardGrid.add(card, c, r);
                index++;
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

            // When break duration is reached, return to StudentDashboardScene.
            if (elapsedSeconds[0] >= totalSeconds) {
                timelineRef[0].stop();
                nav.setRoot(StudentDashboardScene.build(nav, dyslexicFont));
            }
        }));
        timelineRef[0].setCycleCount(Animation.INDEFINITE);
        timelineRef[0].play();

        return root;
    }

    // Resets the game board for a new round while keeping the timer running.
    private static void resetGame(Button[][] cards, int rows, int cols, int totalCards,
                                  int[] matchedPairs, Button[] firstSelected, Button[] secondSelected) {
        List<Integer> newValues = new ArrayList<>();
        for (int i = 1; i <= totalCards / 2; i++) {
            newValues.add(i);
            newValues.add(i);
        }
        Collections.shuffle(newValues);
        int index = 0;
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                Button card = cards[r][c];
                card.setText("");
                card.setDisable(false);
                card.setUserData(newValues.get(index));
                index++;
            }
        }
        matchedPairs[0] = 0;
        firstSelected[0] = null;
        secondSelected[0] = null;
    }
}
