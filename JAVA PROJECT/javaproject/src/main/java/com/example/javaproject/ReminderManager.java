package com.example.javaproject;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.util.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ReminderManager {
    private static List<Reminder> reminders = new ArrayList<>();

    // Start a periodic checker to trigger reminders
    static {
        Timeline reminderChecker = new Timeline(new KeyFrame(Duration.seconds(30), e -> checkReminders()));
        reminderChecker.setCycleCount(Timeline.INDEFINITE);
        reminderChecker.play();
    }

    public static void addReminder(Reminder reminder) {
        reminders.add(reminder);
    }

    private static void checkReminders() {
        LocalDateTime now = LocalDateTime.now();
        List<Reminder> triggered = new ArrayList<>();
        for (Reminder r : reminders) {
            if (!r.isTriggered() && !r.getDateTime().isAfter(now)) {
                r.setTriggered(true);
                triggered.add(r);
                // Show notification in the TeacherDashboardScene
                Platform.runLater(() -> {
                    Alert alert = new Alert(Alert.AlertType.INFORMATION);
                    alert.setTitle("Reminder Notification");
                    alert.setHeaderText(null);
                    alert.setContentText("Reminder: " + r.getText());
                    alert.show();
                });
            }
        }
        // Optionally remove triggered reminders
        reminders.removeAll(triggered);
    }
}
