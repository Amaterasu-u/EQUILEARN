package com.example.javaproject;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.Background;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class EquationSolverScene {

    public static Parent build(SceneNavigator nav, Font dyslexicFont) {
        // Main layout with padding and background bg16
        BorderPane mainPane = new BorderPane();
        mainPane.setPadding(new Insets(20));
        Background bg = UIHelper.getBackground("bg16.jpg");
        if (bg != null) {
            mainPane.setBackground(bg);
        }

        // Derive a larger font for all UI elements (except back button)
        Font bigFont = Font.font(dyslexicFont.getFamily(), dyslexicFont.getSize() + 6);
        // Derive a big bold font for the title.
        Font titleFont = Font.font(dyslexicFont.getFamily(), FontWeight.BOLD, dyslexicFont.getSize() + 12);

        // Title at the top with the new text in big bold fonts
        Label titleLabel = new Label("EquiLearn: Empowering every learner with inclusive education");
        titleLabel.setFont(titleFont);
        titleLabel.setStyle("-fx-text-fill: #333333;");
        mainPane.setTop(titleLabel);
        BorderPane.setAlignment(titleLabel, Pos.CENTER);

        // Center content: VBox for the equation solver UI components
        VBox centerBox = new VBox(15);
        centerBox.setAlignment(Pos.CENTER);
        centerBox.setPadding(new Insets(20));

        // Input fields for quadratic coefficients
        HBox coeffBox = new HBox(10);
        coeffBox.setAlignment(Pos.CENTER);

        Label aLabel = new Label("a:");
        aLabel.setFont(bigFont);
        TextField aField = new TextField();
        aField.setPrefWidth(50);
        aField.setFont(bigFont);

        Label bLabel = new Label("b:");
        bLabel.setFont(bigFont);
        TextField bField = new TextField();
        bField.setPrefWidth(50);
        bField.setFont(bigFont);

        Label cLabel = new Label("c:");
        cLabel.setFont(bigFont);
        TextField cField = new TextField();
        cField.setPrefWidth(50);
        cField.setFont(bigFont);

        coeffBox.getChildren().addAll(aLabel, aField, bLabel, bField, cLabel, cField);

        // Button to solve equation, using bigger font, centered text, and rounded corners.
        Button solveButton = new Button("Solve Equation");
        solveButton.setFont(bigFont);
        solveButton.setStyle("-fx-background-radius: 15px; -fx-font-size: " + bigFont.getSize() + "px;");
        solveButton.setAlignment(Pos.CENTER);

        // Label to display the solution
        Label solutionLabel = new Label("Solution:");
        solutionLabel.setFont(bigFont);

        // Canvas for plotting the function (400x300)
        Canvas plotCanvas = new Canvas(400, 300);
        GraphicsContext gc = plotCanvas.getGraphicsContext2D();

        // Set up the action for the solve button
        solveButton.setOnAction(e -> {
            try {
                double a = Double.parseDouble(aField.getText());
                double b = Double.parseDouble(bField.getText());
                double c = Double.parseDouble(cField.getText());

                // Solve quadratic equation: ax^2 + bx + c = 0
                double discriminant = b * b - 4 * a * c;
                String solText;
                if (a == 0) {
                    // Handle linear case: bx + c = 0
                    if (b != 0) {
                        double solution = -c / b;
                        solText = "Linear solution: " + solution;
                    } else {
                        solText = "Invalid Equation";
                    }
                } else if (discriminant < 0) {
                    solText = "No real solutions.";
                } else if (discriminant == 0) {
                    double solution = -b / (2 * a);
                    solText = "One solution: " + solution;
                } else {
                    double solution1 = (-b + Math.sqrt(discriminant)) / (2 * a);
                    double solution2 = (-b - Math.sqrt(discriminant)) / (2 * a);
                    solText = "Two solutions: " + solution1 + " and " + solution2;
                }
                solutionLabel.setText("Solution: " + solText);

                // Plot the function f(x) = ax^2 + bx + c
                plotFunction(gc, a, b, c, plotCanvas.getWidth(), plotCanvas.getHeight());
            } catch (NumberFormatException ex) {
                solutionLabel.setText("Please enter valid numbers.");
            }
        });

        // Add all components to the center box
        centerBox.getChildren().addAll(coeffBox, solveButton, solutionLabel, plotCanvas);
        mainPane.setCenter(centerBox);

        // Wrap with particle effect and add the back button (only one back button is added)
        StackPane rootStack = UIHelper.addParticleEffect(mainPane);
        Node backButton = UIHelper.createBackButton(nav);
        StackPane.setAlignment(backButton, Pos.TOP_LEFT);
        StackPane.setMargin(backButton, new Insets(10, 0, 0, 10));
        rootStack.getChildren().add(backButton);

        return rootStack;
    }

    /**
     * Plot the function f(x)=ax^2+bx+c on the given GraphicsContext.
     * The plot is drawn with x range from -10 to 10.
     */
    private static void plotFunction(GraphicsContext gc, double a, double b, double c, double width, double height) {
        // Clear previous drawing
        gc.clearRect(0, 0, width, height);

        // Draw axes
        gc.setStroke(Color.GRAY);
        gc.setLineWidth(1);
        // X-axis: horizontal line at y = height/2
        gc.strokeLine(0, height / 2, width, height / 2);
        // Y-axis: vertical line at x = width/2
        gc.strokeLine(width / 2, 0, width / 2, height);

        // Draw the function
        gc.setStroke(Color.BLUE);
        gc.setLineWidth(2);
        double scaleX = width / 20;  // since x range is 20 units (-10 to 10)
        double scaleY = height / 20; // arbitrary scale for y; adjust if needed

        // Move the origin to the center
        double prevX = -10;
        double prevY = a * prevX * prevX + b * prevX + c;
        double prevScreenX = (prevX + 10) * scaleX;
        double prevScreenY = height - ((prevY + 10) * scaleY);

        for (double x = -10; x <= 10; x += 0.1) {
            double y = a * x * x + b * x + c;
            double screenX = (x + 10) * scaleX;
            double screenY = height - ((y + 10) * scaleY);
            gc.strokeLine(prevScreenX, prevScreenY, screenX, screenY);
            prevScreenX = screenX;
            prevScreenY = screenY;
        }
    }
}
