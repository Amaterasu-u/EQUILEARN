package com.example.javaproject;

import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.util.Duration;
import java.util.Objects;

public class UIHelper {

    /**
     * Loads a background image and returns a Background object.
     *
     * The image is scaled using "cover" behavior so that it always fills
     * the entire window, removing any blank space. If the window's aspect ratio
     * differs from the image's aspect ratio, parts of the image may be cropped.
     *
     * @param imageFileName Name of the background image file located in /images folder.
     * @return a Background object or null if the image is not found.
     */
    public static Background getBackground(String imageFileName) {
        Image backgroundImage = null;
        try {
            backgroundImage = new Image(Objects.requireNonNull(
                    UIHelper.class.getResourceAsStream("/images/" + imageFileName)));
        } catch (Exception e) {
            System.out.println("Background image not found! Check the file path: /images/" + imageFileName);
            e.printStackTrace();
        }
        if (backgroundImage != null) {
            // Use "cover" to fill the entire region with no blank space.
            // (widthAsPercentage = true, heightAsPercentage = true, contain = false, cover = true)
            BackgroundSize backgroundSize = new BackgroundSize(
                    100, 100, true, true, false, true
            );
            BackgroundImage bgImage = new BackgroundImage(
                    backgroundImage,
                    BackgroundRepeat.NO_REPEAT,
                    BackgroundRepeat.NO_REPEAT,
                    BackgroundPosition.CENTER,
                    backgroundSize
            );
            return new Background(bgImage);
        }
        return null;
    }

    /**
     * Creates a Pane with an animated paper airplane particle effect.
     *
     * @param width  the width of the pane.
     * @param height the height of the pane.
     * @return a Pane with particle effects.
     */
    /**
     * Creates a Pane with an animated paper airplane particle effect.
     * Now the particles are interactive: clicking a particle makes it vanish quickly.
     *
     * @param width  the width of the pane.
     * @param height the height of the pane.
     * @return a Pane with particle effects.
     */
    public static Pane createPaperAirplaneParticlePane(double width, double height) {
        Pane pane = new Pane();
        pane.setPickOnBounds(false);
        // Load the paper airplane image from resources.
        Image paperAirplaneImage = new Image(Objects.requireNonNull(
                UIHelper.class.getResourceAsStream("/images/particle.png")));
        Timeline emitterTimeline = new Timeline(new KeyFrame(Duration.seconds(2), event -> {
            int edge = (int) (Math.random() * 4);
            double startX = 0, startY = 0, endX = 0, endY = 0;
            switch (edge) {
                case 0:
                    startX = 0;
                    startY = Math.random() * height;
                    endX = width;
                    endY = Math.random() * height;
                    break;
                case 1:
                    startY = 0;
                    startX = Math.random() * width;
                    endY = height;
                    endX = Math.random() * width;
                    break;
                case 2:
                    startX = width;
                    startY = Math.random() * height;
                    endX = 0;
                    endY = Math.random() * height;
                    break;
                case 3:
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

            // Make the particle interactive: on click, fade it out quickly.
            particle.setOnMouseClicked(e -> {
                Timeline vanishTimeline = new Timeline(
                        new KeyFrame(Duration.ZERO,
                                new KeyValue(particle.opacityProperty(), particle.getOpacity())
                        ),
                        new KeyFrame(Duration.millis(300),
                                new KeyValue(particle.opacityProperty(), 0.0)
                        )
                );
                vanishTimeline.setOnFinished(ev -> pane.getChildren().remove(particle));
                vanishTimeline.play();
            });

            pane.getChildren().add(particle);
        }));
        emitterTimeline.setCycleCount(Timeline.INDEFINITE);
        emitterTimeline.play();
        return pane;
    }


    /**
     * Wraps the given Node in a StackPane and adds a dynamic particle effect layer.
     *
     * @param content the Node to be wrapped.
     * @return a StackPane containing the content and particle effects.
     */
    public static StackPane addParticleEffect(Node content) {
        StackPane root = new StackPane();
        root.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        root.getChildren().add(content);
        Pane particlePane = createPaperAirplaneParticlePane(800, 600);
        // Bind the particle pane size to the root so it resizes dynamically.
        particlePane.prefWidthProperty().bind(root.widthProperty());
        particlePane.prefHeightProperty().bind(root.heightProperty());
        root.getChildren().add(particlePane);
        return root;
    }

    /**
     * Creates a back button with a left arrow that triggers the pop action on the navigator.
     *
     * @param nav the SceneNavigator instance.
     * @return a styled back Button.
     */
    public static Button createBackButton(SceneNavigator nav) {
        Button backButton = new Button("←");
        backButton.setStyle("-fx-font-size: 24px; -fx-background-color: transparent; -fx-text-fill: #333333;");
        backButton.setOnAction(e -> nav.popCurrentRoot());
        StackPane.setAlignment(backButton, Pos.TOP_LEFT);
        StackPane.setMargin(backButton, new Insets(10));
        return backButton;
    }

    /**
     * Creates a sign-up button that loads different sign-up scenes based on the role.
     *
     * @param role         the user role (Student, Peer, or Teacher).
     * @param nav          the SceneNavigator instance.
     * @param dyslexicFont the font to be used on the button.
     * @return a styled sign-up Button.
     */
    public static Button createSignUpButton(String role, SceneNavigator nav, Font dyslexicFont) {
        Button signUpButton = new Button("Sign Up");
        signUpButton.setStyle("-fx-font-size: 18px; -fx-background-color: #eeeeee; -fx-border-color: #333333; -fx-border-width: 1px;");
        signUpButton.setFont(dyslexicFont);
        signUpButton.setOnAction(e -> {
            nav.pushCurrentRoot();
            if (role.equalsIgnoreCase("Student")) {
                nav.setRoot(StudentSignUpScene.build(nav, dyslexicFont));
            } else if (role.equalsIgnoreCase("Peer")) {
                nav.setRoot(PeerSignUpScene.build(nav, dyslexicFont));
            } else if (role.equalsIgnoreCase("Teacher")) {
                nav.setRoot(TeacherSignUpScene.build(nav, dyslexicFont));
            }
        });
        return signUpButton;
    }
}
