package com.example.javaproject;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.input.Dragboard;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.FileChooser;
import javafx.util.Duration;

import java.awt.Desktop;
import java.io.File;
import java.io.IOException;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PeerDashboardScene {

    private static Button draggedButton = null;
    private static boolean darkMode = false;

    public static Parent build(SceneNavigator nav, Font dyslexicFont) {
        // ----- Main Dashboard Layout -----
        BorderPane dashboard = new BorderPane();
        dashboard.setPadding(new Insets(20));

        // Set background
        Background bg = UIHelper.getBackground("bg3.jpg");
        if (bg != null) {
            dashboard.setBackground(bg);
        }

        // Derive a bigger font for UI elements (except the back button)
        Font bigFont = Font.font(dyslexicFont.getFamily(), dyslexicFont.getSize() + 6);
        // Derive a big bold font for the top title
        Font titleFont = Font.font(dyslexicFont.getFamily(), FontWeight.BOLD, dyslexicFont.getSize() + 12);

        // --- Top Bar ---
        BorderPane topBar = new BorderPane();
        topBar.setPadding(new Insets(10));

        // LEFT: Digital clock
        Label clockLabel = new Label();
        clockLabel.setFont(bigFont);
        Timeline clockTimeline = new Timeline(new KeyFrame(Duration.seconds(1), event -> {
            clockLabel.setText(LocalTime.now().withNano(0).toString());
        }));
        clockTimeline.setCycleCount(Animation.INDEFINITE);
        clockTimeline.play();

        HBox clockContainer = new HBox(clockLabel);
        clockContainer.setAlignment(Pos.CENTER);
        clockContainer.setPadding(new Insets(5));
        clockContainer.setStyle("-fx-background-color: #E6E6FA; -fx-background-radius: 5; -fx-border-color: #D8BFD8; -fx-border-width: 1px; -fx-border-radius: 5;");

        VBox leftVBox = new VBox(10, clockContainer);
        leftVBox.setAlignment(Pos.CENTER_LEFT);
        topBar.setLeft(leftVBox);

        // CENTER: Big bold title
        Label titleLabel = new Label("                         EquiLearn: Empowering every learner with inclusive education");
        titleLabel.setFont(titleFont);
        titleLabel.setStyle("-fx-text-fill: #333333;");
        topBar.setCenter(titleLabel);
        BorderPane.setAlignment(titleLabel, Pos.CENTER);

        // RIGHT: Dark mode toggle, help, logout
        HBox rightControls = new HBox(10);
        rightControls.setAlignment(Pos.CENTER_RIGHT);

        ToggleButton darkModeToggle = new ToggleButton("Dark Mode");
        darkModeToggle.setFont(bigFont);
        darkModeToggle.setAlignment(Pos.CENTER);
        darkModeToggle.setOnAction(e -> toggleDarkMode(dashboard, darkModeToggle.isSelected()));

        Button helpButton = new Button("Help");
        helpButton.setFont(bigFont);
        helpButton.setAlignment(Pos.CENTER);
        helpButton.setOnAction(e -> {
            Alert helpAlert = new Alert(Alert.AlertType.INFORMATION);
            helpAlert.setTitle("Help");
            helpAlert.setHeaderText("Peer Dashboard Help");
            helpAlert.setContentText("Instructions:\n"
                    + "- Use the square and circular buttons to navigate functionalities.\n"
                    + "- Use the File Manager to add files, filter, sort, or clear the file list.\n"
                    + "- Toggle Dark Mode for a different visual style.\n"
                    + "- Drag and drop file buttons to reorder them.\n"
                    + "- Right-click a file button for options to rename or remove it.");
            helpAlert.showAndWait();
        });

        Button logoutButton = new Button("Logout");
        logoutButton.setFont(bigFont);
        logoutButton.setAlignment(Pos.CENTER);
        logoutButton.setStyle("-fx-background-color: lavender; -fx-text-fill: #333333; -fx-background-radius: 15px; -fx-font-size: " + bigFont.getSize() + "px;");
        logoutButton.setOnAction(e -> {
            SessionManager.clearSession();
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Logout");
            alert.setHeaderText(null);
            alert.setContentText("You have been logged out");
            alert.showAndWait();
            nav.pushCurrentRoot();
            nav.setRoot(LoginScene.build(nav, dyslexicFont, "Peer"));
        });

        rightControls.getChildren().addAll(darkModeToggle, helpButton, logoutButton);
        topBar.setRight(rightControls);
        dashboard.setTop(topBar);

        // --- Center Content: Square & Circular Buttons ---
        VBox centerContent = new VBox(30);
        centerContent.setAlignment(Pos.CENTER);

        // Grid of Square Buttons for various functionalities
        GridPane grid6 = new GridPane();
        grid6.setHgap(20);
        grid6.setVgap(20);
        grid6.setAlignment(Pos.CENTER);

        // Square button style: bigger font, center text, rounded corners
        String squareButtonStyle = "-fx-background-color: lightblue; -fx-text-fill: #333333; -fx-border-color: #333333; -fx-border-width: 1px;" +
                " -fx-font-size: " + bigFont.getSize() + "px; -fx-background-radius: 15px; -fx-border-radius: 15px;";

        Button btn1 = new Button("Sign Language Practice");
        btn1.setFont(bigFont);
        btn1.setAlignment(Pos.CENTER);
        btn1.setPrefSize(170, 170);
        btn1.setWrapText(true);
        btn1.setStyle(squareButtonStyle);
        addHoverEffect(btn1, squareButtonStyle);
        btn1.setOnAction(e -> {
            nav.pushCurrentRoot();
            nav.setRoot(SignLanguagePracticeScene.build(nav, dyslexicFont));
        });

        Button btn3 = new Button("Match with your Student");
        btn3.setFont(bigFont);
        btn3.setAlignment(Pos.CENTER);
        btn3.setPrefSize(170, 170);
        btn3.setWrapText(true);
        btn3.setStyle(squareButtonStyle);
        addHoverEffect(btn3, squareButtonStyle);
        btn3.setOnAction(e -> {
            nav.pushCurrentRoot();
            nav.setRoot(CompatibilityTestScene.build(nav, dyslexicFont));
        });

        Button btn4 = new Button("Career Guide");
        btn4.setFont(bigFont);
        btn4.setAlignment(Pos.CENTER);
        btn4.setPrefSize(170, 170);
        btn4.setWrapText(true);
        btn4.setStyle(squareButtonStyle);
        addHoverEffect(btn4, squareButtonStyle);
        btn4.setOnAction(e -> {
            nav.pushCurrentRoot();
            nav.setRoot(CareerGuideScene.build(nav, dyslexicFont));
        });

        Button btn6 = new Button("Play Instrument");
        btn6.setFont(bigFont);
        btn6.setAlignment(Pos.CENTER);
        btn6.setPrefSize(170, 170);
        btn6.setWrapText(true);
        btn6.setStyle(squareButtonStyle);
        addHoverEffect(btn6, squareButtonStyle);
        btn6.setOnAction(e -> {
            nav.pushCurrentRoot();
            nav.setRoot(InstrumentLearningScene.build(nav, dyslexicFont));
        });

        // Arrange the 4 buttons in a 2x2 grid
        grid6.add(btn1, 0, 0);
        grid6.add(btn3, 1, 0);
        grid6.add(btn4, 0, 1);
        grid6.add(btn6, 1, 1);

        // HBox of Circular Buttons for additional functionalities
        HBox circleButtons = new HBox(20);
        circleButtons.setAlignment(Pos.CENTER);

        // Circular button style: bigger font, center text, round shape
        String circularButtonStyle = "-fx-background-color: lightpink; -fx-text-fill: #333333; -fx-border-color: #333333;" +
                " -fx-border-width: 1px; -fx-background-radius: 50%; -fx-border-radius: 50%;" +
                " -fx-font-size: " + bigFont.getSize() + "px;";

        Button circBtn1 = new Button("Writing practice");
        circBtn1.setFont(bigFont);
        circBtn1.setAlignment(Pos.CENTER);
        circBtn1.setPrefSize(140, 140);
        circBtn1.setWrapText(true);
        circBtn1.setStyle(circularButtonStyle);
        addHoverEffect(circBtn1, circularButtonStyle);
        circBtn1.setOnAction(e -> {
            nav.pushCurrentRoot();
            nav.setRoot(HandWritingHelpScene.build(nav, dyslexicFont));
        });

        // Modified "Read Story Book" button: navigates to StoryBookScene
        Button circBtn2 = new Button("Read Story Book");
        circBtn2.setFont(bigFont);
        circBtn2.setAlignment(Pos.CENTER);
        circBtn2.setPrefSize(140, 140);
        circBtn2.setWrapText(true);
        circBtn2.setStyle(circularButtonStyle);
        addHoverEffect(circBtn2, circularButtonStyle);
        circBtn2.setOnAction(e -> {
            nav.pushCurrentRoot();
            nav.setRoot(StoryBookScene.build(nav, dyslexicFont));
        });

        Button circBtn3 = new Button("Studying Buddy");
        circBtn3.setFont(bigFont);
        circBtn3.setAlignment(Pos.CENTER);
        circBtn3.setPrefSize(140, 140);
        circBtn3.setWrapText(true);
        circBtn3.setStyle(circularButtonStyle);
        addHoverEffect(circBtn3, circularButtonStyle);
        circBtn3.setOnAction(e -> {
            nav.pushCurrentRoot();
            nav.setRoot(StudyBuddyScene.build(nav, dyslexicFont));
        });

        circleButtons.getChildren().addAll(circBtn1, circBtn2, circBtn3);

        centerContent.getChildren().addAll(grid6, circleButtons);
        dashboard.setCenter(centerContent);

        // Wrap with particle effect & add the single back button
        StackPane root = UIHelper.addParticleEffect(dashboard);
        Node backButton = UIHelper.createBackButton(nav);
        StackPane.setAlignment(backButton, Pos.TOP_LEFT);
        StackPane.setMargin(backButton, new Insets(10, 0, 0, 10));
        root.getChildren().add(backButton);

        // ----- File Manager Panel Setup (unchanged) -----
        VBox fileManagerPanel = new VBox(10);
        fileManagerPanel.setPadding(new Insets(10));
        fileManagerPanel.setPrefWidth(400);
        fileManagerPanel.setStyle("-fx-background-color: rgba(255,255,255,0.7); -fx-border-color: #333333;");
        fileManagerPanel.prefHeightProperty().bind(root.heightProperty().multiply(0.1));

        final boolean[] panelVisible = {false};
        fileManagerPanel.heightProperty().addListener((obs, oldH, newH) -> {
            if (!panelVisible[0]) {
                fileManagerPanel.setTranslateY(newH.doubleValue());
            }
        });

        Label fmTitle = new Label("Your Files");
        fmTitle.setFont(bigFont);
        fileManagerPanel.getChildren().add(fmTitle);

        TextField searchField = new TextField();
        searchField.setPromptText("Search files...");
        searchField.setFont(bigFont);
        fileManagerPanel.getChildren().add(searchField);

        HBox fileManagerButtons = new HBox(10);
        Button addFilesButton = new Button("ADD FILES");
        addFilesButton.setFont(bigFont);
        addFilesButton.setAlignment(Pos.CENTER);
        addFilesButton.setStyle("-fx-background-color: lightgreen; -fx-text-fill: #333333; -fx-background-radius: 15px;" +
                " -fx-font-size: " + bigFont.getSize() + "px;");
        addFilesButton.setPrefHeight(40);
        Button clearFilesButton = new Button("Clear Files");
        clearFilesButton.setFont(bigFont);
        clearFilesButton.setAlignment(Pos.CENTER);
        clearFilesButton.setStyle("-fx-background-color: tomato; -fx-text-fill: white; -fx-background-radius: 15px;" +
                " -fx-font-size: " + bigFont.getSize() + "px;");
        clearFilesButton.setPrefHeight(40);

        fileManagerButtons.getChildren().addAll(addFilesButton, clearFilesButton);
        fileManagerPanel.getChildren().add(fileManagerButtons);

        ComboBox<String> sortComboBox = new ComboBox<>();
        // Use CSS styling to set the font instead of setFont
        sortComboBox.setStyle("-fx-font: " + bigFont.getSize() + "px \"" + bigFont.getFamily() + "\";");
        sortComboBox.getItems().addAll("Sort by: Name Ascending", "Sort by: Name Descending");
        sortComboBox.setPromptText("Sort Files");
        fileManagerPanel.getChildren().add(sortComboBox);

        VBox pdfBox = new VBox(5);
        Label pdfLabel = new Label("PDF Files");
        pdfLabel.setFont(bigFont);
        pdfBox.getChildren().add(pdfLabel);

        VBox docBox = new VBox(5);
        Label docLabel = new Label("Doc Files");
        docLabel.setFont(bigFont);
        docBox.getChildren().add(docLabel);

        VBox imageBox = new VBox(5);
        Label imageLabel = new Label("Image Files");
        imageLabel.setFont(bigFont);
        imageBox.getChildren().add(imageLabel);

        VBox videoBox = new VBox(5);
        Label videoLabel = new Label("Video Files");
        videoLabel.setFont(bigFont);
        videoBox.getChildren().add(videoLabel);

        VBox fileListContainer = new VBox(10, pdfBox, docBox, imageBox, videoBox);
        ScrollPane scrollPane = new ScrollPane(fileListContainer);
        scrollPane.setFitToWidth(true);
        scrollPane.setPrefHeight(500);
        fileManagerPanel.getChildren().add(scrollPane);

        // Search filtering
        searchField.textProperty().addListener((obs, oldVal, newVal) -> {
            filterFileButtons(pdfBox, newVal);
            filterFileButtons(docBox, newVal);
            filterFileButtons(imageBox, newVal);
            filterFileButtons(videoBox, newVal);
        });

        // Add files
        addFilesButton.setOnAction(e -> {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Select File(s)");
            FileChooser.ExtensionFilter docFilter = new FileChooser.ExtensionFilter("Documents", "*.pdf", "*.doc", "*.docx");
            FileChooser.ExtensionFilter imageFilter = new FileChooser.ExtensionFilter("Images", "*.jpg", "*.jpeg", "*.png");
            FileChooser.ExtensionFilter videoFilter = new FileChooser.ExtensionFilter("Videos", "*.mp4");
            fileChooser.getExtensionFilters().addAll(docFilter, imageFilter, videoFilter);
            List<File> selectedFiles = fileChooser.showOpenMultipleDialog(root.getScene().getWindow());
            if (selectedFiles != null) {
                for (File file : selectedFiles) {
                    createFileButton(file, bigFont, pdfBox, docBox, imageBox, videoBox);
                }
                updateUserFilesPersistence();
            }
        });

        // Clear files
        clearFilesButton.setOnAction(e -> {
            clearFileButtons(pdfBox);
            clearFileButtons(docBox);
            clearFileButtons(imageBox);
            clearFileButtons(videoBox);
            updateUserFilesPersistence();
        });

        // Sort files
        sortComboBox.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                boolean ascending = newVal.contains("Ascending");
                sortFileButtons(pdfBox, ascending);
                sortFileButtons(docBox, ascending);
                sortFileButtons(imageBox, ascending);
                sortFileButtons(videoBox, ascending);
            }
        });

        // Toggle button to show/hide file manager
        Button fileManagerToggleButton = new Button("Files");
        fileManagerToggleButton.setFont(bigFont);
        fileManagerToggleButton.setAlignment(Pos.CENTER);
        fileManagerToggleButton.setStyle("-fx-background-color: lightcoral; -fx-text-fill: #333333; " +
                "-fx-background-radius: 50%; -fx-font-size: " + bigFont.getSize() + "px;");
        fileManagerToggleButton.setPrefSize(80, 80);
        StackPane.setAlignment(fileManagerToggleButton, Pos.BOTTOM_LEFT);
        StackPane.setMargin(fileManagerToggleButton, new Insets(10));

        fileManagerToggleButton.setOnAction(e -> {
            TranslateTransition transition = new TranslateTransition(Duration.millis(300), fileManagerPanel);
            double targetY;
            if (!panelVisible[0]) {
                targetY = 0;
                panelVisible[0] = true;
            } else {
                targetY = fileManagerPanel.getHeight();
                panelVisible[0] = false;
            }
            transition.setToY(targetY);
            transition.play();
        });

        StackPane.setAlignment(fileManagerPanel, Pos.BOTTOM_LEFT);
        StackPane.setMargin(fileManagerPanel, new Insets(80, 0, 10, 10));
        root.getChildren().addAll(fileManagerPanel, fileManagerToggleButton);

        return root;
    }

    // -------------------- Helper Methods --------------------

    private static void addHoverEffect(Button btn, String originalStyle) {
        btn.setOnMouseEntered(e -> btn.setStyle(originalStyle +
                " -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 10, 0, 0, 0);"));
        btn.setOnMouseExited(e -> btn.setStyle(originalStyle));
    }

    private static void createFileButton(File file, Font bigFont, VBox pdfBox, VBox docBox,
                                         VBox imageBox, VBox videoBox) {
        String fileName = file.getName();
        Button fileButton = new Button(fileName);
        fileButton.setFont(bigFont);
        fileButton.setStyle("-fx-background-color: white; -fx-text-fill: #333333; -fx-background-radius: 15px;" +
                " -fx-font-size: " + bigFont.getSize() + "px;");
        fileButton.setPrefWidth(120);
        fileButton.setWrapText(true);

        // Right-click context menu for rename/remove
        ContextMenu contextMenu = new ContextMenu();
        MenuItem renameItem = new MenuItem("Rename");
        renameItem.setOnAction(event -> {
            TextInputDialog dialog = new TextInputDialog(fileButton.getText());
            dialog.setTitle("Rename File");
            dialog.setHeaderText(null);
            dialog.setContentText("Enter new name:");
            Optional<String> result = dialog.showAndWait();
            result.ifPresent(newName -> fileButton.setText(newName));
        });
        MenuItem removeItem = new MenuItem("Remove");
        removeItem.setOnAction(event -> {
            ((VBox) fileButton.getParent()).getChildren().remove(fileButton);
            updateUserFilesPersistence();
        });
        contextMenu.getItems().addAll(renameItem, removeItem);
        fileButton.setOnContextMenuRequested(event ->
                contextMenu.show(fileButton, event.getScreenX(), event.getScreenY())
        );

        // Drag-and-drop reordering
        fileButton.setOnDragDetected(event -> {
            draggedButton = fileButton;
            Dragboard db = fileButton.startDragAndDrop(TransferMode.MOVE);
            db.setDragView(fileButton.snapshot(null, null));
            event.consume();
        });
        fileButton.setOnDragOver(event -> {
            if (draggedButton != null && draggedButton != fileButton) {
                event.acceptTransferModes(TransferMode.MOVE);
            }
            event.consume();
        });
        fileButton.setOnDragDropped(event -> {
            if (draggedButton != null) {
                VBox parent = (VBox) fileButton.getParent();
                int index = parent.getChildren().indexOf(fileButton);
                parent.getChildren().remove(draggedButton);
                parent.getChildren().add(index, draggedButton);
                event.setDropCompleted(true);
                draggedButton = null;
                updateUserFilesPersistence();
            } else {
                event.setDropCompleted(false);
            }
            event.consume();
        });

        // Clicking opens the file
        fileButton.setOnAction(e -> {
            try {
                Desktop.getDesktop().open(file);
            } catch (IOException ex) {
                ex.printStackTrace();
                Alert alert = new Alert(Alert.AlertType.ERROR, "Could not open file: " + ex.getMessage());
                alert.showAndWait();
            }
        });

        String lowerName = fileName.toLowerCase();
        if (lowerName.endsWith(".pdf")) {
            pdfBox.getChildren().add(fileButton);
        } else if (lowerName.endsWith(".doc") || lowerName.endsWith(".docx")) {
            docBox.getChildren().add(fileButton);
        } else if (lowerName.endsWith(".jpg") || lowerName.endsWith(".jpeg") || lowerName.endsWith(".png")) {
            imageBox.getChildren().add(fileButton);
        } else if (lowerName.endsWith(".mp4")) {
            videoBox.getChildren().add(fileButton);
        }
    }

    private static void clearFileButtons(VBox container) {
        if (container.getChildren().size() > 1) {
            container.getChildren().remove(1, container.getChildren().size());
        }
    }

    private static void filterFileButtons(VBox container, String query) {
        String lowerQuery = query.toLowerCase();
        for (int i = 1; i < container.getChildren().size(); i++) {
            if (container.getChildren().get(i) instanceof Button) {
                Button btn = (Button) container.getChildren().get(i);
                btn.setVisible(btn.getText().toLowerCase().contains(lowerQuery));
            }
        }
    }

    private static void sortFileButtons(VBox container, boolean ascending) {
        if (container.getChildren().size() <= 1) return;
        List<Button> buttons = new ArrayList<>();
        for (int i = 1; i < container.getChildren().size(); i++) {
            if (container.getChildren().get(i) instanceof Button) {
                buttons.add((Button) container.getChildren().get(i));
            }
        }
        List<Button> sortedButtons = mergeSortButtons(buttons, ascending);
        clearFileButtons(container);
        container.getChildren().addAll(sortedButtons);
    }

    private static List<Button> mergeSortButtons(List<Button> buttons, boolean ascending) {
        if (buttons.size() <= 1) {
            return buttons;
        }
        int mid = buttons.size() / 2;
        List<Button> left = mergeSortButtons(new ArrayList<>(buttons.subList(0, mid)), ascending);
        List<Button> right = mergeSortButtons(new ArrayList<>(buttons.subList(mid, buttons.size())), ascending);
        return merge(left, right, ascending);
    }

    private static List<Button> merge(List<Button> left, List<Button> right, boolean ascending) {
        List<Button> merged = new ArrayList<>();
        int i = 0, j = 0;
        while (i < left.size() && j < right.size()) {
            int cmp = left.get(i).getText().compareTo(right.get(j).getText());
            if (ascending) {
                if (cmp <= 0) {
                    merged.add(left.get(i++));
                } else {
                    merged.add(right.get(j++));
                }
            } else {
                if (cmp >= 0) {
                    merged.add(left.get(i++));
                } else {
                    merged.add(right.get(j++));
                }
            }
        }
        while (i < left.size()) {
            merged.add(left.get(i++));
        }
        while (j < right.size()) {
            merged.add(right.get(j++));
        }
        return merged;
    }

    private static void updateUserFilesPersistence() {
        System.out.println("User file information updated (stub).");
    }

    private static void toggleDarkMode(Parent root, boolean dark) {
        darkMode = dark;
        if (dark) {
            root.setStyle("-fx-background-color: #2b2b2b; -fx-text-fill: white;");
        } else {
            root.setStyle("");
        }
    }
}
