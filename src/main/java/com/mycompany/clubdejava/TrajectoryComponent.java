/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.clubdejava;

import com.almasb.fxgl.dsl.FXGL;
import com.almasb.fxgl.entity.component.Component;
import javafx.geometry.Point2D;
import javafx.scene.Group;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.scene.shape.Polyline;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;


/**
 *
 * @author super
 */
public class TrajectoryComponent extends Component {
    
    private static final double MIN_DRAG = 5;
    private static final double MAX_DRAG = 200;

    private static final double MIN_ARROW_LENGTH = 30;
    private static final double MAX_ARROW_LENGTH = 250;
    
    private static final double ARROW_GAP = 0;
    private static final double HEAD_SIZE = 8;

    private final Group root = new Group();
    private final Line dragLine = new Line();
    private final Group launchGuide = new Group();
    private final Line launchLine = new Line();
    private final Polyline arrowHead = new Polyline();

    private BallComponent ball;
    private boolean aiming = false;

    public TrajectoryComponent() {
        dragLine.setStroke(Color.web("#ff2a2a"));
        dragLine.setStrokeWidth(3);
        dragLine.setStrokeLineCap(StrokeLineCap.ROUND);

        Color yellow = Color.web("#ffe600");

        launchLine.setStroke(yellow);
        launchLine.setStrokeWidth(5);
        launchLine.setStrokeLineCap(StrokeLineCap.ROUND);

        arrowHead.setStroke(yellow);
        arrowHead.setStrokeWidth(5);
        arrowHead.setStrokeLineCap(StrokeLineCap.ROUND);
        arrowHead.setStrokeLineJoin(StrokeLineJoin.ROUND);
        arrowHead.setFill(null);

        launchGuide.getChildren().addAll(launchLine, arrowHead);
        root.getChildren().addAll(dragLine, launchGuide);

        root.setMouseTransparent(true);
        root.setVisible(false);
    }
    
    @Override
    public void onAdded() {
        entity.getViewComponent().addChild(root);
    }
    
    /**
     * Sets which ball the guide follows.
     * @param ball the ball to guide the aim for.
     */
    public void setBall(BallComponent ball) {
        this.ball = ball;
        if (aiming) {
            stopAiming();
        }
    }
    
    /**
     * Shows the aim guide for the current ball.
     */
    public void startAiming() {
        if (ball == null) {
            return;
        }
        aiming = true;
        redraw();
        root.setVisible(true);
    }
    
    /**
     * Same as the other startAiming(), but switches the ball to follow.
     * @param ball the new ball to follow.
     */
    public void startAiming(BallComponent ball) {
        setBall(ball);
        startAiming();
    }
    
    /**
     * Hides the aim guide.
     */
    public void stopAiming() {
        aiming = false;
        root.setVisible(false);
    }
    
    @Override
    public void onUpdate(double tpf) {
        if (aiming && ball != null) {
            redraw();
        }
    }
    
    /**
     * Redraws the aim guide to fit the user's current drag.
     */
    private void redraw() {
        Point2D center = ball.getCenter();
        Point2D mouse = FXGL.getInput().getMousePositionWorld();
        Point2D drag = mouse.subtract(center);
        double dragLength = drag.magnitude();

        boolean outsideBall = dragLength > GolfFactory.BALL_RADIUS;
        dragLine.setVisible(outsideBall);
        if (outsideBall) {
            Point2D edge = center.add(drag.normalize().multiply(GolfFactory.BALL_RADIUS));
            dragLine.setStartX(edge.getX());
            dragLine.setStartY(edge.getY());
            dragLine.setEndX(mouse.getX());
            dragLine.setEndY(mouse.getY());
        }

        boolean pulledBack = dragLength >= MIN_DRAG;
        launchGuide.setVisible(pulledBack);
        if (!pulledBack) {
            return;
        }

        Point2D direction = drag.normalize().multiply(-1);
        double strength = Math.min(dragLength / MAX_DRAG, 1.0);
        double length = MIN_ARROW_LENGTH + strength * (MAX_ARROW_LENGTH - MIN_ARROW_LENGTH);

        Point2D start = center.add(direction.multiply(GolfFactory.BALL_RADIUS + ARROW_GAP));
        Point2D tip = start.add(direction.multiply(length));

        launchLine.setStartX(start.getX());
        launchLine.setStartY(start.getY());
        launchLine.setEndX(tip.getX());
        launchLine.setEndY(tip.getY());

        Point2D back = tip.subtract(direction.multiply(HEAD_SIZE));
        Point2D normal = new Point2D(-direction.getY(), direction.getX());
        Point2D left = back.add(normal.multiply(HEAD_SIZE));
        Point2D right = back.subtract(normal.multiply(HEAD_SIZE));

        arrowHead.getPoints().setAll(
                left.getX(), left.getY(),
                tip.getX(), tip.getY(),
                right.getX(), right.getY());
    }
    
}
