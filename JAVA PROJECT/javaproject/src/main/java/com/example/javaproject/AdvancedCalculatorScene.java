package com.example.javaproject;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.control.Label;
import javafx.scene.layout.Background;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class AdvancedCalculatorScene {

    public static Parent build(SceneNavigator nav, Font dyslexicFont) {
        // Derive a bigger font for general usage.
        Font bigFont = Font.font(dyslexicFont.getFamily(), dyslexicFont.getSize() + 10);

        // Main layout with padding and background bg14
        BorderPane mainPane = new BorderPane();
        mainPane.setPadding(new Insets(20));
        Background bg = UIHelper.getBackground("bg14.jpg");
        if (bg != null) {
            mainPane.setBackground(bg);
        }

        // Title at the top with big bold fonts
        Label titleLabel = new Label("EquiLearn: Empowering every learner with inclusive education");
        titleLabel.setFont(Font.font(dyslexicFont.getFamily(), FontWeight.BOLD, dyslexicFont.getSize() + 12));
        mainPane.setTop(titleLabel);
        BorderPane.setAlignment(titleLabel, Pos.CENTER);

        // Create a display for the calculator
        TextField display = new TextField();
        display.setFont(bigFont);
        display.setEditable(false);
        display.setPrefHeight(50);

        // GridPane for calculator buttons
        GridPane grid = new GridPane();
        grid.setHgap(5);
        grid.setVgap(5);
        grid.setAlignment(Pos.CENTER);
        grid.setPadding(new Insets(10));

        // Helper lambda to create buttons that append text to the display
        java.util.function.Function<String, Button> createButton = (text) -> {
            Button btn = new Button(text);
            btn.setFont(bigFont);
            btn.setPrefSize(70, 50);
            btn.setAlignment(Pos.CENTER);
            btn.setOnAction(e -> display.appendText(text));
            addHoverEffect(btn, "-fx-background-color: lightgray;", "-fx-background-color: darkgray;");
            return btn;
        };

        // Clear button
        Button clearButton = new Button("C");
        clearButton.setFont(bigFont);
        clearButton.setPrefSize(70, 50);
        clearButton.setAlignment(Pos.CENTER);
        clearButton.setOnAction(e -> display.clear());
        addHoverEffect(clearButton, "-fx-background-color: #ff9999;", "-fx-background-color: #ff4d4d;");

        // Equals button: evaluates the expression in the display using our custom evaluator
        Button equalsButton = new Button("=");
        equalsButton.setFont(bigFont);
        equalsButton.setPrefSize(70, 50);
        equalsButton.setAlignment(Pos.CENTER);
        equalsButton.setOnAction(e -> {
            try {
                double result = evaluateExpression(display.getText());
                display.setText(Double.toString(result));
            } catch (Exception ex) {
                display.setText("Error");
            }
        });
        addHoverEffect(equalsButton, "-fx-background-color: #99ff99;", "-fx-background-color: #33cc33;");

        // Scientific function buttons: they append the function name with an opening parenthesis
        Button sinButton = new Button("sin");
        sinButton.setFont(bigFont);
        sinButton.setPrefSize(70, 50);
        sinButton.setAlignment(Pos.CENTER);
        sinButton.setOnAction(e -> display.appendText("sin("));
        addHoverEffect(sinButton, "-fx-background-color: #e6e6fa;", "-fx-background-color: #b0c4de;");

        Button cosButton = new Button("cos");
        cosButton.setFont(bigFont);
        cosButton.setPrefSize(70, 50);
        cosButton.setAlignment(Pos.CENTER);
        cosButton.setOnAction(e -> display.appendText("cos("));
        addHoverEffect(cosButton, "-fx-background-color: #e6e6fa;", "-fx-background-color: #b0c4de;");

        Button tanButton = new Button("tan");
        tanButton.setFont(bigFont);
        tanButton.setPrefSize(70, 50);
        tanButton.setAlignment(Pos.CENTER);
        tanButton.setOnAction(e -> display.appendText("tan("));
        addHoverEffect(tanButton, "-fx-background-color: #e6e6fa;", "-fx-background-color: #b0c4de;");

        Button logButton = new Button("log");
        logButton.setFont(bigFont);
        logButton.setPrefSize(70, 50);
        logButton.setAlignment(Pos.CENTER);
        logButton.setOnAction(e -> display.appendText("log("));
        addHoverEffect(logButton, "-fx-background-color: #e6e6fa;", "-fx-background-color: #b0c4de;");

        Button sqrtButton = new Button("√");
        sqrtButton.setFont(bigFont);
        sqrtButton.setPrefSize(70, 50);
        sqrtButton.setAlignment(Pos.CENTER);
        sqrtButton.setOnAction(e -> display.appendText("sqrt("));
        addHoverEffect(sqrtButton, "-fx-background-color: #e6e6fa;", "-fx-background-color: #b0c4de;");

        // Create number and operator buttons using the helper lambda
        Button btn7 = createButton.apply("7");
        Button btn8 = createButton.apply("8");
        Button btn9 = createButton.apply("9");
        Button btnDivide = createButton.apply("/");
        Button btn4 = createButton.apply("4");
        Button btn5 = createButton.apply("5");
        Button btn6 = createButton.apply("6");
        Button btnMultiply = createButton.apply("*");
        Button btn1 = createButton.apply("1");
        Button btn2 = createButton.apply("2");
        Button btn3 = createButton.apply("3");
        Button btnMinus = createButton.apply("-");
        Button btn0 = createButton.apply("0");
        Button btnDot = createButton.apply(".");
        Button btnPlus = createButton.apply("+");

        // Arrange buttons in the grid (example layout)
        grid.add(btn7, 0, 0);
        grid.add(btn8, 1, 0);
        grid.add(btn9, 2, 0);
        grid.add(btnDivide, 3, 0);

        grid.add(btn4, 0, 1);
        grid.add(btn5, 1, 1);
        grid.add(btn6, 2, 1);
        grid.add(btnMultiply, 3, 1);

        grid.add(btn1, 0, 2);
        grid.add(btn2, 1, 2);
        grid.add(btn3, 2, 2);
        grid.add(btnMinus, 3, 2);

        grid.add(btn0, 0, 3);
        grid.add(btnDot, 1, 3);
        grid.add(equalsButton, 2, 3);
        grid.add(btnPlus, 3, 3);

        // Scientific functions row
        grid.add(sinButton, 0, 4);
        grid.add(cosButton, 1, 4);
        grid.add(tanButton, 2, 4);
        grid.add(logButton, 3, 4);

        grid.add(sqrtButton, 0, 5);
        grid.add(clearButton, 1, 5, 3, 1); // Clear spans three columns

        // Combine display and grid in a VBox
        VBox centerBox = new VBox(10);
        centerBox.setAlignment(Pos.CENTER);
        centerBox.getChildren().addAll(display, grid);
        mainPane.setCenter(centerBox);

        // Wrap with particle effect and add the back button (common navigation)
        StackPane rootStack = UIHelper.addParticleEffect(mainPane);
        Node backButton = UIHelper.createBackButton(nav);
        StackPane.setAlignment(backButton, Pos.TOP_LEFT);
        StackPane.setMargin(backButton, new Insets(10, 0, 0, 10));
        rootStack.getChildren().add(backButton);

        return rootStack;
    }

    /**
     * Evaluates a simple expression.
     * Supports:
     *   - Binary operations: a+b, a-b, a*b, a/b (only one operator, no chaining)
     *   - Scientific functions: sin(x), cos(x), tan(x), log(x), sqrt(x)
     * If the expression is a plain number, returns its value.
     */
    private static double evaluateExpression(String expr) throws Exception {
        expr = expr.replaceAll("\\s", "");
        // Check for scientific function calls
        if (expr.startsWith("sin(") && expr.endsWith(")")) {
            String inner = expr.substring(4, expr.length() - 1);
            double x = Double.parseDouble(inner);
            return Math.sin(x);
        } else if (expr.startsWith("cos(") && expr.endsWith(")")) {
            String inner = expr.substring(4, expr.length() - 1);
            double x = Double.parseDouble(inner);
            return Math.cos(x);
        } else if (expr.startsWith("tan(") && expr.endsWith(")")) {
            String inner = expr.substring(4, expr.length() - 1);
            double x = Double.parseDouble(inner);
            return Math.tan(x);
        } else if (expr.startsWith("log(") && expr.endsWith(")")) {
            String inner = expr.substring(4, expr.length() - 1);
            double x = Double.parseDouble(inner);
            return Math.log(x);
        } else if (expr.startsWith("sqrt(") && expr.endsWith(")")) {
            String inner = expr.substring(5, expr.length() - 1);
            double x = Double.parseDouble(inner);
            return Math.sqrt(x);
        } else {
            // Look for a binary operator (only one operator allowed)
            int opIndex = -1;
            char op = ' ';
            for (char c : new char[]{'+', '-', '*', '/'}) {
                int index = expr.indexOf(c, 1); // start at 1 to avoid a leading minus sign
                if (index != -1) {
                    opIndex = index;
                    op = c;
                    break;
                }
            }
            if (opIndex != -1) {
                String left = expr.substring(0, opIndex);
                String right = expr.substring(opIndex + 1);
                double leftVal = Double.parseDouble(left);
                double rightVal = Double.parseDouble(right);
                switch (op) {
                    case '+':
                        return leftVal + rightVal;
                    case '-':
                        return leftVal - rightVal;
                    case '*':
                        return leftVal * rightVal;
                    case '/':
                        return leftVal / rightVal;
                }
            }
            // If no operator is found, attempt to parse the expression as a number
            return Double.parseDouble(expr);
        }
    }

    // Helper method to add a simple hover effect to buttons.
    private static void addHoverEffect(Button btn, String baseStyle, String hoverStyle) {
        btn.setStyle(baseStyle);
        btn.setOnMouseEntered(e -> btn.setStyle(hoverStyle));
        btn.setOnMouseExited(e -> btn.setStyle(baseStyle));
    }
}
