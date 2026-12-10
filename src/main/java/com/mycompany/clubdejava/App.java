package com.mycompany.clubdejava;



import static com.almasb.fxgl.dsl.FXGLForKtKt.*;
import javafx.geometry.Point2D;
import javafx.scene.input.MouseEvent;

import com.almasb.fxgl.app.GameApplication;
import com.almasb.fxgl.app.GameSettings;
import com.almasb.fxgl.entity.SpawnData;
import com.almasb.fxgl.physics.CollisionHandler;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import java.io.IOException;

import com.almasb.fxgl.dsl.FXGL;
import javafx.event.ActionEvent;
import static com.almasb.fxgl.dsl.FXGL.getGameScene;
import static com.almasb.fxgl.dsl.FXGL.getGameWorld;
import static com.almasb.fxgl.dsl.FXGL.spawn;
import static com.almasb.fxgl.dsl.FXGL.getPhysicsWorld;
import com.almasb.fxgl.entity.Entity;
import java.util.ArrayList;
import java.util.List;

/**
 * Club De Java: a turn-based, top-down golf game.
 */
public class App extends GameApplication {
  
    public static final int WIDTH = 1100;
    public static final int HEIGHT = 700;
    
    private static int INITIAL_X = 0;
    private static int INITIAL_Y = 0;
    
    private static final double RADIUS = 20;
    private static final double POWER = 4.0;
    
    private static final double SINK_DISTANCE = 15;
    private static final double SINK_SPEED = 300;

    private static BallComponent ballComponent;
    private static final List<BallComponent> balls = new ArrayList<>();
    private static int currentPlayer = 0;
    
    private boolean dragging = false;
    private boolean shotInProgress = false;
    
    private static final GolfGameProperties properties = new GolfGameProperties();

    private static Parent titleScreen;
    
    private static Parent hudNode;
    private static UiHandler hud;
    private static Parent resultsScreen;
    private static TrajectoryComponent trajectory;
    
    

    public static void main(String[] args) {
        launch(args);
    }
    
    @Override
    protected void initSettings(GameSettings settings) {
        settings.setWidth(WIDTH);
        settings.setHeight(HEIGHT);
        settings.setTitle("Club De Java");
        settings.setIntroEnabled(false);

        settings.setManualResizeEnabled(true);   // lets you resize and maximize the window
        settings.setPreserveResizeRatio(true);   // keeps the 1100x700 shape so no stretching
    }
    
        @Override
    protected void initGame() {
        // GolfFactory creates the entities when we call spawn("name")
        getGameWorld().addEntityFactory(new GolfFactory());
    }
    
        @Override
    protected void initPhysics() {
        // the game is seen from the top so we shouldnt need any gravity
        getPhysicsWorld().setGravity(0, 0);
        
        getPhysicsWorld().addCollisionHandler(new CollisionHandler(EntityType.BALL, EntityType.GOAL) {
            @Override
            protected void onCollision(Entity ball, Entity goal) {
                BallComponent b = ball.getComponent(BallComponent.class);
                if (b.isSunk()) {
                    return;
                }

                double distance = b.getCenter().distance(goal.getCenter());
                if (distance <= SINK_DISTANCE && b.getSpeed() < SINK_SPEED) {
                    b.sink();
                }
            }
        });
    }

    @Override
    protected void initInput() {
        getInput().addEventHandler(MouseEvent.MOUSE_PRESSED, e -> {
            // NO BALL YET WHILE TITLE SCREEN IS SHOWN IF NOT IT INSTANTLY CRASHES WHEN YOU CLICK SOMEWHERE
            if (ballComponent == null) {
                return;
            }
            
            // STOPS SHOOTING WHILE BALL IS ROLLING
            if (shotInProgress) {
                return;
            }
            
            if (ballComponent.isSunk()) {
                return;
            }
            
            Point2D mouse = getInput().getMousePositionWorld();
            dragging = ballComponent.getCenter().distance(mouse) <= RADIUS;

            if (dragging) {
                trajectory.startAiming(ballComponent);
            }
        });

        getInput().addEventHandler(MouseEvent.MOUSE_RELEASED, e -> {
            if (!dragging) return;
            dragging = false;
            trajectory.stopAiming();  

            Point2D drag = getInput().getMousePositionWorld().subtract(ballComponent.getCenter());
            ballComponent.launch(drag.multiply(-POWER));
            properties.recordLaunch();

            properties.addStroke(currentPlayer);
            
            updateHud();
            

            shotInProgress = true;
        });
    }
    
