package com.example.javaproject;

import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;

import java.util.Objects;

public class TeacherDashboard {

    /**
     * Builds and returns the teacher dashboard view.
     *
     * @param backAction A Runnable that is executed when the back button is pressed.
     *                   (For example, this could call your main class’s popCurrentRoot() method.)
     * @return the dashboard view as a Parent node.
     */
    public static Parent getDashboard(Runnable backAction) {
        Font dyslexicFont = FontUtil.loadDyslexicFont();
        // Derive a bigger font for UI elements (for buttons, etc.)
        Font bigFont = Font.font(dyslexicFont.getFamily(), dyslexicFont.getSize() + 6);
        // Derive a big bold font for the title
        Font titleFont = Font.font(dyslexicFont.getFamily(), FontWeight.BOLD, dyslexicFont.getSize() + 12);

        // Main layout using BorderPane.
        BorderPane dashboard = new BorderPane();
        dashboard.setPadding(new Insets(20));

        // Set the background using the image "bg3.jpg".
        Background bg = getBackground("bg3.jpg");
        if (bg != null) {
            dashboard.setBackground(bg);
        }

        // --- Top Bar: Using a BorderPane for proper left/center/right alignment ---
        BorderPane topBar = new BorderPane();
        topBar.setPadding(new Insets(10));

        // Top left: "Name" button (flush left) with a light orange background.
        Button nameButton = new Button("Name");
        nameButton.setFont(bigFont);
        nameButton.setStyle("-fx-background-color: peachpuff; -fx-text-fill: #333333; -fx-font-size: " + bigFont.getSize() + "px;");
        nameButton.setAlignment(Pos.CENTER);
        topBar.setLeft(nameButton);

        // Top center: Welcome label (centered)
        Label welcomeLabel = new Label("Welcome user_name");
        welcomeLabel.setFont(dyslexicFont);
        welcomeLabel.setAlignment(Pos.CENTER);
        topBar.setCenter(welcomeLabel);

        // Top right: "Sign Up/Login" button (flush right) with pastel purple background.
        Button signUpLoginButton = new Button("Sign Up/Login");
        signUpLoginButton.setFont(bigFont);
        signUpLoginButton.setStyle("-fx-background-color: lavender; -fx-text-fill: #333333; -fx-font-size: " + bigFont.getSize() + "px;");
        signUpLoginButton.setAlignment(Pos.CENTER);
        signUpLoginButton.setOnAction(e -> {
            // TODO: Implement your showTeacherSignUp functionality here.
        });
        topBar.setRight(signUpLoginButton);

        // --- Title Label: Big bold title at the top of the scene ---
        Label titleLabel = new Label("EquiLearn: Empowering every learner with inclusive education");
        titleLabel.setFont(titleFont);
        titleLabel.setAlignment(Pos.CENTER);
        titleLabel.setMaxWidth(Double.MAX_VALUE);

        // Create a VBox to hold the title and the original top bar.
        VBox topContainer = new VBox(10);
        topContainer.getChildren().addAll(titleLabel, topBar);
        topContainer.setAlignment(Pos.CENTER);
        dashboard.setTop(topContainer);

        // --- Center Content ---
        VBox centerContent = new VBox(30);
        centerContent.setAlignment(Pos.CENTER);

        // GridPane for 6 square buttons (light blue)
        GridPane grid6 = new GridPane();
        grid6.setHgap(20);
        grid6.setVgap(20);
        grid6.setAlignment(Pos.CENTER);

        String squareButtonStyle = "-fx-background-color: lightblue; -fx-text-fill: #333333; " +
                "-fx-font-size: " + bigFont.getSize() + "px; -fx-border-color: #333333; -fx-border-width: 1px; " +
                "-fx-background-radius: 15px; -fx-border-radius: 15px;";
        Button btn1 = new Button("Create Announcements");
        Button btn2 = new Button("Join Discussions");
        Button btn3 = new Button("Grade Assignments");
        Button btn4 = new Button("Upcoming Events");
        Button btn5 = new Button("Issue Certificate");
        Button btn6 = new Button("Review Feedback");

        // Set preferred sizes for square buttons (a little bigger than before)
        btn1.setPrefSize(170, 170);
        btn2.setPrefSize(170, 170);
        btn3.setPrefSize(170, 170);
        btn4.setPrefSize(170, 170);
        btn5.setPrefSize(170, 170);
        btn6.setPrefSize(170, 170);

        Button[] squareButtons = {btn1, btn2, btn3, btn4, btn5, btn6};
        for (Button btn : squareButtons) {
            btn.setStyle(squareButtonStyle);
            btn.setFont(bigFont);
            btn.setAlignment(Pos.CENTER);
        }

        // Arrange the square buttons in 2 rows and 3 columns.
        grid6.add(btn1, 0, 0);
        grid6.add(btn2, 1, 0);
        grid6.add(btn3, 2, 0);
        grid6.add(btn4, 0, 1);
        grid6.add(btn5, 1, 1);
        grid6.add(btn6, 2, 1);

        // HBox for 3 circular buttons (light pink)
        HBox circleButtons = new HBox(20);
        circleButtons.setAlignment(Pos.CENTER);
        String circularButtonStyle = "-fx-background-color: lightpink; -fx-text-fill: #333333; " +
                "-fx-font-size: " + bigFont.getSize() + "px; -fx-border-color: #333333; -fx-border-width: 1px; " +
                "-fx-background-radius: 50%; -fx-border-radius: 50%;";
        Button circBtn1 = new Button("Individualized Education Plans (IEPs)");
        Button circBtn2 = new Button("Extended Time for Assignments/Tests");
        Button circBtn3 = new Button("Scheduled Check-ins");

        // Set preferred sizes for circular buttons (ensuring they are square and a bit bigger)
        circBtn1.setPrefSize(140, 140);
        circBtn2.setPrefSize(140, 140);
        circBtn3.setPrefSize(140, 140);

        Button[] circularButtonsArr = {circBtn1, circBtn2, circBtn3};
        for (Button btn : circularButtonsArr) {
            btn.setStyle(circularButtonStyle);
            btn.setFont(bigFont);
            btn.setAlignment(Pos.CENTER);
        }

        circleButtons.getChildren().addAll(circBtn1, circBtn2, circBtn3);

        // Add the grid and circular button row to the center content.
        centerContent.getChildren().addAll(grid6, circleButtons);
        dashboard.setCenter(centerContent);

        // Wrap the dashboard with the particle effect and add the back button.
        StackPane root = addParticleEffect(dashboard);
        root.getChildren().add(createBackButton(backAction));
        return root;
    }

