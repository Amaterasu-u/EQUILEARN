package com.example.javaproject;

import com.microsoft.cognitiveservices.speech.*;
import com.microsoft.cognitiveservices.speech.audio.AudioConfig;
import javafx.application.Platform;
import java.util.concurrent.Future;
import java.util.function.Consumer;

public class SpeechService {
    private SpeechConfig speechConfig;
    private SpeechRecognizer currentRecognizer; // <-- Added field

    public SpeechService() {
        // Read system properties using the consistent names
        String key = System.getProperty("AZURE_SUBSCRIPTION_KEY");
        String region = System.getProperty("AZURE_SERVICE_REGION");
        if (key == null || region == null) {
            throw new RuntimeException("AZURE subscription key and service region must be set.");
        }
        speechConfig = SpeechConfig.fromSubscription(key, region);
    }

    // Start continuous speech recognition and pass recognized text to a callback
    public void startSpeechToText(Consumer<String> onResult) {
        AudioConfig audioConfig = AudioConfig.fromDefaultMicrophoneInput();
        currentRecognizer = new SpeechRecognizer(speechConfig, audioConfig); // Use the field

        currentRecognizer.recognized.addEventListener((s, e) -> {
            String recognizedText = e.getResult().getText();
            // Update UI on JavaFX Application Thread
            Platform.runLater(() -> onResult.accept(recognizedText));
        });

        currentRecognizer.canceled.addEventListener((s, e) -> {
            System.err.println("Speech recognition canceled. Reason: " + e.getReason());
            if (e.getReason() == CancellationReason.Error) {
                System.err.println("Error details: " + e.getErrorDetails());
            }
        });

        // Start recognition asynchronously
        currentRecognizer.startContinuousRecognitionAsync();
    }

    // <-- Add this method to stop recognition
    public void stopSpeechToText() {
        if (currentRecognizer != null) {
            try {
                currentRecognizer.stopContinuousRecognitionAsync().get();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
            currentRecognizer = null;
        }
    }

    // Synthesize speech for the provided text
    public Future<SpeechSynthesisResult> speakText(String text) {
        SpeechSynthesizer synthesizer = new SpeechSynthesizer(speechConfig);
        return synthesizer.SpeakTextAsync(text);
    }
}
