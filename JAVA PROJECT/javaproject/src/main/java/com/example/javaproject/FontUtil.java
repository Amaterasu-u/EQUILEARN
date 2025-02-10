package com.example.javaproject;

import javafx.scene.text.Font;

public class FontUtil {

    public static Font loadDyslexicFont() {
        // Load the font from resources using the class’s resource stream
        Font dyslexicFont = Font.loadFont(FontUtil.class.getResourceAsStream("/fonts/FuzzyBubbles-Bold.ttf"), 36);
        if (dyslexicFont == null) {
            System.out.println("Dyslexic font not found in resources, using default.");
            dyslexicFont = Font.font(24);
        }
        return dyslexicFont;
    }
}
