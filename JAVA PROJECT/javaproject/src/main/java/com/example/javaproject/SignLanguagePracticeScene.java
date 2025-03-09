package com.example.javaproject;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;

import java.awt.Desktop;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.List;

public class SignLanguagePracticeScene {

    // Helper class to hold lesson data
    private static class Lesson {
        String title;
        String url;

        Lesson(String title, String url) {
            this.title = title;
            this.url = url;
        }
    }

    public static Parent build(SceneNavigator nav, Font dyslexicFont) {
        // Create main layout with background image "bg9.jpg"
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(20));
        root.setBackground(UIHelper.getBackground("bg9.jpg"));

        // Prepare the list of lessons
        List<Lesson> lessons = new ArrayList<>();
        lessons.add(new Lesson("Lesson 1: About Dr. Bridges", "https://www.signlanguage101.com/free-lessons/asl-level-1/about-dr-bridges"));
        lessons.add(new Lesson("Lesson 2: Words You Already Know", "https://www.signlanguage101.com/free-lessons/asl-level-1/words-you-already-know"));
        lessons.add(new Lesson("Lesson 3: Facial Expressions", "https://www.signlanguage101.com/free-lessons/asl-level-1/facial-expressions"));
        lessons.add(new Lesson("Lesson 4: Body Language", "https://www.signlanguage101.com/free-lessons/asl-level-1/body-language"));
        lessons.add(new Lesson("Lesson 5: Numbers 1 to 10", "https://www.signlanguage101.com/free-lessons/asl-level-1/numbers-1-to-10"));
        lessons.add(new Lesson("Lesson 6: Language Tip – Reading Signs", "https://www.signlanguage101.com/free-lessons/asl-level-1/language-tip-reading-signs"));
        lessons.add(new Lesson("Lesson 7: The ABCs", "https://www.signlanguage101.com/free-lessons/asl-level-1/the-abcs"));
        lessons.add(new Lesson("Lesson 8: Colors", "https://www.signlanguage101.com/free-lessons/asl-level-1/colors"));
        lessons.add(new Lesson("Lesson 9: Numbers 11 to 20", "https://www.signlanguage101.com/free-lessons/asl-level-1/numbers-11-to-20"));
        lessons.add(new Lesson("Lesson 10: Language Tip – Hand Shapes", "https://www.signlanguage101.com/free-lessons/asl-level-1/language-tip-hand-shapes-and-p"));
        lessons.add(new Lesson("Lesson 11: Pronouns", "https://www.signlanguage101.com/free-lessons/asl-level-1/pronouns"));
        lessons.add(new Lesson("Lesson 12: Everyday Phrases", "https://www.signlanguage101.com/free-lessons/asl-level-1/everyday-phrases"));
        lessons.add(new Lesson("Lesson 13: Numbers 21 to 30", "https://www.signlanguage101.com/free-lessons/asl-level-1/numbers-21-to-30"));
        lessons.add(new Lesson("Lesson 14: Left or Right Hand", "https://www.signlanguage101.com/free-lessons/asl-level-1/left-or-right-hand"));
        lessons.add(new Lesson("Lesson 15: Common Phrases", "https://www.signlanguage101.com/free-lessons/asl-level-1/common-phrases"));
        lessons.add(new Lesson("Lesson 16: Antonyms", "https://www.signlanguage101.com/free-lessons/asl-level-1/antonyms"));
        lessons.add(new Lesson("Lesson 17: Numbers 31 to 40", "https://www.signlanguage101.com/free-lessons/asl-level-1/numbers-31-to-40"));
        lessons.add(new Lesson("Lesson 18: Tip – Facial Expressions", "https://www.signlanguage101.com/free-lessons/asl-level-1/tip-facial-expressions"));
        lessons.add(new Lesson("Lesson 19: More Common Phrases", "https://www.signlanguage101.com/free-lessons/asl-level-1/more-common-phrases"));
        lessons.add(new Lesson("Lesson 20: Around the House", "https://www.signlanguage101.com/free-lessons/asl-level-1/around-the-house"));
        lessons.add(new Lesson("Lesson 21: Numbers 40 to 50", "https://www.signlanguage101.com/free-lessons/asl-level-1/numbers-40-to-50"));
        lessons.add(new Lesson("Lesson 22: How to Improve Fingerspelling", "https://www.signlanguage101.com/free-lessons/asl-level-1/how-to-improve-fingerspelling"));
        lessons.add(new Lesson("Lesson 23: Hobbies", "https://www.signlanguage101.com/free-lessons/asl-level-1/hobbies"));
        lessons.add(new Lesson("Lesson 24: People", "https://www.signlanguage101.com/free-lessons/asl-level-1/people"));
        lessons.add(new Lesson("Lesson 25: The Body", "https://www.signlanguage101.com/free-lessons/asl-level-1/the-body"));
        lessons.add(new Lesson("Lesson 26: Numbers 51 to 60", "https://www.signlanguage101.com/free-lessons/asl-level-1/numbers-51-to-60"));
        lessons.add(new Lesson("Lesson 27: Masculine and Feminine Signs", "https://www.signlanguage101.com/free-lessons/asl-level-1/masculine-and-feminine-signs"));
        lessons.add(new Lesson("Lesson 28: Clothes", "https://www.signlanguage101.com/free-lessons/asl-level-1/clothes"));
        lessons.add(new Lesson("Lesson 29: Time", "https://www.signlanguage101.com/free-lessons/asl-level-1/time"));
        lessons.add(new Lesson("Lesson 30: Numbers 61 to 70", "https://www.signlanguage101.com/free-lessons/asl-level-1/numbers-61-to-70"));
        lessons.add(new Lesson("Lesson 31: Months of the Year", "https://www.signlanguage101.com/free-lessons/asl-level-1/months-of-the-year"));
        lessons.add(new Lesson("Lesson 32: Calendar", "https://www.signlanguage101.com/free-lessons/asl-level-1/calendar"));
        lessons.add(new Lesson("Lesson 33: Verbs", "https://www.signlanguage101.com/free-lessons/asl-level-1/verbs"));
        lessons.add(new Lesson("Lesson 34: Numbers 71 to 80", "https://www.signlanguage101.com/free-lessons/asl-level-1/numbers-71-to-80"));
        lessons.add(new Lesson("Lesson 35: Past, Present, Future", "https://www.signlanguage101.com/free-lessons/asl-level-1/past-present-future"));
        lessons.add(new Lesson("Lesson 36: Directions", "https://www.signlanguage101.com/free-lessons/asl-level-1/directions"));
        lessons.add(new Lesson("Lesson 37: Directions", "https://www.signlanguage101.com/free-lessons/asl-level-1/directions"));
        lessons.add(new Lesson("Lesson 38: Fruits and Vegetables", "https://www.signlanguage101.com/free-lessons/asl-level-1/fruits-and-vegetables"));
        lessons.add(new Lesson("Lesson 39: Numbers 81 to 90", "https://www.signlanguage101.com/free-lessons/asl-level-1/numbers-81-to-90"));
        lessons.add(new Lesson("Lesson 40: More Food and Drinks", "https://www.signlanguage101.com/free-lessons/asl-level-1/more-food-and-drinks"));
        lessons.add(new Lesson("Lesson 41: More Eye Contact", "https://www.signlanguage101.com/free-lessons/asl-level-1/more-eye-contact"));
        lessons.add(new Lesson("Lesson 42: Animals", "https://www.signlanguage101.com/free-lessons/asl-level-1/animals"));
        lessons.add(new Lesson("Lesson 43: Numbers 91 to 100", "https://www.signlanguage101.com/free-lessons/asl-level-1/numbers-91-to-100"));
        lessons.add(new Lesson("Lesson 44: Signing Speed", "https://www.signlanguage101.com/free-lessons/asl-level-1/signing-speed"));
        lessons.add(new Lesson("Lesson 45: Sports", "https://www.signlanguage101.com/free-lessons/asl-level-1/sports"));

