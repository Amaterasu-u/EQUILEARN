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
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import javafx.util.Duration;
import javafx.scene.input.KeyCode;
import java.util.Objects;
import java.util.Stack;

public class myProject extends Application {

    private Stage primaryStage;
    private Scene mainScene;
    // Instead of storing full Scene objects, we store their root nodes.
    private Stack<Parent> rootStack = new Stack<>();


    private void pushCurrentRoot() {
        if (mainScene != null && mainScene.getRoot() != null) {
            rootStack.push(mainScene.getRoot());
        }
    }


    private void popCurrentRoot() {
        if (!rootStack.isEmpty()) {
            mainScene.setRoot(rootStack.pop());
        }
    }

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

    private Pane createPaperAirplaneParticlePane(double width, double height) {
        Pane pane = new Pane();
        pane.setPickOnBounds(false);

        // Load your paper airplane PNG from resources.
        Image paperAirplaneImage = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/particle.png")));

        // Emitter: spawn a new paper airplane every 300 milliseconds.
        Timeline emitterTimeline = new Timeline(new KeyFrame(Duration.seconds(1), event -> {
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

            ImageView particle = new ImageView(paperAirplaneImage);
            particle.setLayoutX(startX);
            particle.setLayoutY(startY);
            particle.setFitWidth(30);
            particle.setFitHeight(30);
            particle.setOpacity(1.0);
            double angle = Math.toDegrees(Math.atan2(startY - endY, endX - startX));
            particle.setRotate(angle);
            double durationSeconds = 10 + Math.random() * 10;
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
            particleTimeline.setOnFinished(e -> pane.getChildren().remove(particle));
            particleTimeline.play();
            pane.getChildren().add(particle);
        }));
        emitterTimeline.setCycleCount(Timeline.INDEFINITE);
        emitterTimeline.play();
        return pane;
    }


    private StackPane addParticleEffect(Node content) {
        StackPane root = new StackPane();
        root.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        root.getChildren().add(content);
        Pane paperAirplanePane = createPaperAirplaneParticlePane(800, 600);
        paperAirplanePane.prefWidthProperty().bind(root.widthProperty());
        paperAirplanePane.prefHeightProperty().bind(root.heightProperty());
        root.getChildren().add(paperAirplanePane);
        return root;
    }


    private Button createBackButton() {
        Button backButton = new Button("←");
        backButton.setStyle("-fx-font-size: 24px; -fx-background-color: transparent; -fx-text-fill: #333333;");
        backButton.setOnAction(e -> popCurrentRoot());
        StackPane.setAlignment(backButton, Pos.TOP_LEFT);
        StackPane.setMargin(backButton, new Insets(10));
        return backButton;
    }


