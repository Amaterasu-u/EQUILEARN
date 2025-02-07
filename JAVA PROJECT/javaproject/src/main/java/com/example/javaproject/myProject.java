package com.example.javaproject;

import javafx.animation.Animation;
import javafx.animation.TranslateTransition;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.Objects;
import java.util.Stack;

public class myProject extends Application {

    private Stage primaryStage;
    private Stack<Scene> sceneStack = new Stack<>();

    private Background getBackground() {
        Image backgroundImage = null;
        try {
            backgroundImage = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/bg.jpg")));
        } catch (Exception e) {
            System.out.println("Background image not found! Check the file path.");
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

    private Pane createParticlePane(double width, double height) {
        Pane particlePane = new Pane();
        particlePane.setPickOnBounds(false);

        int particleCount = 50;
        for (int i = 0; i < particleCount; i++) {
            Circle particle = new Circle(3, Color.WHITE);
            particle.setOpacity(0.7);
            particle.setLayoutX(Math.random() * width);
            particle.setLayoutY(Math.random() * height);

            TranslateTransition tt = new TranslateTransition(Duration.seconds(5 + Math.random() * 5), particle);
            tt.setByX((Math.random() - 0.5) * 200);
            tt.setByY((Math.random() - 0.5) * 200);
            tt.setCycleCount(Animation.INDEFINITE);
            tt.setAutoReverse(true);
            tt.play();

            particlePane.getChildren().add(particle);
        }
        return particlePane;
    }

    private StackPane addParticleEffect(Node content) {
        StackPane root = new StackPane();
        root.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        root.getChildren().add(content);

        Pane particlePane = createParticlePane(800, 600);
        particlePane.prefWidthProperty().bind(root.widthProperty());
        particlePane.prefHeightProperty().bind(root.heightProperty());
        root.getChildren().add(particlePane);

        return root;
    }

    private void pushCurrentScene() {
        Scene currentScene = primaryStage.getScene();
        if (currentScene != null) {
            sceneStack.push(currentScene);
        }
    }

    private Button createBackButton() {
        Button backButton = new Button("←");
        backButton.setStyle("-fx-font-size: 24px; -fx-background-color: transparent; -fx-text-fill: #333333;");
        backButton.setOnAction(e -> {
            if (!sceneStack.isEmpty()) {
                Scene previousScene = sceneStack.pop();
                primaryStage.setScene(previousScene);
            }
        });
        StackPane.setAlignment(backButton, Pos.TOP_LEFT);
        StackPane.setMargin(backButton, new Insets(10));
        return backButton;
    }

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;

        Image icon = new Image("F:\\JAVA PROJECT\\javaproject\\src\\main\\resources\\icon.png");
        primaryStage.getIcons().add(icon);

        Font dyslexicFont = FontUtil.loadDyslexicFont();

        VBox roleSelectionLayout = new VBox(20);
        roleSelectionLayout.setAlignment(Pos.CENTER);
        roleSelectionLayout.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        Background bg = getBackground();
        if (bg != null) {
            roleSelectionLayout.setBackground(bg);
        }

        Label welcomeLabel = new Label("Welcome to your learning platform!");
        welcomeLabel.setFont(Font.loadFont("file:F:\\JAVA PROJECT\\javaproject\\src\\main\\resources\\FuzzyBubbles-Bold.ttf", 48));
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

        studentButton.setOnAction(e -> showStudentLoginOptions());
        peerButton.setOnAction(e -> showLoginScene("Peer"));
        teacherButton.setOnAction(e -> showLoginScene("Teacher"));

        roleSelectionLayout.getChildren().addAll(welcomeLabel, roleLabel, studentButton, peerButton, teacherButton);

        StackPane root = addParticleEffect(roleSelectionLayout);

        Scene roleSelectionScene = new Scene(root);
        primaryStage.setTitle("EQUILEARN");
        primaryStage.setScene(roleSelectionScene);
        primaryStage.setWidth(800);
        primaryStage.setHeight(600);
        primaryStage.show();
    }

    private void showStudentLoginOptions() {
        pushCurrentScene();

        Font dyslexicFont = FontUtil.loadDyslexicFont();
        VBox loginOptionsLayout = new VBox(20);
        loginOptionsLayout.setAlignment(Pos.CENTER);
        loginOptionsLayout.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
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

        StackPane root = addParticleEffect(loginOptionsLayout);
        root.getChildren().add(createBackButton());
        Scene loginOptionsScene = new Scene(root);
        primaryStage.setScene(loginOptionsScene);
    }

    private void showSpeechToTextScene() {
        pushCurrentScene();

        VBox layout = new VBox(20);
        layout.setAlignment(Pos.CENTER);
        layout.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        Background bg = getBackground();
        if (bg != null) {
            layout.setBackground(bg);
        }
        Label label = new Label("Speech to Text Authentication will be here.");
        label.setStyle("-fx-text-fill: #333333;");
        layout.getChildren().add(label);

        StackPane root = addParticleEffect(layout);
        root.getChildren().add(createBackButton());
        Scene speechToTextScene = new Scene(root);
        primaryStage.setScene(speechToTextScene);
    }

    private void showDyslexicLoginScene() {
        pushCurrentScene();

        Font dyslexicFont = FontUtil.loadDyslexicFont();
        VBox dyslexicLoginLayout = new VBox(20);
        dyslexicLoginLayout.setAlignment(Pos.CENTER);
        dyslexicLoginLayout.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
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
        root.getChildren().add(createBackButton());
        Scene dyslexicLoginScene = new Scene(root);
        primaryStage.setScene(dyslexicLoginScene);
    }

    private void showLoginScene(String role) {
        pushCurrentScene();

        Font dyslexicFont = FontUtil.loadDyslexicFont();
        VBox loginLayout = new VBox(20);
        loginLayout.setAlignment(Pos.CENTER);
        loginLayout.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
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
        root.getChildren().add(createBackButton());
        Scene loginScene = new Scene(root);
        primaryStage.setScene(loginScene);
    }

    public static void main(String[] args) {
        launch(args);
    }
}