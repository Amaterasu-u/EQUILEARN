package com.example.javaproject;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoCursor;
import com.mongodb.client.model.Sorts;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import org.bson.Document;

import java.util.ArrayList;
import java.util.List;

public class LeaderBoardScene {

    public static Parent build(SceneNavigator nav, Font dyslexicFont) {
        // Create the main container
        VBox layout = new VBox(20);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(20));
        layout.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);

        // Optionally set a scoreboard-themed background
        Background bg = UIHelper.getBackground("leaderboard_bg.jpg"); // adjust filename if needed
        if (bg != null) {
            layout.setBackground(bg);
        }

        // Title label
        Label titleLabel = new Label("LEADERBOARD");
        titleLabel.setFont(Font.font(dyslexicFont.getFamily(), 36));
        titleLabel.setStyle("-fx-text-fill: #d9534f;");
        layout.getChildren().add(titleLabel);

        // Grid for headers + rows
        GridPane grid = new GridPane();
        grid.setHgap(40);
        grid.setVgap(15);
        grid.setAlignment(Pos.CENTER);

        // Column headers
        Label noHeader = new Label("NO");
        Label nameHeader = new Label("Name");
        Label starHeader = new Label("Star Rating");
        Label pointsHeader = new Label("Points");

        noHeader.setFont(Font.font(dyslexicFont.getFamily(), 20));
        nameHeader.setFont(Font.font(dyslexicFont.getFamily(), 20));
        starHeader.setFont(Font.font(dyslexicFont.getFamily(), 20));
        pointsHeader.setFont(Font.font(dyslexicFont.getFamily(), 20));

        // Place the headers in the grid (row 0)
        grid.add(noHeader,     0, 0);
        grid.add(nameHeader,   1, 0);
        grid.add(starHeader,   2, 0);
        grid.add(pointsHeader, 3, 0);

        // Fetch top 5 scores from DB
        List<Document> topScores = fetchTopScores(5);

        // Fill rows
        for (int i = 0; i < topScores.size(); i++) {
            Document doc = topScores.get(i);
            int rank = i + 1;

            // Get fields from doc
            String username = doc.getString("username");
            int score = doc.getInteger("score", 0); // default 0 if missing

            // For the NO column, if rank <=3 show medals, else show rank
            HBox medalOrRank = new HBox(5);
            medalOrRank.setAlignment(Pos.CENTER);
            if (rank == 1) {
                medalOrRank.getChildren().addAll(createMedalImage("medal_gold.png"), new Label("" + rank));
            } else if (rank == 2) {
                medalOrRank.getChildren().addAll(createMedalImage("medal_silver.png"), new Label("" + rank));
            } else if (rank == 3) {
                medalOrRank.getChildren().addAll(createMedalImage("medal_bronze.png"), new Label("" + rank));
            } else {
                medalOrRank.getChildren().add(new Label("" + rank));
            }

            // Name label
            Label nameLabel = new Label(username != null ? username : "-");
            nameLabel.setFont(Font.font(dyslexicFont.getFamily(), 18));

            // Star rating
            int starCount = convertScoreToStars(score);
            String starString = "★".repeat(starCount);
            Label starLabel = new Label(starString);
            starLabel.setFont(Font.font(dyslexicFont.getFamily(), 20));
            starLabel.setStyle("-fx-text-fill: #FFA500;"); // orange color for stars

            // Points label
            Label pointsLabel = new Label("" + score);
            pointsLabel.setFont(Font.font(dyslexicFont.getFamily(), 18));

            // Add to grid
            grid.add(medalOrRank, 0, rank);
            grid.add(nameLabel,   1, rank);
            grid.add(starLabel,   2, rank);
            grid.add(pointsLabel, 3, rank);
        }

        layout.getChildren().add(grid);

        // Wrap in StackPane for any particle effect, back button, etc.
        StackPane root = UIHelper.addParticleEffect(layout);

        // Optional back button
        Button backButton = UIHelper.createBackButton(nav);
        root.getChildren().add(backButton);

        return root;
    }

    /**
     * Fetch top N docs from "scores" collection, sorted by "score" descending.
     */
    private static List<Document> fetchTopScores(int n) {
        List<Document> result = new ArrayList<>();
        try {
            // retrieve from your DB connection
            MongoCollection<Document> collection =
                    DatabaseConnection.getCollection("EquiLearnDB", "scores");

            // sorted descending by "score", limit n
            try (MongoCursor<Document> cursor =
                         collection.find()
                                 .sort(com.mongodb.client.model.Sorts.descending("score"))
                                 .limit(n).iterator()) {
                while (cursor.hasNext()) {
                    result.add(cursor.next());
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result;
    }

    /**
     * Convert a score into a star rating (0..5). Tweak thresholds as you like.
     */
    private static int convertScoreToStars(int score) {
        if (score >= 90) return 5;
        if (score >= 75) return 4;
        if (score >= 60) return 3;
        if (score >= 45) return 2;
        if (score >= 30) return 1;
        return 0;
    }

    /**
     * Create an ImageView for medal icons (30x30).
     */
    private static ImageView createMedalImage(String filename) {
        // "medal_gold.png", etc. stored in src/main/resources/images/
        return UIHelper.createImageView("/images/" + filename, 30, 30);
    }
}
