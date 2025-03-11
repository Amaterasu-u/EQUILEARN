package com.example.javaproject;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.layout.Background;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;

import java.util.List;

public class EducationScene {

    public static Parent build(SceneNavigator nav, Font dyslexicFont) {
        // Main layout with dynamic resizing
        BorderPane mainPane = new BorderPane();
        mainPane.setPadding(new Insets(20));

        // Set a background image (ensure "bgEdu.jpg" is in your resources)
        Background bg = UIHelper.getBackground("bg19.jpg");
        if (bg != null) {
            mainPane.setBackground(bg);
        }

        // Derive a larger font for all UI elements (except the back button)
        Font bigFont = Font.font(dyslexicFont.getFamily(), dyslexicFont.getSize() + 6);
        // Derive a big bold font for the top title.
        Font titleFont = Font.font(dyslexicFont.getFamily(), FontWeight.BOLD, dyslexicFont.getSize() + 12);

        // Top title: set at the top center with the new text in big bold fonts.
        Label topTitle = new Label("EquiLearn: Empowering every learner with inclusive education");
        topTitle.setFont(titleFont);
        topTitle.setStyle("-fx-text-fill: #333333;");
        mainPane.setTop(topTitle);
        BorderPane.setAlignment(topTitle, Pos.CENTER);

        // Create central content container
        VBox content = new VBox(20);
        content.setAlignment(Pos.CENTER);

        // --- Grade Selection ---
        Label gradeLabel = new Label("Select your grade:");
        gradeLabel.setFont(bigFont);
        ComboBox<String> gradeCombo = new ComboBox<>();
        gradeCombo.getItems().addAll("Grade 3-5", "Grade 6-8", "Grade 9-10", "Grade 11-12");
        gradeCombo.setPromptText("Choose grade");

        // --- Subject Category Selection ---
        Label categoryLabel = new Label("Select your subject category:");
        categoryLabel.setFont(bigFont);
        ComboBox<String> categoryCombo = new ComboBox<>();
        categoryCombo.getItems().addAll("Science", "Arts", "Commerce");
        categoryCombo.setPromptText("Choose category");

        // --- Specific Subject Selection (disabled until category is selected) ---
        Label subjectLabel = new Label("Select your subject:");
        subjectLabel.setFont(bigFont);
        ComboBox<String> subjectCombo = new ComboBox<>();
        subjectCombo.setPromptText("Choose subject");
        subjectCombo.setDisable(true);

        // Populate subject options when a category is chosen
        categoryCombo.setOnAction(e -> {
            String selectedCategory = categoryCombo.getSelectionModel().getSelectedItem();
            subjectCombo.getItems().clear();
            if (selectedCategory != null) {
                subjectCombo.setDisable(false);
                if (selectedCategory.equals("Science")) {
                    subjectCombo.getItems().addAll("Physics", "Chemistry", "Biology", "Mathematics", "ICT");
                } else if (selectedCategory.equals("Arts")) {
                    subjectCombo.getItems().addAll("History", "Geography", "Literature", "Political Science", "Philosophy");
                } else if (selectedCategory.equals("Commerce")) {
                    subjectCombo.getItems().addAll("Accountancy", "Business Studies", "Economics", "Mathematics", "Commerce");
                }
            }
        });

        // --- Search Button and Results ---
        Button searchButton = new Button("Search Playlists");
        searchButton.setFont(bigFont);
        // Center the text inside the button and round its corners
        searchButton.setAlignment(Pos.CENTER);
        searchButton.setStyle("-fx-background-radius: 15px; -fx-font-size: " + (bigFont.getSize()) + "px;");

        // Container to display the resulting playlist links
        VBox resultsBox = new VBox(10);
        resultsBox.setAlignment(Pos.CENTER);

        // When search is clicked, validate inputs and then call the YouTube API helper
        searchButton.setOnAction(e -> {
            resultsBox.getChildren().clear();
            String grade = gradeCombo.getSelectionModel().getSelectedItem();
            String category = categoryCombo.getSelectionModel().getSelectedItem();
            String subject = subjectCombo.getSelectionModel().getSelectedItem();
            if (grade == null || category == null || subject == null) {
                Alert alert = new Alert(Alert.AlertType.ERROR, "Please select grade, category, and subject.");
                alert.showAndWait();
            } else {
                // Call the helper method to fetch live playlist links
                List<String> links = YouTubeAPIHelper.getYoutubePlaylistLinks(grade, category, subject);
                if (links.isEmpty()) {
                    resultsBox.getChildren().add(new Label("No playlists found for your selection."));
                } else {
                    for (String url : links) {
                        Hyperlink link = new Hyperlink(url);
                        link.setOnAction(event -> {
                            try {
                                java.awt.Desktop.getDesktop().browse(new java.net.URI(url));
                            } catch (Exception ex) {
                                ex.printStackTrace();
                            }
                        });
                        resultsBox.getChildren().add(link);
                    }
                }
            }
        });

        // Assemble all controls in the content container
        content.getChildren().addAll(gradeLabel, gradeCombo,
                categoryLabel, categoryCombo,
                subjectLabel, subjectCombo,
                searchButton, resultsBox);
        mainPane.setCenter(content);

        // Wrap with particle effect and add the back button (only one back button is added)
        StackPane rootStack = UIHelper.addParticleEffect(mainPane);
        Node backButton = UIHelper.createBackButton(nav);
        StackPane.setAlignment(backButton, Pos.TOP_LEFT);
        StackPane.setMargin(backButton, new Insets(10));
        rootStack.getChildren().add(backButton);

        return rootStack;
    }
}
