package com.example.javaproject;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.control.DateCell;
import javafx.scene.layout.Background;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.util.Callback;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class ReminderScene {

    public static Parent build(SceneNavigator nav, Font dyslexicFont) {
        BorderPane remPane = new BorderPane();
        remPane.setPadding(new Insets(20));

        // Set background to bg5
        Background bg = UIHelper.getBackground("bg5.jpg");
        if (bg != null) {
            remPane.setBackground(bg);
        }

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

        // Time selection using two Spinners (hour and minute)
        Spinner<Integer> hourSpinner = new Spinner<>(0, 23, LocalTime.now().getHour());
        hourSpinner.setEditable(true);
        Spinner<Integer> minuteSpinner = new Spinner<>(0, 59, LocalTime.now().getMinute());
        minuteSpinner.setEditable(true);
        HBox timeBox = new HBox(10, new Label("Select Time:"), hourSpinner, new Label(":"), minuteSpinner);
        timeBox.setAlignment(Pos.CENTER);

        // Text area for reminder description
        TextArea reminderText = new TextArea();
        reminderText.setPromptText("Enter reminder description");
        reminderText.setWrapText(true);
        reminderText.setPrefRowCount(3);

        // Submit button in light green
        Button submitButton = new Button("Submit");
        submitButton.setStyle("-fx-background-color: lightgreen;");
        submitButton.setFont(dyslexicFont);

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

        // Add back button using UIHelper (same as TeacherDashboardScene)
        Node backButton = UIHelper.createBackButton(nav);
        BorderPane.setAlignment(backButton, Pos.TOP_LEFT);
        BorderPane.setMargin(backButton, new Insets(10));
        remPane.setTop(backButton);

        return remPane;
    }

    private static void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
