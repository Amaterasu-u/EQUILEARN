package com.example.javaproject;

import javafx.embed.swing.SwingFXUtils;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.SnapshotParameters;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.*;
import javafx.scene.image.WritableImage;
import javafx.scene.image.Image;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.DirectoryChooser;
import javafx.stage.FileChooser;
import javafx.stage.FileChooser.ExtensionFilter;

import javax.imageio.ImageIO;
import java.io.File;
import java.io.IOException;
import java.util.Stack;

public class WhiteboardScene {
clear
    private static final int CANVAS_WIDTH = 800;
    private static final int CANVAS_HEIGHT = 600;

    // Stacks to hold canvas snapshots for undo/redo.
    private static Stack<WritableImage> undoStack = new Stack<>();
    private static Stack<WritableImage> redoStack = new Stack<>();

    public static Parent build(SceneNavigator nav, Font dyslexicFont,
                               String projectName, String projectPass,
                               boolean isNewProject) {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(20));

        // Use bg9 (or any desired background)
        Background bg = UIHelper.getBackground("bg9.jpg");
        if (bg != null) {
            root.setBackground(bg);
        }

        // ----- Top Bar -----
        HBox topBar = new HBox(10);
        topBar.setPadding(new Insets(10));
        topBar.setAlignment(Pos.CENTER_LEFT);

        // Color picker and brush size slider
        Label colorLabel = new Label("Color:");
        colorLabel.setFont(dyslexicFont);
        ColorPicker colorPicker = new ColorPicker(Color.BLACK);

        // Eraser toggle button
        ToggleButton eraserToggle = new ToggleButton("Eraser");
        eraserToggle.setFont(dyslexicFont);

        Label sizeLabel = new Label("Brush Size:");
        sizeLabel.setFont(dyslexicFont);
        Slider sizeSlider = new Slider(1, 20, 3);
        sizeSlider.setShowTickMarks(true);
        sizeSlider.setShowTickLabels(true);

        // Undo and Redo buttons
        Button undoButton = new Button("Undo");
        undoButton.setFont(dyslexicFont);
        Button redoButton = new Button("Redo");
        redoButton.setFont(dyslexicFont);

        // Save to Files button (changed from "Export JPG")
        Button saveToFilesButton = new Button("Save to Files");
        saveToFilesButton.setFont(dyslexicFont);

        // Spacer to push the submit button to the right
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Submit button (Create Project / Save Changes)
        Button submitButton = new Button(isNewProject ? "Create Project" : "Save Changes");
        submitButton.setFont(dyslexicFont);

        topBar.getChildren().addAll(colorLabel, colorPicker, eraserToggle, sizeLabel, sizeSlider,
                undoButton, redoButton, saveToFilesButton, spacer, submitButton);
        root.setTop(topBar);

        // ----- Center: Canvas for drawing -----
        Canvas canvas = new Canvas(CANVAS_WIDTH, CANVAS_HEIGHT);
        GraphicsContext gc = canvas.getGraphicsContext2D();
        // Initialize canvas with white background
        gc.setFill(Color.WHITE);
        gc.fillRect(0, 0, CANVAS_WIDTH, CANVAS_HEIGHT);

