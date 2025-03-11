package com.example.javaproject;

import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.Background;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.Shape;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class MindMappingScene {

    public static Parent build(SceneNavigator nav, Font dyslexicFont) {
        // Set up main pane with padding and background.
        BorderPane mainPane = new BorderPane();
        mainPane.setPadding(new Insets(20));
        Background bg = UIHelper.getBackground("bg17.jpg");
        if (bg != null) {
            mainPane.setBackground(bg);
        }

        // Derive larger fonts.
        Font bigFont = Font.font(dyslexicFont.getFamily(), dyslexicFont.getSize() + 6);
        Font titleFont = Font.font(dyslexicFont.getFamily(), FontWeight.BOLD, dyslexicFont.getSize() + 12);

        // Title at the top.
        Label titleLabel = new Label("EquiLearn: Empowering every learner with inclusive education");
        titleLabel.setFont(titleFont);
        titleLabel.setStyle("-fx-text-fill: #333333;");
        titleLabel.setAlignment(Pos.CENTER);
        mainPane.setTop(titleLabel);
        BorderPane.setAlignment(titleLabel, Pos.CENTER);

        // Pane where nodes will be added and dragged.
        Pane mindMapPane = new Pane();
        mindMapPane.setPrefSize(800, 600);
        mainPane.setCenter(mindMapPane);

        // Button to add a new node.
        Button addNodeButton = new Button("Add Node");
        addNodeButton.setFont(bigFont);
        addNodeButton.setStyle("-fx-background-radius: 15px;");
        addNodeButton.setPrefWidth(150);
        addNodeButton.setAlignment(Pos.CENTER);
        addNodeButton.setOnAction(e -> {
            // Create a new node as a StackPane.
            StackPane node = new StackPane();

            // Randomly select a shape type: 0=Circle, 1=Square, 2=Rectangle, 3=Oval.
            int shapeType = (int)(Math.random() * 4);
            Shape shape;
            switch (shapeType) {
                case 0: // Circle
                    shape = new Circle(80); // radius = 80
                    break;
                case 1: // Square
                    shape = new Rectangle(150, 150);
                    ((Rectangle)shape).setArcWidth(30);
                    ((Rectangle)shape).setArcHeight(30);
                    break;
                case 2: // Rectangle
                    shape = new Rectangle(200, 120);
                    ((Rectangle)shape).setArcWidth(20);
                    ((Rectangle)shape).setArcHeight(20);
                    break;
                case 3: // Oval
                    shape = new Ellipse(80, 50); // radii for oval
                    break;
                default:
                    shape = new Circle(80);
            }
            shape.setFill(Color.LIGHTYELLOW);
            shape.setStroke(Color.BLACK);

            // Create an editable TextField for node text.
            TextField textField = new TextField("New Node");
            textField.setFont(bigFont);
            textField.setMaxWidth(120);
            textField.setAlignment(Pos.CENTER);
            textField.setStyle("-fx-background-color: transparent; -fx-border-color: transparent;");

            // Add the shape and text to the node.
            node.getChildren().addAll(shape, textField);
            // Set a larger preferred size for the node.
            node.setPrefSize(220, 220);
            // Position the node at the center of the pane.
            node.setLayoutX(mindMapPane.getWidth() / 2 - 110);
            node.setLayoutY(mindMapPane.getHeight() / 2 - 110);
            // Enable dragging of the node.
            makeDraggable(node);
            // Add the node to the mind map pane.
            mindMapPane.getChildren().add(node);
        });

        // Bottom container for the Add Node button.
        VBox bottomBox = new VBox(addNodeButton);
        bottomBox.setAlignment(Pos.CENTER);
        bottomBox.setPadding(new Insets(10));
        mainPane.setBottom(bottomBox);

        // Wrap with particle effect and add a single back button.
        StackPane rootStack = UIHelper.addParticleEffect(mainPane);
        Node backButton = UIHelper.createBackButton(nav);
        StackPane.setAlignment(backButton, Pos.TOP_LEFT);
        StackPane.setMargin(backButton, new Insets(10, 0, 0, 10));
        rootStack.getChildren().add(backButton);

        return rootStack;
    }

    // Helper method to enable dragging for a node.
    private static void makeDraggable(Node node) {
        final Delta dragDelta = new Delta();
        node.setOnMousePressed(e -> {
            dragDelta.x = node.getLayoutX() - e.getSceneX();
            dragDelta.y = node.getLayoutY() - e.getSceneY();
            node.setCursor(Cursor.MOVE);
        });
        node.setOnMouseReleased(e -> node.setCursor(Cursor.HAND));
        node.setOnMouseDragged(e -> {
            node.setLayoutX(e.getSceneX() + dragDelta.x);
            node.setLayoutY(e.getSceneY() + dragDelta.y);
        });
        node.setOnMouseEntered(e -> {
            if (!e.isPrimaryButtonDown()) {
                node.setCursor(Cursor.HAND);
            }
        });
        node.setOnMouseExited(e -> {
            if (!e.isPrimaryButtonDown()) {
                node.setCursor(Cursor.DEFAULT);
            }
        });
    }

    // Helper class to store drag offset.
    private static class Delta {
        double x, y;
    }
}
