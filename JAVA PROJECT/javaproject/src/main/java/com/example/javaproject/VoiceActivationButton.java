package com.example.javaproject;

import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.scene.control.Button;
import javafx.util.Duration;

public class VoiceActivationButton {

    public static Button create(SpeechService speechService) {
        Button voiceButton = new Button("Activate Voice Recognition");
        voiceButton.setStyle("-fx-background-color: linear-gradient(to right, #ff7e5f, #feb47b); " +
                "-fx-text-fill: white; -fx-font-size: 16px; -fx-background-radius: 10;");

        Timeline timeline = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(voiceButton.styleProperty(),
                        "-fx-background-color: linear-gradient(to right, #ff7e5f, #feb47b); " +
                                "-fx-text-fill: white; -fx-font-size: 16px; -fx-background-radius: 10;")),
                new KeyFrame(Duration.seconds(2), new KeyValue(voiceButton.styleProperty(),
                        "-fx-background-color: linear-gradient(to right, #6a11cb, #2575fc); " +
                                "-fx-text-fill: white; -fx-font-size: 16px; -fx-background-radius: 10;"))
        );
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.setAutoReverse(true);

        BooleanProperty active = new SimpleBooleanProperty(false);

        voiceButton.setOnAction(e -> {
            if (active.get()) {
                speechService.stopSpeechToText();
                active.set(false);
                voiceButton.setText("Activate Voice Recognition");
                timeline.pause();
            } else {
                // Start voice recognition with a simple handler (this handler can be expanded later).
                speechService.startSpeechToText(recognizedText -> {
                    System.out.println("Voice command: " + recognizedText);
                    // Process commands as needed.
                });
                active.set(true);
                voiceButton.setText("Deactivate Voice Recognition");
                timeline.play();
            }
        });

        return voiceButton;
    }
}
