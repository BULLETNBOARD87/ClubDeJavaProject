/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.clubdejava;

import java.util.ArrayList;
import java.util.List;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

/**
 * Controller of results.fxml. Shows the leaderboard at the end of a game.
 */
public class ResultsController {

    private static final String[] PLACES = {"1st", "2nd", "3rd", "4th"};

    @FXML
    private Label courseLabel;

    @FXML
    private VBox leaderboard;

    /**
     * Ranks the leaderboard from fewest to most strokes
     */
    public void showResults(GolfGameProperties properties, int players) {
        
        courseLabel.setText(GameSetup.getDifficulty().getDisplayName() + "  -  Par " + properties.getPar());

        // player numbers (0 = player 1) sorted by their strokes
        List<Integer> order = new ArrayList<>();
        for (int i = 0; i < players; i++) {
            order.add(i);
        }
        order.sort((a, b) -> properties.getStrokes(a) - properties.getStrokes(b));

        for (int place = 0; place < order.size(); place++) {
            int player = order.get(place);
            leaderboard.getChildren().add(makeRow(place, player, properties));
        }
    }

    /**
     * One line of the leaderboard for their place in board, ball color, player, strokes and score name
     */
    private HBox makeRow(int place, int player, GolfGameProperties properties) {
        
        int strokes = properties.getStrokes(player);

        Label placeLabel = new Label(PLACES[place]);
        placeLabel.getStyleClass().add("result-place");

        Circle dot = new Circle(12, GolfFactory.PLAYER_COLORS[player]);
        dot.setStroke(Color.BLACK);
        dot.setStrokeWidth(2);

        Label nameLabel = new Label("Player " + (player + 1));
        nameLabel.getStyleClass().add("result-name");

        String strokesText = strokes + " strokes";
        
        if (strokes == 1) {
            strokesText = "1 stroke";
        }
        
        Label strokesLabel = new Label(strokesText);
        strokesLabel.getStyleClass().add("result-text");

        Label scoreLabel = new Label(properties.getScoreName(strokes));
        scoreLabel.getStyleClass().add("result-score");

        HBox row = new HBox(16, placeLabel, dot, nameLabel, strokesLabel, scoreLabel);
        
        row.setAlignment(Pos.CENTER_LEFT);
        row.setMaxWidth(640);
        row.getStyleClass().add("result-row");
        
        return row;
    }
    
    @FXML
    private void onReturnHome() {
        App.returnToTitle();
    }
}
