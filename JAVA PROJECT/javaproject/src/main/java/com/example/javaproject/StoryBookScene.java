package com.example.javaproject;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Background;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;

import java.awt.Desktop;
import java.util.List;

public class StoryBookScene {

    public static Parent build(SceneNavigator nav, Font dyslexicFont) {
        BorderPane root = new BorderPane();
        // Set background using bg13 image.
        Background bg = UIHelper.getBackground("bg13.jpg");
        if (bg != null) {
            root.setBackground(bg);
        }

        // Title at the top
        Label title = new Label("Children's Books");
        title.setFont(Font.font(dyslexicFont.getFamily(), 24));
        title.setStyle("-fx-text-fill: darkgreen;");
        root.setTop(title);
        BorderPane.setAlignment(title, Pos.CENTER);

        // VBox to hold the search controls and the list of books
        VBox mainContent = new VBox(15);
        mainContent.setPadding(new Insets(20));
        mainContent.setAlignment(Pos.TOP_CENTER);

        // --- Search Input Controls ---
        HBox searchBox = new HBox(10);
        searchBox.setAlignment(Pos.CENTER);
        TextField searchField = new TextField();
        searchField.setPromptText("Enter book title, author, or genre");
        searchField.setPrefWidth(300);
        Button searchButton = new Button("Search Books");
        searchButton.setFont(dyslexicFont);
        searchBox.getChildren().addAll(searchField, searchButton);

        // Container for the list of books (will be updated dynamically)
        VBox booksList = new VBox(15);
        booksList.setPadding(new Insets(20));
        booksList.setAlignment(Pos.TOP_CENTER);

        // Add the search controls and books list to the main content container
        mainContent.getChildren().addAll(searchBox, booksList);

        // When search button is clicked, validate input and call the BooksAPIHelper
        searchButton.setOnAction(e -> {
            booksList.getChildren().clear();
            String query = searchField.getText();
            if (query == null || query.trim().isEmpty()) {
                Alert alert = new Alert(Alert.AlertType.ERROR, "Invalid input: please enter a book title, author, or genre.");
                alert.showAndWait();
            } else {
                try {
                    List<BooksAPIHelper.Book> books = BooksAPIHelper.getBooks(query);
                    if (books.isEmpty()) {
                        Label noResult = new Label("No books found for your search.");
                        booksList.getChildren().add(noResult);
                    } else {
                        for (BooksAPIHelper.Book book : books) {
                            HBox bookItem = new HBox(10);
                            bookItem.setAlignment(Pos.CENTER_LEFT);

                            // Cover image (set width/height for uniformity)
                            ImageView coverImage = new ImageView();
                            try {
                                if (book.coverUrl != null && !book.coverUrl.isEmpty()) {
                                    Image img = new Image(book.coverUrl, 60, 80, true, true);
                                    coverImage.setImage(img);
                                } else {
                                    throw new Exception("No image");
                                }
                            } catch (Exception ex) {
                                // If image fails to load, set a default placeholder image
                                Image placeholder = new Image("https://via.placeholder.com/60x80.png?text=No+Image", 60, 80, true, true);
                                coverImage.setImage(placeholder);
                            }

                            // VBox for book details: title, author, and hyperlink.
                            VBox details = new VBox(5);
                            Label bookTitle = new Label(book.title);
                            bookTitle.setFont(Font.font(dyslexicFont.getFamily(), 16));
                            bookTitle.setStyle("-fx-text-fill: darkgreen;");
                            Label bookAuthor = new Label("by " + book.author);
                            bookAuthor.setFont(Font.font(dyslexicFont.getFamily(), 14));
                            bookAuthor.setStyle("-fx-text-fill: darkgreen;");
                            Hyperlink ebookLink = new Hyperlink("read book");
                            ebookLink.setFont(dyslexicFont);
                            ebookLink.setStyle("-fx-text-fill: blue;");
                            ebookLink.setOnAction(event -> {
                                try {
                                    Desktop.getDesktop().browse(new java.net.URI(book.previewLink));
                                } catch (Exception ex) {
                                    ex.printStackTrace();
                                }
                            });
                            details.getChildren().addAll(bookTitle, bookAuthor, ebookLink);

                            bookItem.getChildren().addAll(coverImage, details);
                            booksList.getChildren().add(bookItem);
                        }
                    }
                } catch (IllegalArgumentException ex) {
                    Alert alert = new Alert(Alert.AlertType.ERROR, ex.getMessage());
                    alert.showAndWait();
                }
            }
        });

        ScrollPane scrollPane = new ScrollPane(mainContent);
        scrollPane.setFitToWidth(true);
        root.setCenter(scrollPane);

        // Back button to return to the previous scene.
        Button backButton = new Button("Back");
        backButton.setFont(dyslexicFont);
        backButton.setOnAction(e -> nav.popCurrentRoot());
        root.setBottom(backButton);
        BorderPane.setAlignment(backButton, Pos.CENTER);
        BorderPane.setMargin(backButton, new Insets(10));

        return root;
    }
}