    @Override
    protected void onUpdate(double tpf) {
        // WHEN THE BALL THAT WAS SHOT STOPS ROLLING THE SHOT IS OVER
        
        if (shotInProgress && ballComponent.isStopped()) {
            shotInProgress = false;
            
            nextPlayer();
        }
    }
    
    private void nextPlayer() {

        if (allBallsSunk()) {
            showResults();
            return;
        }

        // NEEDED TO SKIP PLAYERS WHEN THEY DONE IF NOT WONT BE ABLE TO SHOOT
        do {
            currentPlayer = (currentPlayer + 1) % balls.size();

            if (currentPlayer == 0) {
                properties.nextTurn();
            }
        } while (balls.get(currentPlayer).isSunk());

        ballComponent = balls.get(currentPlayer);

        showCurrentBallOnTop();
        
        updateHud();
    }

    private static boolean allBallsSunk() {
        for (BallComponent ball : balls) {
            if (!ball.isSunk()) {
                return false;
            }
        }
        return true;
    }
    
    @Override
    protected void initUI() {
        showTitleScreen();
    }

    private static void showTitleScreen() {
        try {
            titleScreen = FXMLLoader.load(App.class.getResource("title.fxml"));
            titleScreen.getStylesheets().add(App.class.getResource("style.css").toString());
            titleScreen.addEventFilter(ActionEvent.ACTION, e -> FXGL.play("click.wav"));
            getGameScene().addUINode(titleScreen);
        } catch (IOException e) {
            throw new RuntimeException("Could not load title.fxml", e);
        }
    }
    
  
    public static void startGame() {
        
        getGameScene().removeUINode(titleScreen);
        properties.reset();
        properties.startCourse(GameSetup.getDifficulty().getPar());
        buildCourse();
        FXGL.loopBGM("spinning.mp3");
        showHud();
    }
    
