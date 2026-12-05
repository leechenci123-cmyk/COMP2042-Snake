package com.comp2042.view;

import com.comp2042.model.coin.Coin;
import com.comp2042.model.game.Game;
import com.comp2042.model.game.LevelConfig;
import com.comp2042.model.game.LevelManager;
import com.comp2042.model.game.Obstacle;
import com.comp2042.model.snake.Direction;
import com.comp2042.model.snake.EnemySnake;
import com.comp2042.model.snake.Snake;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.SnapshotParameters;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.TextAlignment;
import javafx.stage.Screen;
import javafx.stage.Stage;

import java.awt.*;
import java.util.List;

/**
 * JavaFX view layer responsible for rendering the game canvas (board, coins, obstacles,
 * and stateless sprite-based snakes), top status pills, HUD score label, level banner,
 * fullscreen scaling, and end-game overlay controls.
 */
public class GameView {

    private static final String CSS_PATH = "resources/views/styling.css";

    private Canvas gridCanvas;
    private GraphicsContext gc;

    private Label scoreLabel;
    private Label boostLabel;
    private Label effectLabel;
    private Label muteLabel;
    private HBox statusBar;
    private Label levelBannerLabel;
    private VBox endGameOverlay;
    private Label endGameTitleLabel;
    private Label endGameScoreLabel;

    private Runnable onRestart;
    private Runnable onMainMenu;

    private final Game game;
    private final LevelManager levelManager;
    private double initX;
    private double initY;
    private double fullScale = 1;
    private boolean fullsize = false;
    private boolean pvpMode = false;

    /**
     * Constructs a {@link GameView} bound to the given game configuration and level manager.
     *
     * @param game         current game configuration and score model
     * @param levelManager level progression manager providing board themes and targets
     */
    public GameView(Game game, LevelManager levelManager) {
        this.game = game;
        this.levelManager = levelManager;
    }

    /**
     * Configures whether the view is rendering a local PvP match (keeping both snakes visible on death).
     *
     * @param pvpMode {@code true} for PvP mode; {@code false} for single-player
     */
    public void setPvpMode(boolean pvpMode) {
        this.pvpMode = pvpMode;
    }

    /**
     * Initializes the canvas and HUD nodes for a single-snake scene.
     *
     * @param scene    target gameplay {@link Scene}
     * @param snek     player snake
     * @param coins    active coins
     * @param obstacle board obstacles
     */
    public void makeScene(Scene scene, Snake snek, List<Coin> coins, Obstacle obstacle) {
        makeScene(scene, snek, coins, obstacle, null);
    }

    /**
     * Initializes the canvas, status bar, banners, and end-game overlay for a gameplay scene.
     *
     * @param scene      target gameplay {@link Scene}
     * @param snek       player snake
     * @param coins      active coins
     * @param obstacle   board obstacles
     * @param enemySnake optional AI rival or Player 2 snake
     */
    public void makeScene(Scene scene, Snake snek, List<Coin> coins, Obstacle obstacle, EnemySnake enemySnake) {
        gridCanvas = new Canvas(scene.getWidth(), scene.getHeight());
        initX = scene.getWidth();
        initY = scene.getHeight();
        gc = gridCanvas.getGraphicsContext2D();
        drawGrid(coins, snek, obstacle, enemySnake);

        scoreLabel = new Label();
        scoreLabel.setId("scoreLabel");
        scoreLabel.getStylesheets().add(CSS_PATH);
        scoreLabel.setVisible(true);
        updateScoreLabel();

        boostLabel = new Label("BOOST!");
        boostLabel.setId("boostLabel");
        boostLabel.getStylesheets().add(CSS_PATH);
        boostLabel.setVisible(false);
        boostLabel.setManaged(false);

        effectLabel = new Label();
        effectLabel.setId("effectLabel");
        effectLabel.getStylesheets().add(CSS_PATH);
        effectLabel.setVisible(false);
        effectLabel.setManaged(false);

        boolean muted = SoundManager.getInstance().isMuted();
        muteLabel = new Label("MUTED");
        muteLabel.setId("muteLabel");
        muteLabel.getStylesheets().add(CSS_PATH);
        muteLabel.setVisible(muted);
        muteLabel.setManaged(muted);

        statusBar = new HBox(8, boostLabel, effectLabel, muteLabel);
        statusBar.setAlignment(Pos.CENTER);
        statusBar.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        statusBar.setMouseTransparent(true);

        levelBannerLabel = new Label();
        levelBannerLabel.setId("levelBannerLabel");
        levelBannerLabel.getStylesheets().add(CSS_PATH);
        levelBannerLabel.setWrapText(true);
        levelBannerLabel.setTextAlignment(TextAlignment.CENTER);
        levelBannerLabel.setMaxWidth(340);
        levelBannerLabel.setVisible(false);

        buildEndGameOverlay();
    }

