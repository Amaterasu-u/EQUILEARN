package com.example.javaproject; // Same package as the main project

import javafx.scene.text.Font;
import java.io.FileInputStream;
import java.io.FileNotFoundException;

public class FontUtil {

    public static Font loadDyslexicFont() {
        Font dyslexicFont = null;
        try {
            FileInputStream fontStream = new FileInputStream("F:\\JAVA PROJECT\\javaproject\\src\\main\\resources\\FuzzyBubbles-Bold.ttf");
            dyslexicFont = Font.loadFont(fontStream, 36);
            if (dyslexicFont == null) {
                dyslexicFont = Font.font(24); // Default font if custom font is not loaded
            }
        } catch (FileNotFoundException e) {
            System.err.println("Font file not found: " + e.getMessage());
            dyslexicFont = Font.font(24); // Default font
        }
        return dyslexicFont;
    }
}
