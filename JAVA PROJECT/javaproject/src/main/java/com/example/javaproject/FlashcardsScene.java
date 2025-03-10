package com.example.javaproject;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.Background;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;

import java.util.ArrayList;

public class FlashcardsScene {

    // Mutable current flashcard index holder
    private static final int[] currentIndex = {0};

    public static Parent build(SceneNavigator nav, Font dyslexicFont) {
        // Main layout with padding and background bg17
        BorderPane mainPane = new BorderPane();
        mainPane.setPadding(new Insets(20));
        Background bg = UIHelper.getBackground("bg17.jpg");
        if (bg != null) {
            mainPane.setBackground(bg);
        }

        // Title at the top
        Label titleLabel = new Label("Flashcards & Quizzes");
        titleLabel.setFont(dyslexicFont);
        mainPane.setTop(titleLabel);
        BorderPane.setAlignment(titleLabel, Pos.CENTER);

        // Data structure to store flashcards (each as a String array: [question, answer])
        ArrayList<String[]> flashcards = new ArrayList<>();

        // --- Review Mode UI Components (declared before creation mode so they can be used in lambdas) ---
        VBox reviewBox = new VBox(20);
        reviewBox.setAlignment(Pos.CENTER);
        reviewBox.setPadding(new Insets(20));
        reviewBox.setVisible(false); // initially hidden

        Label questionLabelReview = new Label();
        questionLabelReview.setFont(dyslexicFont);
        questionLabelReview.setWrapText(true);
        questionLabelReview.setAlignment(Pos.CENTER);
        questionLabelReview.setMaxWidth(400);

        Label answerLabelReview = new Label();
        answerLabelReview.setFont(dyslexicFont);
        answerLabelReview.setWrapText(true);
        answerLabelReview.setAlignment(Pos.CENTER);
        answerLabelReview.setMaxWidth(400);

        Button showAnswerButton = new Button("Show Answer");
        showAnswerButton.setFont(dyslexicFont);
        showAnswerButton.setOnAction(e -> {
            if (answerLabelReview.getText().isEmpty()) {
                answerLabelReview.setText("Answer: " + flashcards.get(currentIndex[0])[1]);
                showAnswerButton.setText("Hide Answer");
            } else {
                answerLabelReview.setText("");
                showAnswerButton.setText("Show Answer");
            }
        });
        addHoverEffect(showAnswerButton, "-fx-background-color: #FFDAB9; -fx-text-fill: #333333;");

        Button nextButton = new Button("Next Flashcard");
        nextButton.setFont(dyslexicFont);
        nextButton.setOnAction(e -> {
            currentIndex[0] = (currentIndex[0] + 1) % flashcards.size();
            updateReviewUI(flashcards, currentIndex[0], questionLabelReview, answerLabelReview, showAnswerButton);
        });
        addHoverEffect(nextButton, "-fx-background-color: #FFB6C1; -fx-text-fill: #333333;");

        reviewBox.getChildren().addAll(questionLabelReview, answerLabelReview, showAnswerButton, nextButton);

        // --- Creation Mode UI ---
        VBox creationBox = new VBox(15);
        creationBox.setAlignment(Pos.CENTER);
        creationBox.setPadding(new Insets(20));

        Label createLabel = new Label("Create a Flashcard");
        createLabel.setFont(dyslexicFont);

        TextArea questionInput = new TextArea();
        questionInput.setPromptText("Enter your question here...");
        questionInput.setPrefRowCount(2);
        questionInput.setWrapText(true);
        questionInput.setFont(dyslexicFont);
        questionInput.setMaxWidth(400);

        TextArea answerInput = new TextArea();
        answerInput.setPromptText("Enter the answer here...");
        answerInput.setPrefRowCount(2);
        answerInput.setWrapText(true);
        answerInput.setFont(dyslexicFont);
        answerInput.setMaxWidth(400);

        Button addFlashcardButton = new Button("Add Flashcard");
        addFlashcardButton.setFont(dyslexicFont);
        addFlashcardButton.setOnAction(e -> {
            String question = questionInput.getText().trim();
            String answer = answerInput.getText().trim();
            if (!question.isEmpty() && !answer.isEmpty()) {
                flashcards.add(new String[]{question, answer});
                questionInput.clear();
                answerInput.clear();
            }
        });
        addHoverEffect(addFlashcardButton, "-fx-background-color: lightblue; -fx-text-fill: #333333;");

        Button startReviewButton = new Button("Start Review");
        startReviewButton.setFont(dyslexicFont);
        startReviewButton.setOnAction(e -> {
            if (!flashcards.isEmpty()) {
                creationBox.setVisible(false);
                reviewBox.setVisible(true);
                currentIndex[0] = 0;
                updateReviewUI(flashcards, currentIndex[0], questionLabelReview, answerLabelReview, showAnswerButton);
            }
        });
        addHoverEffect(startReviewButton, "-fx-background-color: lightgreen; -fx-text-fill: #333333;");

        creationBox.getChildren().addAll(createLabel, questionInput, answerInput, addFlashcardButton, startReviewButton);

        // Main content VBox: contains both creation and review boxes (only one is visible at a time)
        VBox mainContent = new VBox(30);
        mainContent.setAlignment(Pos.CENTER);
        mainContent.getChildren().addAll(creationBox, reviewBox);
        mainPane.setCenter(mainContent);

        // Wrap with particle effect and add the back button (consistent with TeacherDashboardScene)
        StackPane rootStack = UIHelper.addParticleEffect(mainPane);
        Node backButton = UIHelper.createBackButton(nav);
        StackPane.setAlignment(backButton, Pos.TOP_LEFT);
        StackPane.setMargin(backButton, new Insets(10, 0, 0, 10));
        rootStack.getChildren().add(backButton);

        return rootStack;
    }

    // Helper method to update the review UI based on the current flashcard index
    private static void updateReviewUI(ArrayList<String[]> flashcards, int index, Label questionLabel, Label answerLabel, Button showAnswerButton) {
        questionLabel.setText(flashcards.get(index)[0]);
        answerLabel.setText("");
        showAnswerButton.setText("Show Answer");
    }

    // Helper method to add hover effects to buttons
    private static void addHoverEffect(Button btn, String baseStyle) {
        btn.setStyle(baseStyle);
        btn.setOnMouseEntered(e -> btn.setStyle(baseStyle + " -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 10, 0, 0, 0);"));
        btn.setOnMouseExited(e -> btn.setStyle(baseStyle));
    }
}
