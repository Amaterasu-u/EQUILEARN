
package com.example.javaproject;
import com.example.javaproject.RoleSelectionScene;
import com.example.javaproject.SceneNavigator;
import com.example.javaproject.SpeechService;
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
    private SpeechService speechService; // Your SpeechService instance

    @Override
    public void start(Stage primaryStage) {
        // Set system properties early
        System.setProperty("AZURE_SUBSCRIPTION_KEY", "ETo9CsMHb5gwLiiBZmPRcQt9j6a2t9bjlHLhw7WgtNDDBBlKWawuJQQJ99BCAC3pKaRXJ3w3AAAYACOG72s2");
        System.setProperty("AZURE_SERVICE_REGION", "eastasia");

        // Updated resource path for the icon
        Image icon = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/icon.png")));
        primaryStage.getIcons().add(icon);

        // Load your font
        Font dyslexicFont = Font.loadFont(getClass().getResourceAsStream("/fonts/FuzzyBubbles-Bold.ttf"), 14);
        if (dyslexicFont == null) {
            System.out.println("Dyslexic font not loaded, using default.");
            dyslexicFont = Font.font(14);
        }

        // Create your SpeechService instance
        speechService = new SpeechService();

        // Create the main scene with an initial root.
        // It’s important to create a root that you can later replace.
        StackPane initialRoot = new StackPane();
        mainScene = new Scene(initialRoot, 800, 600);

        // Initialize your SceneNavigator BEFORE building the RoleSelectionScene.
        nav = new SceneNavigator(primaryStage, mainScene);

        // Now build the RoleSelectionScene and pass the non-null nav and speechService.
        Parent roleSelectionRoot = RoleSelectionScene.build(nav, dyslexicFont, speechService);

        // Set the new root into your SceneNavigator.
        nav.setRoot(roleSelectionRoot);

        primaryStage.setTitle("EQUILEARN");
        primaryStage.setScene(mainScene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}