package com.example.javaproject;

import javafx.application.Application;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.layout.StackPane;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import java.util.Objects;

public class myProject extends Application {

    private SceneNavigator nav;
    private Scene mainScene;
    private SpeechService speechService;

    @Override
    public void start(Stage primaryStage) {
        // Set system properties early.
        System.setProperty("AZURE_SUBSCRIPTION_KEY", "BqOQEMz3B30h6InCczWPeDb50cjA7pmJRlWgcRVTt1SveyrnBCw9JQQJ99BCACYeBjFXJ3w3AAAYACOGTOOW");
        System.setProperty("AZURE_SERVICE_REGION", "eastus");
        // Updated resource path for the icon.
        Image icon = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/icon.png")));
        primaryStage.getIcons().add(icon);

        // Load your font.
        Font dyslexicFont = Font.loadFont(getClass().getResourceAsStream("/fonts/FuzzyBubbles-Bold.ttf"), 14);
        if (dyslexicFont == null) {
            System.out.println("Dyslexic font not loaded, using default.");
            dyslexicFont = Font.font(14);
        }

        // Create your SpeechService instance.
        speechService = new SpeechService();

        // Create the main scene with an initial root.
        StackPane initialRoot = new StackPane();
        mainScene = new Scene(initialRoot, 800, 600);

        // Initialize your SceneNavigator BEFORE building the RoleSelectionScene.
        nav = new SceneNavigator(primaryStage, mainScene);

        // For example, we start with the Role Selection scene.
        Parent roleSelectionRoot = RoleSelectionScene.build(nav, dyslexicFont, speechService);
        nav.setRoot(roleSelectionRoot);

        primaryStage.setTitle("EQUILEARN");
        primaryStage.setScene(mainScene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
