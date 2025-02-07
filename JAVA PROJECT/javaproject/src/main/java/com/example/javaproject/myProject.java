package com.example.javaproject;

import javafx.animation.Animation;
import javafx.animation.TranslateTransition;
import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.Objects;

public class myProject extends Application {

    private Stage primaryStage;  // Main application window

    /**
     * Returns a Background that uses the background image from resources,
     * fills the entire container, and resizes automatically.
     * To change the background image for every scene, modify the path here.
     */
    private Background getBackground() {
        Image backgroundImage = null;
        try {
            // Ensure your background image is placed in src/main/resources/images/bg.jpg
            backgroundImage = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/bg.jpg")));
        } catch (Exception e) {
            System.out.println("Background image not found! Check the file path.");
            e.printStackTrace();
        }
        if (backgroundImage != null) {
            // BackgroundSize(width, height, widthAsPercentage, heightAsPercentage, contain, cover)
            // 'contain' is false and 'cover' is true so that the image covers the entire region.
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
     * Creates a simple particle effect animation overlay.
     *
     * @param width  The width for the particle pane.
     * @param height The height for the particle pane.
     * @return A Pane containing animated particles.
     */
    private Pane createParticlePane(double width, double height) {
        Pane particlePane = new Pane();
        particlePane.setPickOnBounds(false);  // Allow mouse events to pass through

        int particleCount = 50;  // Number of particles
        for (int i = 0; i < particleCount; i++) {
            // Create a small circle (particle) with a white fill and partial opacity
            Circle particle = new Circle(3, Color.WHITE);
            particle.setOpacity(0.7);

            // Set a random initial position within the specified width and height
            particle.setLayoutX(Math.random() * width);
            particle.setLayoutY(Math.random() * height);

            // Create a TranslateTransition for simple movement of the particle
            TranslateTransition tt = new TranslateTransition(Duration.seconds(5 + Math.random() * 5), particle);
            // Random movement offset in X and Y directions
            tt.setByX((Math.random() - 0.5) * 200);
            tt.setByY((Math.random() - 0.5) * 200);
            tt.setCycleCount(Animation.INDEFINITE);  // Run indefinitely
            tt.setAutoReverse(true);                // Reverse direction after reaching the end
            tt.play();  // Start the animation

            particlePane.getChildren().add(particle);
        }
        return particlePane;
    }

    /**
     * Wraps a content Node with a particle effect overlay using a StackPane.
     *
     * @param content The main content Node.
     * @return A StackPane containing the content and the particle effect.
     */
    private StackPane addParticleEffect(Node content) {
        StackPane root = new StackPane();
        root.getChildren().add(content);

        // Create a particle pane with an initial size of 800x600.
        // Its size is later bound to the root's size.
        Pane particlePane = createParticlePane(800, 600);
        // Bind the particle pane's preferred width and height to that of the root,
        // so the effect always covers the entire window.
        particlePane.prefWidthProperty().bind(root.widthProperty());
        particlePane.prefHeightProperty().bind(root.heightProperty());
        root.getChildren().add(particlePane);

        return root;
    }

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;

        // Set the window icon using an absolute path
        Image icon = new Image("F:\\JAVA PROJECT\\javaproject\\src\\main\\resources\\icon.png");
        primaryStage.getIcons().add(icon);

        // Load a dyslexic-friendly font (assuming FontUtil is implemented)
        Font dyslexicFont = FontUtil.loadDyslexicFont();

        // Create the main layout for role selection using a VBox
        VBox roleSelectionLayout = new VBox(20);
        roleSelectionLayout.setAlignment(Pos.CENTER);
        // Set the background image for this layout (change via getBackground() if needed)
        Background bg = getBackground();
        if (bg != null) {
            roleSelectionLayout.setBackground(bg);
        }

        // Create a welcome label with a custom font loaded from a file
        Label welcomeLabel = new Label("Welcome to your learning platform!");
        welcomeLabel.setFont(Font.loadFont("file:F:\\JAVA PROJECT\\javaproject\\src\\main\\resources\\FuzzyBubbles-Bold.ttf", 48));
        welcomeLabel.setStyle("-fx-text-fill: #333333;");

        // Create a label prompting the user to select their role
        Label roleLabel = new Label("Please select your role:");
        roleLabel.setFont(dyslexicFont);
        roleLabel.setStyle("-fx-text-fill: #333333;");

        // Create buttons for different roles
        Button studentButton = new Button("Student");
        Button peerButton = new Button("Peer");
        Button teacherButton = new Button("Teacher");

        // Set the font and text style for the buttons
        studentButton.setFont(dyslexicFont);
        studentButton.setStyle("-fx-text-fill: #333333;");
        peerButton.setFont(dyslexicFont);
        peerButton.setStyle("-fx-text-fill: #333333;");
        teacherButton.setFont(dyslexicFont);
        teacherButton.setStyle("-fx-text-fill: #333333;");

        // Set event handlers to switch scenes when buttons are clicked
        studentButton.setOnAction(e -> showStudentLoginOptions());
        peerButton.setOnAction(e -> showLoginScene("Peer"));
        teacherButton.setOnAction(e -> showLoginScene("Teacher"));

        // Add the labels and buttons to the role selection layout
        roleSelectionLayout.getChildren().addAll(welcomeLabel, roleLabel, studentButton, peerButton, teacherButton);

        // Wrap the role selection layout with a particle effect overlay using a StackPane
        StackPane root = addParticleEffect(roleSelectionLayout);

        // Create the scene with the combined layout and an initial size of 800x600 pixels.
        Scene roleSelectionScene = new Scene(root, 800, 600);
        primaryStage.setTitle("EQUILEARN");
        primaryStage.setScene(roleSelectionScene);
        primaryStage.show();
    }

    // --------------------- Scene Methods ---------------------

    /**
     * Shows the student login options scene.
     */
    private void showStudentLoginOptions() {
        Font dyslexicFont = FontUtil.loadDyslexicFont();

        VBox loginOptionsLayout = new VBox(20);
        loginOptionsLayout.setAlignment(Pos.CENTER);
        Background bg = getBackground();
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

        // Wrap this layout with the particle effect overlay
        StackPane root = addParticleEffect(loginOptionsLayout);
        Scene loginOptionsScene = new Scene(root, primaryStage.getWidth(), primaryStage.getHeight());
        primaryStage.setScene(loginOptionsScene);
    }

    /**
     * Shows the Speech-to-Text authentication scene.
     */
    private void showSpeechToTextScene() {
        VBox layout = new VBox(20);
        layout.setAlignment(Pos.CENTER);
        Background bg = getBackground();
        if (bg != null) {
            layout.setBackground(bg);
        }
        Label label = new Label("Speech to Text Authentication will be here.");
        label.setStyle("-fx-text-fill: #333333;");
        layout.getChildren().add(label);

        StackPane root = addParticleEffect(layout);
        Scene speechToTextScene = new Scene(root, primaryStage.getWidth(), primaryStage.getHeight());
        primaryStage.setScene(speechToTextScene);
    }

    /**
     * Shows the Dyslexic Student login scene.
     */
    private void showDyslexicLoginScene() {
        Font dyslexicFont = FontUtil.loadDyslexicFont();
        VBox dyslexicLoginLayout = new VBox(20);
        dyslexicLoginLayout.setAlignment(Pos.CENTER);
        Background bg = getBackground();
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
        usernameField.setMaxSize(200, 200);
        usernameField.setStyle("-fx-font-size: 18px; -fx-pref-height: 40px;");

        Label question1Label = new Label("What is the name of your first pet?");
        question1Label.setFont(dyslexicFont);
        question1Label.setStyle("-fx-text-fill: #333333;");
        TextField answer1Field = new TextField();
        answer1Field.setPromptText("Enter your answer");
        answer1Field.setMaxSize(200, 200);
        answer1Field.setStyle("-fx-font-size: 18px; -fx-pref-height: 40px;");

        Label question2Label = new Label("What is your favorite color?");
        question2Label.setFont(dyslexicFont);
        question2Label.setStyle("-fx-text-fill: #333333;");
        TextField answer2Field = new TextField();
        answer2Field.setPromptText("Enter your answer");
        answer2Field.setMaxSize(200, 200);
        answer2Field.setStyle("-fx-font-size: 18px; -fx-pref-height: 40px;");

        Label question3Label = new Label("What is your mother's maiden name?");
        question3Label.setFont(dyslexicFont);
        question3Label.setStyle("-fx-text-fill: #333333;");
        TextField answer3Field = new TextField();
        answer3Field.setPromptText("Enter your answer");
        answer3Field.setMaxSize(200, 200);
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
        Scene dyslexicLoginScene = new Scene(root, primaryStage.getWidth(), primaryStage.getHeight());
        primaryStage.setScene(dyslexicLoginScene);
    }

    /**
     * Shows a generic login scene based on the given role.
     *
     * @param role the role for which to display the login (e.g., "Peer" or "Teacher")
     */
    private void showLoginScene(String role) {
        Font dyslexicFont = FontUtil.loadDyslexicFont();
        VBox loginLayout = new VBox(20);
        loginLayout.setAlignment(Pos.CENTER);
        Background bg = getBackground();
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
        usernameField.setMaxSize(200, 200);
        usernameField.setStyle("-fx-font-size: 18px; -fx-pref-height: 40px;");

        Label passwordLabel = new Label("Password:");
        passwordLabel.setFont(dyslexicFont);
        passwordLabel.setStyle("-fx-text-fill: #333333;");
        PasswordField passwordField = new PasswordField();
        passwordField.setMaxSize(200, 200);
        passwordField.setStyle("-fx-font-size: 18px; -fx-pref-height: 40px;");

        CheckBox showPasswordCheckBox = new CheckBox("Show Password");
        showPasswordCheckBox.setFont(dyslexicFont);
        showPasswordCheckBox.setStyle("-fx-text-fill: #333333;");

        showPasswordCheckBox.setOnAction(e -> {
            if (showPasswordCheckBox.isSelected()) {
                passwordField.setVisible(false);
                TextField visiblePasswordField = new TextField(passwordField.getText());
                visiblePasswordField.setMaxSize(200, 40);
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
        Scene loginScene = new Scene(root, primaryStage.getWidth(), primaryStage.getHeight());
        primaryStage.setScene(loginScene);
    }

    public static void main(String[] args) {
        launch(args);  // Launch the JavaFX application
    }
}
