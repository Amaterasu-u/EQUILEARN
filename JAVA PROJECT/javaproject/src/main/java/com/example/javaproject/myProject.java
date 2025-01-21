package com.example.javaproject;  // Package declaration: organizes the code into a namespace

import javafx.application.Application;  // Importing Application class to launch a JavaFX application
import javafx.scene.Scene;  // Importing Scene class to represent the visual content
import javafx.scene.control.*;  // Importing controls like Label, Button, etc.
import javafx.scene.layout.VBox;  // Importing VBox layout manager for arranging UI elements vertically
import javafx.scene.text.Font;  // Importing Font class for font styling
import javafx.stage.Stage;  // Importing Stage class to represent a window in the application

import java.io.FileInputStream;  // Importing FileInputStream to load external font files
import java.io.FileNotFoundException;  // Importing FileNotFoundException to handle errors in loading files

// Main class extending Application (a JavaFX base class) to build the UI
public class myProject extends Application {

    private Stage primaryStage;  // Stage object to represent the main window of the application

    // Overriding the start() method from the Application class to set up the initial UI
    @Override

    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;  // Storing reference to the main window (Stage)

        // Font loading with encapsulation: try to load a custom font, if failed, fallback to a default font
        Font dyslexicFont = FontUtil.loadDyslexicFont();


        // VBox layout: vertically arranges elements with a gap of 20px between them
        VBox roleSelectionLayout = new VBox(20);

        // Label displaying a welcome message
        Label welcomeLabel = new Label("Welcome to your learning platform!");
        welcomeLabel.setFont(Font.loadFont("file:F:\\JAVA PROJECT\\javaproject\\src\\main\\resources\\FuzzyBubbles-Bold.ttf", 48));  // Set custom font size
        welcomeLabel.setStyle("-fx-text-fill: #333333;");  // Styling label text color to dark gray

        // Label asking user to select their role
        Label roleLabel = new Label("Please select your role:");
        roleLabel.setFont(dyslexicFont);  // Set dyslexic-friendly font
        roleLabel.setStyle("-fx-text-fill: #333333;");  // Styling label text color

        // Buttons for different roles with custom fonts and styles
        Button studentButton = new Button("Student");
        Button peerButton = new Button("Peer");
        Button teacherButton = new Button("Teacher");

        studentButton.setFont(dyslexicFont);  // Setting the font for the student button
        studentButton.setStyle("-fx-text-fill: #333333;");  // Styling the button's text color
        peerButton.setFont(dyslexicFont);  // Setting font for peer button
        peerButton.setStyle("-fx-text-fill: #333333;");  // Styling the button's text color
        teacherButton.setFont(dyslexicFont);  // Setting font for teacher button
        teacherButton.setStyle("-fx-text-fill: #333333;");  // Styling the button's text color

        // Event handling: when buttons are clicked, respective login scenes will be shown
        studentButton.setOnAction(e -> showStudentLoginOptions());  // Show student login options
        peerButton.setOnAction(e -> showLoginScene("Peer"));  // Show peer login scene
        teacherButton.setOnAction(e -> showLoginScene("Teacher"));  // Show teacher login scene

        // Adding all elements (labels and buttons) to the VBox layout
        roleSelectionLayout.getChildren().addAll(welcomeLabel, roleLabel, studentButton, peerButton, teacherButton);
        roleSelectionLayout.setStyle("-fx-alignment: center; -fx-background-color: #96ADFC;");  // Center alignment and background color
        roleSelectionLayout.setSpacing(30);  // Setting spacing between elements

