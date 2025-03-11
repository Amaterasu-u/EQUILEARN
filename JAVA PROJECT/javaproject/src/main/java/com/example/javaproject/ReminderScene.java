package com.example.javaproject;

import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.control.DateCell;
import javafx.scene.layout.Background;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Callback;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class ReminderScene {

    public static Parent build(SceneNavigator nav, Font dyslexicFont) {
        // Derive a larger font for buttons and inputs (increase by 12 points)
        Font bigFont = Font.font(dyslexicFont.getFamily(), dyslexicFont.getSize() + 12);
        // Derive a big bold font for the title (increase by 20 points)
        Font titleFont = Font.font(dyslexicFont.getFamily(), FontWeight.BOLD, dyslexicFont.getSize() + 20);

        BorderPane remPane = new BorderPane();
        remPane.setPadding(new Insets(20));

        // Set background to bg5.jpg
        Background bg = UIHelper.getBackground("bg5.jpg");
        if (bg != null) {
            remPane.setBackground(bg);
        }

        // Create a top bar with a back button on the left and title at the center.
        BorderPane topBar = new BorderPane();
        Node backButton = UIHelper.createBackButton(nav);
        BorderPane.setAlignment(backButton, Pos.CENTER_LEFT);
        BorderPane.setMargin(backButton, new Insets(10));
        topBar.setLeft(backButton);
        Label titleLabel = new Label("EquiLearn: Empowering every learner with inclusive education");
        titleLabel.setFont(titleFont);
        titleLabel.setStyle("-fx-text-fill: #333333;");
        titleLabel.setAlignment(Pos.CENTER);
        topBar.setCenter(titleLabel);
        remPane.setTop(topBar);

        VBox content = new VBox(20);
        content.setAlignment(Pos.CENTER);

        // DatePicker with a dayCellFactory to allow only dates between 2025 and 2029.
        DatePicker datePicker = new DatePicker();
        datePicker.setPromptText("Select Date");
        final Callback<DatePicker, DateCell> dayCellFactory = new Callback<>() {
            @Override
            public DateCell call(final DatePicker dp) {
                return new DateCell() {
                    @Override
                    public void updateItem(LocalDate item, boolean empty) {
                        super.updateItem(item, empty);
                        LocalDate minDate = LocalDate.of(2025, 1, 1);
                        LocalDate maxDate = LocalDate.of(2029, 12, 31);
                        if (item.isBefore(minDate) || item.isAfter(maxDate)) {
                            setDisable(true);
                            setStyle("-fx-background-color: #EEEEEE;");
                        }
                    }
                };
            }
        };
        datePicker.setDayCellFactory(dayCellFactory);
        datePicker.setStyle("-fx-font-size: " + (bigFont.getSize() + 4) + "px;");

        // Time selection using two Spinners (hour and minute)
        Spinner<Integer> hourSpinner = new Spinner<>(0, 23, LocalTime.now().getHour());
        hourSpinner.setEditable(true);
        hourSpinner.getEditor().setFont(bigFont);
        Spinner<Integer> minuteSpinner = new Spinner<>(0, 59, LocalTime.now().getMinute());
        minuteSpinner.setEditable(true);
        minuteSpinner.getEditor().setFont(bigFont);
        HBox timeBox = new HBox(10, new Label("Select Time:"), hourSpinner, new Label(":"), minuteSpinner);
        timeBox.setAlignment(Pos.CENTER);
        for (Node n : timeBox.getChildren()) {
            if(n instanceof Label) {
                ((Label)n).setFont(bigFont);
            }
        }

        // Text area for reminder description
        TextArea reminderText = new TextArea();
        reminderText.setPromptText("Enter reminder description");
        reminderText.setWrapText(true);
        reminderText.setPrefRowCount(3);
        reminderText.setFont(bigFont);
        reminderText.setStyle("-fx-font-size: " + (bigFont.getSize() + 4) + "px;");

        // Submit button in light green, with larger font, bigger size, centered text, and rounded corners.
        Button submitButton = new Button("Submit");
        submitButton.setFont(bigFont);
        submitButton.setPrefSize(300, 80);
        submitButton.setAlignment(Pos.CENTER);
        submitButton.setStyle("-fx-background-color: lightgreen; -fx-font-size: " + (bigFont.getSize() + 4) + "px; -fx-background-radius: 15px;");
        submitButton.setOnAction(e -> {
            LocalDate selectedDate = datePicker.getValue();
            if (selectedDate == null) {
                showAlert("Please select a date.");
                return;
            }
            int hour = hourSpinner.getValue();
            int minute = minuteSpinner.getValue();
            LocalTime selectedTime = LocalTime.of(hour, minute);
            LocalDateTime reminderDateTime = LocalDateTime.of(selectedDate, selectedTime);
            if (reminderDateTime.isBefore(LocalDateTime.now())) {
                showAlert("The date has already passed, select a new date");
                return;
            }
            String text = reminderText.getText().trim();
            if (text.isEmpty()) {
                showAlert("Please enter a reminder description.");
                return;
            }
            // Add the reminder to our ReminderManager
            Reminder reminder = new Reminder(reminderDateTime, text);
            ReminderManager.addReminder(reminder);
            showAlert("Reminder set successfully!");
            // Navigate back to the TeacherDashboardScene
            nav.popCurrentRoot();
        });

        content.getChildren().addAll(datePicker, timeBox, reminderText, submitButton);
        remPane.setCenter(content);

        return remPane;
    }

    private static void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
