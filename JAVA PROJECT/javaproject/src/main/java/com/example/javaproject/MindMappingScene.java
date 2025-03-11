package com.example.javaproject;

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
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class MindMappingScene {

    public static Parent build(SceneNavigator nav, Font dyslexicFont) {
        // Create main layout and set background to bg17
        BorderPane mainPane = new BorderPane();
        mainPane.setPadding(new Insets(20));
        Background bg = UIHelper.getBackground("bg17.jpg");
        if (bg != null) {
            mainPane.setBackground(bg);
        }

        // Derive a larger font for UI elements (except back button)
        Font bigFont = Font.font(dyslexicFont.getFamily(), dyslexicFont.getSize() + 6);
        // Derive a big bold font for the top title.
        Font titleFont = Font.font(dyslexicFont.getFamily(), FontWeight.BOLD, dyslexicFont.getSize() + 12);

        // Title at the top: change text to the new title, using titleFont and centered.
        Label titleLabel = new Label("EquiLearn: Empowering every learner with inclusive education");
        titleLabel.setFont(titleFont);
        titleLabel.setStyle("-fx-text-fill: #333333;");
        titleLabel.setAlignment(Pos.CENTER);
        mainPane.setTop(titleLabel);
        BorderPane.setAlignment(titleLabel, Pos.CENTER);

        // Create a pane where nodes can be added and dragged
        Pane mindMapPane = new Pane();
        mindMapPane.setPrefSize(800, 600);
        mainPane.setCenter(mindMapPane);

        // Button to add a new node: update font, alignment and rounded corners
        Button addNodeButton = new Button("Add Node");
        addNodeButton.setFont(bigFont);
        addNodeButton.setStyle("-fx-background-radius: 15px;");
        addNodeButton.setPrefWidth(150);
        addNodeButton.setAlignment(Pos.CENTER);
        addNodeButton.setOnAction(e -> {
            // Create a new node as a StackPane containing a Circle and an editable TextField.
            StackPane node = new StackPane();
            // Create the circular background
            Circle circle = new Circle(50); // radius of 50
            circle.setFill(Color.LIGHTYELLOW);
            circle.setStroke(Color.BLACK);
            // Create a TextField for the node's text
            TextField textField = new TextField("New Node");
            textField.setFont(bigFont);
            textField.setMaxWidth(80);
            textField.setAlignment(Pos.CENTER);
            // Remove background and border from TextField for a cleaner look
            textField.setStyle("-fx-background-color: transparent; -fx-border-color: transparent;");
            // Add circle and textField to the StackPane
            node.getChildren().addAll(circle, textField);
            // Set initial size for the node (optional)
            node.setPrefSize(100, 100);
            // Position the node at the center of the pane
            node.setLayoutX(mindMapPane.getWidth() / 2 - 50);
            node.setLayoutY(mindMapPane.getHeight() / 2 - 50);
            // Make the node draggable
            makeDraggable(node);
            // Add node to the mind map pane
            mindMapPane.getChildren().add(node);
        });

        // Bottom container for the Add Node button
        VBox bottomBox = new VBox(addNodeButton);
        bottomBox.setAlignment(Pos.CENTER);
        bottomBox.setPadding(new Insets(10));
        mainPane.setBottom(bottomBox);

        // Wrap with particle effect and add a single back button (unchanged)
        StackPane rootStack = UIHelper.addParticleEffect(mainPane);
        Node backButton = UIHelper.createBackButton(nav);
        StackPane.setAlignment(backButton, Pos.TOP_LEFT);
        StackPane.setMargin(backButton, new Insets(10, 0, 0, 10));
        rootStack.getChildren().add(backButton);

        return rootStack;
    }

    // Helper method to enable dragging for a node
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

    // Helper class to store drag offset
    private static class Delta {
        double x, y;
    }
}
