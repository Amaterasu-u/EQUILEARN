package com.example.javaproject;

import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.Objects;
import java.util.Stack;

public class myProject extends Application {

    private Stage primaryStage;
    private Scene mainScene;
    // Instead of storing full Scene objects, we store their root nodes.
    private Stack<Parent> rootStack = new Stack<>();

    /**
     * Returns a Background using the given image file from the resources.
     * This method is used to set your background images.
     *
     * @param imageFileName the file name of the background image (e.g., "bg1.jpg")
     * @return a Background built from the specified image, or null if the image is not found.
     */
    private Background getBackground(String imageFileName) {
        Image backgroundImage = null;
        try {
            backgroundImage = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/" + imageFileName)));
        } catch (Exception e) {
            System.out.println("Background image not found! Check the file path: /images/" + imageFileName);
            e.printStackTrace();
        }
        if (backgroundImage != null) {
            BackgroundSize backgroundSize = new BackgroundSize(100, 100, true, true, false, true);
            BackgroundImage bgImage = new BackgroundImage(
                    backgroundImage,
                    BackgroundRepeat.NO_REPEAT,
                    BackgroundRepeat.NO_REPEAT,
                    BackgroundPosition.CENTER,
                    backgroundSize);
            return new Background(bgImage);
        }
        return null;
    }

    /**
     * Creates a particle pane that continuously emits paper airplane particles.
     * Each paper airplane (loaded from a PNG file) will spawn at a random edge
     * and fly toward the opposite edge with a fade-out effect.
     *
     * @param width  the preferred width of the pane
     * @param height the preferred height of the pane
     * @return a Pane containing the animated paper airplane particles
     */
    private Pane createPaperAirplaneParticlePane(double width, double height) {
        Pane pane = new Pane();
        pane.setPickOnBounds(false);

        // Load your paper airplane PNG from resources.
        Image paperAirplaneImage = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/particle.png")));

        // Emitter: spawn a new paper airplane every 300 milliseconds.
        Timeline emitterTimeline = new Timeline(new KeyFrame(Duration.millis(300), event -> {
            // Determine a random edge to spawn from: 0=left, 1=top, 2=right, 3=bottom.
            int edge = (int) (Math.random() * 4);
            double startX = 0, startY = 0, endX = 0, endY = 0;

            switch (edge) {
                case 0: // left edge; destination: right edge
                    startX = 0;
                    startY = Math.random() * height;
                    endX = width;
                    endY = Math.random() * height;
                    break;
                case 1: // top edge; destination: bottom edge
                    startY = 0;
                    startX = Math.random() * width;
                    endY = height;
                    endX = Math.random() * width;
                    break;
                case 2: // right edge; destination: left edge
                    startX = width;
                    startY = Math.random() * height;
                    endX = 0;
                    endY = Math.random() * height;
                    break;
                case 3: // bottom edge; destination: top edge
                    startY = height;
                    startX = Math.random() * width;
                    endY = 0;
                    endX = Math.random() * width;
                    break;
            }

            // Create a new ImageView for the paper airplane.
            ImageView particle = new ImageView(paperAirplaneImage);
            // Set its initial position.
            particle.setLayoutX(startX);
            particle.setLayoutY(startY);
            // Optionally set a fixed size (adjust as needed).
            particle.setFitWidth(30);
            particle.setFitHeight(30);
            // Start fully opaque.
            particle.setOpacity(1.0);

            // Rotate to roughly point in the direction of travel.
            double angle = Math.toDegrees(Math.atan2(startY - endY, endX - startX));
            particle.setRotate(angle);

            // Determine a random flight duration between 2 and 4 seconds.
            double durationSeconds = 2 + Math.random() * 2;

            // Animate the particle's movement and fade-out.
            Timeline particleTimeline = new Timeline(
                    new KeyFrame(Duration.ZERO,
                            new KeyValue(particle.layoutXProperty(), startX),
                            new KeyValue(particle.layoutYProperty(), startY),
                            new KeyValue(particle.opacityProperty(), 1.0)
                    ),
                    new KeyFrame(Duration.seconds(durationSeconds),
                            new KeyValue(particle.layoutXProperty(), endX),
                            new KeyValue(particle.layoutYProperty(), endY),
                            new KeyValue(particle.opacityProperty(), 0.0)
                    )
            );
            // Remove the particle once its animation is finished.
            particleTimeline.setOnFinished(e -> pane.getChildren().remove(particle));
            particleTimeline.play();
            pane.getChildren().add(particle);
        }));
        emitterTimeline.setCycleCount(Timeline.INDEFINITE);
        emitterTimeline.play();
        return pane;
    }

