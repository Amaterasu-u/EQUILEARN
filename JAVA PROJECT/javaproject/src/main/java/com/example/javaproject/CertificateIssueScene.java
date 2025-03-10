package com.example.javaproject;

import javafx.embed.swing.SwingFXUtils;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.SnapshotParameters;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.WritableImage;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.stage.FileChooser;
import java.awt.Desktop;
import java.io.File;

public class CertificateIssueScene {

    public static Parent build(SceneNavigator nav, Font dyslexicFont) {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(20));
        Background bg = UIHelper.getBackground("bg17.jpg");
        // Title at the top
        Label titleLabel = new Label("Issue Certificate");
        titleLabel.setFont(dyslexicFont);
        titleLabel.setAlignment(Pos.CENTER);
        root.setTop(titleLabel);
        BorderPane.setAlignment(titleLabel, Pos.CENTER);

        // Center content (form for certificate details)
        VBox centerBox = new VBox(15);
        centerBox.setPadding(new Insets(10));
        centerBox.setAlignment(Pos.TOP_LEFT);

        // Student Name and Grade
        Label nameLabel = new Label("Student Name:");
        nameLabel.setFont(dyslexicFont);
        TextField nameField = new TextField();

        Label gradeLabel = new Label("Student Grade:");
        gradeLabel.setFont(dyslexicFont);
        TextField gradeField = new TextField();

        // Subjects section: teacher inputs subject name, score, and grade.
        Label subjectsLabel = new Label("Subjects, Scores, and Grades:");
        subjectsLabel.setFont(dyslexicFont);
        VBox subjectsBox = new VBox(10);
        // Add an initial subject row.
        subjectsBox.getChildren().add(createSubjectRow(dyslexicFont));

        Button addSubjectButton = new Button("Add Subject");
        addSubjectButton.setFont(dyslexicFont);
        addSubjectButton.setOnAction(e -> subjectsBox.getChildren().add(createSubjectRow(dyslexicFont)));

        // Comments and Recommendations
        Label commentsLabel = new Label("Comments and Recommendations:");
        commentsLabel.setFont(dyslexicFont);
        TextArea commentsArea = new TextArea();
        commentsArea.setPrefRowCount(4);

        // Button for adding student image (passport size)
        Button addImageButton = new Button("Add Student Image");
        addImageButton.setFont(dyslexicFont);
        ImageView studentImageView = new ImageView();
        studentImageView.setFitWidth(150);
        studentImageView.setFitHeight(150);
        studentImageView.setPreserveRatio(true);
        addImageButton.setOnAction(e -> {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Select Student Image (Passport Size)");
            FileChooser.ExtensionFilter imageFilter = new FileChooser.ExtensionFilter("Images", "*.jpg", "*.jpeg", "*.png");
            fileChooser.getExtensionFilters().add(imageFilter);
            File selectedFile = fileChooser.showOpenDialog(root.getScene().getWindow());
            if (selectedFile != null) {
                Image img = new Image(selectedFile.toURI().toString());
                studentImageView.setImage(img);
            }
        });

        // Signature whiteboard (Canvas for teacher's signature)
        Label signatureLabel = new Label("Signature (Draw Here):");
        signatureLabel.setFont(dyslexicFont);
        Canvas signatureCanvas = new Canvas(300, 100);
        signatureCanvas.setStyle("-fx-border-color: black;");
        setupSignatureDrawing(signatureCanvas);

        // Generate Certificate PDF Button
        Button generatePDFButton = new Button("Generate Certificate PDF");
        generatePDFButton.setFont(dyslexicFont);
        generatePDFButton.setOnAction(e -> {
            try {
                String studentName = nameField.getText();
                String studentGrade = gradeField.getText();
                String comments = commentsArea.getText();

                // Aggregate subjects info into a table-like string.
                StringBuilder subjectsInfo = new StringBuilder();
                subjectsInfo.append("Subject\tScore\tGrade\n");
                subjectsInfo.append("-------------------------------------\n");
                for (Node node : subjectsBox.getChildren()) {
                    if (node instanceof HBox) {
                        HBox row = (HBox) node;
                        String subject = ((TextField) row.getChildren().get(0)).getText();
                        String score = ((TextField) row.getChildren().get(1)).getText();
                        String subjGrade = ((TextField) row.getChildren().get(2)).getText();
                        subjectsInfo.append(subject).append("\t").append(score).append("\t").append(subjGrade).append("\n");
                    }
                }

                // Get signature image from canvas snapshot.
                WritableImage signatureSnapshot = signatureCanvas.snapshot(new SnapshotParameters(), null);

                // Call CertificateGenerator to create the PDF.
                File certificateFile = CertificateGenerator.generateCertificate(
                        studentName, studentGrade, subjectsInfo.toString(), comments,
                        studentImageView.getImage(), signatureSnapshot
                );

                // Open the generated certificate PDF.
                if (certificateFile != null) {
                    Desktop.getDesktop().open(certificateFile);
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                Alert alert = new Alert(Alert.AlertType.ERROR, "Error generating certificate PDF: " + ex.getMessage());
                alert.showAndWait();
            }
        });

        // Assemble the form.
        centerBox.getChildren().addAll(
                nameLabel, nameField,
                gradeLabel, gradeField,
                subjectsLabel, subjectsBox, addSubjectButton,
                commentsLabel, commentsArea,
                addImageButton, studentImageView,
                signatureLabel, signatureCanvas,
                generatePDFButton
        );

        // Wrap the form in a ScrollPane for scrolling.
        ScrollPane centerScroll = new ScrollPane(centerBox);
        centerScroll.setFitToWidth(true);
        root.setCenter(centerScroll);

        // Dynamic resizing: bind root's dimensions to the scene.
        root.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null) {
                root.prefWidthProperty().bind(newScene.widthProperty());
                root.prefHeightProperty().bind(newScene.heightProperty());
            }
        });

        // Wrap in a StackPane and add the back button.
        StackPane rootStack = new StackPane(root);
        Node backButton = UIHelper.createBackButton(nav);
        StackPane.setAlignment(backButton, Pos.TOP_LEFT);
        StackPane.setMargin(backButton, new Insets(10));
        rootStack.getChildren().add(backButton);

        return rootStack;
    }

    // Helper method to create a subject input row.
    private static HBox createSubjectRow(Font font) {
        TextField subjectField = new TextField();
        subjectField.setPromptText("Subject Name");
        subjectField.setFont(font);

        TextField scoreField = new TextField();
        scoreField.setPromptText("Score");
        scoreField.setFont(font);

        TextField gradeField = new TextField();
        gradeField.setPromptText("Grade");
        gradeField.setFont(font);

        HBox row = new HBox(10, subjectField, scoreField, gradeField);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    // Setup the canvas for signature drawing.
    private static void setupSignatureDrawing(Canvas canvas) {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.setLineWidth(2);

        canvas.addEventHandler(MouseEvent.MOUSE_PRESSED, e -> {
            gc.beginPath();
            gc.moveTo(e.getX(), e.getY());
            gc.stroke();
        });

        canvas.addEventHandler(MouseEvent.MOUSE_DRAGGED, e -> {
            gc.lineTo(e.getX(), e.getY());
            gc.stroke();
        });
    }
}
