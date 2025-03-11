package com.example.javaproject;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.control.Toggle;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.Button;
import javafx.scene.layout.Background;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import java.util.ArrayList;
import java.util.List;

public class CompatibilityTestScene {

    // Inner class to represent a peer
    private static class Peer {
        String name;
        String skills;

        Peer(String name, String skills) {
            this.name = name;
            this.skills = skills;
        }
    }

    // Build a pre-set list of 50 peers (for demo purposes)
    private static List<Peer> buildPeerList() {
        List<Peer> peers = new ArrayList<>();
        // Create 50 sample peers with varying "compatibility" attributes.
        for (int i = 1; i <= 50; i++) {
            peers.add(new Peer("Peer " + i, "Expertise in subject area " + i));
        }
        return peers;
    }

    public static Parent build(SceneNavigator nav, Font dyslexicFont) {
        // Main layout with padding and background
        BorderPane mainPane = new BorderPane();
        mainPane.setPadding(new Insets(20));
        Background bg = UIHelper.getBackground("bg17.jpg");
        if (bg != null) {
            mainPane.setBackground(bg);
        }

        // Title at the top
        Label titleLabel = new Label("Compatibility Test");
        titleLabel.setFont(dyslexicFont);
        mainPane.setTop(titleLabel);
        BorderPane.setAlignment(titleLabel, Pos.CENTER);

        // Optional: Student Name Field for Personalization
        HBox nameBox = new HBox(10);
        nameBox.setAlignment(Pos.CENTER_LEFT);
        Label nameLabel = new Label("Student Name:");
        nameLabel.setFont(dyslexicFont);
        TextField nameField = new TextField();
        nameField.setPromptText("Enter your name");
        nameField.setFont(dyslexicFont);
        nameBox.getChildren().addAll(nameLabel, nameField);

        // Create a list of 15 questions
        List<String> questions = new ArrayList<>();
        questions.add("What languages are you comfortable with?");
        questions.add("Do you know Sign Language?");
        questions.add("Do you have prior experience working with students who have ADHD?");
        questions.add("Have you previously volunteered in academic support roles?");
        questions.add("Are you familiar with using assistive technology for learning?");
        questions.add("Can you adapt your teaching style to accommodate various learning needs?");
        questions.add("Do you have experience working with students who have dyslexia or other learning disabilities?");
        questions.add("How comfortable are you with using visual aids or hands-on learning activities?");
        questions.add("Are you patient and willing to provide one-on-one guidance?");
        questions.add("Can you commit to regular sessions to support the student’s academic growth?");
        questions.add("Are you comfortable modifying lesson plans based on the student’s progress?");
        questions.add("Do you have a background in special education or related training?");
        questions.add("How do you handle challenging behavior or frustration in a learning environment?");
        questions.add("Are you willing to collaborate with teachers or caregivers to tailor your approach?");
        questions.add("Do you have any personal strategies that have successfully helped students overcome learning challenges?");

        // VBox to hold each question row
        VBox questionsBox = new VBox(15);
        questionsBox.setPadding(new Insets(10));
        questionsBox.setAlignment(Pos.TOP_LEFT);

        // List to hold ToggleGroups for each question
        List<ToggleGroup> toggleGroups = new ArrayList<>();

        // Create an HBox for each question with a label and Yes/No radio buttons
        for (String q : questions) {
            HBox questionRow = new HBox(10);
            questionRow.setAlignment(Pos.CENTER_LEFT);
            Label qLabel = new Label(q);
            qLabel.setFont(dyslexicFont);
            ToggleGroup group = new ToggleGroup();
            RadioButton yesBtn = new RadioButton("Yes");
            yesBtn.setFont(dyslexicFont);
            yesBtn.setToggleGroup(group);
            RadioButton noBtn = new RadioButton("No");
            noBtn.setFont(dyslexicFont);
            noBtn.setToggleGroup(group);
            questionRow.getChildren().addAll(qLabel, yesBtn, noBtn);
            questionsBox.getChildren().add(questionRow);
            toggleGroups.add(group);
        }

        // Wrap the questions in a scroll pane
        ScrollPane scrollPane = new ScrollPane(questionsBox);
        scrollPane.setFitToWidth(true);
        scrollPane.setPrefHeight(500);

        // Combine student name field and questions in one vertical box
        VBox centerContent = new VBox(20, nameBox, scrollPane);
        centerContent.setPadding(new Insets(10));

        mainPane.setCenter(centerContent);

        // Submit button at the bottom
        Button submitButton = new Button("Submit");
        submitButton.setFont(dyslexicFont);
        submitButton.setOnAction(e -> {
            // Validate that the student name is provided
            String studentName = nameField.getText().trim();
            if (studentName.isEmpty()) {
                Alert alert = new Alert(Alert.AlertType.ERROR, "Please enter your name.");
                alert.showAndWait();
                return;
            }
            // Validate that all questions have an answer
            for (ToggleGroup tg : toggleGroups) {
                if (tg.getSelectedToggle() == null) {
                    Alert alert = new Alert(Alert.AlertType.ERROR, "Please answer all the questions.");
                    alert.showAndWait();
                    return;
                }
            }
            // Points system: each "Yes" gives one point.
            int points = 0;
            for (ToggleGroup tg : toggleGroups) {
                Toggle selected = tg.getSelectedToggle();
                if (selected != null && ((RadioButton) selected).getText().equalsIgnoreCase("Yes")) {
                    points++;
                }
            }
            // Build the peer list (50 peers pre-set)
            List<Peer> peers = buildPeerList();
            // Map the total points (0 to 15) to an index in 0 to 49.
            int peerIndex = (points * (peers.size() - 1)) / questions.size();
            Peer selectedPeer = peers.get(peerIndex);

            // Build a dynamic message that matches the student.
            String resultMessage = "Hello " + studentName + ",\n\n" +
                    "You answered 'Yes' to " + points + " out of " + questions.size() + " questions.\n\n" +
                    "We recommend you connect with " + selectedPeer.name + ".\n" +
                    selectedPeer.skills + "\n\n" +
                    "This peer's experience and expertise are well-suited to support your academic journey.";
            Alert resultAlert = new Alert(Alert.AlertType.INFORMATION);
            resultAlert.setTitle("Compatibility Test Result");
            resultAlert.setHeaderText(null);
            resultAlert.setContentText(resultMessage);
            resultAlert.showAndWait();
        });

        VBox bottomBox = new VBox(submitButton);
        bottomBox.setAlignment(Pos.CENTER);
        bottomBox.setPadding(new Insets(10));
        mainPane.setBottom(bottomBox);

        // Wrap with particle effect and add the back button for navigation.
        StackPane rootStack = UIHelper.addParticleEffect(mainPane);
        Node backButton = UIHelper.createBackButton(nav);
        StackPane.setAlignment(backButton, Pos.TOP_LEFT);
        StackPane.setMargin(backButton, new Insets(10, 0, 0, 10));
        rootStack.getChildren().add(backButton);

        return rootStack;
    }
}
