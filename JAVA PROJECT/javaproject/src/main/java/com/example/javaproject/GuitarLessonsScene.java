package com.example.javaproject;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.Background;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import java.awt.Desktop;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.List;

public class GuitarLessonsScene {

    // Helper class to hold lesson data
    private static class Lesson {
        String title;
        String url;
        Lesson(String title, String url) {
            this.title = title;
            this.url = url;
        }
    }

    // Persistent storage of watched state for each lesson.
    // This array will retain its values across scene rebuilds for the same user.
    private static boolean[] persistentWatched;

    public static Parent build(SceneNavigator nav, Font dyslexicFont) {
        // Create the main layout and set background to bg12
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(20));
        Background bg = UIHelper.getBackground("bg12.jpg");
        if (bg != null) {
            root.setBackground(bg);
        }

        // List of guitar lessons
        List<Lesson> lessons = new ArrayList<>();
        lessons.add(new Lesson("LESSON 1", "https://www.youtube.com/watch?v=BBz-Jyr23M4"));
        lessons.add(new Lesson("LESSON 2", "https://www.youtube.com/watch?v=6Jxz9F3CYuo"));
        lessons.add(new Lesson("LESSON 3", "https://www.youtube.com/watch?v=SV2ehlxGEFw"));
        lessons.add(new Lesson("LESSON 4", "https://www.youtube.com/watch?v=VK1Fe0mnXvE"));
        lessons.add(new Lesson("LESSON 5", "https://www.youtube.com/watch?v=VCIsdvZheC8"));
        lessons.add(new Lesson("LESSON 6", "https://www.youtube.com/watch?v=Zr0WmWpeWL8"));
        lessons.add(new Lesson("LESSON 7", "https://www.youtube.com/watch?v=Ix0A3ps_vgg"));
        lessons.add(new Lesson("LESSON 8", "https://www.youtube.com/watch?v=dwVwAuO3NHA"));
        lessons.add(new Lesson("LESSON 9", "https://www.youtube.com/watch?v=WjPLAkGjH_g"));
        lessons.add(new Lesson("LESSON 10", "https://www.youtube.com/watch?v=LNkDdyvqgJY"));

        final int totalLessons = lessons.size();
        // Initialize persistentWatched if first time
        if (persistentWatched == null || persistentWatched.length != totalLessons) {
            persistentWatched = new boolean[totalLessons];
            for (int i = 0; i < totalLessons; i++) {
                persistentWatched[i] = false;
            }
        }

        // Compute how many lessons have been watched from the saved state.
        int initialCount = 0;
        for (boolean watched : persistentWatched) {
            if (watched) initialCount++;
        }

        // Create a progress bar for tracking lesson completion
        ProgressBar progressBar = new ProgressBar((double) initialCount / totalLessons);
        progressBar.setPrefWidth(400);

        // Container for lesson items
        VBox lessonsContainer = new VBox(15);
        lessonsContainer.setPadding(new Insets(20));
        lessonsContainer.setAlignment(Pos.TOP_CENTER);

        // For each lesson, create a row with the lesson title, link, and a "Watched" button.
        // We'll use the persistentWatched array to set the initial state.
        for (int i = 0; i < totalLessons; i++) {
            Lesson lesson = lessons.get(i);
            int lessonIndex = i;  // used in lambda below

            HBox lessonBox = new HBox(10);
            lessonBox.setAlignment(Pos.CENTER_LEFT);

            Label lessonLabel = new Label(lesson.title + ": ");
            lessonLabel.setFont(dyslexicFont);

            Hyperlink lessonLink = new Hyperlink(lesson.url);
            lessonLink.setFont(dyslexicFont);
            lessonLink.setOnAction(e -> {
                try {
                    Desktop.getDesktop().browse(new URI(lesson.url));
                } catch (IOException | URISyntaxException ex) {
                    ex.printStackTrace();
                }
            });

            Button watchedButton = new Button("Watched");
            watchedButton.setFont(dyslexicFont);
            // Set initial style based on persistent state
            if (persistentWatched[lessonIndex]) {
                watchedButton.setStyle("-fx-background-color: green; -fx-text-fill: white;");
            } else {
                watchedButton.setStyle("-fx-background-color: yellow; -fx-text-fill: black;");
            }

            watchedButton.setOnAction(e -> {
                if (!persistentWatched[lessonIndex]) {
                    watchedButton.setStyle("-fx-background-color: green; -fx-text-fill: white;");
                    persistentWatched[lessonIndex] = true;
                    // Recalculate completed count
                    int count = 0;
                    for (boolean watched : persistentWatched) {
                        if (watched) count++;
                    }
                    progressBar.setProgress((double) count / totalLessons);
                    if (count == totalLessons) {
                        Alert alert = new Alert(Alert.AlertType.INFORMATION);
                        alert.setTitle("Congratulations!");
                        alert.setHeaderText(null);
                        alert.setContentText("Congratulations! You have completed your preliminary Beginner's Guitar lessons");
                        alert.showAndWait();
                    }
                }
            });

            lessonBox.getChildren().addAll(lessonLabel, lessonLink, watchedButton);
            lessonsContainer.getChildren().add(lessonBox);
        }

        ScrollPane scrollPane = new ScrollPane(lessonsContainer);
        scrollPane.setFitToWidth(true);
        root.setCenter(scrollPane);

        // Create a bottom container for the progress bar
        VBox bottomContainer = new VBox(10);
        bottomContainer.setAlignment(Pos.CENTER);
        bottomContainer.getChildren().add(progressBar);
        root.setBottom(bottomContainer);

        // Apply particle effect to the entire root and add a top-left back button
        StackPane particleRoot = UIHelper.addParticleEffect(root);
        particleRoot.getChildren().add(UIHelper.createBackButton(nav));

        return particleRoot;
    }
}
