package com.example.javaproject;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import javax.mail.*;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

public class PeerMatching {
    // Email settings (update these with your actual email credentials)
    private static final String EMAIL_USERNAME = "ibnatmatin@gmail.com";
    // Ensure the app password is a single continuous string with no spaces
    private static final String EMAIL_PASSWORD = "imwknyhygfpswfyn"; // E

    // Preset peers (50 total, each with a Bengali-style name, email, and skill set)
    private static final List<Peer> PRESET_PEERS = new ArrayList<>();

    static {
        PRESET_PEERS.add(new Peer("Momtaz",               "saveramomtaz123@gmail.com.com",        "Java, Math"));
        PRESET_PEERS.add(new Peer("Sumaiya Islam",        "sumaiya.islam@example.com",       "Chemistry, Physics"));
        PRESET_PEERS.add(new Peer("Rahim Ahmed",          "rahim.ahmed@example.com",         "C++, Java"));
        PRESET_PEERS.add(new Peer("Karim Reza",           "karim.reza@example.com",          "Biology, Writing"));
        PRESET_PEERS.add(new Peer("Marium Khan",          "marium.khan@example.com",         "Math, JavaFX"));
        PRESET_PEERS.add(new Peer("Tania Rahman",         "tania.rahman@example.com",        "Python, Physics"));
        PRESET_PEERS.add(new Peer("Rubina Sultana",       "rubina.sultana@example.com",      "History, English"));
        PRESET_PEERS.add(new Peer("Farhan Uddin",         "farhan.uddin@example.com",        "Java, C++"));
        PRESET_PEERS.add(new Peer("Fahmida Banu",         "fahmida.banu@example.com",        "Chemistry, Math"));
        PRESET_PEERS.add(new Peer("Hasan Chowdhury",      "hasan.chowdhury@example.com",     "JavaFX, Writing"));
        PRESET_PEERS.add(new Peer("Mehedi Hasan",         "mehedi.hasan@example.com",        "Physics, Java"));
        PRESET_PEERS.add(new Peer("Shakila Parvin",       "shakila.parvin@example.com",      "Biology, Math"));
        PRESET_PEERS.add(new Peer("Nusrat Jahan",         "nusrat.jahan@example.com",        "Java, Python"));
        PRESET_PEERS.add(new Peer("Riyad Ahmed",          "riyad.ahmed@example.com",         "Writing, Math"));
        PRESET_PEERS.add(new Peer("Shafiqul Islam",       "shafiqul.islam@example.com",      "Chemistry, C++"));
        PRESET_PEERS.add(new Peer("Mitu Das",             "mitu.das@example.com",            "JavaFX, History"));
        PRESET_PEERS.add(new Peer("Priyanka Roy",         "priyanka.roy@example.com",        "Python, Java"));
        PRESET_PEERS.add(new Peer("Mizanur Rahman",       "mizanur.rahman@example.com",      "Math, Physics"));
        PRESET_PEERS.add(new Peer("Masum Billah",         "masum.billah@example.com",        "Java, English"));
        PRESET_PEERS.add(new Peer("Aminul Haque",         "aminul.haque@example.com",        "C++, Biology"));
        PRESET_PEERS.add(new Peer("Afroza Begum",         "afroza.begum@example.com",        "History, Writing"));
        PRESET_PEERS.add(new Peer("Asif Chowdhury",       "asif.chowdhury@example.com",      "JavaFX, Physics"));
        PRESET_PEERS.add(new Peer("Rumki Khatun",         "rumki.khatun@example.com",        "Math, Chemistry"));
        PRESET_PEERS.add(new Peer("Shuvo Sarker",         "shuvo.sarker@example.com",        "Java, C++"));
        PRESET_PEERS.add(new Peer("Shakib Ali",           "shakib.ali@example.com",          "Physics, English"));
        PRESET_PEERS.add(new Peer("Nabil Hossain",        "nabil.hossain@example.com",       "JavaFX, Math"));
        PRESET_PEERS.add(new Peer("Tasmia Islam",         "tasmia.islam@example.com",        "Biology, Python"));
        PRESET_PEERS.add(new Peer("Bijoy Ghosh",          "bijoy.ghosh@example.com",         "History, Chemistry"));
        PRESET_PEERS.add(new Peer("Arpita Bose",          "arpita.bose@example.com",         "Java, Writing"));
        PRESET_PEERS.add(new Peer("Adrita Siddiqua",      "adrita.siddiqua@example.com",     "C++, Math"));
        PRESET_PEERS.add(new Peer("Rashedul Karim",       "rashedul.karim@example.com",      "Physics, JavaFX"));
        PRESET_PEERS.add(new Peer("Mehnaz Haque",         "mehnaz.haque@example.com",        "Python, Biology"));
        PRESET_PEERS.add(new Peer("Jannatul Ferdous",     "jannatul.ferdous@example.com",    "Chemistry, Math"));
        PRESET_PEERS.add(new Peer("Naimul Hasan",         "naimul.hasan@example.com",        "Java, C++"));
        PRESET_PEERS.add(new Peer("Mahfuzur Rahman",      "mahfuzur.rahman@example.com",     "English, Writing"));
        PRESET_PEERS.add(new Peer("Sadia Alam",           "sadia.alam@example.com",          "Math, Physics"));
        PRESET_PEERS.add(new Peer("Kamrul Arefin",        "kamrul.arefin@example.com",       "JavaFX, History"));
        PRESET_PEERS.add(new Peer("Tahmina Nasrin",       "tahmina.nasrin@example.com",      "Chemistry, Java"));
        PRESET_PEERS.add(new Peer("Imran Kabir",          "imran.kabir@example.com",         "C++, Biology"));
        PRESET_PEERS.add(new Peer("Farida Yeasmin",       "farida.yeasmin@example.com",      "Python, Math"));
        PRESET_PEERS.add(new Peer("Parvez Mahmud",        "parvez.mahmud@example.com",       "Physics, Writing"));
        PRESET_PEERS.add(new Peer("Shamima Akter",        "shamima.akter@example.com",       "JavaFX, English"));
        PRESET_PEERS.add(new Peer("Tahmid Rahman",        "tahmid.rahman@example.com",       "Math, Java"));
        PRESET_PEERS.add(new Peer("Morshedul Islam",      "morshedul.islam@example.com",     "History, Physics"));
        PRESET_PEERS.add(new Peer("Nabila Tasnim",        "nabila.tasnim@example.com",       "C++, Chemistry"));
        PRESET_PEERS.add(new Peer("Azad Khan",            "azad.khan@example.com",           "Biology, JavaFX"));
        PRESET_PEERS.add(new Peer("Tofazzal Hossain",     "tofazzal.hossain@example.com",    "Math, Writing"));
        PRESET_PEERS.add(new Peer("Urmila Shil",          "urmila.shil@example.com",         "Physics, Chemistry"));
        PRESET_PEERS.add(new Peer("Wali Ullah",           "wali.ullah@example.com",          "Java, C++"));
        PRESET_PEERS.add(new Peer("Zakia Sultana",        "zakia.sultana@example.com",       "English, History"));
    }

