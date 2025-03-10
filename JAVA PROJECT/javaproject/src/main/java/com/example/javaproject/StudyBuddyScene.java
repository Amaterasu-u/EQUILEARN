package com.example.javaproject;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.Background;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;

public class StudyBuddyScene {

    public static Parent build(SceneNavigator nav, Font dyslexicFont) {
        // Main layout with padding and background bg15
        BorderPane mainPane = new BorderPane();
        mainPane.setPadding(new Insets(20));
        Background bg = UIHelper.getBackground("bg15.jpg");
        if (bg != null) {
            mainPane.setBackground(bg);
        }

        // Title at the top
        Label titleLabel = new Label("Study Buddy");
        titleLabel.setFont(dyslexicFont);
        mainPane.setTop(titleLabel);
        BorderPane.setAlignment(titleLabel, Pos.CENTER);

        // Center content: VBox with three large button-boxes
        VBox buttonBox = new VBox(30);
        buttonBox.setAlignment(Pos.CENTER);

        // Advanced Scientific Calculator Button (light orange)
        Button calculatorButton = new Button("Advanced Scientific Calculator");
        calculatorButton.setFont(dyslexicFont);
        calculatorButton.setPrefSize(250, 100);
        String calcBaseStyle = "-fx-background-color: #FFDAB9; -fx-text-fill: #333333; -fx-font-size: 16px;";
        String calcHoverStyle = calcBaseStyle + " -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.7), 10, 0, 0, 0);";
        calculatorButton.setStyle(calcBaseStyle);
        addHoverEffect(calculatorButton, calcBaseStyle, calcHoverStyle);
        calculatorButton.setOnAction(e -> {
            nav.pushCurrentRoot();
            nav.setRoot(AdvancedCalculatorScene.build(nav, dyslexicFont));
        });

        // Equation Solver & Plotter Button (light pink)
        Button equationButton = new Button("Equation Solver & Plotter");
        equationButton.setFont(dyslexicFont);
        equationButton.setPrefSize(250, 100);
        String eqBaseStyle = "-fx-background-color: #FFB6C1; -fx-text-fill: #333333; -fx-font-size: 16px;";
        String eqHoverStyle = eqBaseStyle + " -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.7), 10, 0, 0, 0);";
        equationButton.setStyle(eqBaseStyle);
        addHoverEffect(equationButton, eqBaseStyle, eqHoverStyle);
        equationButton.setOnAction(e -> {
            nav.pushCurrentRoot();
            nav.setRoot(EquationSolverScene.build(nav, dyslexicFont));
        });


        // Add buttons to the VBox
        buttonBox.getChildren().addAll(calculatorButton, equationButton);
        mainPane.setCenter(buttonBox);

        // Wrap with particle effect and add the back button (same as in PeerDashboardScene)
        StackPane rootStack = UIHelper.addParticleEffect(mainPane);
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
