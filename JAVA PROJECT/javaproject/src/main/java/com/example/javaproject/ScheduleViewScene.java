package com.example.javaproject;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.text.Font;

public class ScheduleViewScene {

    public static Parent build(SceneNavigator nav, Font dyslexicFont, String grade) {
        BorderPane viewPane = new BorderPane();
        viewPane.setPadding(new Insets(20));

        // Set the same background as ScheduleScene (bg10.jpg)
        viewPane.setBackground(UIHelper.getBackground("bg10.jpg"));

        // Retrieve the schedule data from DataManager
        String scheduleData = DataManager.getInstance().getSchedule(grade);

        // Create a grid to display the schedule in a tabular format
        GridPane grid = new GridPane();
        grid.setHgap(5);
        grid.setVgap(5);
        grid.setAlignment(Pos.CENTER);

        if (scheduleData != null && !scheduleData.isEmpty()) {
            String[] lines = scheduleData.split("\n");
            // Skip the first line if it contains row/col info (assumed to start with "Rows:")
            int startRow = 0;
            if (lines.length > 0 && lines[0].trim().startsWith("Rows:")) {
                startRow = 1;
            }
            for (int i = startRow; i < lines.length; i++) {
                String line = lines[i];
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] cells = line.split("\t", -1);
                for (int j = 0; j < cells.length; j++) {
                    Label cellLabel = new Label(cells[j]);
                    cellLabel.setFont(dyslexicFont);
                    cellLabel.setStyle("-fx-border-color: black; -fx-padding: 5;");
                    grid.add(cellLabel, j, i - startRow);
                }
            }
        }

        // Wrap the grid in a ScrollPane so it is scrollable if needed.
        ScrollPane scrollPane = new ScrollPane(grid);
        scrollPane.setFitToWidth(true);
        viewPane.setCenter(scrollPane);

        // Wrap in a StackPane to add the back button
        StackPane rootStack = new StackPane(viewPane);
        Node backButton = UIHelper.createBackButton(nav);
        StackPane.setAlignment(backButton, Pos.TOP_LEFT);
        StackPane.setMargin(backButton, new Insets(10));
        rootStack.getChildren().add(backButton);

        return rootStack;
    }
}
