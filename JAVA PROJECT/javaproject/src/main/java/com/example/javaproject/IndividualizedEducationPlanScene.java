package com.example.javaproject;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Toggle;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import java.util.ArrayList;
import java.util.List;

public class IndividualizedEducationPlanScene {

    // Five branches with 15 questions each.
    private static final String[] learningHabitsQuestions = {
            "1. The student regularly completes homework on time.",
            "2. The student actively participates in class discussions.",
            "3. The student demonstrates effective time management skills.",
            "4. The student uses study gitaids effectively.",
            "5. The student seeks help when encountering difficult topics.",
            "6. The student organizes study materials efficiently.",
            "7. The student maintains focus during lessons.",
            "8. The student is proactive in planning study schedules.",
            "9. The student demonstrates self-discipline in academic tasks.",
            "10. The student exhibits good concentration during independent study.",
            "11. The student applies varied learning strategies when needed.",
            "12. The student shows perseverance in challenging assignments.",
            "13. The student engages in reflective practices after lessons.",
            "14. The student effectively balances academics with extracurriculars.",
            "15. The student takes initiative to improve learning habits."
    };

    private static final String[] interestsQuestions = {
            "1. The student shows enthusiasm for exploring new topics.",
            "2. The student actively seeks opportunities to expand their knowledge.",
            "3. The student pursues academic interests outside class.",
            "4. The student enjoys participating in projects related to their interests.",
            "5. The student frequently discusses topics they are passionate about.",
            "6. The student is curious and asks insightful questions.",
            "7. The student seeks additional resources on class topics.",
            "8. The student demonstrates creativity in expressing interests.",
            "9. The student collaborates well on interest-based projects.",
            "10. The student participates in extracurricular activities related to academics.",
            "11. The student takes initiative in joining academic clubs or groups.",
            "12. The student shows a strong preference for subjects they love.",
            "13. The student integrates personal interests into assignments.",
            "14. The student is motivated by topics aligning with their passions.",
            "15. The student seeks mentorship in areas of academic interest."
    };

    private static final String[] strengthsQuestions = {
            "1. The student excels in understanding complex concepts.",
            "2. The student has strong problem-solving skills.",
            "3. The student demonstrates critical thinking in assignments.",
            "4. The student performs consistently well on assessments.",
            "5. The student shows strong analytical abilities.",
            "6. The student is proficient in applying theoretical knowledge.",
            "7. The student has a robust grasp of foundational concepts.",
            "8. The student excels in practical applications.",
            "9. The student quickly grasps new ideas.",
            "10. The student exhibits high creativity in problem solving.",
            "11. The student communicates their understanding effectively.",
            "12. The student consistently performs above average.",
            "13. The student demonstrates leadership in group projects.",
            "14. The student shows resilience in tackling challenges.",
            "15. The student leverages their strengths to overcome difficulties."
    };

    private static final String[] weaknessesQuestions = {
            "1. The student struggles with staying focused during lectures.",
            "2. The student has difficulty managing time effectively.",
            "3. The student often fails to complete assignments on time.",
            "4. The student shows signs of academic procrastination.",
            "5. The student finds it challenging to organize study materials.",
            "6. The student frequently requires additional explanations.",
            "7. The student hesitates to ask for help when needed.",
            "8. The student struggles with self-motivation in independent study.",
            "9. The student shows limited engagement during class activities.",
            "10. The student has difficulty adapting to new learning strategies.",
            "11. The student is easily distracted in the classroom.",
            "12. The student exhibits low persistence when faced with challenges.",
            "13. The student often appears unprepared for assessments.",
            "14. The student struggles with applying feedback constructively.",
            "15. The student finds it challenging to balance workload."
    };

    private static final String[] specialFeaturesQuestions = {
            "1. The student has unique talents that can be nurtured further.",
            "2. The student demonstrates exceptional creativity in certain areas.",
            "3. The student shows strong leadership potential.",
            "4. The student possesses advanced problem-solving abilities.",
            "5. The student is adept at innovative thinking.",
            "6. The student has a distinct learning style that sets them apart.",
            "7. The student often excels in artistic or creative tasks.",
            "8. The student shows strong interpersonal skills in group work.",
            "9. The student has a keen interest in technology and digital media.",
            "10. The student displays aptitude for research and independent projects.",
            "11. The student shows promise in strategic thinking and planning.",
            "12. The student has remarkable resilience in overcoming obstacles.",
            "13. The student is known for their curiosity and desire to learn.",
            "14. The student exhibits strong communication skills.",
            "15. The student has special talents that could be further developed."
    };

    public static Parent build(SceneNavigator nav, Font dyslexicFont) {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(20));

        // TODO: Add background image code here, e.g.:
        // root.setBackground(UIHelper.getBackground("yourBackgroundImage.jpg"));

        // Title at the top
        Label titleLabel = new Label("Individualized Education Plan Wizard");
        titleLabel.setFont(dyslexicFont);
        titleLabel.setAlignment(Pos.CENTER);
        root.setTop(titleLabel);
        BorderPane.setAlignment(titleLabel, Pos.CENTER);