    private void buildEndGameOverlay() {
        endGameTitleLabel = new Label("GAME OVER");
        endGameTitleLabel.setId("gameOverLabel");

        endGameScoreLabel = new Label("Final Score: 0");
        endGameScoreLabel.setId("endGameScoreLabel");

        Button restartButton = new Button("Restart");
        restartButton.getStyleClass().add("overlayBtn");
        restartButton.setFocusTraversable(false);
        restartButton.setOnAction(e -> {
            if (onRestart != null) {
                onRestart.run();
            }
        });

        Button mainMenuButton = new Button("Main Menu");
        mainMenuButton.getStyleClass().addAll("overlayBtn", "overlayBtnSecondary");
        mainMenuButton.setFocusTraversable(false);
        mainMenuButton.setOnAction(e -> {
            if (onMainMenu != null) {
                onMainMenu.run();
            }
        });

        endGameOverlay = new VBox(12, endGameTitleLabel, endGameScoreLabel, restartButton, mainMenuButton);
        endGameOverlay.setId("endGameOverlay");
        endGameOverlay.getStylesheets().add(CSS_PATH);
        endGameOverlay.setAlignment(Pos.CENTER);
        endGameOverlay.setPadding(new Insets(20, 28, 20, 28));
        endGameOverlay.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        endGameOverlay.setVisible(false);
    }

    /**
     * Registers the callback invoked when the Restart button on the end-game overlay is clicked.
     *
     * @param onRestart restart action callback
     */
    public void setOnRestart(Runnable onRestart) {
        this.onRestart = onRestart;
    }

    /**
     * Registers the callback invoked when the Main Menu button on the end-game overlay is clicked.
     *
     * @param onMainMenu return-to-menu action callback
     */
    public void setOnMainMenu(Runnable onMainMenu) {
        this.onMainMenu = onMainMenu;
    }

    /**
     * Toggles fullscreen scaling for a single-snake scene.
     *
     * @param fullScreen   {@code true} to enter fullscreen; {@code false} to restore windowed size
     * @param primaryStage gameplay stage
     * @param obstacle     board obstacles
     * @param snek         player snake
     * @param coins        active coins
     */
    public void scaleToFullscreen(boolean fullScreen, Stage primaryStage, Obstacle obstacle, Snake snek, List<Coin> coins) {
        scaleToFullscreen(fullScreen, primaryStage, obstacle, snek, coins, null);
    }

