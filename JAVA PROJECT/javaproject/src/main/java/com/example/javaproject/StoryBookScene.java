package com.example.javaproject;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Background;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;

import java.awt.Desktop;
import java.util.ArrayList;
import java.util.List;

// StoryBookScene displays a scrollable list of 10 children’s books with cover images on the left, title, author, and a hyperlink.
// It uses "bg13.jpg" as its background.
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

        // VBox to hold the list of books
        VBox booksList = new VBox(15);
        booksList.setPadding(new Insets(20));

        // Populate the list with 10 sample books using updated cover image URLs.
        List<Book> books = new ArrayList<>();
        books.add(new Book("Alice's Adventures in Wonderland", "Lewis Carroll",
                "https://www.gutenberg.org/ebooks/11",
                "https://www.gutenberg.org/cache/epub/11/pg11.cover.medium.jpg"));
        books.add(new Book("The Wonderful Wizard of Oz", "L. Frank Baum",
                "https://www.gutenberg.org/ebooks/55",
                "https://www.gutenberg.org/cache/epub/55/pg55.cover.medium.jpg"));
        books.add(new Book("Peter Pan", "J.M. Barrie",
                "https://www.gutenberg.org/ebooks/16",
                "https://www.gutenberg.org/cache/epub/16/pg16.cover.medium.jpg"));
        books.add(new Book("Treasure Island", "Robert Louis Stevenson",
                "https://www.gutenberg.org/ebooks/120",
                "https://www.gutenberg.org/cache/epub/120/pg120.cover.medium.jpg"));
        books.add(new Book("The Secret Garden", "Frances Hodgson Burnett",
                "https://www.gutenberg.org/ebooks/17396",
                "https://www.gutenberg.org/cache/epub/17396/pg17396.cover.medium.jpg"));  // if not available, consider a placeholder
        books.add(new Book("Little Women", "Louisa May Alcott",
                "https://www.gutenberg.org/ebooks/514",
                "https://www.gutenberg.org/cache/epub/514/pg514.cover.medium.jpg"));  // if not available, a placeholder can be used
        books.add(new Book("Grimm's Fairy Tales", "The Brothers Grimm",
                "https://www.gutenberg.org/ebooks/2591",
                "https://www.gutenberg.org/cache/epub/2591/pg2591.cover.medium.jpg"));  // if available
        books.add(new Book("Hans Christian Andersen Fairy Tales", "Hans Christian Andersen",
                "https://www.gutenberg.org/ebooks/27200",
                "https://www.gutenberg.org/cache/epub/27200/pg27200.cover.medium.jpg"));  // if available
        books.add(new Book("The Jungle Book", "Rudyard Kipling",
                "https://www.gutenberg.org/ebooks/236",
                "https://www.gutenberg.org/cache/epub/236/pg236.cover.medium.jpg"));
        books.add(new Book("Heidi", "Johanna Spyri",
                "https://www.gutenberg.org/ebooks/1448",
                "https://www.gutenberg.org/cache/epub/1448/pg1448.cover.medium.jpg"));  // if not available, placeholder

        // For each book, create an HBox with a cover image, book details, and a hyperlink labeled "read book" in blue.
        for (Book book : books) {
            HBox bookItem = new HBox(10);
            bookItem.setAlignment(Pos.CENTER_LEFT);

            // Cover image (set width/height for uniformity)
            ImageView coverImage = new ImageView();
            try {
                Image img = new Image(book.coverUrl, 60, 80, true, true);
                coverImage.setImage(img);
            } catch (Exception e) {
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
            ebookLink.setOnAction(e -> {
                try {
                    Desktop.getDesktop().browse(new java.net.URI(book.pdfUrl));
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            });
            details.getChildren().addAll(bookTitle, bookAuthor, ebookLink);

            bookItem.getChildren().addAll(coverImage, details);
            booksList.getChildren().add(bookItem);
        }

        ScrollPane scrollPane = new ScrollPane(booksList);
        scrollPane.setFitToWidth(true);
        root.setCenter(scrollPane);

        // Back button to return to the PeerDashboardScene.
        Button backButton = new Button("Back");
        backButton.setFont(dyslexicFont);
        backButton.setOnAction(e -> nav.popCurrentRoot());
        root.setBottom(backButton);
        BorderPane.setAlignment(backButton, Pos.CENTER);
        BorderPane.setMargin(backButton, new Insets(10));

        return root;
    }

    // Inner class to hold book data.
    private static class Book {
        String title;
        String author;
        String pdfUrl;
        String coverUrl;

        public Book(String title, String author, String pdfUrl, String coverUrl) {
            this.title = title;
            this.author = author;
            this.pdfUrl = pdfUrl;
            this.coverUrl = coverUrl;
        }
    }
}
