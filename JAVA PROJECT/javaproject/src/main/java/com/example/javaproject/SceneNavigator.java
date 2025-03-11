package com.example.javaproject;

import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.util.Stack;

public class SceneNavigator {
    private Stage primaryStage;
    private Scene mainScene;
    private Stack<Parent> rootStack = new Stack<>();

    public SceneNavigator(Stage primaryStage, Scene mainScene) {
        this.primaryStage = primaryStage;
        this.mainScene = mainScene;
    }

    public void pushCurrentRoot() {
        if (mainScene != null && mainScene.getRoot() != null) {
            rootStack.push(mainScene.getRoot());
        }
    }

    public void popCurrentRoot() {
        if (!rootStack.isEmpty()) {
            mainScene.setRoot(rootStack.pop());
        }
    }

    public void navigateTo(Parent root) {
        pushCurrentRoot();
        mainScene.setRoot(root);
    }

    public void setRoot(Parent root) {
        mainScene.setRoot(root);
    }

    public Stage getPrimaryStage() {
        return primaryStage;
    }

    // Add the missing goBack() method
    public void goBack() {
        if (!rootStack.isEmpty()) {
            mainScene.setRoot(rootStack.pop());
        } else {
            System.out.println("No previous scene available");
        }
    }
}