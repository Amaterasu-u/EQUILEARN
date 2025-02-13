package com.example.javaproject;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.layout.Background;
import javafx.scene.control.Label;
import javafx.scene.text.Font;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
public class PeerDashboardScene {

    public static Parent build(SceneNavigator nav, Font dyslexicFont) {
        // Create the main dashboard pane.
        BorderPane dashboard = new BorderPane();
        dashboard.setPadding(new Insets(20));
        Background bg = UIHelper.getBackground("bg3.jpg");
        if (bg != null) {
            dashboard.setBackground(bg);
        }

        // Build the top bar that includes the name button, welcome label, and logout button.
        BorderPane topBar = new BorderPane();
        topBar.setPadding(new Insets(10));

        Button nameButton = new Button("Name");
        nameButton.setFont(dyslexicFont);
        nameButton.setStyle("-fx-background-color: peachpuff; -fx-text-fill: #333333; -fx-font-size: 14px;");
        topBar.setLeft(nameButton);

        Label welcomeLabel = new Label("Welcome user_name");
        welcomeLabel.setFont(dyslexicFont);
        welcomeLabel.setAlignment(Pos.CENTER);
        topBar.setCenter(welcomeLabel);

// Other necessary imports

// Inside your PeerDashboardScene.build(...) method:
        Button logoutButton = new Button("Logout");
        logoutButton.setFont(dyslexicFont);
        logoutButton.setStyle("-fx-background-color: lavender; -fx-text-fill: #333333; -fx-font-size: 14px;");
        topBar.setRight(logoutButton);

// Set up the logout button action:
        logoutButton.setOnAction(e -> {
            // Clear session data.
            SessionManager.clearSession();

            // Display an information alert indicating the user has been logged out.
            Alert alert = new Alert(AlertType.INFORMATION);
            alert.setTitle("Logout");
            alert.setHeaderText(null);
            alert.setContentText("You have been logged out");
            alert.showAndWait();  // Wait until the user dismisses the alert.

            // After the user acknowledges the alert, reset the UI to the login scene.
            nav.pushCurrentRoot();
            nav.setRoot(LoginScene.build(nav, dyslexicFont, "Peer"));
        });



        // Place the top bar into the dashboard.
        dashboard.setTop(topBar);

        // Build the center content that contains various feature buttons.
        VBox centerContent = new VBox(30);
        centerContent.setAlignment(Pos.CENTER);

        GridPane grid6 = new GridPane();
        grid6.setHgap(20);
        grid6.setVgap(20);
        grid6.setAlignment(Pos.CENTER);

        String squareButtonStyle = "-fx-background-color: lightblue; -fx-text-fill: #333333; " +
                "-fx-font-size: 14px; -fx-border-color: #333333; -fx-border-width: 1px;";

        Button btn1 = new Button("Sign Language Practice");
        Button btn2 = new Button("Play online Games");
        Button btn3 = new Button("Group Project Collaboration");
        Button btn4 = new Button("Career Guide");
        Button btn5 = new Button("Homework Help");
        Button btn6 = new Button("PLay Instrument");
        btn1.setPrefSize(150, 150);
        btn2.setPrefSize(150, 150);
        btn3.setPrefSize(150, 150);
        btn4.setPrefSize(150, 150);
        btn5.setPrefSize(150, 150);
        btn6.setPrefSize(150, 150);
        Button[] squareButtons = {btn1, btn2, btn3, btn4, btn5, btn6};
        for (Button btn : squareButtons) {
            btn.setStyle(squareButtonStyle);
            btn.setFont(dyslexicFont);
        }
        grid6.add(btn1, 0, 0);
        grid6.add(btn2, 1, 0);
        grid6.add(btn3, 2, 0);
        grid6.add(btn4, 0, 1);
        grid6.add(btn5, 1, 1);
        grid6.add(btn6, 2, 1);

        HBox circleButtons = new HBox(20);
        circleButtons.setAlignment(Pos.CENTER);
        String circularButtonStyle = "-fx-background-color: lightpink; -fx-text-fill: #333333; " +
                "-fx-font-size: 14px; -fx-border-color: #333333; -fx-border-width: 1px; " +
                "-fx-background-radius: 50%; -fx-border-radius: 50%;";
        Button circBtn1 = new Button("Hand Writing practice");
        Button circBtn2 = new Button("Read Story Book");
        Button circBtn3 = new Button("Study Buddy");
        circBtn1.setPrefSize(120, 120);
        circBtn2.setPrefSize(120, 120);
        circBtn3.setPrefSize(120, 120);
        Button[] circularButtonsArr = {circBtn1, circBtn2, circBtn3};
        for (Button btn : circularButtonsArr) {
            btn.setStyle(circularButtonStyle);
            btn.setFont(dyslexicFont);
        }
        circleButtons.getChildren().addAll(circBtn1, circBtn2, circBtn3);

        centerContent.getChildren().addAll(grid6, circleButtons);
        dashboard.setCenter(centerContent);

        // Optionally, add additional visual effects and navigation buttons.
        StackPane root = UIHelper.addParticleEffect(dashboard);
        root.getChildren().add(UIHelper.createBackButton(nav));

        return root;
    }
}