    // ------------------------- Helper Methods -------------------------

    /**
     * Loads an image from the /images folder and creates a Background.
     */
    private static Background getBackground(String imageFileName) {
        Image backgroundImage = null;
        try {
            backgroundImage = new Image(Objects.requireNonNull(
                    TeacherDashboard.class.getResourceAsStream("/images/" + imageFileName)));
        } catch (Exception e) {
            System.out.println("Background image not found! Check the file path: /images/" + imageFileName);
            e.printStackTrace();
        }
        if (backgroundImage != null) {
            BackgroundSize backgroundSize = new BackgroundSize(100, 100, true, true, false, true);
            BackgroundImage bgImage = new BackgroundImage(
                    backgroundImage,
                    BackgroundRepeat.NO_REPEAT,
                    BackgroundRepeat.NO_REPEAT,
                    BackgroundPosition.CENTER,
                    backgroundSize);
            return new Background(bgImage);
        }
        return null;
    }

    /**
     * Creates a StackPane that wraps the given content node and adds a paper airplane particle effect.
     */
    private static StackPane addParticleEffect(Node content) {
        StackPane root = new StackPane();
        root.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        root.getChildren().add(content);
        Pane paperAirplanePane = createPaperAirplaneParticlePane(800, 600);
        paperAirplanePane.prefWidthProperty().bind(root.widthProperty());
        paperAirplanePane.prefHeightProperty().bind(root.heightProperty());
        root.getChildren().add(paperAirplanePane);
        return root;
    }

    /**
     * Creates a Pane that emits paper airplane particles.
     */
    private static Pane createPaperAirplaneParticlePane(double width, double height) {
        Pane pane = new Pane();
        pane.setPickOnBounds(false);

        Image paperAirplaneImage = new Image(Objects.requireNonNull(
                TeacherDashboard.class.getResourceAsStream("/images/particle.png")));

        Timeline emitterTimeline = new Timeline(new KeyFrame(Duration.seconds(1), event -> {
            int edge = (int) (Math.random() * 4);
            double startX = 0, startY = 0, endX = 0, endY = 0;

            switch (edge) {
                case 0: // left edge; destination: right edge
                    startX = 0;
                    startY = Math.random() * height;
                    endX = width;
                    endY = Math.random() * height;
                    break;
                case 1: // top edge; destination: bottom edge
                    startY = 0;
                    startX = Math.random() * width;
                    endY = height;
                    endX = Math.random() * width;
                    break;
                case 2: // right edge; destination: left edge
                    startX = width;
                    startY = Math.random() * height;
                    endX = 0;
                    endY = Math.random() * height;
                    break;
                case 3: // bottom edge; destination: top edge
                    startY = height;
                    startX = Math.random() * width;
                    endY = 0;
                    endX = Math.random() * width;
                    break;
            }

            ImageView particle = new ImageView(paperAirplaneImage);
            particle.setLayoutX(startX);
            particle.setLayoutY(startY);
            particle.setFitWidth(30);
            particle.setFitHeight(30);
            particle.setOpacity(1.0);
            double angle = Math.toDegrees(Math.atan2(startY - endY, endX - startX));
            particle.setRotate(angle);
            double durationSeconds = 10 + Math.random() * 10;
            Timeline particleTimeline = new Timeline(
                    new KeyFrame(Duration.ZERO,
                            new KeyValue(particle.layoutXProperty(), startX),
                            new KeyValue(particle.layoutYProperty(), startY),
                            new KeyValue(particle.opacityProperty(), 1.0)
                    ),
                    new KeyFrame(Duration.seconds(durationSeconds),
                            new KeyValue(particle.layoutXProperty(), endX),
                            new KeyValue(particle.layoutYProperty(), endY),
                            new KeyValue(particle.opacityProperty(), 0.0)
                    )
            );
            particleTimeline.setOnFinished(e -> pane.getChildren().remove(particle));
            particleTimeline.play();
            pane.getChildren().add(particle);
        }));
        emitterTimeline.setCycleCount(Timeline.INDEFINITE);
        emitterTimeline.play();
        return pane;
    }

    /**
     * Creates a back button that executes the given Runnable when clicked.
     */
    private static Button createBackButton(Runnable backAction) {
        Button backButton = new Button("←");
        backButton.setStyle("-fx-font-size: 24px; -fx-background-color: transparent; -fx-text-fill: #333333;");
        backButton.setOnAction(e -> backAction.run());
        StackPane.setAlignment(backButton, Pos.TOP_LEFT);
        StackPane.setMargin(backButton, new Insets(10));
        return backButton;
    }
}
