package com.example.javaproject;

import com.microsoft.cognitiveservices.speech.*;
import com.microsoft.cognitiveservices.speech.audio.AudioConfig;

public class SpeechToTextExample {
    public static void main(String[] args) {
        // Replace with your subscription key and service region
        System.setProperty("AZURE_SUBSCRIPTION_KEY", "BqOQEMz3B30h6InCczWPeDb50cjA7pmJRlWgcRVTt1SveyrnBCw9JQQJ99BCACYeBjFXJ3w3AAAYACOGTOOW");
        System.setProperty("AZURE_SERVICE_REGION", "eastus");
        String speechSubscriptionKey = System.getProperty("AZURE_SUBSCRIPTION_KEY");
        String serviceRegion = System.getProperty("AZURE_SERVICE_REGION");

        if (speechSubscriptionKey == null || serviceRegion == null) {
            System.err.println("Please set the AZURE_SUBSCRIPTION_KEY and AZURE_SERVICE_REGION environment variables.");
            return;
        }

        // Create a SpeechConfig object
        SpeechConfig speechConfig = SpeechConfig.fromSubscription(speechSubscriptionKey, serviceRegion);

        // Create an AudioConfig object
        AudioConfig audioConfig = AudioConfig.fromDefaultMicrophoneInput();

        // Create a SpeechRecognizer object
        try (SpeechRecognizer recognizer = new SpeechRecognizer(speechConfig, audioConfig)) {
            // Start continuous speech recognition
            recognizer.recognized.addEventListener((s, e) -> {
                System.out.println("Recognized: " + e.getResult().getText());
            });

            recognizer.sessionStarted.addEventListener((s, e) -> {
                System.out.println("Session started");
            });

            recognizer.sessionStopped.addEventListener((s, e) -> {
                System.out.println("Session stopped");
            });

            recognizer.canceled.addEventListener((s, e) -> {
                System.out.println("CANCELED: Reason=" + e.getReason());
                if (e.getReason() == CancellationReason.Error) {
                    System.out.println("CANCELED: ErrorCode=" + e.getErrorCode());
                    System.out.println("CANCELED: ErrorDetails=" + e.getErrorDetails());
                }
            });

            recognizer.startContinuousRecognitionAsync().get();
            // Press any key to exit...
            System.in.read();
            recognizer.stopContinuousRecognitionAsync().get();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}