    /**
     * Wraps the given content Node in a StackPane that adds the paper airplane particle effect overlay.
     * Because the particle effect is added as an overlay, your background images and content remain visible.
     *
     * @param content the main content node of the scene
     * @return a StackPane with the content and the particle effect overlay
     */
    private StackPane addParticleEffect(Node content) {
        StackPane root = new StackPane();
        // Allow the root to expand with the scene.
        root.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        // Add your main content (which includes the background image).
        root.getChildren().add(content);

        // Add the paper airplane particle effect overlay.
        Pane paperAirplanePane = createPaperAirplaneParticlePane(800, 600);
        // Bind the particle pane's size to the root so it always fills the scene.
        paperAirplanePane.prefWidthProperty().bind(root.widthProperty());
        paperAirplanePane.prefHeightProperty().bind(root.heightProperty());
        root.getChildren().add(paperAirplanePane);

        return root;
    }

    /**
     * Creates a back button that, when clicked, sets the Scene's root to the previous one.
     */
    private Button createBackButton() {
        Button backButton = new Button("←");
        backButton.setStyle("-fx-font-size: 24px; -fx-background-color: transparent; -fx-text-fill: #333333;");
        backButton.setOnAction(e -> {
            if (!rootStack.isEmpty()) {
                Parent previousRoot = rootStack.pop();
                mainScene.setRoot(previousRoot);
            }
        });
        StackPane.setAlignment(backButton, Pos.TOP_LEFT);
        StackPane.setMargin(backButton, new Insets(10));
        return backButton;
    }

    /**
     * Creates a dynamic "Sign Up" button that stays at the top right corner.
     * When clicked, it navigates to the appropriate sign up scene based on the given role.
     *
     * @param role the current role ("Student", "Peer", or "Teacher")
     * @return a Button configured as described
     */
    private Button createSignUpButton(String role) {
        Button signUpButton = new Button("Sign Up");
        // Give it a box shape with border styling.
        signUpButton.setStyle("-fx-font-size: 18px; -fx-background-color: #eeeeee; -fx-border-color: #333333; -fx-border-width: 1px;");
        signUpButton.setOnAction(e -> {
            if (role.equalsIgnoreCase("Student")) {
                showStudentSignUp();
            } else if (role.equalsIgnoreCase("Peer")) {
                showPeerSignUp();
            } else if (role.equalsIgnoreCase("Teacher")) {
                showTeacherSignUp();
            }
        });
        return signUpButton;
    }