        // Create wizard pages for each branch.
        List<WizardPage> pages = new ArrayList<>();
        pages.add(new WizardPage("Learning Habits", learningHabitsQuestions, dyslexicFont));
        pages.add(new WizardPage("Interests", interestsQuestions, dyslexicFont));
        pages.add(new WizardPage("Strengths", strengthsQuestions, dyslexicFont));
        pages.add(new WizardPage("Weaknesses", weaknessesQuestions, dyslexicFont));
        pages.add(new WizardPage("Special Features", specialFeaturesQuestions, dyslexicFont));

        // Container for the current wizard page.
        StackPane pageHolder = new StackPane();
        ScrollPane scrollPane = new ScrollPane(pages.get(0));
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(true);
        pageHolder.getChildren().add(scrollPane);

        // Navigation buttons
        Button prevButton = new Button("Previous");
        Button nextButton = new Button("Next");
        Button submitButton = new Button("Submit");

        HBox navBar = new HBox(10);
        navBar.setAlignment(Pos.CENTER);
        navBar.getChildren().addAll(prevButton, nextButton, submitButton);

        // Initial state
        prevButton.setDisable(true);
        nextButton.setDisable(false);
        submitButton.setVisible(false);

        final int[] currentIndex = {0};

        prevButton.setOnAction(e -> {
            if (currentIndex[0] > 0) {
                currentIndex[0]--;
                ScrollPane sp = new ScrollPane(pages.get(currentIndex[0]));
                sp.setFitToWidth(true);
                sp.setFitToHeight(true);
                pageHolder.getChildren().setAll(sp);
                nextButton.setDisable(false);
                submitButton.setVisible(false);
                if (currentIndex[0] == 0) {
                    prevButton.setDisable(true);
                }
            }
        });

        nextButton.setOnAction(e -> {
            if (currentIndex[0] < pages.size() - 1) {
                currentIndex[0]++;
                ScrollPane sp = new ScrollPane(pages.get(currentIndex[0]));
                sp.setFitToWidth(true);
                sp.setFitToHeight(true);
                pageHolder.getChildren().setAll(sp);
                prevButton.setDisable(false);
                if (currentIndex[0] == pages.size() - 1) {
                    nextButton.setDisable(true);
                    submitButton.setVisible(true);
                }
            }
        });

        submitButton.setOnAction(e -> {
            try {
                // Validate that every question in every branch has been answered.
                for (WizardPage page : pages) {
                    for (ToggleGroup group : page.getToggleGroups()) {
                        if (group.getSelectedToggle() == null) {
                            throw new RuntimeException("Invalid Operation");
                        }
                    }
                }
                // All questions answered, perform analysis.
                String analysis = analyzeResponses(pages);
                Alert resultAlert = new Alert(AlertType.INFORMATION);
                resultAlert.setTitle("Customized Education Plan");
                resultAlert.setHeaderText("Tailored Recommendations for Your Student");
                resultAlert.setContentText(analysis);
                resultAlert.getDialogPane().setMinHeight(Region.USE_PREF_SIZE);
                resultAlert.showAndWait();
            } catch (RuntimeException ex) {
                Alert errorAlert = new Alert(AlertType.ERROR, ex.getMessage());
                errorAlert.showAndWait();
            }
        });

        root.setCenter(pageHolder);
        root.setBottom(navBar);

