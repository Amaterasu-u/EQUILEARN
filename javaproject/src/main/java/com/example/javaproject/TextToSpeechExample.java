package com.example.javaproject;

import com.microsoft.cognitiveservices.speech.*;

import java.util.Scanner;

public class TextToSpeechExample {
    public static void main(String[] args) {
        // Replace with your subscription key and service region
        System.setProperty("AZURE_SUBSCRIPTION_KEY", "ETo9CsMHb5gwLiiBZmPRcQt9j6a2t9bjlHLhw7WgtNDDBBlKWawuJQQJ99BCAC3pKaRXJ3w3AAAYACOG72s2");
        System.setProperty("AZURE_SERVICE_REGION", "eastasia");
        String speechSubscriptionKey = System.getProperty("AZURE_SUBSCRIPTION_KEY");
        String serviceRegion = System.getProperty("AZURE_SERVICE_REGION");

        if (speechSubscriptionKey == null || serviceRegion == null) {
            System.err.println("Please set the AZURE_SUBSCRIPTION_KEY and AZURE_SERVICE_REGION environment variables.");
            return;
        }

        // Create a SpeechConfig object
        SpeechConfig speechConfig = SpeechConfig.fromSubscription(speechSubscriptionKey, serviceRegion);

        // Create a SpeechSynthesizer object
        try (SpeechSynthesizer synthesizer = new SpeechSynthesizer(speechConfig)) {
            // The text to be synthesized
            Scanner ob=new Scanner(System.in);
            String text = ob.nextLine();
            // Synthesize the text to speech
            SpeechSynthesisResult result = synthesizer.SpeakTextAsync(text).get();

            // Check the result and print appropriate messages
            if (result.getReason() == ResultReason.SynthesizingAudioCompleted) {
                System.out.println("Speech synthesized successfully.");
            } else if (result.getReason() == ResultReason.Canceled) {
                SpeechSynthesisCancellationDetails cancellation = SpeechSynthesisCancellationDetails.fromResult(result);
                System.out.println("Speech synthesis canceled.");
                System.out.println("Cancellation Reason: " + cancellation.getReason());
                System.out.println("Cancellation Error Code: " + cancellation.getErrorCode());
                System.out.println("Cancellation Error Details: " + cancellation.getErrorDetails());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}