    // Simple model for a Peer
    private static class Peer {
        private final String name;
        private final String email;
        private final String skills;

        public Peer(String name, String email, String skills) {
            this.name = name;
            this.email = email;
            this.skills = skills;
        }

        public String getName() {
            return name;
        }

        public String getEmail() {
            return email;
        }

        public String getSkills() {
            return skills;
        }
    }

    public static void showPeerMatchingDialog(Stage primaryStage) {
        // Create the dialog window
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
                // Extract the peer name and email from the display text
                String[] parts = selectedPeer.split(" - ");
                String peerName = parts[0];
                String peerEmail = parts[1];

                // Send email
                sendEmail(
                        peerEmail,
                        "Assistance Request",
                        "Dear " + peerName + ",\n\nI would like to request your assistance.\n\nBest regards,\nStudent"
                );

                Alert alert = new Alert(Alert.AlertType.INFORMATION, "Email sent to " + peerName, ButtonType.OK);
                alert.showAndWait();
            }
        });

        dialog.initOwner(primaryStage);
        dialog.show();
    }


    private static List<String> searchPeersBySkill(String skill) {
        List<String> matchingPeers = new ArrayList<>();
        String lowercaseSkill = skill.toLowerCase();

        for (Peer peer : PRESET_PEERS) {
            if (peer.getSkills().toLowerCase().contains(lowercaseSkill)) {
                matchingPeers.add(peer.getName() + " - " + peer.getEmail());
            }
        }
        return matchingPeers;
    }


    private static void sendEmail(String to, String subject, String body) {
        Properties props = new Properties();
        // Gmail SMTP configuration
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");

        // Create mail session
        Session session = Session.getInstance(props, new javax.mail.Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(EMAIL_USERNAME, EMAIL_PASSWORD);
            }
        });

        try {
            // Construct the message
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(EMAIL_USERNAME));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to));
            message.setSubject(subject);
            message.setText(body);

            // Send the message
            Transport.send(message);
        } catch (MessagingException e) {
            e.printStackTrace();
        }
    }
}