        // Container to hold all lesson items
        VBox lessonsContainer = new VBox(15);
        lessonsContainer.setPadding(new Insets(20));
        lessonsContainer.setAlignment(Pos.TOP_CENTER);

        // Create a progress bar to track completion
        ProgressBar progressBar = new ProgressBar(0);
        progressBar.setPrefWidth(400);
        // Total number of lessons for tracking
        final int totalLessons = lessons.size();
        // Counter for completed lessons
        final int[] completedCount = {0};

        // For each lesson, create a component with its title, link, and a tick button
        for (Lesson lesson : lessons) {
            HBox lessonBox = new HBox(10);
            lessonBox.setAlignment(Pos.CENTER_LEFT);

            // Label for the lesson title
            Label titleLabel = new Label(lesson.title);
            titleLabel.setFont(dyslexicFont);

            // Hyperlink for the lesson URL
            Hyperlink lessonLink = new Hyperlink(lesson.url);
            lessonLink.setFont(dyslexicFont);
            lessonLink.setOnAction(e -> {
                try {
                    Desktop.getDesktop().browse(new URI(lesson.url));
                } catch (IOException | URISyntaxException ex) {
                    ex.printStackTrace();
                }
            });

            // Tick button: starts with yellow background
            Button tickButton = new Button("✓");
            tickButton.setFont(dyslexicFont);
            tickButton.setStyle("-fx-background-color: yellow; -fx-text-fill: black;");
            // Use a flag to ensure the button only counts once
            final boolean[] isTicked = {false};
            tickButton.setOnAction(e -> {
                if (!isTicked[0]) {
                    // Change button color to green
                    tickButton.setStyle("-fx-background-color: green; -fx-text-fill: white;");
                    isTicked[0] = true;
                    // Update progress
                    completedCount[0]++;
                    double progress = (double) completedCount[0] / totalLessons;
                    progressBar.setProgress(progress);
                    // If all lessons are complete, show notification
                    if (completedCount[0] == totalLessons) {
                        Alert alert = new Alert(Alert.AlertType.INFORMATION);
                        alert.setTitle("Congratulations!");
                        alert.setHeaderText(null);
                        alert.setContentText("Congratulations! You have completed your preliminary Sign Language lessons");
                        alert.showAndWait();
                    }
                }
            });

            // Combine title, link, and tick button into the lessonBox
            lessonBox.getChildren().addAll(titleLabel, lessonLink, tickButton);
            lessonsContainer.getChildren().add(lessonBox);
        }

        // Wrap lessonsContainer in a ScrollPane for scrolling
        ScrollPane scrollPane = new ScrollPane(lessonsContainer);
        scrollPane.setFitToWidth(true);

        // Create a container for the progress bar and the back button at the bottom
        VBox bottomContainer = new VBox(10);
        bottomContainer.setAlignment(Pos.CENTER);

        // Back button to return to the dashboard
        Button backButton = new Button("Back");
        backButton.setFont(dyslexicFont);
        backButton.setOnAction(e -> nav.popCurrentRoot());

        bottomContainer.getChildren().addAll(progressBar, backButton);

        root.setCenter(scrollPane);
        root.setBottom(bottomContainer);
        return root;
    }
}
