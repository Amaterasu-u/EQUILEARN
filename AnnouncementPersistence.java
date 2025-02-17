package com.example.javaproject;

import java.io.*;

public class AnnouncementPersistence {
    private static final String FILE_NAME = "announcement.txt";

    public static void saveAnnouncement(String text, String date) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_NAME))) {
            writer.write(text);
            writer.newLine();
            writer.write(date);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static String[] loadAnnouncement() {
        File file = new File(FILE_NAME);
        if (!file.exists()) {
            return null;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String text = reader.readLine();
            String date = reader.readLine();
            if (text != null && date != null) {
                return new String[]{text, date};
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }
}
