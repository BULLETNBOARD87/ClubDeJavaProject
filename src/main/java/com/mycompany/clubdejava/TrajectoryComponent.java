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
    
    private static final double ARROW_GAP = 8;
    private static final double HEAD_SIZE = 8;

    private final Group root = new Group();
    private final Line dragLine = new Line();
    private final Group launchGuide = new Group();
    private final Line launchLine = new Line();
    private final Polyline arrowHead = new Polyline();

    private BallComponent ball;
    private boolean aiming = false;

    
}
