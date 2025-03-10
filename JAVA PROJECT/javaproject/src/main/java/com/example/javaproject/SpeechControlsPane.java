package com.example.javaproject;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;

public class SpeechControlsPane extends HBox {
    private SpeechService speechService;
    private TextField targetTextField;

    public SpeechControlsPane(SpeechService service, TextField targetTextField) {
        this.speechService = service;
        this.targetTextField = targetTextField;
        setSpacing(10);
        setPadding(new Insets(10));

        // Button to start speech recognition
        Button micButton = new Button("🎤 Speak");
        micButton.setOnAction(e -> speechService.startSpeechToText(recognizedText -> {
            targetTextField.setText(recognizedText);
        }));

        // Button to read out text from the text field
        Button speakerButton = new Button("🔊 Read");
        speakerButton.setOnAction(e -> {
            String text = targetTextField.getText();
            if (text != null && !text.isEmpty()) {
                speechService.speakText(text);
            }
        });

        getChildren().addAll(micButton, speakerButton);
    }
}