    /**
     * Toggles fullscreen scaling, resizing the canvas and HUD fonts and redrawing the board.
     *
     * @param fullScreen   {@code true} to enter fullscreen; {@code false} to restore windowed size
     * @param primaryStage gameplay stage
     * @param obstacle     board obstacles
     * @param snek         player snake
     * @param coins        active coins
     * @param enemySnake   optional rival or Player 2 snake
     */
    public void scaleToFullscreen(boolean fullScreen, Stage primaryStage, Obstacle obstacle,
                                  Snake snek, List<Coin> coins, EnemySnake enemySnake) {
        primaryStage.setFullScreen(fullScreen);

        double xScaling = Screen.getPrimary().getVisualBounds().getHeight() / initY;
        double yScaling = Screen.getPrimary().getVisualBounds().getWidth() / initX;

        if (fullScreen && !fullsize) {
            fullScale = Math.min(xScaling, yScaling);
            gridCanvas.setWidth(gridCanvas.getWidth() * fullScale);
            gridCanvas.setHeight(gridCanvas.getHeight() * fullScale);
            fullsize = true;
        } else if (!fullScreen) {
            fullScale = 1;
            gridCanvas.setWidth(initX);
            gridCanvas.setHeight(initY);
            fullsize = false;
        }

        if (fullScreen) {
            endGameTitleLabel.setStyle("-fx-font-size: 46;");
            endGameScoreLabel.setStyle("-fx-font-size: 28;");
            scoreLabel.setStyle("-fx-font-size: 32;");
            boostLabel.setStyle("-fx-font-size: 28;");
            effectLabel.setStyle("-fx-font-size: 28;");
            muteLabel.setStyle("-fx-font-size: 28;");
            levelBannerLabel.setStyle("-fx-font-size: 28;");
            levelBannerLabel.setMaxWidth(680);
        } else {
            endGameTitleLabel.setStyle("-fx-font-size: 28;");
            endGameScoreLabel.setStyle("-fx-font-size: 16;");
            scoreLabel.setStyle("-fx-font-size: 16;");
            boostLabel.setStyle("-fx-font-size: 16;");
            effectLabel.setStyle("-fx-font-size: 16;");
            muteLabel.setStyle("-fx-font-size: 16;");
            levelBannerLabel.setStyle("-fx-font-size: 16;");
            levelBannerLabel.setMaxWidth(340);
        }
        drawGrid(coins, snek, obstacle, enemySnake);
    }

    /**
     * Redraws the board background, coins, player snake, and obstacles.
     *
     * @param coins    active coins
     * @param snek     player snake
     * @param obstacle board obstacles (may be {@code null})
     */
    public void drawGrid(List<Coin> coins, Snake snek, Obstacle obstacle) {
        drawGrid(coins, snek, obstacle, null);
    }

    /**
     * Redraws the entire board frame including coins, player snake, optional rival/Player 2 snake, and obstacles.
     *
     * @param coins      active coins
     * @param snek       player snake
     * @param obstacle   board obstacles (may be {@code null})
     * @param enemySnake optional rival AI or Player 2 snake
     */
    public void drawGrid(List<Coin> coins, Snake snek, Obstacle obstacle, EnemySnake enemySnake) {
        gc.setFill(Color.web(levelManager.getCurrentLevel().getBoardColorHex()));
        gc.fillRect(0, 0, gridCanvas.getWidth(), gridCanvas.getHeight());

        for (Coin coin : coins) {
            gc.drawImage(coin.getImage(), (coin.getPos().x * game.getMultiplier()) * fullScale, (coin.getPos().y * game.getMultiplier()) * fullScale, game.getMultiplier() * fullScale - 3 * fullScale, game.getMultiplier() * fullScale - 3 * fullScale);
        }
        drawSnake(snek);
        if (enemySnake != null && (pvpMode || !enemySnake.getDead())) {
            drawSnake(enemySnake);
        }
        if (obstacle != null) {
            gc.setFill(obstacle.getColor());
            for (Point point : obstacle.getObstacles()) {
                gc.fillRect(point.x * game.getMultiplier() * fullScale, point.y * game.getMultiplier() * fullScale, game.getMultiplier() * fullScale, game.getMultiplier() * fullScale);
            }
        }
    }

    private void drawSnake(Snake snake) {
        if (snake == null) {
            return;
        }
        List<Point> body = snake.getBody();
        for (int i = 0; i < body.size(); i++) {
            drawBodySegment(snake, body, i);
        }
        drawHead(snake);
    }