        // If this is an existing project and file exists, load it.
        if (!isNewProject) {
            File existing = getProjectFile(projectName, projectPass);
            if (existing.exists()) {
                try {
                    Image loadedImg = new Image(existing.toURI().toString());
                    gc.drawImage(loadedImg, 0, 0);
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        }

        // ----- Mouse Events for Drawing & Undo/Redo -----
        canvas.setOnMousePressed(e -> {
            // Before drawing, capture the current state for undo.
            undoStack.push(captureSnapshot(canvas));
            // Clear the redo stack whenever a new stroke starts.
            redoStack.clear();

            gc.setLineWidth(sizeSlider.getValue());
            // Use white color if eraser is active; otherwise, use colorPicker value.
            if (eraserToggle.isSelected()) {
                gc.setStroke(Color.WHITE);
            } else {
                gc.setStroke(colorPicker.getValue());
            }
            gc.beginPath();
            gc.moveTo(e.getX(), e.getY());
            gc.stroke();
        });
        canvas.setOnMouseDragged(e -> {
            gc.lineTo(e.getX(), e.getY());
            gc.stroke();
        });
        canvas.setOnMouseReleased(e -> {
            gc.closePath();
        });

        // ----- Undo Button Action -----
        undoButton.setOnAction(e -> {
            if (!undoStack.isEmpty()) {
                // Save current state to redo stack
                redoStack.push(captureSnapshot(canvas));
                // Restore last state from undo stack
                WritableImage previousState = undoStack.pop();
                restoreSnapshot(canvas, previousState);
            }
        });

        // ----- Redo Button Action -----
        redoButton.setOnAction(e -> {
            if (!redoStack.isEmpty()) {
                // Save current state to undo stack
                undoStack.push(captureSnapshot(canvas));
                // Restore state from redo stack
                WritableImage nextState = redoStack.pop();
                restoreSnapshot(canvas, nextState);
            }
        });

        // ----- Save to Files Button Action -----
        saveToFilesButton.setOnAction(e -> {
            DirectoryChooser directoryChooser = new DirectoryChooser();
            directoryChooser.setTitle("Select Directory to Save JPG");
            File selectedDirectory = directoryChooser.showDialog(root.getScene().getWindow());
            if (selectedDirectory != null) {
                // Create the file name based on project name and password.
                String fileName = projectName + "_" + projectPass + ".jpg";
                File file = new File(selectedDirectory, fileName);
                saveCanvasToJPG(canvas, file);
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Saved");
                alert.setHeaderText(null);
                alert.setContentText("Whiteboard saved successfully to:\n" + file.getAbsolutePath());
                alert.showAndWait();
            }
        });

        // ----- Submit Button Action -----
        submitButton.setOnAction(e -> {
            // Save the current whiteboard to a file for future editing.
            saveCanvasToFile(canvas, projectName, projectPass);
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Saved");
            alert.setHeaderText(null);
            if (isNewProject) {
                alert.setContentText("New project has been created successfully!");
            } else {
                alert.setContentText("Changes have been saved successfully!");
            }
            alert.showAndWait();
        });

        // Wrap canvas in a StackPane for centering
        StackPane centerPane = new StackPane(canvas);
        centerPane.setAlignment(Pos.CENTER);
        root.setCenter(centerPane);

        // ----- Back Button -----
        StackPane stack = new StackPane(root);
        Node backButton = UIHelper.createBackButton(nav);
        StackPane.setAlignment(backButton, Pos.TOP_LEFT);
        StackPane.setMargin(backButton, new Insets(10));
        stack.getChildren().add(backButton);

        return stack;
    }

    /**
     * Captures and returns a snapshot of the current canvas state.
     */
    private static WritableImage captureSnapshot(Canvas canvas) {
        WritableImage snapshot = new WritableImage((int) canvas.getWidth(), (int) canvas.getHeight());
        SnapshotParameters params = new SnapshotParameters();
        params.setFill(Color.TRANSPARENT);
        canvas.snapshot(params, snapshot);
        return snapshot;
    }

    /**
     * Restores the canvas to the provided snapshot.
     */
    private static void restoreSnapshot(Canvas canvas, WritableImage snapshot) {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.setFill(Color.WHITE);
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());
        gc.drawImage(snapshot, 0, 0);
    }

    /**
     * Saves the current canvas drawing to a PNG file in the "whiteboards" directory.
     */
    private static void saveCanvasToFile(Canvas canvas, String projectName, String projectPass) {
        File dir = new File("whiteboards");
        if (!dir.exists()) {
            dir.mkdirs();
        }
        String fileName = projectName + "_" + projectPass + ".png";
        File file = new File(dir, fileName);

        WritableImage image = new WritableImage((int) canvas.getWidth(), (int) canvas.getHeight());
        canvas.snapshot(null, image);
        try {
            ImageIO.write(SwingFXUtils.fromFXImage(image, null), "png", file);
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    /**
     * Saves the current canvas drawing to a JPG file chosen by the user.
     */
    private static void saveCanvasToJPG(Canvas canvas, File file) {
        WritableImage image = new WritableImage((int) canvas.getWidth(), (int) canvas.getHeight());
        canvas.snapshot(null, image);
        try {
            // Write the image in JPG format
            ImageIO.write(SwingFXUtils.fromFXImage(image, null), "jpg", file);
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    /**
     * Returns the File object for an existing project image, or the location
     * where we would store a new one.
     */
    private static File getProjectFile(String projectName, String projectPass) {
        File dir = new File("whiteboards");
        if (!dir.exists()) {
            dir.mkdirs();
        }
        return new File(dir, projectName + "_" + projectPass + ".png");
    }
}