    private Button createSignUpButton(String role) {
        Button signUpButton = new Button("Sign Up");
        signUpButton.setStyle("-fx-font-size: 18px; -fx-background-color: #eeeeee; -fx-border-color: #333333; -fx-border-width: 1px;");
        signUpButton.setFont(FontUtil.loadDyslexicFont());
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

    private void showTeacherDashboard() {
        pushCurrentRoot();
        Font dyslexicFont = FontUtil.loadDyslexicFont();

        // Main layout using BorderPane.
        BorderPane dashboard = new BorderPane();
        dashboard.setPadding(new Insets(20));

        // Set the background to bg3.ppg for teacher dashboard.
        Background bg = getBackground("bg3.jpg");
        if (bg != null) {
            dashboard.setBackground(bg);
        }

        // --- Top Bar: Using a BorderPane for proper left/center/right alignment ---
        BorderPane topBar = new BorderPane();
        topBar.setPadding(new Insets(10));

        // Top left: "Name" button (flush left) with light orange background.
        Button nameButton = new Button("Name");
        nameButton.setFont(dyslexicFont);
        nameButton.setStyle("-fx-background-color: peachpuff; -fx-text-fill: #333333; -fx-font-size: 14px;");
        topBar.setLeft(nameButton);

        // Top center: Welcome label (centered)
        Label welcomeLabel = new Label("Welcome user_name");
        welcomeLabel.setFont(dyslexicFont);
        welcomeLabel.setAlignment(Pos.CENTER);
        topBar.setCenter(welcomeLabel);

        // Top right: "Sign Up/Login" button (flush right) with pastel purple background.
        Button signUpLoginButton = new Button("Sign Up/Login");
        signUpLoginButton.setFont(dyslexicFont);
        signUpLoginButton.setStyle("-fx-background-color: lavender; -fx-text-fill: #333333; -fx-font-size: 14px;");
        signUpLoginButton.setOnAction(e -> showTeacherSignUp());
        topBar.setRight(signUpLoginButton);

        dashboard.setTop(topBar);

        // --- Center Content ---
        VBox centerContent = new VBox(30);
        centerContent.setAlignment(Pos.CENTER);

        // GridPane for 6 square buttons (light blue)
        GridPane grid6 = new GridPane();
        grid6.setHgap(20);
        grid6.setVgap(20);
        grid6.setAlignment(Pos.CENTER);

        String squareButtonStyle = "-fx-background-color: lightblue; -fx-text-fill: #333333; " +
                "-fx-font-size: 14px; -fx-border-color: #333333; -fx-border-width: 1px;";
        Button btn1 = new Button("Create Announcements");
        Button btn2 = new Button("Join Discussions");
        Button btn3 = new Button("Grade Assignments");
        Button btn4 = new Button("Upcoming Events");
        Button btn5 = new Button("Issue Certificate");
        Button btn6 = new Button("Review Feedback");

        // Set preferred sizes for square buttons
        btn1.setPrefSize(150, 150);
        btn2.setPrefSize(150, 150);
        btn3.setPrefSize(150, 150);
        btn4.setPrefSize(150, 150);
        btn5.setPrefSize(150, 150);
        btn6.setPrefSize(150, 150);

        // Apply style and font for each square button
        Button[] squareButtons = {btn1, btn2, btn3, btn4, btn5, btn6};
        for (Button btn : squareButtons) {
            btn.setStyle(squareButtonStyle);
            btn.setFont(dyslexicFont);
        }

        // Arrange the square buttons in 2 rows and 3 columns.
        grid6.add(btn1, 0, 0);
        grid6.add(btn2, 1, 0);
        grid6.add(btn3, 2, 0);
        grid6.add(btn4, 0, 1);
        grid6.add(btn5, 1, 1);
        grid6.add(btn6, 2, 1);

        // HBox for 3 circular buttons (light pink)
        HBox circleButtons = new HBox(20);
        circleButtons.setAlignment(Pos.CENTER);
        String circularButtonStyle = "-fx-background-color: lightpink; -fx-text-fill: #333333; " +
                "-fx-font-size: 14px; -fx-border-color: #333333; -fx-border-width: 1px; " +
                "-fx-background-radius: 50%; -fx-border-radius: 50%;";
        Button circBtn1 = new Button("Individualized Education Plans (IEPs)");
        Button circBtn2 = new Button("Extended Time for Assignments/Tests");
        Button circBtn3 = new Button("Scheduled Check-ins");

        // Set preferred sizes for circular buttons (ensure they are square)
        circBtn1.setPrefSize(120, 120);
        circBtn2.setPrefSize(120, 120);
        circBtn3.setPrefSize(120, 120);

        // Apply style and font for each circular button
        Button[] circularButtonsArr = {circBtn1, circBtn2, circBtn3};
        for (Button btn : circularButtonsArr) {
            btn.setStyle(circularButtonStyle);
            btn.setFont(dyslexicFont);
        }

        circleButtons.getChildren().addAll(circBtn1, circBtn2, circBtn3);

        // Add the grid and circular button row to the center content.
        centerContent.getChildren().addAll(grid6, circleButtons);
        dashboard.setCenter(centerContent);

        // Wrap the dashboard with the particle effect and add the back button.
        StackPane root = addParticleEffect(dashboard);
        root.getChildren().add(createBackButton());
        mainScene.setRoot(root);
    }
    private void showPeerDashboard() {
        pushCurrentRoot();
        Font dyslexicFont = FontUtil.loadDyslexicFont();

        // Main layout using BorderPane.
        BorderPane dashboard = new BorderPane();
        dashboard.setPadding(new Insets(20));

        // Set the background to bg3.ppg for teacher dashboard.
        Background bg = getBackground("bg3.jpg");
        if (bg != null) {
            dashboard.setBackground(bg);
        }

        // --- Top Bar: Using a BorderPane for proper left/center/right alignment ---
        BorderPane topBar = new BorderPane();
        topBar.setPadding(new Insets(10));

        // Top left: "Name" button (flush left) with light orange background.
        Button nameButton = new Button("Name");
        nameButton.setFont(dyslexicFont);
        nameButton.setStyle("-fx-background-color: peachpuff; -fx-text-fill: #333333; -fx-font-size: 14px;");
        topBar.setLeft(nameButton);

        // Top center: Welcome label (centered)
        Label welcomeLabel = new Label("Welcome user_name");
        welcomeLabel.setFont(dyslexicFont);
        welcomeLabel.setAlignment(Pos.CENTER);
        topBar.setCenter(welcomeLabel);

        // Top right: "Sign Up/Login" button (flush right) with pastel purple background.
        Button signUpLoginButton = new Button("Sign Up/Login");
        signUpLoginButton.setFont(dyslexicFont);
        signUpLoginButton.setStyle("-fx-background-color: lavender; -fx-text-fill: #333333; -fx-font-size: 14px;");
        signUpLoginButton.setOnAction(e -> showTeacherSignUp());
        topBar.setRight(signUpLoginButton);

        dashboard.setTop(topBar);

        // --- Center Content ---
        VBox centerContent = new VBox(30);
        centerContent.setAlignment(Pos.CENTER);

        // GridPane for 6 square buttons (light blue)
        GridPane grid6 = new GridPane();
        grid6.setHgap(20);
        grid6.setVgap(20);
        grid6.setAlignment(Pos.CENTER);

        String squareButtonStyle = "-fx-background-color: lightblue; -fx-text-fill: #333333; " +
                "-fx-font-size: 14px; -fx-border-color: #333333; -fx-border-width: 1px;";
        Button btn1 = new Button("Sign Language Practice");
        Button btn2 = new Button("Play online Games");
        Button btn3 = new Button("Group Project Collaboration");
        Button btn4 = new Button("Career Guide");
        Button btn5 = new Button("Homework Help");
        Button btn6 = new Button("PLay Instrument");

        // Set preferred sizes for square buttons
        btn1.setPrefSize(150, 150);
        btn2.setPrefSize(150, 150);
        btn3.setPrefSize(150, 150);
        btn4.setPrefSize(150, 150);
        btn5.setPrefSize(150, 150);
        btn6.setPrefSize(150, 150);

        // Apply style and font for each square button
        Button[] squareButtons = {btn1, btn2, btn3, btn4, btn5, btn6};
        for (Button btn : squareButtons) {
            btn.setStyle(squareButtonStyle);
            btn.setFont(dyslexicFont);
        }

        // Arrange the square buttons in 2 rows and 3 columns.
        grid6.add(btn1, 0, 0);
        grid6.add(btn2, 1, 0);
        grid6.add(btn3, 2, 0);
        grid6.add(btn4, 0, 1);
        grid6.add(btn5, 1, 1);
        grid6.add(btn6, 2, 1);

        // HBox for 3 circular buttons (light pink)
        HBox circleButtons = new HBox(20);
        circleButtons.setAlignment(Pos.CENTER);
        String circularButtonStyle = "-fx-background-color: lightpink; -fx-text-fill: #333333; " +
                "-fx-font-size: 14px; -fx-border-color: #333333; -fx-border-width: 1px; " +
                "-fx-background-radius: 50%; -fx-border-radius: 50%;";
        Button circBtn1 = new Button("Hand Writing practice");
        Button circBtn2 = new Button("Read Story Book");
        Button circBtn3 = new Button("Study Buddy");

        // Set preferred sizes for circular buttons (ensure they are square)
        circBtn1.setPrefSize(120, 120);
        circBtn2.setPrefSize(120, 120);
        circBtn3.setPrefSize(120, 120);

        // Apply style and font for each circular button
        Button[] circularButtonsArr = {circBtn1, circBtn2, circBtn3};
        for (Button btn : circularButtonsArr) {
            btn.setStyle(circularButtonStyle);
            btn.setFont(dyslexicFont);
        }

        circleButtons.getChildren().addAll(circBtn1, circBtn2, circBtn3);

        // Add the grid and circular button row to the center content.
        centerContent.getChildren().addAll(grid6, circleButtons);
        dashboard.setCenter(centerContent);

        // Wrap the dashboard with the particle effect and add the back button.
        StackPane root = addParticleEffect(dashboard);
        root.getChildren().add(createBackButton());
        mainScene.setRoot(root);
    }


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


    private void showStudentLoginOptions() {
        pushCurrentRoot();
        Font dyslexicFont = FontUtil.loadDyslexicFont();
        VBox layout = new VBox(20);
        layout.setAlignment(Pos.CENTER);
        layout.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        Background bg = getBackground("bg2.jpg");
        if (bg != null) {
            layout.setBackground(bg);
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
        layout.getChildren().addAll(loginOptionsLabel, speechToTextButton, dyslexicButton, conventionalButton);
        StackPane root = addParticleEffect(layout);
        root.getChildren().add(createBackButton());
        Button signUp = createSignUpButton("Student");
        StackPane.setAlignment(signUp, Pos.TOP_RIGHT);
        StackPane.setMargin(signUp, new Insets(10));
        root.getChildren().add(signUp);
        mainScene.setRoot(root);
    }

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
        Button signUp = createSignUpButton("Student");
        StackPane.setAlignment(signUp, Pos.TOP_RIGHT);
        StackPane.setMargin(signUp, new Insets(10));
        root.getChildren().add(signUp);
        mainScene.setRoot(root);
    }

    private void showDyslexicLoginScene() {
        pushCurrentRoot();
        Font dyslexicFont = FontUtil.loadDyslexicFont();
        VBox layout = new VBox(20);
        layout.setAlignment(Pos.CENTER);
        layout.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        Background bg = getBackground("bg6.jpg");
        if (bg != null) {
            layout.setBackground(bg);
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
        layout.getChildren().addAll(loginLabel, usernameLabel, usernameField, question1Label, answer1Field,
                question2Label, answer2Field, question3Label, answer3Field, submitButton);
        StackPane root = addParticleEffect(layout);
        root.getChildren().add(createBackButton());
        Button signUp = createSignUpButton("Student");
        StackPane.setAlignment(signUp, Pos.TOP_RIGHT);
        StackPane.setMargin(signUp, new Insets(10));
        root.getChildren().add(signUp);
        mainScene.setRoot(root);
    }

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
        mailField.setMaxWidth(250);
        usernameField.setMaxWidth(250);
        passwordField.setMaxWidth(250);
        confirmPasswordField.setMaxWidth(250);
        Button signUpButton = new Button("Sign Up");
        signUpButton.setFont(dyslexicFont);
        signUpButton.setOnAction(e -> {
            System.out.println("Peer Sign Up: " + mailField.getText() + ", " + usernameField.getText());
        });
        layout.getChildren().addAll(label, mailField, usernameField, passwordField, confirmPasswordField, signUpButton);
        StackPane root = addParticleEffect(layout);
        root.getChildren().add(createBackButton());
        mainScene.setRoot(root);
    }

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
        });
        layout.getChildren().addAll(label, mailField, usernameField, passwordField, confirmPasswordField, signUpButton);
        StackPane root = addParticleEffect(layout);
        root.getChildren().add(createBackButton());
        mainScene.setRoot(root);
    }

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
        submitButton.setOnAction(e -> {
            if (role.equalsIgnoreCase("Teacher")) {
                showTeacherDashboard();
            } else if (role.equalsIgnoreCase("Peer")) {
                showPeerDashboard();
            } else {
                System.out.println("Login for " + role + " not implemented yet.");
            }
        });



        loginLayout.getChildren().addAll(loginLabel, usernameLabel, usernameField, passwordLabel, passwordField, showPasswordCheckBox, submitButton);
        StackPane root = addParticleEffect(loginLayout);
        root.getChildren().add(createBackButton());
        Button signUp = createSignUpButton(role);
        StackPane.setAlignment(signUp, Pos.TOP_RIGHT);
        StackPane.setMargin(signUp, new Insets(10));
        root.getChildren().add(signUp);
        mainScene.setRoot(root);
    }

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        Image icon = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/icon.png")));
        primaryStage.getIcons().add(icon);
        Font dyslexicFont = Font.loadFont(getClass().getResourceAsStream("/fonts/FuzzyBubbles-Bold.ttf"), 14);
        if (dyslexicFont == null) {
            System.out.println("Dyslexic font not loaded, using default.");
            dyslexicFont = Font.font(14);
        }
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
        studentButton.setOnAction(e -> showStudentLoginOptions());
        peerButton.setOnAction(e -> showLoginScene("Peer"));
        teacherButton.setOnAction(e -> showLoginScene("Teacher"));
        roleSelectionLayout.getChildren().addAll(welcomeLabel, roleLabel, studentButton, peerButton, teacherButton);
        StackPane root = addParticleEffect(roleSelectionLayout);
        mainScene = new Scene(root, 800, 600);
        primaryStage.setTitle("EQUILEARN");
        primaryStage.setScene(mainScene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}


