package com.example.javaproject;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Background;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import org.bson.Document;

public class VisuallyImpairedSignUpScene {
    private static final String CONNECTION_STRING = "mongodb+srv://ibnatmatin:connectdata@cluster0.y1agf.mongodb.net/?retryWrites=true&w=majority&appName=Cluster0";
    private static MongoClient mongoClient = MongoClients.create(CONNECTION_STRING);
    private static final String DB_NAME = "EquiLearnDB";
    private static final String COLLECTION_NAME = "visuallyimpaired";

    public static Parent build(SceneNavigator nav, Font font, SpeechService speechService) {
        VBox layout = new VBox(20);
        layout.setAlignment(Pos.CENTER);
        layout.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        Background bg = UIHelper.getBackground("bg9.jpg");
        if (bg != null) {
            layout.setBackground(bg);
        }

        Label titleLabel = new Label("Visually Impaired Student Sign Up");
        titleLabel.setFont(font);
        titleLabel.setStyle("-fx-text-fill: #333333;");

        HBox emailBox = createFixedAnswerBox("Email", font, speechService);
        HBox usernameBox = createFixedAnswerBox("Username", font, speechService);
        HBox passwordBox = createFixedAnswerBox("Password", font, speechService);

        Button signUpButton = new Button("Sign Up");
        signUpButton.setFont(font);
        signUpButton.setOnAction(e -> {
            TextField emailField = (TextField) emailBox.getChildren().get(0);
            TextField usernameField = (TextField) usernameBox.getChildren().get(0);
            TextField passwordField = (TextField) passwordBox.getChildren().get(0);

            Document newUser = new Document("email", emailField.getText())
                    .append("username", usernameField.getText())
                    .append("password", passwordField.getText());
            try {
                MongoDatabase database = mongoClient.getDatabase(DB_NAME);
                MongoCollection<Document> collection = database.getCollection(COLLECTION_NAME);
                collection.insertOne(newUser);
                EmailSender.sendEmail(emailField.getText(), "Welcome to EquiLearn", "Dear " + usernameField.getText() + ",\n\nWelcome to EquiLearn! We are thrilled to have you join us. Your determination and courage are truly inspiring, and we are here to support you every step of the way. Together, we can achieve great things!\n\nBest regards,\nEquiLearn Team");
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Sign Up Successful");
                alert.setHeaderText(null);
                alert.setContentText("You have successfully signed up!");
                alert.showAndWait();
                nav.pushCurrentRoot();
                nav.setRoot(VisuallyImpairedLoginScene.build(nav, font, speechService));
            } catch (Exception ex) {
                ex.printStackTrace();
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Sign Up Failed");
                alert.setHeaderText(null);
                alert.setContentText("There was an error signing you up. Please try again.");
                alert.showAndWait();
            }
        });

        Button voiceActivation = VoiceActivationButton.create(speechService);

        Button ttsButton = new Button("🔊 Read Instructions");
        ttsButton.setFont(font);
        ttsButton.setOnAction(e -> {
            String instructions = "Please enter your email, username, and password. " +
                    "Use the microphone button next to each field to enter the information by voice. " +
                    "Once entered, the field will be fixed.";
            speechService.speakText(instructions);
        });

        layout.getChildren().addAll(titleLabel, emailBox, usernameBox, passwordBox, signUpButton, voiceActivation, ttsButton);

        layout.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.SPACE) {
                String instructions = "Please enter your email, username, and password, then click Sign Up.";
                speechService.speakText(instructions);
            }
        });
        layout.setFocusTraversable(true);
        layout.requestFocus();

        StackPane root = UIHelper.addParticleEffect(layout);
        root.getChildren().add(UIHelper.createBackButton(nav));
        return root;
    }

    private static HBox createFixedAnswerBox(String prompt, Font font, SpeechService speechService) {
        TextField field = new TextField();
        field.setPromptText(prompt);
        field.setMaxWidth(250);
        field.setStyle("-fx-font-size: 18px; -fx-pref-height: 40px;");
        HBox box = new HBox(10);
        box.setAlignment(Pos.CENTER);
        Button micButton = new Button("🎤");
        micButton.setFont(font);
        micButton.setOnAction(e -> {
            speechService.startSpeechToText(recognizedText -> {
                Platform.runLater(() -> {
                    field.setText(recognizedText);
                    field.setEditable(false);
                    micButton.setDisable(true);
                });
                speechService.stopSpeechToText();
            });
        });
        box.getChildren().addAll(field, micButton);
        return box;
    }
}