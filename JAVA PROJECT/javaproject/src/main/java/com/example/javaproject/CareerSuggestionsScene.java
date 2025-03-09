package com.example.javaproject;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.layout.Background;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import java.awt.Desktop;
import java.net.URI;
import java.util.List;

public class CareerSuggestionsScene {

    public static Parent build(SceneNavigator nav, Font dyslexicFont, List<String> suggestions) {
        BorderPane root = new BorderPane();
        // Set background (using bg11 for consistency)
        Background bg = UIHelper.getBackground("bg11.jpg");
        if (bg != null) {
            root.setBackground(bg);
        }

        // Center the suggestions and resources
        VBox content = new VBox(20);
        content.setPadding(new Insets(20));
        content.setAlignment(Pos.CENTER);

        Label title = new Label("Career Suggestions");
        title.setFont(dyslexicFont);

        VBox suggestionBox = new VBox(10);
        suggestionBox.setAlignment(Pos.CENTER);
        for (String suggestion : suggestions) {
            Label label = new Label("- " + suggestion);
            label.setFont(dyslexicFont);
            suggestionBox.getChildren().add(label);
        }

        // Additional resource links for more information
        Label resourcesLabel = new Label("Additional Resources:");
        resourcesLabel.setFont(dyslexicFont);
        resourcesLabel.setAlignment(Pos.CENTER);

        // Changed first link to a working alternative (jobsearch.gov)
        Hyperlink link1 = new Hyperlink("Career GuidelineBD");
        link1.setFont(dyslexicFont);
        link1.setOnAction(e -> {
            try {
                Desktop.getDesktop().browse(new URI("https://careerguidelinebd.com/"));
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });
        Hyperlink link2 = new Hyperlink("O*NET Online");
        link2.setFont(dyslexicFont);
        link2.setOnAction(e -> {
            try {
                Desktop.getDesktop().browse(new URI("https://www.onetonline.org"));
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });
        Hyperlink link3 = new Hyperlink("My Next Move");
        link3.setFont(dyslexicFont);
        link3.setOnAction(e -> {
            try {
                Desktop.getDesktop().browse(new URI("https://www.mynextmove.org"));
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        VBox linksBox = new VBox(5, link1, link2, link3);
        linksBox.setAlignment(Pos.CENTER);

        content.getChildren().addAll(title, suggestionBox, resourcesLabel, linksBox);
        root.setCenter(content);

        // Add the back button as in PeerDashboardScene
        StackPane stack = UIHelper.addParticleEffect(root);
        Node backButton = UIHelper.createBackButton(nav);
        StackPane.setAlignment(backButton, Pos.TOP_LEFT);
        StackPane.setMargin(backButton, new Insets(10, 0, 0, 10));
        stack.getChildren().add(backButton);

        return stack;
    }
}