        // Dynamic resizing: Bind root dimensions to the scene.
        root.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null) {
                root.prefWidthProperty().bind(newScene.widthProperty());
                root.prefHeightProperty().bind(newScene.heightProperty());
            }
        });

        // Wrap the root in a StackPane and add the back button.
        StackPane rootStack = new StackPane(root);
        // Create the back button using your existing helper.
        // This button should navigate back to the previous scene.
        // (Assuming UIHelper.createBackButton(nav) is implemented in your project.)
        javafx.scene.Node backButton = UIHelper.createBackButton(nav);
        StackPane.setAlignment(backButton, Pos.TOP_LEFT);
        StackPane.setMargin(backButton, new Insets(10, 0, 0, 10));
        rootStack.getChildren().add(backButton);

        return rootStack;
    }

    // Analyze responses: For each branch, compute an average score and generate a tailored recommendation.
    private static String analyzeResponses(List<WizardPage> pages) {
        StringBuilder plan = new StringBuilder();

        for (WizardPage page : pages) {
            double total = 0;
            int count = page.getToggleGroups().size();
            for (ToggleGroup group : page.getToggleGroups()) {
                Toggle selected = group.getSelectedToggle();
                // Map responses to scores:
                // Strongly Agree=4, Agree=3, Disagree=2, Strongly Disagree=1, Not applicable=0.
                if (selected != null && selected instanceof RadioButton) {
                    String text = ((RadioButton) selected).getText();
                    switch (text) {
                        case "Strongly Agree":
                            total += 4;
                            break;
                        case "Agree":
                            total += 3;
                            break;
                        case "Disagree":
                            total += 2;
                            break;
                        case "Strongly Disagree":
                            total += 1;
                            break;
                        case "Not applicable":
                            total += 0;
                            break;
                        default:
                            total += 0;
                    }
                }
            }
            double avg = count > 0 ? total / count : 0;
            String branchRec = generateBranchRecommendation(page.getBranchName(), avg);
            plan.append(page.getBranchName())
                    .append(" (Average Score: ").append(String.format("%.2f", avg)).append("):\n")
                    .append(branchRec).append("\n\n");
        }

        return plan.toString();
    }

    // Generate a customized recommendation for a branch based on the average rating.
    private static String generateBranchRecommendation(String branch, double avg) {
        String rec;
        switch (branch) {
            case "Learning Habits":
                if (avg >= 3.5) {
                    rec = "The student demonstrates excellent learning habits. Consider advanced projects to foster leadership.";
                } else if (avg >= 2.5) {
                    rec = "The student shows moderate learning habits. Provide structured routines and regular feedback.";
                } else {
                    rec = "The student struggles with learning habits. Implement personalized mentoring and study skills training.";
                }
                break;
            case "Interests":
                if (avg >= 3.5) {
                    rec = "The student is highly engaged and curious. Tailor lessons to integrate their passions.";
                } else if (avg >= 2.5) {
                    rec = "The student shows average interest. Introduce varied topics and interactive activities.";
                } else {
                    rec = "The student appears less interested. Use hands-on experiments to ignite curiosity.";
                }
                break;
            case "Strengths":
                if (avg >= 3.5) {
                    rec = "The student exhibits strong academic strengths. Focus on enrichment programs and advanced coursework.";
                } else if (avg >= 2.5) {
                    rec = "The student has moderate strengths. Identify key areas for development and provide targeted challenges.";
                } else {
                    rec = "The student’s strengths are not readily apparent. Consider diagnostic assessments to uncover hidden talents.";
                }
                break;
            case "Weaknesses":
                if (avg >= 3.5) {
                    rec = "The student faces significant challenges. Immediate intervention with remedial programs is recommended.";
                } else if (avg >= 2.5) {
                    rec = "The student demonstrates some weaknesses. Provide regular support through formative assessments.";
                } else {
                    rec = "The student shows minimal weaknesses. Continue reinforcing positive behaviors while offering subtle enhancements.";
                }
                break;
            case "Special Features":
                if (avg >= 3.5) {
                    rec = "The student has remarkable special features. Leverage these talents with specialized projects and mentorships.";
                } else if (avg >= 2.5) {
                    rec = "The student shows some unique qualities. Encourage exploration of diverse fields to uncover latent talents.";
                } else {
                    rec = "The student’s special features are less evident. Broaden their exposure to help identify potential strengths.";
                }
                break;
            default:
                rec = "No specific recommendation available.";
        }
        return rec;
    }

    // Inner class representing a wizard page for one branch.
    private static class WizardPage extends VBox {
        private final String branchName;
        private final List<ToggleGroup> toggleGroups = new ArrayList<>();
        private final Font font;

        public WizardPage(String branchName, String[] questions, Font font) {
            this.branchName = branchName;
            this.font = font;
            setSpacing(15);
            setPadding(new Insets(20));
            // Branch title
            Label branchTitle = new Label(branchName);
            branchTitle.setFont(font);
            getChildren().add(branchTitle);

            // Add each question
            for (String question : questions) {
                addQuestion(question);
            }
        }

        public String getBranchName() {
            return branchName;
        }

        public List<ToggleGroup> getToggleGroups() {
            return toggleGroups;
        }

        // Add a question with a 5-option Likert-scale (including "Not applicable").
        public void addQuestion(String questionText) {
            Label questionLabel = new Label(questionText);
            questionLabel.setFont(font);

            ToggleGroup group = new ToggleGroup();
            RadioButton rb1 = new RadioButton("Strongly Agree");
            rb1.setFont(font);
            rb1.setToggleGroup(group);
            RadioButton rb2 = new RadioButton("Agree");
            rb2.setFont(font);
            rb2.setToggleGroup(group);
            RadioButton rb3 = new RadioButton("Disagree");
            rb3.setFont(font);
            rb3.setToggleGroup(group);
            RadioButton rb4 = new RadioButton("Strongly Disagree");
            rb4.setFont(font);
            rb4.setToggleGroup(group);
            RadioButton rb5 = new RadioButton("Not applicable");
            rb5.setFont(font);
            rb5.setToggleGroup(group);

            HBox optionsBox = new HBox(10, rb1, rb2, rb3, rb4, rb5);
            optionsBox.setAlignment(Pos.CENTER_LEFT);
            VBox questionBox = new VBox(5, questionLabel, optionsBox);
            getChildren().add(questionBox);
            toggleGroups.add(group);
        }
    }
}
