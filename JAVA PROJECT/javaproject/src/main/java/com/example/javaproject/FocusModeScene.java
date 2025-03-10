package com.example.javaproject;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.animation.Animation;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.util.Duration;

public class FocusModeScene {

    // To track overall focus mode duration
    private static long startTime;

    public static Parent build(SceneNavigator nav, Font dyslexicFont) {
        // Record the time when Focus Mode is loaded
        startTime = System.currentTimeMillis();

        // ----- Main Focus Mode Layout -----
        BorderPane focusPane = new BorderPane();
        focusPane.setPadding(new Insets(20));

        // Set background to bg8.jpg using UIHelper (similar to StudentDashboardScene)
        focusPane.setBackground(UIHelper.getBackground("bg8.jpg"));

        // Create a VBox to hold the focus mode controls
        VBox contentBox = new VBox(15);
        contentBox.setAlignment(Pos.CENTER);

        // 1. Question Label (bigger text and black color)
        Label questionLabel = new Label("How many minutes do you plan to Study?");
        questionLabel.setFont(Font.font(dyslexicFont.getFamily(), 24));
        questionLabel.setStyle("-fx-text-fill: black;");
        contentBox.getChildren().add(questionLabel);

        // 2. Input field for entering an integer number (minutes)
        TextField minutesInput = new TextField();
        minutesInput.setPromptText("Enter minutes");
        minutesInput.setMaxWidth(200);
        minutesInput.setFont(Font.font(dyslexicFont.getFamily(), 24));
        minutesInput.setStyle("-fx-text-fill: black; -fx-font-size: 24px;");
        contentBox.getChildren().add(minutesInput);

        // 3. Submit Button in light green to start the timers
        String submitNormalStyle = "-fx-background-color: lightgreen; -fx-text-fill: black; -fx-font-size: 24px;";
        String submitHoverStyle  = "-fx-background-color: #90EE90; -fx-text-fill: black; -fx-font-size: 24px;";
        Button submitButton = new Button("Submit");
        submitButton.setFont(Font.font(dyslexicFont.getFamily(), 24));
        submitButton.setStyle(submitNormalStyle);
        addHoverEffect(submitButton, submitNormalStyle, submitHoverStyle);
        contentBox.getChildren().add(submitButton);

        // 4. Timer Labels (initially set to 0 minutes and 0 seconds, with bigger text in black)
        Label elapsedTimerLabel = new Label("Elapsed Time: 0 minute(s) 0 second(s)");
        elapsedTimerLabel.setFont(Font.font(dyslexicFont.getFamily(), 24));
        elapsedTimerLabel.setStyle("-fx-text-fill: black;");
        Label remainingTimerLabel = new Label("Remaining Time: 0 minute(s) 0 second(s)");
        remainingTimerLabel.setFont(Font.font(dyslexicFont.getFamily(), 24));
        remainingTimerLabel.setStyle("-fx-text-fill: black;");
        contentBox.getChildren().addAll(elapsedTimerLabel, remainingTimerLabel);

        // 5. Score Label (to display current score after time is exceeded)
        Label scoreLabel = new Label("");
        scoreLabel.setFont(Font.font(dyslexicFont.getFamily(), 24));
        scoreLabel.setStyle("-fx-text-fill: black;");
        contentBox.getChildren().add(scoreLabel);

        // 6. "Work Completed" button in light pink to stop the timers and check score
        String workNormalStyle = "-fx-background-color: lightpink; -fx-text-fill: black; -fx-font-size: 24px;";
        String workHoverStyle  = "-fx-background-color: #FFB6C1; -fx-text-fill: black; -fx-font-size: 24px;";
        Button workCompletedButton = new Button("Work Completed");
        workCompletedButton.setFont(Font.font(dyslexicFont.getFamily(), 24));
        workCompletedButton.setStyle(workNormalStyle);
        addHoverEffect(workCompletedButton, workNormalStyle, workHoverStyle);
        contentBox.getChildren().add(workCompletedButton);

        // Place the contentBox in the center of the focusPane
        focusPane.setCenter(contentBox);
        BorderPane.setAlignment(contentBox, Pos.CENTER);

        // Wrap the pane with a particle effect (if required)
        StackPane rootStack = UIHelper.addParticleEffect(focusPane);

        // Create the back button using the same UIHelper method as in StudentDashboardScene
        Node backButton = UIHelper.createBackButton(nav);
        StackPane.setAlignment(backButton, Pos.TOP_LEFT);
        StackPane.setMargin(backButton, new Insets(10, 0, 0, 10));
        // Override the back button action to show overall Focus Mode duration before navigating back
        if (backButton instanceof Button) {
            ((Button) backButton).setOnAction(e -> {
                long elapsedMillis = System.currentTimeMillis() - startTime;
                long totalSeconds = elapsedMillis / 1000;
                long minutes = totalSeconds / 60;
                long seconds = totalSeconds % 60;
                Alert timeAlert = new Alert(Alert.AlertType.INFORMATION);
                timeAlert.setTitle("Focus Mode Time");
                timeAlert.setHeaderText(null);
                timeAlert.setContentText("You spent " + minutes + " minute(s) and " + seconds + " second(s) in Focus Mode.");
                timeAlert.showAndWait();
                nav.popCurrentRoot();
            });
        }
        rootStack.getChildren().add(backButton);

        // Timer timelines for elapsed and remaining time
        Timeline elapsedTimeline = new Timeline();
        Timeline remainingTimeline = new Timeline();
        // To store the total study time in seconds (set on submit)
        final int[] totalStudySeconds = {0};
        // To hold the time when timers started (so that it can be accessed later)
        final long[] timersStartTimeHolder = new long[1];
        // Flag to ensure the warning is only shown once when time runs out
        final boolean[] warningShown = {false};

        // When Submit is clicked, parse the input and start the timers
        submitButton.setOnAction(e -> {
            try {
                int minutes = Integer.parseInt(minutesInput.getText().trim());
                totalStudySeconds[0] = minutes * 60;
                // Reset the warning flag whenever a new session starts
                warningShown[0] = false;
                // Capture the start time for the timer logic
                timersStartTimeHolder[0] = System.currentTimeMillis();

                // Configure elapsed time timeline: update every second
                elapsedTimeline.stop();
                elapsedTimeline.getKeyFrames().clear();
                elapsedTimeline.setCycleCount(Timeline.INDEFINITE);
                elapsedTimeline.getKeyFrames().add(new KeyFrame(Duration.seconds(1), event -> {
                    long elapsedSeconds = (System.currentTimeMillis() - timersStartTimeHolder[0]) / 1000;
                    long elapsedMinutes = elapsedSeconds / 60;
                    long elapsedRemainSeconds = elapsedSeconds % 60;
                    elapsedTimerLabel.setText("Elapsed Time: " + elapsedMinutes + " minute(s) " + elapsedRemainSeconds + " second(s)");
                }));
                elapsedTimeline.play();

                // Configure remaining time timeline: update every second
                remainingTimeline.stop();
                remainingTimeline.getKeyFrames().clear();
                remainingTimeline.setCycleCount(Timeline.INDEFINITE);
                remainingTimeline.getKeyFrames().add(new KeyFrame(Duration.seconds(1), event -> {
                    long elapsedSeconds = (System.currentTimeMillis() - timersStartTimeHolder[0]) / 1000;
                    long remainingSeconds = totalStudySeconds[0] - elapsedSeconds;
                    if (remainingSeconds < 0) {
                        remainingSeconds = 0;
                    }
                    long remainingMinutes = remainingSeconds / 60;
                    long remainingRemainSeconds = remainingSeconds % 60;
                    remainingTimerLabel.setText("Remaining Time: " + remainingMinutes + " minute(s) " + remainingRemainSeconds + " second(s)");

                    // When remaining time reaches 0 for the first time, show warning notification.
                    if (remainingSeconds == 0 && !warningShown[0]) {
                        warningShown[0] = true;
                        Alert warningAlert = new Alert(Alert.AlertType.WARNING);
                        warningAlert.setTitle("Time Limit Exceeded");
                        warningAlert.setHeaderText(null);
                        warningAlert.setContentText("Your time limit has exceeded. With every extra minute taken one point will be deducted.");
                        warningAlert.showAndWait();
                    }
                }));
                remainingTimeline.play();

            } catch (NumberFormatException ex) {
                Alert alert = new Alert(Alert.AlertType.ERROR, "Please enter a valid integer number for minutes.");
                alert.showAndWait();
            }
        });

        // When "Work Completed" is clicked, stop both timers and calculate score
        workCompletedButton.setOnAction(e -> {
            elapsedTimeline.stop();
            remainingTimeline.stop();
            if (timersStartTimeHolder[0] == 0) {
                // No study session was started
                return;
            }
            long elapsedSeconds = (System.currentTimeMillis() - timersStartTimeHolder[0]) / 1000;
            if (elapsedSeconds <= totalStudySeconds[0]) {
                // Completed within planned time
                scoreLabel.setText("Score: 100");
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Congratulations!");
                alert.setHeaderText(null);
                alert.setContentText("Your work was completed within time. You scored 100 points!");
                alert.showAndWait();
            } else {
                // Calculate extra minutes and deduct 1 point per full extra minute
                long extraSeconds = elapsedSeconds - totalStudySeconds[0];
                int extraMinutes = (int) (extraSeconds / 60); // deduct 1 point per full extra minute
                int score = 100 - extraMinutes;
                if(score < 0) score = 0;
                scoreLabel.setText("Score: " + score);
                Alert alert = new Alert(Alert.AlertType.WARNING);
                alert.setTitle("Time Limit Exceeded");
                alert.setHeaderText(null);
                alert.setContentText("Your time limit has exceeded. With every extra minute taken one point was deducted.\nYou scored " + score + " points.");
                alert.showAndWait();
            }
        });

        return rootStack;
    }

    /**
     * Helper method to add a hover effect to a button.
     *
     * @param btn the Button to add the effect to.
     * @param normalStyle the normal style string.
     * @param hoverStyle the style string when hovered.
     */
    private static void addHoverEffect(Button btn, String normalStyle, String hoverStyle) {
        btn.setOnMouseEntered(e -> btn.setStyle(hoverStyle));
        btn.setOnMouseExited(e -> btn.setStyle(normalStyle));
    }
}
