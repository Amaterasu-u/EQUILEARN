package com.example.javaproject;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import java.net.URL;
import java.util.ResourceBundle;

public class TeacherDashboardController implements Initializable {

    @FXML
    private BorderPane dashboardPane;

    @FXML
    private BorderPane topBar;

    @FXML
    private Button nameButton;

    @FXML
    private Label welcomeLabel;

    @FXML
    private Button signUpLoginButton;

    @FXML
    private VBox centerContent;

    @FXML
    private GridPane grid6;

    @FXML
    private HBox circleButtons;

    @FXML
    private Button btn1, btn2, btn3, btn4, btn5, btn6;

    @FXML
    private Button circBtn1, circBtn2, circBtn3;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Example: Load a custom dyslexic font
        Font dyslexicFont = FontUtil.loadDyslexicFont();
        if (dyslexicFont != null) {
            nameButton.setFont(dyslexicFont);
            welcomeLabel.setFont(dyslexicFont);
            signUpLoginButton.setFont(dyslexicFont);
            btn1.setFont(dyslexicFont);
            btn2.setFont(dyslexicFont);
            btn3.setFont(dyslexicFont);
            btn4.setFont(dyslexicFont);
            btn5.setFont(dyslexicFont);
            btn6.setFont(dyslexicFont);
            circBtn1.setFont(dyslexicFont);
            circBtn2.setFont(dyslexicFont);
            circBtn3.setFont(dyslexicFont);
        }

        // Attach event handlers as needed
        signUpLoginButton.setOnAction(e -> {
            // For example, navigate to a teacher sign-up scene
            System.out.println("Teacher Sign Up/Login pressed.");
            // You might load another FXML or change scenes here.
        });

        // Attach other button actions similarly...
    }
}
