package com.example.javaproject;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;

public class BooksAPIHelper {

    // Paste your API key here:
    private static final String API_KEY = "AIzaSyAeJBpEpxRRUA00QMSOAA6gtU_XBMFZPH0";

    public static List<Book> getBooks(String query) throws IllegalArgumentException {
        if (query == null || query.trim().isEmpty()) {
            throw new IllegalArgumentException("Invalid input: search query cannot be empty.");
        }

        List<Book> books = new ArrayList<>();
        try {
            // Build the API URL: include your API key in the URL.
            String encodedQuery = URLEncoder.encode(query, "UTF-8");
            String urlStr = "https://www.googleapis.com/books/v1/volumes?q="
                    + encodedQuery + "&maxResults=10&key=" + API_KEY;

            URL url = new URL(urlStr);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");

            int responseCode = conn.getResponseCode();
            if(responseCode == HttpURLConnection.HTTP_OK) {
                BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                String inputLine;
                StringBuilder responseStr = new StringBuilder();
                while ((inputLine = in.readLine()) != null) {
                    responseStr.append(inputLine);
                }
                in.close();

                // Parse the JSON response using GSON
                JsonObject jsonResponse = JsonParser.parseString(responseStr.toString()).getAsJsonObject();
                JsonArray items = jsonResponse.getAsJsonArray("items");

                if (items != null) {
                    for (JsonElement item : items) {
                        JsonObject itemObj = item.getAsJsonObject();
                        JsonObject volumeInfo = itemObj.getAsJsonObject("volumeInfo");

                        String title = volumeInfo.has("title") ? volumeInfo.get("title").getAsString() : "No Title";
                        String author = "Unknown Author";
                        if (volumeInfo.has("authors")) {
                            JsonArray authorsArray = volumeInfo.getAsJsonArray("authors");
                            if (authorsArray.size() > 0) {
                                author = authorsArray.get(0).getAsString();
                            }
                        }
                        String previewLink = volumeInfo.has("previewLink") ? volumeInfo.get("previewLink").getAsString() : "";
                        String coverUrl = "";
                        if (volumeInfo.has("imageLinks")) {
                            JsonObject imageLinks = volumeInfo.getAsJsonObject("imageLinks");
                            coverUrl = imageLinks.has("thumbnail") ? imageLinks.get("thumbnail").getAsString() : "";
                        }

                        books.add(new Book(title, author, previewLink, coverUrl));
                    }
                }
            } else {
                System.err.println("Books API request failed. Response Code: " + responseCode);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return books;
    }

    // Inner class representing a book.
    public static class Book {
        public String title;
        public String author;
        public String previewLink;
        public String coverUrl;

        public Book(String title, String author, String previewLink, String coverUrl) {
            this.title = title;
            this.author = author;
            this.previewLink = previewLink;
            this.coverUrl = coverUrl;
        }
    }
}