    private void drawBodySegment(Snake snake, List<Point> body, int index) {
        Point current = body.get(index);
        Image rotatedImage;
        SnapshotParameters params = new SnapshotParameters();
        params.setFill(Color.TRANSPARENT);

        if (body.size() <= 1) {
            snake.getImageViewTail().setRotate(snake.getSnakeDir());
            rotatedImage = snake.getImageViewTail().snapshot(params, null);
        } else if (index == 0) {
            int rotateTail = computeTailRotation(body.get(0), body.get(1));
            snake.getImageViewTail().setRotate(rotateTail);
            rotatedImage = snake.getImageViewTail().snapshot(params, null);
        } else {
            Point prev = body.get(index - 1);
            Point next = (index + 1 < body.size()) ? body.get(index + 1) : snake.getHead();
            int turnCode = computeTurnCode(prev, current, next);
            if (turnCode != 0) {
                snake.getImageViewTurn().setRotate(90 * turnCode);
                rotatedImage = snake.getImageViewTurn().snapshot(params, null);
            } else {
                snake.getImageViewBody().setRotate(snake.getBodyDir(index));
                rotatedImage = snake.getImageViewBody().snapshot(params, null);
            }
        }

        gc.drawImage(rotatedImage, (current.x * game.getMultiplier()) * fullScale,
                (current.y * game.getMultiplier()) * fullScale,
                game.getMultiplier() * fullScale, game.getMultiplier() * fullScale);
    }

    private int computeTailRotation(Point tail, Point next) {
        Direction dir = directionBetween(tail, next);
        return dir != null ? dir.getRotationAngle() : 90;
    }

    private int computeTurnCode(Point prev, Point curr, Point next) {
        Direction fromDir = directionBetween(prev, curr);
        Direction toDir = directionBetween(curr, next);
        if (fromDir == null || toDir == null || fromDir == toDir) {
            return 0;
        }
        if ((fromDir == Direction.LEFT && toDir == Direction.UP) || (fromDir == Direction.DOWN && toDir == Direction.RIGHT)) {
            return 2;
        } else if ((fromDir == Direction.LEFT && toDir == Direction.DOWN) || (fromDir == Direction.UP && toDir == Direction.RIGHT)) {
            return 3;
        } else if ((fromDir == Direction.RIGHT && toDir == Direction.UP) || (fromDir == Direction.DOWN && toDir == Direction.LEFT)) {
            return 1;
        } else if ((fromDir == Direction.UP && toDir == Direction.LEFT) || (fromDir == Direction.RIGHT && toDir == Direction.DOWN)) {
            return 4;
        }
        return 0;
    }

    private Direction directionBetween(Point from, Point to) {
        int dx = to.x - from.x;
        int dy = to.y - from.y;
        if (dx == game.getWidth() - 1) {
            dx = -1;
        } else if (dx == -(game.getWidth() - 1)) {
            dx = 1;
        }
        if (dy == game.getHeight() - 1) {
            dy = -1;
        } else if (dy == -(game.getHeight() - 1)) {
            dy = 1;
        }
        if (dx == 0 && dy == -1) {
            return Direction.UP;
        } else if (dx == 0 && dy == 1) {
            return Direction.DOWN;
        } else if (dx == -1 && dy == 0) {
            return Direction.LEFT;
        } else if (dx == 1 && dy == 0) {
            return Direction.RIGHT;
        }
        return null;
    }

    private void drawHead(Snake snek) {
        snek.getImageViewHead().setRotate(snek.getSnakeDir());
        SnapshotParameters params = new SnapshotParameters();
        params.setFill(Color.TRANSPARENT);
        Image rotatedImage = snek.getImageViewHead().snapshot(params, null);
        gc.drawImage(rotatedImage, (snek.getHead().x * game.getMultiplier()) * fullScale, (snek.getHead().y * game.getMultiplier()) * fullScale, game.getMultiplier() * fullScale, game.getMultiplier() * fullScale);
    }

    /** Displays the standard single-player Game Over overlay with the final score. */
    public void showGameOver() {
        endGameTitleLabel.setText("GAME OVER");
        endGameTitleLabel.setId("gameOverLabel");
        endGameScoreLabel.setText("Final Score: " + game.getScorePoints());
        endGameOverlay.setVisible(true);
    }

