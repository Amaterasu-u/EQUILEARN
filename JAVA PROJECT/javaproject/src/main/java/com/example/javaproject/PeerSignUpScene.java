package com.example.javaproject;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import org.bson.Document;

public class PeerSignUpScene {

    // MongoDB connection settings
    private static final String CONNECTION_STRING = "mongodb+srv://ibnatmatin:connectdata@cluster0.y1agf.mongodb.net/?retryWrites=true&w=majority&appName=Cluster0";
    private static final String DB_NAME = "EquiLearnDB";
    private static final String COLLECTION_NAME = "peers";

    public static Parent build(SceneNavigator nav, Font dyslexicFont) {
        // A VBox layout for all the sign-up elements
        VBox layout = new VBox(20);
        layout.setAlignment(Pos.CENTER);
        layout.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);

        // Set background image (bg7.jpg) if available
        Background bg = UIHelper.getBackground("bg7.jpg");
        if (bg != null) {
            layout.setBackground(bg);
        }

        // Derive a larger font for UI elements (except the back button)
        Font bigFont = Font.font(dyslexicFont.getFamily(), dyslexicFont.getSize() + 8);
        // Derive a big bold font for the top title
        Font titleFont = Font.font(dyslexicFont.getFamily(), FontWeight.BOLD, dyslexicFont.getSize() + 12);

        // Title at the top center in big bold fonts
        Label mainTitle = new Label("EquiLearn: Empowering every learner with inclusive education");
        mainTitle.setFont(titleFont);
        mainTitle.setStyle("-fx-text-fill: #333333;");

        // Labels and text fields
        Label label = new Label("Peer Sign Up");
        label.setFont(bigFont);
        label.setStyle("-fx-text-fill: #333333;");

        TextField emailField = new TextField();
        emailField.setPromptText("Email");
        emailField.setFont(bigFont);
        emailField.setMaxWidth(250);

        TextField usernameField = new TextField();
        usernameField.setPromptText("Username");
        usernameField.setFont(bigFont);
        usernameField.setMaxWidth(250);

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");
        passwordField.setFont(bigFont);
        passwordField.setMaxWidth(250);

        PasswordField confirmPasswordField = new PasswordField();
        confirmPasswordField.setPromptText("Confirm Password");
        confirmPasswordField.setFont(bigFont);
        confirmPasswordField.setMaxWidth(250);

        TextField skillsField = new TextField();
        skillsField.setPromptText("Your Skills (comma-separated)");
        skillsField.setFont(bigFont);
        skillsField.setMaxWidth(250);

        // Sign Up Button: bigger, text centered, rounded corners
        Button signUpButton = new Button("Sign Up");
        signUpButton.setFont(bigFont);
        signUpButton.setPrefSize(200, 60);
        signUpButton.setStyle("-fx-background-radius: 15px;");
        signUpButton.setAlignment(Pos.CENTER);
        signUpButton.setOnAction(e -> {
            String email = emailField.getText().trim();
            String username = usernameField.getText().trim();
            String password = passwordField.getText();
            String confirmPassword = confirmPasswordField.getText();
            String skills = skillsField.getText().trim();

            // Check if password and confirmation match
            if (!password.equals(confirmPassword)) {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Sign Up Failed");
                alert.setHeaderText(null);
                alert.setContentText("Passwords do not match.");
                alert.showAndWait();
                return;
            }

            // Connect to MongoDB and insert the peer document
            try (MongoClient mongoClient = MongoClients.create(CONNECTION_STRING)) {
                MongoDatabase database = mongoClient.getDatabase(DB_NAME);
                MongoCollection<Document> collection = database.getCollection(COLLECTION_NAME);

                // Check if the username already exists
                Document query = new Document("username", username);
                Document existing = collection.find(query).first();
                if (existing != null) {
                    Alert alert = new Alert(Alert.AlertType.ERROR);
                    alert.setTitle("Sign Up Failed");
                    alert.setHeaderText(null);
                    alert.setContentText("Username already exists.");
                    alert.showAndWait();
                    return;
                }

                // Create the peer document
                Document newPeer = new Document("email", email)
                        .append("username", username)
                        .append("password", password)
                        .append("skills", skills);
                collection.insertOne(newPeer);
                System.out.println("Peer signed up successfully.");

                // Optionally, send a welcome email
                EmailSender.sendEmail(email, "Welcome to EquiLearn",
                        "Dear " + username + ",\n\nWelcome to EquiLearn! We are excited to have you join as a peer volunteer.\n\nBest regards,\nEquiLearn Team");

                // Inform the user that sign-up was successful
                Alert successAlert = new Alert(Alert.AlertType.INFORMATION);
                successAlert.setTitle("Sign Up Successful");
                successAlert.setHeaderText(null);
                successAlert.setContentText("You have successfully signed up!");
                successAlert.showAndWait();

                // Navigate to the login scene
                nav.pushCurrentRoot();
                nav.setRoot(LoginScene.build(nav, dyslexicFont, "Peer"));
            } catch (Exception ex) {
                ex.printStackTrace();
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Sign Up Failed");
                alert.setHeaderText(null);
                alert.setContentText("An error occurred during sign up. Please try again.");
                alert.showAndWait();
            }
        });

        // Add all nodes to the layout
        layout.getChildren().addAll(
                mainTitle,  // New top title
                label,
                emailField,
                usernameField,
                passwordField,
                confirmPasswordField,
                skillsField,
                signUpButton
        );

        // Wrap the layout in a StackPane to add particle effects and a single back button
        StackPane rootPane = UIHelper.addParticleEffect(layout);
        Node backButton = UIHelper.createBackButton(nav);
        StackPane.setAlignment(backButton, Pos.TOP_LEFT);
        StackPane.setMargin(backButton, new Insets(10));
        rootPane.getChildren().add(backButton);

        return rootPane;
    }
}
