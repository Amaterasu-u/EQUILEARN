package com.example.javaproject;

import java.time.LocalDateTime;

public class Reminder {
    private LocalDateTime dateTime;
    private String text;
    private boolean triggered;

    public Reminder(LocalDateTime dateTime, String text) {
        this.dateTime = dateTime;
        this.text = text;
        this.triggered = false;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public String getText() {
        return text;
    }

    public boolean isTriggered() {
        return triggered;
    }

    public void setTriggered(boolean triggered) {
        this.triggered = triggered;
    }
}
