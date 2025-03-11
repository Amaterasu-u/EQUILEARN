package com.example.javaproject;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.animation.TranslateTransition;
import javafx.animation.Animation;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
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

import java.io.InputStream;
import java.util.Objects;

public class UIHelper {


    public static Background getBackground(String imageFileName) {
        Image backgroundImage = null;
        try {
            // Attempt to load the image from resources
            InputStream is = UIHelper.class.getResourceAsStream("/images/" + imageFileName);
            if (is != null) {
                backgroundImage = new Image(is);
            }
        } catch (Exception e) {
            System.out.println("Background image not found: /images/" + imageFileName);
            e.printStackTrace();
        }

        if (backgroundImage != null) {
            // Use "cover" to fill the entire region with no blank space.
            BackgroundSize backgroundSize = new BackgroundSize(100, 100, true, true, false, true);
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


    public static StackPane addParticleEffect(Node content) {
        StackPane root = new StackPane();
        root.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        root.getChildren().add(content);
        Pane particlePane = createPaperAirplaneParticlePane(800, 600);
        // Bind the particle pane size to the root so it resizes dynamically
        particlePane.prefWidthProperty().bind(root.widthProperty());
        particlePane.prefHeightProperty().bind(root.heightProperty());
        root.getChildren().add(particlePane);
        return root;
    }


    public static Pane createPaperAirplaneParticlePane(double width, double height) {
        Pane pane = new Pane();
        pane.setPickOnBounds(false);

        // Attempt to load the particle image from /images/
        Image paperAirplaneImage = null;
        try {
            InputStream is = UIHelper.class.getResourceAsStream("/images/particle.png");
            if (is != null) {
                paperAirplaneImage = new Image(is);
            }
        } catch (Exception e) {
            System.out.println("Particle image not found: /images/particle.png");
            e.printStackTrace();
        }

        if (paperAirplaneImage != null) {
            Image finalPaperAirplaneImage = paperAirplaneImage;
            Timeline emitterTimeline = new Timeline(new KeyFrame(Duration.seconds(2), event -> {
                // randomly start at edges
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

                ImageView particle = new ImageView(finalPaperAirplaneImage);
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
                                new javafx.animation.KeyValue(particle.layoutXProperty(), startX),
                                new javafx.animation.KeyValue(particle.layoutYProperty(), startY),
                                new javafx.animation.KeyValue(particle.opacityProperty(), 1.0)
                        ),
                        new KeyFrame(Duration.seconds(durationSeconds),
                                new javafx.animation.KeyValue(particle.layoutXProperty(), endX),
                                new javafx.animation.KeyValue(particle.layoutYProperty(), endY),
                                new javafx.animation.KeyValue(particle.opacityProperty(), 0.0)
                        )
                );
                particleTimeline.setOnFinished(e2 -> pane.getChildren().remove(particle));
                particleTimeline.play();

                // Make the particle interactive: on click, fade it out quickly
                particle.setOnMouseClicked(e2 -> {
                    Timeline vanishTimeline = new Timeline(
                            new KeyFrame(Duration.ZERO,
                                    new javafx.animation.KeyValue(particle.opacityProperty(), particle.getOpacity())),
                            new KeyFrame(Duration.millis(300),
                                    new javafx.animation.KeyValue(particle.opacityProperty(), 0.0))
                    );
                    vanishTimeline.setOnFinished(ev -> pane.getChildren().remove(particle));
                    vanishTimeline.play();
                });

                pane.getChildren().add(particle);
            }));
            emitterTimeline.setCycleCount(Animation.INDEFINITE);
            emitterTimeline.play();
        }

        return pane;
    }


    public static Button createBackButton(SceneNavigator nav) {
        Button backButton = new Button("←");
        backButton.setStyle("-fx-font-size: 24px; -fx-background-color: transparent; -fx-text-fill: #333333;");
        backButton.setOnAction(e -> nav.popCurrentRoot());
        StackPane.setAlignment(backButton, Pos.TOP_LEFT);
        StackPane.setMargin(backButton, new Insets(10));
        return backButton;
    }


    public static Button createSignUpButton(String role, SceneNavigator nav, Font dyslexicFont) {
        Button signUpButton = new Button("Sign Up");
        signUpButton.setStyle("-fx-font-size: 18px; -fx-background-color: #eeeeee; -fx-border-color: #333333; -fx-border-width: 1px;");
        signUpButton.setFont(dyslexicFont);
        signUpButton.setOnAction(e -> {
            nav.pushCurrentRoot();
            if (role.equalsIgnoreCase("Student")) {
                nav.setRoot(StudentSignUpScene.build(nav, dyslexicFont, new SpeechService()));
            } else if (role.equalsIgnoreCase("Peer")) {
                nav.setRoot(PeerSignUpScene.build(nav, dyslexicFont));
            } else if (role.equalsIgnoreCase("Teacher")) {
                nav.setRoot(TeacherSignUpScene.build(nav, dyslexicFont));
            }
        });
        return signUpButton;
    }


    public static ImageView createImageView(String resourcePath, int width, int height) {
        ImageView imageView = new ImageView();
        try {
            Image image = new Image(Objects.requireNonNull(UIHelper.class.getResourceAsStream(resourcePath)));
            imageView.setImage(image);
            imageView.setFitWidth(width);
            imageView.setFitHeight(height);
            imageView.setPreserveRatio(true); // keep aspect ratio
        } catch (Exception e) {
            System.err.println("Failed to load image: " + resourcePath);
            e.printStackTrace();
        }
        return imageView;
    }

}
