package com.example.javaproject;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.Background;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class StudyBuddyScene {

    public static Parent build(SceneNavigator nav, Font dyslexicFont) {
        // Derive a larger font for buttons and labels (increase by 12 points).
        Font bigFont = Font.font(dyslexicFont.getFamily(), dyslexicFont.getSize() + 12);
        // Derive a big bold font for the title (increase by 20 points).
        Font titleFont = Font.font(dyslexicFont.getFamily(), FontWeight.BOLD, dyslexicFont.getSize() + 20);

        // Main layout with padding and background bg15.
        BorderPane mainPane = new BorderPane();
        mainPane.setPadding(new Insets(20));
        Background bg = UIHelper.getBackground("bg18.jpg");
        if (bg != null) {
            mainPane.setBackground(bg);
        }

        // Title at the top middle.
        // Replace the old title with the new one.
        Label titleLabel = new Label("EquiLearn: Empowering every learner with inclusive education");
        titleLabel.setFont(titleFont);
        titleLabel.setStyle("-fx-text-fill: #333333;");
        titleLabel.setAlignment(Pos.CENTER);
        mainPane.setTop(titleLabel);
        BorderPane.setAlignment(titleLabel, Pos.CENTER);

        // Center content: VBox with two large button-boxes.
        VBox buttonBox = new VBox(30);
        buttonBox.setAlignment(Pos.CENTER);

        // Advanced Scientific Calculator Button (light orange).
        Button calculatorButton = new Button("Scientific Calculator");
        calculatorButton.setFont(bigFont);
        // Increase preferred size.
        calculatorButton.setPrefSize(300, 120);
        // New style: larger font size (24px) with rounded corners.
        String calcBaseStyle = "-fx-background-color: #FFDAB9; -fx-text-fill: #333333; -fx-font-size: 24px; -fx-background-radius: 15px;";
        String calcHoverStyle = calcBaseStyle + " -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.7), 10, 0, 0, 0);";
        calculatorButton.setStyle(calcBaseStyle);
        addHoverEffect(calculatorButton, calcBaseStyle, calcHoverStyle);
        calculatorButton.setAlignment(Pos.CENTER);
        calculatorButton.setOnAction(e -> {
            nav.pushCurrentRoot();
            nav.setRoot(AdvancedCalculatorScene.build(nav, dyslexicFont));
        });

        // Equation Solver & Plotter Button (light pink).
        Button equationButton = new Button("Equation Solver");
        equationButton.setFont(bigFont);
        equationButton.setPrefSize(300, 120);
        String eqBaseStyle = "-fx-background-color: #FFB6C1; -fx-text-fill: #333333; -fx-font-size: 24px; -fx-background-radius: 15px;";
        String eqHoverStyle = eqBaseStyle + " -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.7), 10, 0, 0, 0);";
        equationButton.setStyle(eqBaseStyle);
        addHoverEffect(equationButton, eqBaseStyle, eqHoverStyle);
        equationButton.setAlignment(Pos.CENTER);
        equationButton.setOnAction(e -> {
            nav.pushCurrentRoot();
            nav.setRoot(EquationSolverScene.build(nav, dyslexicFont));
        });

        // Add buttons to the VBox.
        buttonBox.getChildren().addAll(calculatorButton, equationButton);
        mainPane.setCenter(buttonBox);

        // Wrap with particle effect.
        StackPane rootStack = UIHelper.addParticleEffect(mainPane);
        // Back Button: add only one, unmodified.
        Node backButton = UIHelper.createBackButton(nav);
        StackPane.setAlignment(backButton, Pos.TOP_LEFT);
        StackPane.setMargin(backButton, new Insets(10, 0, 0, 10));
        rootStack.getChildren().add(backButton);

        return rootStack;
    }

    private static void addHoverEffect(Button btn, String baseStyle, String hoverStyle) {
        btn.setOnMouseEntered(e -> btn.setStyle(hoverStyle));
        btn.setOnMouseExited(e -> btn.setStyle(baseStyle));
    }
}
