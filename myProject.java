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

    @Override
    public void start(Stage primaryStage) {
        // Updated resource path for the icon
        Image icon = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/icon.png")));
        primaryStage.getIcons().add(icon);

        Font dyslexicFont = Font.loadFont(getClass().getResourceAsStream("/fonts/FuzzyBubbles-Bold.ttf"), 14);
        if (dyslexicFont == null) {
            System.out.println("Dyslexic font not loaded, using default.");
            dyslexicFont = Font.font(14);
        }
        // Create an initial dummy root for the Scene.
        StackPane initialRoot = UIHelper.addParticleEffect(new StackPane());
        mainScene = new Scene(initialRoot, 800, 600);
        nav = new SceneNavigator(primaryStage, mainScene);
        // Set the initial scene to RoleSegit clectionScene.
        Parent root = RoleSelectionScene.build(nav, dyslexicFont);
        nav.setRoot(root);
        primaryStage.setTitle("EQUILEARN");
        primaryStage.setScene(mainScene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