    /**
     * Shows the Student Sign Up scene which includes three selectable buttons:
     * Dyslexic, Blind, and Regular. The Blind button requires five ENTER key presses.
     */
    private void showStudentSignUp() {
        pushCurrentRoot();

        Font dyslexicFont = FontUtil.loadDyslexicFont();
        VBox layout = new VBox(20);
        layout.setAlignment(Pos.CENTER);
        layout.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        // You can set a background image if desired.
        Background bg = getBackground("bg1.jpg");
        if (bg != null) {
            layout.setBackground(bg);
        }

        Label label = new Label("Student Sign Up");
        label.setFont(dyslexicFont);
        label.setStyle("-fx-text-fill: #333333;");

        Button dyslexicButton = new Button("Visually Impaired");
        Button blindButton = new Button("Dyslexic");
        Button regularButton = new Button("Regular");

        dyslexicButton.setFont(dyslexicFont);
        blindButton.setFont(dyslexicFont);
        regularButton.setFont(dyslexicFont);

        // For the Blind button, count ENTER presses.
        final int[] enterCount = {0};
        blindButton.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                enterCount[0]++;
                if (enterCount[0] >= 5) {
                    System.out.println("Blind student sign up selected.");
                    // Reset counter after selection.
                    enterCount[0] = 0;
                }
            }
        });

        dyslexicButton.setOnAction(e -> System.out.println("Dyslexic student sign up selected."));
        regularButton.setOnAction(e -> System.out.println("Regular student sign up selected."));

        HBox buttonBox = new HBox(20, dyslexicButton, blindButton, regularButton);
        buttonBox.setAlignment(Pos.CENTER);

        layout.getChildren().addAll(label, buttonBox);

        StackPane root = addParticleEffect(layout);
        root.getChildren().add(createBackButton());
        // (No Sign Up button in a sign up scene.)
        mainScene.setRoot(root);
    }

    /**
     * Shows the Peer Sign Up scene with four entries: Email, Username, Password, and Confirm Password.
     */
    private void showPeerSignUp() {
        pushCurrentRoot();

        Font dyslexicFont = FontUtil.loadDyslexicFont();
        VBox layout = new VBox(20);
        layout.setAlignment(Pos.CENTER);
        layout.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        Background bg = getBackground("bg7.jpg");
        if (bg != null) {
            layout.setBackground(bg);
        }

        Label label = new Label("Peer Sign Up");
        label.setFont(dyslexicFont);
        label.setStyle("-fx-text-fill: #333333;");

        TextField mailField = new TextField();
        mailField.setPromptText("Email");
        TextField usernameField = new TextField();
        usernameField.setPromptText("Username");
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");
        PasswordField confirmPasswordField = new PasswordField();
        confirmPasswordField.setPromptText("Confirm Password");

        // Set maximum width for responsiveness.
        mailField.setMaxWidth(250);
        usernameField.setMaxWidth(250);
        passwordField.setMaxWidth(250);
        confirmPasswordField.setMaxWidth(250);

        Button signUpButton = new Button("Sign Up");
        signUpButton.setFont(dyslexicFont);
        signUpButton.setOnAction(e -> {
            System.out.println("Peer Sign Up: " + mailField.getText() + ", " + usernameField.getText());
            // Add additional sign up logic here.
        });

        layout.getChildren().addAll(label, mailField, usernameField, passwordField, confirmPasswordField, signUpButton);

        StackPane root = addParticleEffect(layout);
        root.getChildren().add(createBackButton());
        mainScene.setRoot(root);
    }

    /**
     * Shows the Teacher Sign Up scene with four entries: Email, Username, Password, and Confirm Password.
     */
    private void showTeacherSignUp() {
        pushCurrentRoot();

        Font dyslexicFont = FontUtil.loadDyslexicFont();
        VBox layout = new VBox(20);
        layout.setAlignment(Pos.CENTER);
        layout.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        Background bg = getBackground("bg7.jpg");
        if (bg != null) {
            layout.setBackground(bg);
        }

        Label label = new Label("Teacher Sign Up");
        label.setFont(dyslexicFont);
        label.setStyle("-fx-text-fill: #333333;");

        TextField mailField = new TextField();
        mailField.setPromptText("Email");
        TextField usernameField = new TextField();
        usernameField.setPromptText("Username");
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");
        PasswordField confirmPasswordField = new PasswordField();
        confirmPasswordField.setPromptText("Confirm Password");

        mailField.setMaxWidth(250);
        usernameField.setMaxWidth(250);
        passwordField.setMaxWidth(250);
        confirmPasswordField.setMaxWidth(250);

        Button signUpButton = new Button("Sign Up");
        signUpButton.setFont(dyslexicFont);
        signUpButton.setOnAction(e -> {
            System.out.println("Teacher Sign Up: " + mailField.getText() + ", " + usernameField.getText());
            // Add additional sign up logic here.
        });

        layout.getChildren().addAll(label, mailField, usernameField, passwordField, confirmPasswordField, signUpButton);

        StackPane root = addParticleEffect(layout);
        root.getChildren().add(createBackButton());
        mainScene.setRoot(root);
    }

    /**
     * Pushes the current root onto the back stack.
     */
    private void pushCurrentRoot() {
        Parent currentRoot = mainScene.getRoot();
        if (currentRoot != null) {
            rootStack.push(currentRoot);
        }
    }

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;

        // Set the application icon.
        Image icon = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/icon.png")));
        primaryStage.getIcons().add(icon);

        // Load the dyslexic font from resources.
        Font dyslexicFont = Font.loadFont(getClass().getResourceAsStream("/fonts/FuzzyBubbles-Bold.ttf"), 14);
        if (dyslexicFont == null) {
            System.out.println("Dyslexic font not loaded, using default.");
            dyslexicFont = Font.font(14);
        }

        // Build the initial "Select your role" scene.
        VBox roleSelectionLayout = new VBox(20);
        roleSelectionLayout.setAlignment(Pos.CENTER);
        roleSelectionLayout.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        Background bg = getBackground("bg1.jpg");
        if (bg != null) {
            roleSelectionLayout.setBackground(bg);
        }

        Label welcomeLabel = new Label("Welcome to your learning platform!");
        welcomeLabel.setFont(Font.loadFont(getClass().getResourceAsStream("/fonts/FuzzyBubbles-Bold.ttf"), 48));
        welcomeLabel.setStyle("-fx-text-fill: #333333;");

        Label roleLabel = new Label("Please select your role:");
        roleLabel.setFont(dyslexicFont);
        roleLabel.setStyle("-fx-text-fill: #333333;");

        Button studentButton = new Button("Student");
        Button peerButton = new Button("Peer");
        Button teacherButton = new Button("Teacher");

        studentButton.setFont(dyslexicFont);
        studentButton.setStyle("-fx-text-fill: #333333;");
        peerButton.setFont(dyslexicFont);
        peerButton.setStyle("-fx-text-fill: #333333;");
        teacherButton.setFont(dyslexicFont);
        teacherButton.setStyle("-fx-text-fill: #333333;");

        // For the purpose of this demo, clicking a role leads to the corresponding login scene.
        studentButton.setOnAction(e -> showStudentLoginOptions());
        peerButton.setOnAction(e -> showLoginScene("Peer"));
        teacherButton.setOnAction(e -> showLoginScene("Teacher"));

        roleSelectionLayout.getChildren().addAll(welcomeLabel, roleLabel, studentButton, peerButton, teacherButton);

        // Wrap the content with the particle effect.
        StackPane root = addParticleEffect(roleSelectionLayout);
        // (No Sign Up button in the initial "Select your role" scene.)
        mainScene = new Scene(root, 800, 600);
        primaryStage.setTitle("EQUILEARN");
        primaryStage.setScene(mainScene);
        primaryStage.show();
    }

    /**
     * Displays a student login options scene.
     * (This scene is one of the login scenes that will now include a dynamic Sign Up button.)
     */
    private void showStudentLoginOptions() {
        pushCurrentRoot();

        Font dyslexicFont = FontUtil.loadDyslexicFont();
        VBox loginOptionsLayout = new VBox(20);
        loginOptionsLayout.setAlignment(Pos.CENTER);
        loginOptionsLayout.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        Background bg = getBackground("bg2.jpg");
        if (bg != null) {
            loginOptionsLayout.setBackground(bg);
        }

        Label loginOptionsLabel = new Label("Select Login Option");
        loginOptionsLabel.setFont(dyslexicFont);
        loginOptionsLabel.setStyle("-fx-text-fill: #333333;");

        Button speechToTextButton = new Button("Speech to Text Authentication");
        Button dyslexicButton = new Button("Dyslexic Student Authentication");
        Button conventionalButton = new Button("Conventional Username & Password");

        speechToTextButton.setFont(dyslexicFont);
        speechToTextButton.setStyle("-fx-text-fill: #333333;");
        dyslexicButton.setFont(dyslexicFont);
        dyslexicButton.setStyle("-fx-text-fill: #333333;");
        conventionalButton.setFont(dyslexicFont);
        conventionalButton.setStyle("-fx-text-fill: #333333;");

        speechToTextButton.setOnAction(e -> showSpeechToTextScene());
        dyslexicButton.setOnAction(e -> showDyslexicLoginScene());
        conventionalButton.setOnAction(e -> showLoginScene("Student"));

        loginOptionsLayout.getChildren().addAll(loginOptionsLabel, speechToTextButton, dyslexicButton, conventionalButton);

        StackPane root = addParticleEffect(loginOptionsLayout);
        // Add Back button at top left.
        root.getChildren().add(createBackButton());
        // Add dynamic Sign Up button at top right (for Student sign up).
        Button signUp = createSignUpButton("Student");
        StackPane.setAlignment(signUp, Pos.TOP_RIGHT);
        StackPane.setMargin(signUp, new Insets(10));
        root.getChildren().add(signUp);
        mainScene.setRoot(root);
    }

    /**
     * Displays a Speech to Text login scene (student-related) with a dynamic Sign Up button.
     */
    private void showSpeechToTextScene() {
        pushCurrentRoot();

        VBox layout = new VBox(20);
        layout.setAlignment(Pos.CENTER);
        layout.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        Background bg = getBackground("bg5.jpg");
        if (bg != null) {
            layout.setBackground(bg);
        }
        Label label = new Label("Speech to Text Authentication will be here.");
        label.setStyle("-fx-text-fill: #333333;");
        layout.getChildren().add(label);

        StackPane root = addParticleEffect(layout);
        root.getChildren().add(createBackButton());
        // Add Sign Up button for Student.
        Button signUp = createSignUpButton("Student");
        StackPane.setAlignment(signUp, Pos.TOP_RIGHT);
        StackPane.setMargin(signUp, new Insets(10));
        root.getChildren().add(signUp);
        mainScene.setRoot(root);
    }

    /**
     * Displays a Dyslexic Student login scene with a dynamic Sign Up button.
     */
    private void showDyslexicLoginScene() {
        pushCurrentRoot();

        Font dyslexicFont = FontUtil.loadDyslexicFont();
        VBox dyslexicLoginLayout = new VBox(20);
        dyslexicLoginLayout.setAlignment(Pos.CENTER);
        dyslexicLoginLayout.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        Background bg = getBackground("bg6.jpg");
        if (bg != null) {
            dyslexicLoginLayout.setBackground(bg);
        }

        Label loginLabel = new Label("Dyslexic Student Login");
        loginLabel.setFont(dyslexicFont);
        loginLabel.setStyle("-fx-text-fill: #333333;");

        Label usernameLabel = new Label("Username:");
        usernameLabel.setFont(dyslexicFont);
        usernameLabel.setStyle("-fx-text-fill: #333333;");
        TextField usernameField = new TextField();
        usernameField.setPromptText("Enter your username");
        usernameField.setMaxWidth(200);
        usernameField.setStyle("-fx-font-size: 18px; -fx-pref-height: 40px;");

        Label question1Label = new Label("What is the name of your first pet?");
        question1Label.setFont(dyslexicFont);
        question1Label.setStyle("-fx-text-fill: #333333;");
        TextField answer1Field = new TextField();
        answer1Field.setPromptText("Enter your answer");
        answer1Field.setMaxWidth(200);
        answer1Field.setStyle("-fx-font-size: 18px; -fx-pref-height: 40px;");

        Label question2Label = new Label("What is your favorite color?");
        question2Label.setFont(dyslexicFont);
        question2Label.setStyle("-fx-text-fill: #333333;");
        TextField answer2Field = new TextField();
        answer2Field.setPromptText("Enter your answer");
        answer2Field.setMaxWidth(200);
        answer2Field.setStyle("-fx-font-size: 18px; -fx-pref-height: 40px;");

        Label question3Label = new Label("What is your mother's maiden name?");
        question3Label.setFont(dyslexicFont);
        question3Label.setStyle("-fx-text-fill: #333333;");
        TextField answer3Field = new TextField();
        answer3Field.setPromptText("Enter your answer");
        answer3Field.setMaxWidth(200);
        answer3Field.setStyle("-fx-font-size: 18px; -fx-pref-height: 40px;");

        Button submitButton = new Button("Submit");
        submitButton.setFont(dyslexicFont);
        submitButton.setStyle("-fx-text-fill: #333333;");
        submitButton.setOnAction(e -> {
            System.out.println("Username: " + usernameField.getText());
            System.out.println("Answer 1: " + answer1Field.getText());
            System.out.println("Answer 2: " + answer2Field.getText());
            System.out.println("Answer 3: " + answer3Field.getText());
        });

        dyslexicLoginLayout.getChildren().addAll(
                loginLabel, usernameLabel, usernameField,
                question1Label, answer1Field,
                question2Label, answer2Field,
                question3Label, answer3Field,
                submitButton
        );

        StackPane root = addParticleEffect(dyslexicLoginLayout);
        root.getChildren().add(createBackButton());
        // Add Sign Up button for Student.
        Button signUp = createSignUpButton("Student");
        StackPane.setAlignment(signUp, Pos.TOP_RIGHT);
        StackPane.setMargin(signUp, new Insets(10));
        root.getChildren().add(signUp);
        mainScene.setRoot(root);
    }

    /**
     * Displays a login scene for the given role (Peer, Teacher, or Student)
     * with Username/Password fields and a dynamic Sign Up button.
     */
    private void showLoginScene(String role) {
        pushCurrentRoot();

        Font dyslexicFont = FontUtil.loadDyslexicFont();
        VBox loginLayout = new VBox(20);
        loginLayout.setAlignment(Pos.CENTER);
        loginLayout.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        Background bg = getBackground("bg7.jpg");
        if (bg != null) {
            loginLayout.setBackground(bg);
        }

        Label loginLabel = new Label("Login as " + role);
        loginLabel.setFont(dyslexicFont);
        loginLabel.setStyle("-fx-text-fill: #333333;");

        Label usernameLabel = new Label("Username:");
        usernameLabel.setFont(dyslexicFont);
        usernameLabel.setStyle("-fx-text-fill: #333333;");
        TextField usernameField = new TextField();
        usernameField.setMaxWidth(200);
        usernameField.setStyle("-fx-font-size: 18px; -fx-pref-height: 40px;");

        Label passwordLabel = new Label("Password:");
        passwordLabel.setFont(dyslexicFont);
        passwordLabel.setStyle("-fx-text-fill: #333333;");
        PasswordField passwordField = new PasswordField();
        passwordField.setMaxWidth(200);
        passwordField.setStyle("-fx-font-size: 18px; -fx-pref-height: 40px;");

        CheckBox showPasswordCheckBox = new CheckBox("Show Password");
        showPasswordCheckBox.setFont(dyslexicFont);
        showPasswordCheckBox.setStyle("-fx-text-fill: #333333;");

        showPasswordCheckBox.setOnAction(e -> {
            if (showPasswordCheckBox.isSelected()) {
                passwordField.setVisible(false);
                TextField visiblePasswordField = new TextField(passwordField.getText());
                visiblePasswordField.setMaxWidth(200);
                visiblePasswordField.setStyle("-fx-font-size: 18px; -fx-pref-height: 40px; -fx-text-fill: #333333;");
                loginLayout.getChildren().set(4, visiblePasswordField);
            } else {
                passwordField.setVisible(true);
                loginLayout.getChildren().set(4, passwordField);
            }
        });

        Button submitButton = new Button("Login");
        submitButton.setFont(dyslexicFont);
        submitButton.setStyle("-fx-text-fill: #333333;");

        loginLayout.getChildren().addAll(loginLabel, usernameLabel, usernameField, passwordLabel, passwordField, showPasswordCheckBox, submitButton);

        StackPane root = addParticleEffect(loginLayout);
        root.getChildren().add(createBackButton());
        // Add dynamic Sign Up button using the current role.
        Button signUp = createSignUpButton(role);
        StackPane.setAlignment(signUp, Pos.TOP_RIGHT);
        StackPane.setMargin(signUp, new Insets(10));
        root.getChildren().add(signUp);
        mainScene.setRoot(root);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