    /** Displays the standard single-player victory overlay with the final score. */
    public void showGameWon() {
        endGameTitleLabel.setText("YOU WON!");
        endGameTitleLabel.setId("gameWonLabel");
        endGameScoreLabel.setText("Final Score: " + game.getScorePoints());
        endGameOverlay.setVisible(true);
    }

    /**
     * Displays the end-game overlay with custom title, score summary, and styling (used for PvP results).
     *
     * @param title         headline text (e.g., {@code "PLAYER 1 WINS!"} or {@code "DRAW!"})
     * @param scoreSummary  score breakdown line
     * @param positiveStyle {@code true} for victory styling; {@code false} for neutral/defeat styling
     */
    public void showCustomEndGame(String title, String scoreSummary, boolean positiveStyle) {
        endGameTitleLabel.setText(title);
        endGameTitleLabel.setId(positiveStyle ? "gameWonLabel" : "gameOverLabel");
        endGameScoreLabel.setText(scoreSummary);
        endGameOverlay.setVisible(true);
    }

    /** Hides the end-game overlay. */
    public void hideEndGameOverlay() {
        endGameOverlay.setVisible(false);
    }

    /**
     * Shows the centered transition or match-start banner with the given message.
     *
     * @param message banner text to display
     */
    public void showLevelBanner(String message) {
        levelBannerLabel.setText(message);
        levelBannerLabel.setVisible(true);
    }

    /** Hides the centered level/match banner. */
    public void hideLevelBanner() {
        levelBannerLabel.setVisible(false);
    }

    /**
     * Shows or hides the top {@code BOOST!} status pill while keeping layout centered.
     *
     * @param visible {@code true} to display; {@code false} to hide and collapse
     */
    public void setBoostVisible(boolean visible) {
        boostLabel.setVisible(visible);
        boostLabel.setManaged(visible);
    }

    /**
     * Updates the top power-up status pill text, hiding it when {@code effectText} is {@code null} or blank.
     *
     * @param effectText active coin effect label, or {@code null} to clear
     */
    public void setCoinEffect(String effectText) {
        boolean active = effectText != null && !effectText.isEmpty();
        effectLabel.setText(active ? effectText : "");
        effectLabel.setVisible(active);
        effectLabel.setManaged(active);
    }

    /**
     * Shows or hides the top {@code MUTED} status pill.
     *
     * @param muted {@code true} to show the mute badge; {@code false} to hide it
     */
    public void setMutedVisible(boolean muted) {
        muteLabel.setVisible(muted);
        muteLabel.setManaged(muted);
    }

    /** Refreshes the bottom score HUD for single-player level progression. */
    public void updateScoreLabel() {
        LevelConfig level = levelManager.getCurrentLevel();
        scoreLabel.setText("Lv." + level.getLevelNumber()
                + " | Score: " + game.getScorePoints()
                + " / " + level.getTargetScore());
    }

    /**
     * Refreshes the bottom score HUD for a local PvP match.
     *
     * @param p1Score     Player 1 score
     * @param p2Score     Player 2 score
     * @param targetScore score required to win the race
     */
    public void updatePvpScoreLabel(int p1Score, int p2Score, int targetScore) {
        scoreLabel.setText("P1: " + p1Score + " | P2: " + p2Score + " (Goal: " + targetScore + ")");
    }

    /**
     * Returns the main grid {@link Canvas}.
     *
     * @return grid canvas
     */
    public Canvas getGridCanvas() {
        return gridCanvas;
    }

    /**
     * Returns the bottom score {@link Label}.
     *
     * @return score label
     */
    public Label getScoreLabel() {
        return scoreLabel;
    }

    /**
     * Returns the top status pill {@link HBox} containing boost, coin effect, and mute badges.
     *
     * @return top status bar container
     */
    public HBox getStatusBar() {
        return statusBar;
    }

    /**
     * Returns the centered level/match banner {@link Label}.
     *
     * @return level banner label
     */
    public Label getLevelBannerLabel() {
        return levelBannerLabel;
    }

    /**
     * Returns the end-game overlay {@link VBox}.
     *
     * @return end-game overlay container
     */
    public VBox getEndGameOverlay() {
        return endGameOverlay;
    }

}
