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

    public void setRoot(Parent root) {
        mainScene.setRoot(root);
    }
}
