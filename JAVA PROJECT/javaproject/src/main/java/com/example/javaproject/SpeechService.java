package com.example.javaproject;



import com.microsoft.cognitiveservices.speech.*;
import com.microsoft.cognitiveservices.speech.audio.AudioConfig;
import javafx.application.Platform;
import java.util.concurrent.Future;
import java.util.function.Consumer;

public class SpeechService {
    private SpeechConfig speechConfig;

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
        SpeechRecognizer recognizer = new SpeechRecognizer(speechConfig, audioConfig);

        recognizer.recognized.addEventListener((s, e) -> {
            String recognizedText = e.getResult().getText();
            // Update UI on JavaFX Application Thread
            Platform.runLater(() -> onResult.accept(recognizedText));
        });

        recognizer.canceled.addEventListener((s, e) -> {
            System.err.println("Speech recognition canceled. Reason: " + e.getReason());
            if (e.getReason() == CancellationReason.Error) {
                System.err.println("Error details: " + e.getErrorDetails());
            }
        });

        // Start recognition asynchronously
        recognizer.startContinuousRecognitionAsync();
    }

    // Synthesize speech for the provided text
    public Future<SpeechSynthesisResult> speakText(String text) {
        SpeechSynthesizer synthesizer = new SpeechSynthesizer(speechConfig);
        return synthesizer.SpeakTextAsync(text);
    }
}