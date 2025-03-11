package com.example.javaproject;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.Background;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.bson.Document;
import org.bson.conversions.Bson;

import javax.mail.*;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

import static com.mongodb.client.model.Filters.regex;

public class PeerMatching {
    // MongoDB connection settings
    private static final String CONNECTION_STRING = "mongodb+srv://username:password@cluster0.mongodb.net/?retryWrites=true&w=majority";
    private static final String DB_NAME = "EquiLearnDB";
    private static final String COLLECTION_NAME = "peers";

    // Email settings
    private static final String EMAIL_USERNAME = "ibnatmatin@gmail.com";
    private static final String EMAIL_PASSWORD = "imwknyhygfpswfyn";

    public static void showPeerMatchingDialog(Stage primaryStage) {
        // Create the dialog
        Stage dialog = new Stage();
        dialog.setTitle("Peer Matching");

        // Input field for skill criteria
        TextField skillField = new TextField();
        skillField.setPromptText("Enter skill to search for");

        // Button to initiate search
        Button searchButton = new Button("Search");

        // ListView to display matching peers
        ListView<String> peerListView = new ListView<>();

        // Button to send email request
        Button sendEmailButton = new Button("Send Email Request");
        sendEmailButton.setDisable(true);

        // Layout setup
        VBox layout = new VBox(10, skillField, searchButton, peerListView, sendEmailButton);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(20));
        Scene scene = new Scene(layout, 400, 300);
        dialog.setScene(scene);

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
                String[] peerDetails = selectedPeer.split(" - ");
                String peerName = peerDetails[0];
                String peerEmail = peerDetails[1];
                sendEmail(peerEmail, "Assistance Request", "Dear " + peerName + ",\n\nI would like to request your assistance.\n\nBest regards,\nStudent");
                Alert alert = new Alert(Alert.AlertType.INFORMATION, "Email sent to " + peerName, ButtonType.OK);
                alert.showAndWait();
            }
        });

        dialog.initOwner(primaryStage);
        dialog.show();
    }

    private static List<String> searchPeersBySkill(String skill) {
        List<String> peers = new ArrayList<>();
        try (MongoClient mongoClient = MongoClients.create(CONNECTION_STRING)) {
            MongoDatabase database = mongoClient.getDatabase(DB_NAME);
            MongoCollection<Document> collection = database.getCollection(COLLECTION_NAME);
            Bson filter = regex("skills", skill, "i"); // Case-insensitive regex search
            for (Document doc : collection.find(filter)) {
                String name = doc.getString("username");
                String email = doc.getString("email");
                peers.add(name + " - " + email);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return peers;
    }

    private static void sendEmail(String to, String subject, String body) {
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
        } catch (MessagingException e) {
            e.printStackTrace();
        }
    }
}