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

public class YouTubeAPIHelper {
    // Replace with your own API key
    private static final String API_KEY = "AIzaSyAeJBpEpxRRUA00QMSOAA6gtU_XBMFZPH0";

    public static List<String> getYoutubePlaylistLinks(String grade, String category, String subject) {
        List<String> links = new ArrayList<>();
        try {
            // Build a query string, e.g., "Grade 6-8 Science Physics playlist"
            String query = grade + " " + category + " " + subject + " playlist";
            String encodedQuery = URLEncoder.encode(query, "UTF-8");
            String urlStr = "https://www.googleapis.com/youtube/v3/search?part=snippet"
                    + "&q=" + encodedQuery
                    + "&type=playlist"
                    + "&maxResults=5"   // Limit the results; adjust as needed
                    + "&key=" + API_KEY;

            URL url = new URL(urlStr);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");

            int responseCode = conn.getResponseCode();
            if(responseCode == HttpURLConnection.HTTP_OK) {
                BufferedReader in = new BufferedReader(
                        new InputStreamReader(conn.getInputStream()));
                String inputLine;
                StringBuilder responseStr = new StringBuilder();
                while ((inputLine = in.readLine()) != null) {
                    responseStr.append(inputLine);
                }
                in.close();

                // Parse the JSON response using GSON
                JsonObject jsonResponse = JsonParser.parseString(responseStr.toString()).getAsJsonObject();
                JsonArray items = jsonResponse.getAsJsonArray("items");
                for (JsonElement item : items) {
                    JsonObject itemObj = item.getAsJsonObject();
                    JsonObject idObj = itemObj.getAsJsonObject("id");
                    if (idObj.has("playlistId")) {
                        String playlistId = idObj.get("playlistId").getAsString();
                        String playlistLink = "https://www.youtube.com/playlist?list=" + playlistId;
                        links.add(playlistLink);
                    }
                }
            } else {
                System.err.println("YouTube API request failed. Response Code: " + responseCode);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return links;
    }
}
