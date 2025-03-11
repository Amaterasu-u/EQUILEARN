package com.example.javaproject;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.effect.DropShadow;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import javax.mail.*;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

import com.mongodb.client.MongoCollection;
import org.bson.Document;

public class PeerMatching {

    // Email settings (update these with your actual email credentials)
    private static final String EMAIL_USERNAME = "ibnatmatin@gmail.com";
    private static final String EMAIL_PASSWORD = "imwknyhygfpswfyn"; // Ensure this is correct

    // MongoDB collection for peers
    private static final String DATABASE_NAME = "EquiLearnDB";
    private static final String COLLECTION_NAME = "peers";

    public static void showPeerMatchingDialog(Stage primaryStage) {
        // Create the dialog window
        Stage dialog = new Stage();
        dialog.initStyle(StageStyle.TRANSPARENT); // Make the stage transparent
        dialog.setOpacity(0.9); // 90% opacity

        // Create the dialog content
        VBox layout = new VBox(10);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(20));
        layout.setStyle("-fx-background-color: rgba(255, 255, 255, 0.9); -fx-background-radius: 10;");

        // Title label
        Label titleLabel = new Label("Peer Matching");
        titleLabel.setStyle("-fx-font-size: 18px; -fx-text-fill: #4A4A4A;");

        // Input field for skill criteria
        TextField skillField = new TextField();
        skillField.setPromptText("Enter skill to search for");
        skillField.setStyle("-fx-background-color: white; -fx-text-fill: #4A4A4A;");

        // Button to initiate search
        Button searchButton = new Button("Search");
        searchButton.setStyle("-fx-background-color: #32CD32; -fx-text-fill: white;");

        // ListView to display matching peers
        ListView<String> peerListView = new ListView<>();
        peerListView.setPrefHeight(150);
        peerListView.setStyle("-fx-background-color: white; -fx-text-fill: #4A4A4A;");

        // Button to send email request
        Button sendEmailButton = new Button("Send Email Request");
        sendEmailButton.setStyle("-fx-background-color: #1E90FF; -fx-text-fill: white;");
        sendEmailButton.setDisable(true);

        // Back button to navigate to the StudentDashboard
        Button backButton = new Button("Back");
        backButton.setStyle("-fx-background-color: #FF6347; -fx-text-fill: white;");
        backButton.setOnAction(e -> dialog.close());

        // Add drop shadow effect
        DropShadow dropShadow = new DropShadow();
        dropShadow.setRadius(10);
        dropShadow.setOffsetX(3);
        dropShadow.setOffsetY(3);
        dropShadow.setColor(Color.color(0, 0, 0, 0.5));
        layout.setEffect(dropShadow);

        // Add components to the layout
        layout.getChildren().addAll(titleLabel, skillField, searchButton, peerListView, sendEmailButton, backButton);

        // Search button action
        searchButton.setOnAction(e -> {
            String skill = skillField.getText().trim();
            if (!skill.isEmpty()) {
                List<String> matchingPeers = searchPeersBySkill(skill);
                peerListView.getItems().setAll(matchingPeers);
                sendEmailButton.setDisable(matchingPeers.isEmpty());
            }
        });

        // Send email button action
        sendEmailButton.setOnAction(e -> {
            String selectedPeer = peerListView.getSelectionModel().getSelectedItem();
            if (selectedPeer != null) {
                String[] parts = selectedPeer.split(" - ");
                if (parts.length == 2) { // Ensure the string is properly formatted
                    String peerName = parts[0];
                    String peerEmail = parts[1];

                    if (peerName != null && peerEmail != null) {
                        // Run email sending in a separate thread
                        new Thread(() -> {
                            boolean emailSent = sendEmail(
                                    peerEmail,
                                    "Assistance Request",
                                    "Dear " + peerName + ",\n\nI would like to request your assistance.\n\nBest regards,\nStudent"
                            );

                            // Update UI on the JavaFX Application Thread
                            javafx.application.Platform.runLater(() -> {
                                if (emailSent) {
                                    showTransparentAlert("Email sent to " + peerName);
                                } else {
                                    showTransparentAlert("Failed to send email.");
                                }
                            });
                        }).start();
                    } else {
                        showTransparentAlert("Invalid peer information.");
                    }
                } else {
                    showTransparentAlert("Invalid peer format.");
                }
            } else {
                showTransparentAlert("No peer selected.");
            }
        });

        // Create the scene
        Scene scene = new Scene(layout, 400, 300);
        scene.setFill(Color.TRANSPARENT); // Transparent scene background
        dialog.setScene(scene);

        // Center the dialog relative to the primary stage
        dialog.initOwner(primaryStage);
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.show();
    }

    private static List<String> searchPeersBySkill(String skill) {
        List<String> matchingPeers = new ArrayList<>();
        String lowercaseSkill = skill.toLowerCase();

        try {
            // Fetch peers from MongoDB
            MongoCollection<Document> collection = DatabaseConnection.getCollection(DATABASE_NAME, COLLECTION_NAME);

            // Create a MongoDB query to find peers with the specified skill
            Document query = new Document("skills", new Document("$regex", lowercaseSkill).append("$options", "i"));
            System.out.println("Searching for skill: " + lowercaseSkill);
            System.out.println("Query: " + query.toJson());

            for (Document peer : collection.find(query)) {
                String peerName = peer.getString("username"); // Use "username" instead of "name"
                String peerEmail = peer.getString("email");
                String peerSkills = peer.getString("skills");

                // Log the peer's skills for debugging
                System.out.println("Peer: " + peerName + ", Skills: " + peerSkills);

                if (peerName != null && peerEmail != null) {
                    matchingPeers.add(peerName + " - " + peerEmail);
                }
            }

            System.out.println("Matching peers: " + matchingPeers);
        } catch (Exception e) {
            e.printStackTrace();
            showTransparentAlert("Failed to fetch peers from the database.");
        }

        return matchingPeers;
    }

    private static boolean sendEmail(String to, String subject, String body) {
        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");

        Session session = Session.getInstance(props, new javax.mail.Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(EMAIL_USERNAME, EMAIL_PASSWORD);
            }
        });

        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(EMAIL_USERNAME));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to));
            message.setSubject(subject);
            message.setText(body);
            Transport.send(message);
            return true; // Email sent successfully
        } catch (MessagingException e) {
            e.printStackTrace();
            return false; // Email failed to send
        }
    }

    private static void showTransparentAlert(String message) {
        Stage alertStage = new Stage();
        alertStage.initStyle(StageStyle.TRANSPARENT); // Make the stage transparent
        alertStage.setOpacity(0.9); // 90% opacity

        VBox alertLayout = new VBox(10);
        alertLayout.setAlignment(Pos.CENTER);
        alertLayout.setPadding(new Insets(20));
        alertLayout.setStyle("-fx-background-color: rgba(255, 255, 255, 0.9); -fx-background-radius: 10;");

        Label alertLabel = new Label(message);
        alertLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: #4A4A4A;");

        Button okButton = new Button("OK");
        okButton.setStyle("-fx-background-color: #1E90FF; -fx-text-fill: white;");
        okButton.setOnAction(e -> alertStage.close());

        alertLayout.getChildren().addAll(alertLabel, okButton);

        Scene alertScene = new Scene(alertLayout, 300, 150);
        alertScene.setFill(Color.TRANSPARENT); // Transparent scene background
        alertStage.setScene(alertScene);

        // Center the alert relative to the primary stage
        alertStage.initModality(Modality.APPLICATION_MODAL);
        alertStage.showAndWait();
    }
}