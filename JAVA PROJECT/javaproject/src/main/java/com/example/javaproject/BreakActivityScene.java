package com.example.javaproject;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class BreakActivityScene {

    public static Parent build(SceneNavigator nav, Font dyslexicFont) {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(20));

        // Set background to bg19
        Background bg = UIHelper.getBackground("bg19.jpg");
        if (bg != null) {
            root.setBackground(bg);
        }

        // Derive a bigger font for all UI elements and a bold title font.
        Font bigFont = Font.font(dyslexicFont.getFamily(), dyslexicFont.getSize() + 6);
        Font titleFont = Font.font(dyslexicFont.getFamily(), FontWeight.BOLD, dyslexicFont.getSize() + 12);

        // Top: Create a top bar with a back button on the left and the title in the center.
        BorderPane topBar = new BorderPane();
        topBar.setPadding(new Insets(10));

        Node backButton = UIHelper.createBackButton(nav);
        // If the back button is a Button, update its font and center its text.
        if (backButton instanceof Button) {
            ((Button) backButton).setFont(bigFont);
            ((Button) backButton).setAlignment(Pos.CENTER);
        }
        topBar.setLeft(backButton);

        Label titleLabel = new Label("EquiLearn: Empowering every learner with inclusive education");
        titleLabel.setFont(titleFont);
        titleLabel.setAlignment(Pos.CENTER);
        topBar.setCenter(titleLabel);
        BorderPane.setAlignment(titleLabel, Pos.CENTER);

        root.setTop(topBar);

        // Center: Timer selection and game (gate) options
        VBox centerBox = new VBox(20);
        centerBox.setAlignment(Pos.CENTER);

        // Timer selection options
        Label timerLabel = new Label("Select break duration:");
        timerLabel.setFont(bigFont);
        ToggleGroup timerGroup = new ToggleGroup();
        RadioButton rb10 = new RadioButton("10 minutes");
        rb10.setFont(bigFont);
        rb10.setToggleGroup(timerGroup);
        RadioButton rb30 = new RadioButton("30 minutes");
        rb30.setFont(bigFont);
        rb30.setToggleGroup(timerGroup);
        RadioButton rb45 = new RadioButton("45 minutes");
        rb45.setFont(bigFont);
        rb45.setToggleGroup(timerGroup);
        RadioButton rb60 = new RadioButton("60 minutes");
        rb60.setFont(bigFont);
        rb60.setToggleGroup(timerGroup);
        rb10.setSelected(true);
        VBox timerBox = new VBox(10, timerLabel, rb10, rb30, rb45, rb60);
        timerBox.setAlignment(Pos.CENTER);

        // Game selection options
        Label gameLabel = new Label("Select an activity:");
        gameLabel.setFont(bigFont);
        ToggleGroup gameGroup = new ToggleGroup();
        RadioButton ticTacToeOption = new RadioButton("Tic Tac Toe");
        ticTacToeOption.setFont(bigFont);
        ticTacToeOption.setToggleGroup(gameGroup);
        RadioButton memoryGameOption = new RadioButton("Memory Card Game");
        memoryGameOption.setFont(bigFont);
        memoryGameOption.setToggleGroup(gameGroup);
        RadioButton sudokuOption = new RadioButton("Sudoku");
        sudokuOption.setFont(bigFont);
        sudokuOption.setToggleGroup(gameGroup);
        ticTacToeOption.setSelected(true);
        VBox gameBox = new VBox(10, gameLabel, ticTacToeOption, memoryGameOption, sudokuOption);
        gameBox.setAlignment(Pos.CENTER);

        centerBox.getChildren().addAll(timerBox, gameBox);
        root.setCenter(centerBox);

        // Bottom: Submit button to confirm selections
        Button submitButton = new Button("Submit");
        submitButton.setFont(bigFont);
        submitButton.setAlignment(Pos.CENTER);
        submitButton.setOnAction(e -> {
            // Determine selected break duration (in minutes)
            RadioButton selectedTimer = (RadioButton) timerGroup.getSelectedToggle();
            int duration = 10; // default duration
            if (selectedTimer != null) {
                String text = selectedTimer.getText();
                if (text.contains("10")) {
                    duration = 10;
                } else if (text.contains("30")) {
                    duration = 30;
                } else if (text.contains("45")) {
                    duration = 45;
                } else if (text.contains("60")) {
                    duration = 60;
                }
            }
            // Determine selected game activity and navigate accordingly
            RadioButton selectedGame = (RadioButton) gameGroup.getSelectedToggle();
            if (selectedGame != null) {
                String game = selectedGame.getText();
                nav.pushCurrentRoot();
                if (game.equals("Tic Tac Toe")) {
                    nav.setRoot(TicTacToeScene.build(nav, dyslexicFont, duration));
                } else if (game.equals("Memory Card Game")) {
                    nav.setRoot(MemoryCardGameScene.build(nav, dyslexicFont, duration));
                } else if (game.equals("Sudoku")) {
                    nav.setRoot(SudokuScene.build(nav, dyslexicFont, duration));
                }
            }
        });
        HBox bottomBox = new HBox(submitButton);
        bottomBox.setAlignment(Pos.CENTER);
        bottomBox.setPadding(new Insets(20));
        root.setBottom(bottomBox);

        return root;
    }
}
