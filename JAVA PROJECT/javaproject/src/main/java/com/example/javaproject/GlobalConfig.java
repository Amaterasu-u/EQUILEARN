package com.example.javaproject;

public class GlobalConfig {
    private static boolean voiceCommandActive = false;

    public static void setVoiceCommandActive(boolean active) {
        voiceCommandActive = active;
    }

    public static boolean isVoiceCommandActive() {
        return voiceCommandActive;
    }
}
