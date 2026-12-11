# Club De Java

Club De Java is a turn-based, top-down golf game made with **JavaFX** and **FXGL**. One to four players take turns launching their ball around a course, and the goal is to get the ball into the hole in as few shots as possible. The game has three courses (Easy, Medium and Hard), a HUD that shows the current turn, par and strokes, and a leaderboard at the end of each game.


## Features

- Title screen to choose the course (Easy, Medium or Hard) and the number of players (1 to 4)
- Drag to shoot controls with an aim guide that shows the direction and strength of the shot
- Realistic bouncing off walls using FXGL's physics engine
- Turn rotation between players, with finished players skipped automatically
- The ball only drops into the hole if it is slow enough and close to the middle
- In game HUD showing the course, the current player, the turn, the par and the strokes
- Results screen with a leaderboard sorted from fewest to most strokes, and a button to play again
- Sound effects and background music

## Requirements

- **JDK 25**
- **Apache Maven**

## How to Run

### With NetBeans

1. Clone the repository:
   ```
   git clone https://github.com/BULLETNBOARD87/ClubDeJavaProject.git
   ```
2. In NetBeans, select **File -> Open Project** and open the `ClubDeJavaProject` folder.
3. Make sure the project uses JDK 25 (**Right-click the project -> Properties -> Build -> Compile -> Java Platform**).
4. Press **Run** (F6).

### From the command line

From the project folder, run:

```
mvn clean javafx:run
```

## How to Play

1. On the title screen, choose a course and the number of players, then press **START GAME**.
2. Press on your ball, drag the mouse backwards, and release to shoot. The further you drag, the harder the shot.
3. When your ball stops, it is the next player's turn.
4. Get the ball into the hole in as few strokes as possible. When every player is in the hole, the leaderboard appears.
5. Press **RETURN TO HOME** to play another game.

More details are available in the Project Documentation (PDF), which includes a full user's guide, a design overview and troubleshooting tips.

## Project Structure

```
src/main/java/
├── module-info.java
└── com/mycompany/clubdejava/
    ├── App.java                  Main class: game flow, input, turns, sinking, maps
    ├── GolfFactory.java          Builds every entity (floor, walls, hole, balls, aim guide)
    ├── EntityType.java           Entity types: FLOOR, WALL, GOAL, BALL
    ├── BallComponent.java        Ball movement, stopping and sinking
    ├── TrajectoryComponent.java  Aim guide (drag line and launch arrow)
    ├── AudioComponent.java       Launch and goal sound effects
    ├── GolfGameProperties.java   Strokes, turn count, par and score names
    ├── GameSetup.java            Difficulty and player count chosen on the title screen
    ├── Difficulty.java           Easy, Medium and Hard, with their par
    ├── TitleController.java      Title screen controller
    ├── UiHandler.java            HUD controller
    └── ResultsController.java    Results screen controller

src/main/resources/
├── com/mycompany/clubdejava/     title.fxml, hud.fxml, results.fxml, style.css
└── assets/                       sounds and music
```

## Teamwork Summary

The project was split into three deliverables. Each member worked on their own Git branch and merged their work into `master` through pull requests. Tasks were tracked on Trello.

### Anthony Perusse

- **App class and game flow:** title screen -> game -> results -> title screen
- **Title screen design:** layout in FXML (Scene Builder) and styling in CSS
- **EntityType and GolfFactory:** creation of every entity (floor, walls, hole and balls)
- **Wall collisions:** static walls, dynamic balls and bouncing with FXGL physics
- **Player setup and turn rotation:** one ball per player, strokes per player, turn count
- **Goal / sink detection**
- **Hard map**
- **In-game visual design:** striped grass, putting green, tee box and styled walls for every map
- **Skipping finished players and end-of-game detection**
- **HUD** (`UiHandler` and `hud.fxml`)
- **Results screen** (leaderboard) and **Return To Home**

### Francesco De Ciccio

- **Drag to shoot**
- **Ball movement:** slowing down and stopping (`BallComponent`)
- **Scoring:** `GolfGameProperties`, par and score names
- **Easy map** layout and **Medium map**
- **Map loading** based on the chosen difficulty
- **Title screen logic:** selected buttons and Start enabled only when both choices are made
- **Hiding the other players' balls** during a turn
- **Aim guide** (`TrajectoryComponent`)
- **Audio:** sound effects and background music (`AudioComponent`)

## Built With

- [Java](https://www.oracle.com/java/) and [JavaFX](https://openjfx.io/) (FXML and CSS)
- [FXGL](https://github.com/AlmasB/FXGL), a game engine for JavaFX
- [Apache Maven](https://maven.apache.org/)
- Git, GitHub and Trello

## Authors

- Anthony Perusse
- Francesco De Ciccio
