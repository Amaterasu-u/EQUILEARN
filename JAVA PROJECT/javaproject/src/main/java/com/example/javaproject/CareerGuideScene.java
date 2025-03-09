package com.example.javaproject;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Toggle;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.Background;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import java.util.ArrayList;
import java.util.List;

public class CareerGuideScene {

    public static Parent build(SceneNavigator nav, Font dyslexicFont) {
        BorderPane root = new BorderPane();
        // Set background to bg11
        Background bg = UIHelper.getBackground("bg11.jpg");
        if (bg != null) {
            root.setBackground(bg);
        }

        VBox content = new VBox(20);
        content.setPadding(new Insets(20));
        content.setAlignment(Pos.TOP_CENTER);

        Label title = new Label("Career Guidance Quiz");
        title.setFont(dyslexicFont);

        // Container for questions in a scrollable pane
        VBox questionsContainer = new VBox(15);
        questionsContainer.setPadding(new Insets(10));
        questionsContainer.setAlignment(Pos.TOP_LEFT);

        // Create 30 questions with categories
        List<Question> questions = createQuestions();
        List<ToggleGroup> toggleGroups = new ArrayList<>();

        // For each question, add an HBox with the question label and Yes/No radio buttons
        for (Question q : questions) {
            HBox questionBox = new HBox(10);
            questionBox.setAlignment(Pos.CENTER_LEFT);

            Label questionLabel = new Label(q.text);
            questionLabel.setFont(dyslexicFont);

            ToggleGroup group = new ToggleGroup();
            RadioButton yesButton = new RadioButton("Yes");
            yesButton.setFont(dyslexicFont);
            yesButton.setToggleGroup(group);
            RadioButton noButton = new RadioButton("No");
            noButton.setFont(dyslexicFont);
            noButton.setToggleGroup(group);

            questionBox.getChildren().addAll(questionLabel, yesButton, noButton);
            questionsContainer.getChildren().add(questionBox);
            toggleGroups.add(group);
        }

        ScrollPane scrollPane = new ScrollPane(questionsContainer);
        scrollPane.setFitToWidth(true);

        // Submit button to evaluate the quiz answers
        Button submitButton = new Button("Submit");
        submitButton.setFont(dyslexicFont);
        submitButton.setOnAction(e -> {
            // Simple scoring based on answers per category
            int stemScore = 0, socialScore = 0, communicationScore = 0, businessScore = 0, artScore = 0;
            for (int i = 0; i < questions.size(); i++) {
                Toggle selected = toggleGroups.get(i).getSelectedToggle();
                if (selected != null && ((RadioButton) selected).getText().equals("Yes")) {
                    String category = questions.get(i).category;
                    if (category.equals("STEM")) stemScore++;
                    else if (category.equals("Social")) socialScore++;
                    else if (category.equals("Communication")) communicationScore++;
                    else if (category.equals("Business")) businessScore++;
                    else if (category.equals("Art")) artScore++;
                }
            }
            List<String> suggestions = new ArrayList<>();
            if (stemScore >= 3) suggestions.add("Engineering/Technology");
            if (socialScore >= 2) suggestions.add("Community Outreach/Non-Profit");
            if (communicationScore >= 2) suggestions.add("Public Relations/Education");
            if (businessScore >= 2) suggestions.add("Business Management/Entrepreneurship");
            if (artScore >= 2) suggestions.add("Creative Arts/Design");
            // Ensure at least five suggestions
            while (suggestions.size() < 5) {
                suggestions.add("General Career Counseling");
            }
            // Limit to five suggestions if more were added
            suggestions = suggestions.subList(0, 5);

            nav.pushCurrentRoot();
            nav.setRoot(CareerSuggestionsScene.build(nav, dyslexicFont, suggestions));
        });

        content.getChildren().addAll(title, scrollPane, submitButton);
        root.setCenter(content);

        // Add back button as in PeerDashboardScene
        StackPane stack = UIHelper.addParticleEffect(root);
        Node backButton = UIHelper.createBackButton(nav);
        StackPane.setAlignment(backButton, Pos.TOP_LEFT);
        StackPane.setMargin(backButton, new Insets(10, 0, 0, 10));
        stack.getChildren().add(backButton);

        return stack;
    }

    // Helper method to create 30 questions with categories
    private static List<Question> createQuestions() {
        List<Question> qs = new ArrayList<>();
        // Original 10 questions
        qs.add(new Question("Is your peer interested in pursuing STEM-based higher education?", "STEM"));
        qs.add(new Question("Do they enjoy creative problem-solving and technical challenges?", "STEM"));
        qs.add(new Question("Do they have a strong aptitude for mathematics and sciences?", "STEM"));
        qs.add(new Question("Is your peer enthusiastic about working in community or group settings?", "Social"));
        qs.add(new Question("Do they have a passion for helping others and making a social impact?", "Social"));
        qs.add(new Question("Are they comfortable with public speaking and presenting ideas?", "Communication"));
        qs.add(new Question("Do they enjoy organizing and planning events or projects?", "Business"));
        qs.add(new Question("Are they interested in entrepreneurship or starting your own business?", "Business"));
        qs.add(new Question("Do they have a keen interest in art, design, or media production?", "Art"));
        qs.add(new Question("Are they inclined towards academic research and intellectual pursuits?", "STEM"));
        // Additional 20 questions
        qs.add(new Question("Do they enjoy working with computers and emerging technologies?", "STEM"));
        qs.add(new Question("Are they fascinated by robotics and automation?", "STEM"));
        qs.add(new Question("Does your peer like experimenting with new scientific ideas?", "STEM"));
        qs.add(new Question("Do they find satisfaction in mentoring or guiding peers?", "Social"));
        qs.add(new Question("Are they active in community service or volunteer work?", "Social"));
        qs.add(new Question("Do they value teamwork and collaborative projects?", "Social"));
        qs.add(new Question("Do they excel in debates and persuasive communication?", "Communication"));
        qs.add(new Question("Do they feel confident when presenting to a large audience?", "Communication"));
        qs.add(new Question("Are they interested in marketing or advertising strategies?", "Business"));
        qs.add(new Question("Do they have a knack for financial planning or analysis?", "Business"));
        qs.add(new Question("Are they curious about global business trends and economics?", "Business"));
        qs.add(new Question("Do they enjoy designing graphics or digital media content?", "Art"));
        qs.add(new Question("Are they drawn to performing arts like music or theater?", "Art"));
        qs.add(new Question("Does your peer appreciate visiting art galleries and museums?", "Art"));
        qs.add(new Question("Is your peer interested in software development or coding?", "STEM"));
        qs.add(new Question("Do they like solving puzzles and logical problems?", "STEM"));
        qs.add(new Question("Do they feel energized by brainstorming new ideas with others?", "Communication"));
        qs.add(new Question("Are they drawn to roles that involve leadership and strategic planning?", "Business"));
        qs.add(new Question("Do they enjoy hands-on projects in design or craftsmanship?", "Art"));
        qs.add(new Question("Are they curious about advancements in environmental science and sustainability?", "STEM"));
        return qs;
    }

    // Simple inner class to represent a question with its category
    private static class Question {
        String text;
        String category;

        Question(String text, String category) {
            this.text = text;
            this.category = category;
        }
    }
}
