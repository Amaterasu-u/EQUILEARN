package com.example.javaproject;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.animation.TranslateTransition;
import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.control.DateCell;
import javafx.scene.input.Dragboard;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.FileChooser;
import javafx.util.Callback;
import javafx.util.Duration;
import java.awt.Desktop;
import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.zip.ZipEntry;

public class TeacherDashboardScene {

    private static Button draggedButton = null;
    private static boolean darkMode = false;
    // Notification label to display reminder notifications on the dashboard
    private static Label notificationLabel = new Label();
    private static ZipEntry bigFont;

    public static Parent build(SceneNavigator nav, Font dyslexicFont) {

        // Derive a bigger font for UI elements (for buttons, labels, etc.)
        Font bigFont = Font.font(dyslexicFont.getFamily(), dyslexicFont.getSize() + 6);
        // Derive a big bold font for the title
        Font titleFont = Font.font(dyslexicFont.getFamily(), FontWeight.BOLD, dyslexicFont.getSize() + 12);

        // ----- Main Dashboard Layout -----
        BorderPane dashboard = new BorderPane();
        dashboard.setPadding(new Insets(20));

        Background bg = UIHelper.getBackground("bg3.jpg");
        if (bg != null) {
            dashboard.setBackground(bg);
        }

        // --- Top Bar ---
        BorderPane topBar = new BorderPane();
        topBar.setPadding(new Insets(10));

        // Create a Label for the clock
        Label clockLabel = new Label();
        clockLabel.setFont(dyslexicFont);

// Create a Timeline that updates the clockLabel every second
        Timeline clockTimeline = new Timeline(new KeyFrame(Duration.seconds(1), event -> {
            clockLabel.setText(LocalTime.now().withNano(0).toString());
        }));
        clockTimeline.setCycleCount(Animation.INDEFINITE);
        clockTimeline.play();

// Wrap the clock label in a styled container and add to the left side of the top bar
        HBox leftBox = new HBox();
        leftBox.setPrefWidth(150); // Fixed width
        leftBox.setAlignment(Pos.CENTER_LEFT);
        leftBox.setPadding(new Insets(0, 0, 0, 80)); // Left padding

        HBox clockContainer = new HBox();
        clockContainer.setAlignment(Pos.CENTER);
        clockContainer.setPadding(new Insets(5));
        clockContainer.setStyle("-fx-background-color: #E6E6FA; "  // light purple background
                + "-fx-background-radius: 5; "                   // rounded corners
                + "-fx-border-color: #D8BFD8; "                  // light border for effect
                + "-fx-border-width: 1px; "
                + "-fx-border-radius: 5;");
        clockContainer.getChildren().add(clockLabel);
        leftBox.getChildren().add(clockContainer);
        topBar.setLeft(leftBox);


        // Right Side Controls: Dark Mode, Help, Logout
        HBox rightControls = new HBox(10);
        rightControls.setAlignment(Pos.CENTER_RIGHT);

        ToggleButton darkModeToggle = new ToggleButton("Dark Mode");
        darkModeToggle.setFont(bigFont);
        darkModeToggle.setOnAction(e -> toggleDarkMode(dashboard, darkModeToggle.isSelected()));

        Button helpButton = new Button("Help");
        helpButton.setFont(bigFont);
        helpButton.setOnAction(e -> {
            Alert helpAlert = new Alert(Alert.AlertType.INFORMATION);
            helpAlert.setTitle("Help");
            helpAlert.setHeaderText("Teacher Dashboard Help");
            helpAlert.setContentText("Instructions:\n"
                    + "- Use the square and circular buttons to navigate functionalities.\n"
                    + "- Use the File Manager to add files, filter them using the search field, sort them, or clear the list.\n"
                    + "- Toggle Dark Mode for a different visual style.\n"
                    + "- Drag and drop file buttons to reorder them.\n"
                    + "- Right-click a file button for options to rename or remove it.");
            helpAlert.showAndWait();
        });

        Button logoutButton = new Button("Logout");
        logoutButton.setFont(bigFont);
        logoutButton.setStyle("-fx-background-color: lavender; -fx-text-fill: #333333; -fx-font-size: " + bigFont.getSize() + "px;");
        logoutButton.setOnAction(e -> {
            SessionManager.clearSession();
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Logout");
            alert.setHeaderText(null);
            alert.setContentText("You have been logged out");
            alert.showAndWait();
            nav.pushCurrentRoot();
            nav.setRoot(LoginScene.build(nav, dyslexicFont, "Teacher"));
        });

        rightControls.getChildren().addAll(darkModeToggle, helpButton, logoutButton);
        topBar.setRight(rightControls);

        // --- Title Label: Big bold title at the top of the scene ---
        Label titleLabel = new Label("    EquiLearn: Empowering every learner with inclusive education");
        titleLabel.setFont(titleFont);
        titleLabel.setAlignment(Pos.CENTER);
        titleLabel.setMaxWidth(Double.MAX_VALUE);

        // Create a container for the title and the top bar.
        VBox topContainer = new VBox(10);
        topContainer.getChildren().addAll(titleLabel, topBar);
        topContainer.setAlignment(Pos.CENTER);
        dashboard.setTop(topContainer);

        // --- Center Content: Square & Circular Buttons ---
        VBox centerContent = new VBox(30);
        centerContent.setAlignment(Pos.CENTER);

        GridPane grid6 = new GridPane();
        grid6.setHgap(20);
        grid6.setVgap(20);
        grid6.setAlignment(Pos.CENTER);
        String squareButtonStyle = "-fx-background-color: lightblue; -fx-text-fill: #333333; " +
                "-fx-font-size: " + bigFont.getSize() + "px; -fx-border-color: #333333; -fx-border-width: 1px; " +
                "-fx-background-radius: 15px; -fx-border-radius: 15px;";
        // "Create Announcements" button now navigates to AnnouncementScene
        Button btn1 = new Button("Create Announcement");
        btn1.setOnAction(e -> {
            nav.pushCurrentRoot();
            nav.setRoot(AnnouncementScene.build(nav, dyslexicFont));
        });
        // "Give Assignments" button now navigates to AssignmentScene
        Button btn3 = new Button("Give Assignments");
        btn3.setOnAction(e -> {
            nav.pushCurrentRoot();
            nav.setRoot(AssignmentScene.build(nav, dyslexicFont));
        });
        // "Issue Certificate" button navigates to CertificateIssueScene
        Button btn5 = new Button("Issue Certificate");
        btn5.setOnAction(e -> {
            nav.pushCurrentRoot();
            nav.setRoot(CertificateIssueScene.build(nav, dyslexicFont));
        });
        Button btn6 = new Button("Class Preparation");
        btn6.setOnAction(e -> {
            nav.pushCurrentRoot();
            nav.setRoot(ClassPreparationScene.build(nav, dyslexicFont));
        });

        Button[] squareButtons = {btn1, btn3, btn5, btn6};
        for (Button btn : squareButtons) {
            btn.setStyle(squareButtonStyle);
            btn.setFont(bigFont);
            btn.setPrefSize(170, 170);
            btn.setWrapText(true);
            btn.setAlignment(Pos.CENTER);
            addHoverEffect(btn, squareButtonStyle);
        }
        // Arrange the 4 buttons in a 2x2 grid
        grid6.add(btn1, 0, 0);
        grid6.add(btn3, 1, 0);
        grid6.add(btn5, 0, 1);
        grid6.add(btn6, 1, 1);

        HBox circleButtons = new HBox(20);
        circleButtons.setAlignment(Pos.CENTER);
        String circularButtonStyle = "-fx-background-color: lightpink; -fx-text-fill: #333333; " +
                "-fx-font-size: " + bigFont.getSize() + "px; -fx-border-color: #333333; -fx-border-width: 1px; " +
                "-fx-background-radius: 50%; -fx-border-radius: 50%;";
        // Modified IEP button now navigates to the new Individualized Education Plan Wizard
        Button circBtn1 = new Button("Individualized Education Plans (IEPs)");
        circBtn1.setOnAction(e -> {
            nav.pushCurrentRoot();
            nav.setRoot(IndividualizedEducationPlanScene.build(nav, dyslexicFont));
        });
        Button circBtn2 = new Button("Set Reminders");
        circBtn2.setOnAction(e -> {
            nav.pushCurrentRoot();
            nav.setRoot(ReminderScene.build(nav, dyslexicFont));
        });
        Button circBtn3 = new Button("Create Schedules");
        circBtn3.setOnAction(e -> {
            nav.pushCurrentRoot();
            nav.setRoot(ScheduleScene.build(nav, dyslexicFont));
        });
        // NEW: "Grade Assignment" button with same styling as the circular buttons
        Button circBtn4 = new Button("Grade Assignment");
        circBtn4.setOnAction(e -> {
            nav.pushCurrentRoot();
            nav.setRoot(GradeAssignmentScene.build(nav, dyslexicFont));
        });

        Button[] circularButtonsArr = {circBtn1, circBtn2, circBtn3, circBtn4};
        for (Button btn : circularButtonsArr) {
            btn.setStyle(circularButtonStyle);
            btn.setFont(bigFont);
            btn.setPrefSize(140, 140);
            btn.setWrapText(true);
            btn.setAlignment(Pos.CENTER);
            addHoverEffect(btn, circularButtonStyle);
        }
        circleButtons.getChildren().addAll(circBtn1, circBtn2, circBtn3, circBtn4);

        centerContent.getChildren().addAll(grid6, circleButtons);
        dashboard.setCenter(centerContent);

        // Wrap with particle effect & add the back button (unchanged)
        StackPane rootStack = UIHelper.addParticleEffect(dashboard);
        // Reposition back button explicitly so it stays at TOP_LEFT
        Node backButton2 = UIHelper.createBackButton(nav);
        StackPane.setAlignment(backButton2, Pos.TOP_LEFT);
        StackPane.setMargin(backButton2, new Insets(10, 0, 0, 10));
        rootStack.getChildren().add(backButton2);

        // Add the notification label for reminders (overlay on dashboard)
        notificationLabel.setVisible(false);
        StackPane.setAlignment(notificationLabel, Pos.TOP_CENTER);
        StackPane.setMargin(notificationLabel, new Insets(50, 0, 0, 0)); // Adjust margin as needed
        rootStack.getChildren().add(notificationLabel);

        // ----- File Manager Panel Setup (unchanged, with updated fonts and sizes) -----
        VBox fileManagerPanel = new VBox(10);
        fileManagerPanel.setPadding(new Insets(10));
        fileManagerPanel.setPrefWidth(400);
        fileManagerPanel.prefHeightProperty().bind(rootStack.heightProperty().multiply(0.1));
        fileManagerPanel.setStyle("-fx-background-color: rgba(255,255,255,0.7); -fx-border-color: #333333;");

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
        addFilesButton.setStyle("-fx-background-color: lightgreen; -fx-text-fill: #333333; -fx-font-size: " + bigFont.getSize() + "px;");
        Button clearFilesButton = new Button("Clear Files");
        clearFilesButton.setFont(bigFont);
        clearFilesButton.setStyle("-fx-background-color: tomato; -fx-text-fill: white; -fx-font-size: " + bigFont.getSize() + "px;");
        fileManagerButtons.getChildren().addAll(addFilesButton, clearFilesButton);
        fileManagerPanel.getChildren().add(fileManagerButtons);

        ComboBox<String> sortComboBox = new ComboBox<>();
        sortComboBox.getItems().addAll("Sort by: Name Ascending", "Sort by: Name Descending");
        sortComboBox.setPromptText("Sort Files");
        // Use CSS styling to set the font for the combo box
        sortComboBox.setStyle("-fx-font: " + bigFont.getSize() + "px \"" + bigFont.getFamily() + "\";");
        fileManagerPanel.getChildren().add(sortComboBox);

        final VBox pdfBox = new VBox(5);
        Label pdfLabel = new Label("PDF Files");
        pdfLabel.setFont(bigFont);
        pdfBox.getChildren().add(pdfLabel);

        final VBox docBox = new VBox(5);
        Label docLabel = new Label("Doc Files");
        docLabel.setFont(bigFont);
        docBox.getChildren().add(docLabel);

        final VBox imageBox = new VBox(5);
        Label imageLabel = new Label("Image Files");
        imageLabel.setFont(bigFont);
        imageBox.getChildren().add(imageLabel);

        final VBox videoBox = new VBox(5);
        Label videoLabel = new Label("Video Files");
        videoLabel.setFont(bigFont);
        videoBox.getChildren().add(videoLabel);

        VBox fileListContainer = new VBox(10);
        fileListContainer.getChildren().addAll(pdfBox, docBox, imageBox, videoBox);
        ScrollPane scrollPaneFM = new ScrollPane(fileListContainer);
        scrollPaneFM.setFitToWidth(true);
        scrollPaneFM.setPrefHeight(500);
        fileManagerPanel.getChildren().add(scrollPaneFM);

        searchField.textProperty().addListener((obs, oldVal, newVal) -> {
            filterFileButtons(pdfBox, newVal);
            filterFileButtons(docBox, newVal);
            filterFileButtons(imageBox, newVal);
            filterFileButtons(videoBox, newVal);
        });

        addFilesButton.setOnAction(e -> {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Select File(s)");
            FileChooser.ExtensionFilter docFilter = new FileChooser.ExtensionFilter("Documents", "*.pdf", "*.doc", "*.docx");
            FileChooser.ExtensionFilter imageFilter = new FileChooser.ExtensionFilter("Images", "*.jpg", "*.jpeg", "*.png");
            FileChooser.ExtensionFilter videoFilter = new FileChooser.ExtensionFilter("Videos", "*.mp4");
            fileChooser.getExtensionFilters().addAll(docFilter, imageFilter, videoFilter);
            List<File> selectedFiles = fileChooser.showOpenMultipleDialog(rootStack.getScene().getWindow());
            if (selectedFiles != null) {
                for (File file : selectedFiles) {
                    createFileButton(file, bigFont, pdfBox, docBox, imageBox, videoBox);
                }
                updateUserFilesPersistence();
            }
        });

        clearFilesButton.setOnAction(e -> {
            clearFileButtons(pdfBox);
            clearFileButtons(docBox);
            clearFileButtons(imageBox);
            clearFileButtons(videoBox);
            updateUserFilesPersistence();
        });

        sortComboBox.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                boolean ascending = newVal.contains("Ascending");
                sortFileButtons(pdfBox, ascending);
                sortFileButtons(docBox, ascending);
                sortFileButtons(imageBox, ascending);
                sortFileButtons(videoBox, ascending);
            }
        });

        Button fileManagerToggleButton = new Button("Files");
        fileManagerToggleButton.setFont(bigFont);
        fileManagerToggleButton.setStyle("-fx-background-color: lightcoral; -fx-text-fill: #333333; -fx-background-radius: 50%; -fx-font-size: " + bigFont.getSize() + "px;");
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
        rootStack.getChildren().addAll(fileManagerPanel, fileManagerToggleButton);

        return rootStack;
    }

    private static void addHoverEffect(Button btn, String originalStyle) {
        btn.setOnMouseEntered(e -> btn.setStyle(originalStyle + " -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 10, 0, 0, 0);"));
        btn.setOnMouseExited(e -> btn.setStyle(originalStyle));
    }

    private static void createFileButton(File file, Font font, VBox pdfBox, VBox docBox, VBox imageBox, VBox videoBox) {
        String fileName = file.getName();
        Button fileButton = new Button(fileName);
        fileButton.setFont(font);
        fileButton.setStyle("-fx-background-color: white; -fx-text-fill: #333333;");
        fileButton.setPrefWidth(120);
        fileButton.setWrapText(true);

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
            if (ascending ? (cmp <= 0) : (cmp >= 0)) {
                merged.add(left.get(i++));
            } else {
                merged.add(right.get(j++));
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

    public static void displayReminderNotification(String message) {
        notificationLabel.setText(message);
        notificationLabel.setStyle("-fx-background-color: yellow; -fx-text-fill: black; -fx-padding: 10; -fx-font-size: " + bigFont.getSize() + "px;");
        notificationLabel.setOpacity(1);
        notificationLabel.setVisible(true);

        FadeTransition fade = new FadeTransition(Duration.seconds(5), notificationLabel);
        fade.setFromValue(1.0);
        fade.setToValue(0.0);
        fade.setOnFinished(e -> {
            notificationLabel.setVisible(false);
            notificationLabel.setOpacity(1);
        });
        fade.play();
    }
}