        // Creating the scene with the layout and the size of the primary stage
        Scene roleSelectionScene = new Scene(roleSelectionLayout, primaryStage.getWidth(), primaryStage.getHeight());
        primaryStage.setTitle("Learning Platform");  // Setting window title
        primaryStage.setScene(roleSelectionScene);  // Setting the scene for the primary stage
        primaryStage.show();  // Displaying the primary stage
    }

    // Method to show the student login options
    private void showStudentLoginOptions() {
        Font dyslexicFont = FontUtil.loadDyslexicFont();

        // Creating the layout for the login options scene
        VBox loginOptionsLayout = new VBox(20);
        Label loginOptionsLabel = new Label("Select Login Option");
        loginOptionsLabel.setFont(dyslexicFont);  // Set font for the label
        loginOptionsLabel.setStyle("-fx-text-fill: #333333;");

        // Buttons for different login methods
        Button speechToTextButton = new Button("Speech to Text Authentication");
        Button dyslexicButton = new Button("Dyslexic Student Authentication");
        Button conventionalButton = new Button("Conventional Username & Password");

        speechToTextButton.setFont(dyslexicFont);  // Set font for speech to text button
        speechToTextButton.setStyle("-fx-text-fill: #333333;");
        dyslexicButton.setFont(dyslexicFont);  // Set font for dyslexic button
        dyslexicButton.setStyle("-fx-text-fill: #333333;");
        conventionalButton.setFont(dyslexicFont);  // Set font for conventional button
        conventionalButton.setStyle("-fx-text-fill: #333333;");

        // Event handling: when buttons are clicked, respective login scenes will be shown
        speechToTextButton.setOnAction(e -> showSpeechToTextScene());  // Show speech-to-text login
        dyslexicButton.setOnAction(e -> showDyslexicLoginScene());  // Show dyslexic student login
        conventionalButton.setOnAction(e -> showLoginScene("Student"));  // Show conventional login

        // Adding elements to the VBox layout
        loginOptionsLayout.getChildren().addAll(loginOptionsLabel, speechToTextButton, dyslexicButton, conventionalButton);
        loginOptionsLayout.setStyle("-fx-alignment: center; -fx-background-color: #96ADFC;");
        loginOptionsLayout.setSpacing(30);

        // Creating the scene for login options with dynamic size
        Scene loginOptionsScene = new Scene(loginOptionsLayout, primaryStage.getWidth(), primaryStage.getHeight());
        primaryStage.setScene(loginOptionsScene);  // Set the login options scene
    }

    // Method to show the Speech to Text authentication scene
    private void showSpeechToTextScene() {
        Label label = new Label("Speech to Text Authentication will be here.");
        label.setStyle("-fx-text-fill: #333333;");
        VBox layout = new VBox(20);
        layout.getChildren().add(label);  // Add label to layout
        layout.setStyle("-fx-alignment: center; -fx-background-color: #96ADFC;");
        Scene speechToTextScene = new Scene(layout, primaryStage.getWidth(), primaryStage.getHeight());  // Dynamic size
        primaryStage.setScene(speechToTextScene);  // Set the speech-to-text scene
    }

    // Method to show the Dyslexic Student authentication scene

    private void showDyslexicLoginScene() {
        Font dyslexicFont = FontUtil.loadDyslexicFont();
        // Creating layout for the dyslexic login scene
        VBox dyslexicLoginLayout = new VBox(20);

        // Label for the login page
        Label loginLabel = new Label("Dyslexic Student Login");
        loginLabel.setFont(dyslexicFont);
        loginLabel.setStyle("-fx-text-fill: #333333;");

        // Username field
        Label usernameLabel = new Label("Username:");
        usernameLabel.setFont(dyslexicFont);
        usernameLabel.setStyle("-fx-text-fill: #333333;");
        TextField usernameField = new TextField();
        usernameField.setPromptText("Enter your username");
        //usernameField.setMaxWidth(200);
        // usernameField.setMaxSize(200,200);
        // Set the maximum size
        usernameField.setMaxSize(200, 200);

// Increase the height using CSS/
        usernameField.setStyle("-fx-font-size: 18px; -fx-pref-height: 40px;");


        // Personal questions
        Label question1Label = new Label("What is the name of your first pet?");
        question1Label.setFont(dyslexicFont);
        question1Label.setStyle("-fx-text-fill: #333333;");
        TextField answer1Field = new TextField();
        // Set the maximum size
        answer1Field.setMaxSize(200, 200);

// Increase the height using CSS/
        answer1Field.setStyle("-fx-font-size: 18px; -fx-pref-height: 40px;");

        Label question2Label = new Label("What is your favorite color?");
        question2Label.setFont(dyslexicFont);
        question2Label.setStyle("-fx-text-fill: #333333;");
        TextField answer2Field = new TextField();
        answer2Field.setPromptText("Enter your answer");
        // Set the maximum size
        answer2Field.setMaxSize(200, 200);

// Increase the height using CSS/
        answer2Field.setStyle("-fx-font-size: 18px; -fx-pref-height: 40px;");

        Label question3Label = new Label("What is your mother's maiden name?");
        question3Label.setFont(dyslexicFont);
        question3Label.setStyle("-fx-text-fill: #333333;");
        TextField answer3Field = new TextField();
        // Set the maximum size
        answer3Field.setMaxSize(200, 200);

// Increase the height using CSS/
        answer3Field.setStyle("-fx-font-size: 18px; -fx-pref-height: 40px;");

        // Submit button
        Button submitButton = new Button("Submit");
        submitButton.setFont(dyslexicFont);
        submitButton.setStyle("-fx-text-fill: #333333;");
        submitButton.setOnAction(e -> {
            // For now, just print the entered details to the console
            System.out.println("Username: " + usernameField.getText());
            System.out.println("Answer 1: " + answer1Field.getText());
            System.out.println("Answer 2: " + answer2Field.getText());
            System.out.println("Answer 3: " + answer3Field.getText());
            // TODO: Validate the answers with the database
        });

        // Add all elements to the layout
        dyslexicLoginLayout.getChildren().addAll(
                loginLabel, usernameLabel, usernameField,
                question1Label, answer1Field,
                question2Label, answer2Field,
                question3Label, answer3Field,
                submitButton
        );
        dyslexicLoginLayout.setStyle("-fx-alignment: center; -fx-background-color: #96ADFC;");
        dyslexicLoginLayout.setSpacing(20);

        // Create the scene with dynamic dimensions
        Scene dyslexicLoginScene = new Scene(dyslexicLoginLayout, primaryStage.getWidth(), primaryStage.getHeight());
        primaryStage.setScene(dyslexicLoginScene); // Set the new scene
    }


    // Method to show a login scene based on the role passed as argument
    private void showLoginScene(String role) {
        Font dyslexicFont = FontUtil.loadDyslexicFont();

        // Creating layout for the login scene
        VBox loginLayout = new VBox(20);
        Label loginLabel = new Label("Login as " + role);
        loginLabel.setFont(dyslexicFont);  // Set font for login label
        loginLabel.setStyle("-fx-text-fill: #333333;");

        // Labels and fields for username and password
        Label usernameLabel = new Label("Username:");
        usernameLabel.setFont(dyslexicFont);
        usernameLabel.setStyle("-fx-text-fill: #333333;");
        TextField usernameField = new TextField();
        // Set the maximum size
        usernameField.setMaxSize(200, 200);

// Increase the height using CSS/
        usernameField.setStyle("-fx-font-size: 18px; -fx-pref-height: 40px;");

        Label passwordLabel = new Label("Password:");
        passwordLabel.setFont(dyslexicFont);
        passwordLabel.setStyle("-fx-text-fill: #333333;");
        PasswordField passwordField = new PasswordField();
        // Set the maximum size
        passwordField.setMaxSize(200, 200);

// Increase the height using CSS/
        passwordField.setStyle("-fx-font-size: 18px; -fx-pref-height: 40px;");

        // Checkbox to show or hide password
        CheckBox showPasswordCheckBox = new CheckBox("Show Password");
        showPasswordCheckBox.setFont(dyslexicFont);
        showPasswordCheckBox.setStyle("-fx-text-fill: #333333;");

        // Event handling for showing or hiding the password
        showPasswordCheckBox.setOnAction(e -> {
            if (showPasswordCheckBox.isSelected()) {
                passwordField.setVisible(false);  // Hide password field
                TextField visiblePasswordField = new TextField(passwordField.getText());
                //visiblePasswordField.setMaxWidth(800);  // Match width of visible password field with original
                visiblePasswordField.setMaxSize(200, 40);  // Ensure it has the same max size as the original
                visiblePasswordField.setStyle("-fx-font-size: 18px; -fx-pref-height: 40px;");
                visiblePasswordField.setPromptText("Enter your password");
                visiblePasswordField.setStyle("-fx-text-fill: #333333;");
                loginLayout.getChildren().set(4, visiblePasswordField);  // Replace password field with visible password field
            } else {
                passwordField.setVisible(true);  // Show the password field again
                loginLayout.getChildren().set(4, passwordField);  // Replace visible password field with password field
            }
        });

        // Button to submit the login credentials
        Button submitButton = new Button("Login");
        submitButton.setFont(dyslexicFont);
        submitButton.setStyle("-fx-text-fill: #333333;");

        // Adding all elements to layout
        loginLayout.getChildren().addAll(loginLabel, usernameLabel, usernameField, passwordLabel, passwordField, showPasswordCheckBox, submitButton);
        loginLayout.setStyle("-fx-alignment: center; -fx-background-color: #96ADFC;");
        loginLayout.setSpacing(20);

        // Creating the login scene
        Scene loginScene = new Scene(loginLayout, primaryStage.getWidth(), primaryStage.getHeight());
        primaryStage.setScene(loginScene);  // Set the login scene
    }

    // Main method to launch the application
    public static void main(String[] args) {
        launch(args);  // Launches the JavaFX application
    }


}

