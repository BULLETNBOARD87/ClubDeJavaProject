/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.clubdejava;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

/**
 *
 * @author antho
 */
public class UiHandler {
    
    @FXML
    private Label mapLabel;

    @FXML
    private Label playerLabel;

    @FXML
    private Circle playerDot;

    @FXML
    private Label turnLabel;

    @FXML
    private Label parLabel;

    @FXML
    private Label strokesLabel;

    /**
     * Shows the map name (in its difficulty color) and its par
     */
    public void showMap(Difficulty difficulty, int par) {
        mapLabel.setText(difficulty.getDisplayName().toUpperCase());
        mapLabel.getStyleClass().add(difficulty.getDisplayName().toLowerCase() + "-pill");
        parLabel.setText("Par " + par);
    }

    /**
     * Shows whose turn it is, the turn count and that players strokes
     */
    public void showTurn(int player, Color color, int turn, int strokes) {
        playerLabel.setText("Player " + (player + 1));
        playerDot.setFill(color);
        turnLabel.setText("Turn " + turn);
        strokesLabel.setText("Strokes  " + strokes);
    }
}
   