    /**
     * Loads the HUD and puts it on top of the course
     */
    private static void showHud() {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("hud.fxml"));
            hudNode = loader.load();
            hudNode.getStylesheets().add(App.class.getResource("style.css").toString());
            hud = loader.getController();
        } catch (IOException e) {
            throw new RuntimeException("Could not load hud.fxml", e);
        }

        hud.showMap(GameSetup.getDifficulty(), properties.getPar());
        updateHud();
        getGameScene().addUINode(hudNode);
    }

    private static void updateHud() {
        hud.showTurn(currentPlayer, GolfFactory.PLAYER_COLORS[currentPlayer], properties.getTurn(), properties.getStrokes(currentPlayer));
    }
    
    /**
     * Hides the HUD and shows the leaderboard
     */
    private static void showResults() {
        
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("results.fxml"));
            resultsScreen = loader.load();
            resultsScreen.getStylesheets().add(App.class.getResource("style.css").toString());
            resultsScreen.addEventFilter(ActionEvent.ACTION, e -> FXGL.play("click.wav"));
            ResultsController results = loader.getController();
            results.showResults(properties, balls.size());
        } catch (IOException e) {
            throw new RuntimeException("Could not load results.fxml", e);
        }

        getGameScene().removeUINode(hudNode);
        getGameScene().addUINode(resultsScreen);
    }
    
    /**
     * Clears the course and goes back to the title screen for a new game
     */
    public static void returnToTitle() {
        getGameScene().removeUINode(resultsScreen);

        for (Entity entity : getGameWorld().getEntitiesCopy()) {
            entity.removeFromWorld();
        }

        balls.clear();
        ballComponent = null;
        currentPlayer = 0;
        GameSetup.reset();

        showTitleScreen();
    }

    /**
     * Builds the courses that the players will play on.
     */
    private static void buildCourse() {
        
        String[] defaultWalls = {
            "0, 0, 1100, 40",
            "0, 660, 1100, 40",
            "0, 40, 51, 620",
            "1049, 40, 51, 620",
        };
        placeWalls(defaultWalls);
                
        if (GameSetup.getDifficulty() == Difficulty.EASY) {
            INITIAL_X = 955;
            INITIAL_Y = 520;
            String[] walls = {
                "430, 212, 670, 257",   
            };
            placeWalls(walls);
            spawnFloor(968, 135, INITIAL_X + 10, INITIAL_Y + 10);
            spawn("goal", 948, 115);
            spawnBalls(INITIAL_X, INITIAL_Y);
        } else if (GameSetup.getDifficulty() == Difficulty.MEDIUM) {
            INITIAL_X = 955;
            INITIAL_Y = 520;
            
            String [] walls = {
                "130,173,165,36",   
                "295,172,57,488",   
                "147,278,63,117",   
                "52,465,164,36",   
                
                "552,42,57,488",    
                "455,484,233,45",  

                "701,173,233,45", 
                "791,218,57,444",
            };
            placeWalls(walls);
            spawnFloor(89, 621, INITIAL_X + 10, INITIAL_Y + 10);
            spawn("goal", 69, 601);
            spawnBalls(INITIAL_X, INITIAL_Y);
        } else if (GameSetup.getDifficulty() == Difficulty.HARD) {
            INITIAL_X = 110;
            INITIAL_Y = 90;
            String[] walls = {
                "200, 40, 40, 530",
                "400, 130, 40, 530",
                "600, 40, 40, 530",
                "800, 130, 40, 530",
                "285, 300, 70, 70",
                "485, 200, 70, 70",
                "685, 430, 70, 70",
                "880, 520, 120, 20",
            };
            placeWalls(walls);
            spawnFloor(960, 600, INITIAL_X + 10, INITIAL_Y + 10);
            spawn("goal", 940, 580);
            spawnBalls(INITIAL_X, INITIAL_Y);
        }
       
    }
    
    // NEW SPAWNFLOOR METHOD FOR GRASS, AREA AROUND HOLE AND TEE WHERE BALL STARTS
    
    private static void spawnFloor(double holeX, double holeY, double teeX, double teeY) {
        spawn("floor", new SpawnData(0, 0)
                .put("holeX", holeX)
                .put("holeY", holeY)
                .put("teeX", teeX)
                .put("teeY", teeY));
    }
    
    private static void spawnBalls(int initialX, int initialY) {
    int players = GameSetup.getPlayerCount();
    if (players == 0) {
        players = 1;
    }
    
    balls.clear();
    currentPlayer = 0;

    for (int i = 0; i < players; i++) {
        Entity ball = spawn("ball", new SpawnData(initialX, initialY).put("color", GolfFactory.PLAYER_COLORS[i]));

        balls.add(ball.getComponent(BallComponent.class));
    }
    
    ballComponent = balls.get(0);
    
    showCurrentBallOnTop();
    trajectory = spawn("trajectory").getComponent(TrajectoryComponent.class);
    
    }
    
    private static void showCurrentBallOnTop() {
        for (BallComponent ball : balls) {
            boolean isCurrent = (ball == ballComponent);
            ball.getEntity().getViewComponent().setVisible(isCurrent && !ball.isSunk());
        }
    }
    
    
    /**
     * Will spawns a wall at the given x,y coordinate and also with the giben size.
     */
    private static void spawnWall(double x, double y, double width, double height) {
        spawn("wall", new SpawnData(x, y)
                .put("width", width)
                .put("height", height));
    }
    
    /**
     * Places walls in a course.
     * @param walls the coordinates of the walls to place.
     */
    private static void placeWalls(String[] walls) {
        for (String wall : walls) {
                String[] p = wall.split(",");
                spawnWall(
                    Double.parseDouble(p[0].trim()),
                    Double.parseDouble(p[1].trim()),
                    Double.parseDouble(p[2].trim()),
                    Double.parseDouble(p[3].trim())
                );
            }
    }
}
