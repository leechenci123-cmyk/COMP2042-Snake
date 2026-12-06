package com.comp2042.view.game;

import com.comp2042.model.coin.Coin;
import com.comp2042.model.game.Game;
import com.comp2042.model.game.LevelManager;
import com.comp2042.model.game.Obstacle;
import com.comp2042.model.snake.EnemySnake;
import com.comp2042.model.snake.Snake;
import javafx.scene.Scene;
import javafx.scene.SnapshotParameters;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.stage.Screen;
import javafx.stage.Stage;

import java.awt.Point;
import java.util.List;

/**
 * JavaFX view that draws the game board on a {@link Canvas}: background, coins, obstacles and
 * sprite-based snakes, plus fullscreen scaling of the canvas.
 * <p>
 * The controls shown on top of the board belong to {@link HudView}, and the sprite-rotation maths
 * belongs to {@link SnakeSegmentGeometry}, and the images come from {@link SpriteRegistry},
 * so this class only does the drawing.
 */
public class GameView {

    private Canvas gridCanvas;
    private GraphicsContext gc;

    private final Game game;
    private final LevelManager levelManager;
    private final SnakeSegmentGeometry geometry;
    private final HudView hud;
    private final SpriteRegistry sprites;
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
        this.geometry = new SnakeSegmentGeometry(game.getWidth(), game.getHeight());
        this.hud = new HudView(game, levelManager);
        this.sprites = new SpriteRegistry();
    }

    /**
     * Returns the heads-up display (score, status pills, banner and end-game overlay) shown over the board.
     *
     * @return this view's {@link HudView}
     */
    public HudView getHud() {
        return hud;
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
     * Initializes the canvas and HUD for a single-snake scene.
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
     * Initializes the canvas, draws the first frame and builds the HUD controls for a gameplay scene.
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
        hud.build();
    }

    /**
     * Adds the board canvas and then the HUD controls on top of it to the game pane.
     *
     * @param pane the game's root {@link StackPane}
     */
    public void attachTo(StackPane pane) {
        pane.getChildren().add(gridCanvas);
        hud.attachTo(pane);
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

        hud.applyFullscreenFonts(fullScreen);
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
            gc.drawImage(sprites.coinImage(coin.getType()),(coin.getPos().x * game.getMultiplier()) * fullScale, (coin.getPos().y * game.getMultiplier()) * fullScale, game.getMultiplier() * fullScale - 3 * fullScale, game.getMultiplier() * fullScale - 3 * fullScale);
        }
        drawSnake(snek);
        if (enemySnake != null && (pvpMode || !enemySnake.getDead())) {
            drawSnake(enemySnake);
        }
        if (obstacle != null) {
            gc.setFill(sprites.obstacleColor());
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
        SpriteRegistry.SnakeSprites view = sprites.spritesFor(snake);
        Image rotatedImage;
        SnapshotParameters params = new SnapshotParameters();
        params.setFill(Color.TRANSPARENT);

        if (body.size() <= 1) {
            view.tail().setRotate(snake.getSnakeDir());
            rotatedImage = view.tail().snapshot(params, null);
        } else if (index == 0) {
            int rotateTail = geometry.tailRotation(body.get(0), body.get(1));
            view.tail().setRotate(rotateTail);
            rotatedImage = view.tail().snapshot(params, null);
        } else {
            Point prev = body.get(index - 1);
            Point next = (index + 1 < body.size()) ? body.get(index + 1) : snake.getHead();
            int turnCode = geometry.turnCode(prev, current, next);
            if (turnCode != 0) {
                view.turn().setRotate(90 * turnCode);
                rotatedImage = view.turn().snapshot(params, null);
            } else {
                view.body().setRotate(snake.getBodyDir(index));
                rotatedImage = view.body().snapshot(params, null);
            }
        }

        gc.drawImage(rotatedImage, (current.x * game.getMultiplier()) * fullScale,
                (current.y * game.getMultiplier()) * fullScale,
                game.getMultiplier() * fullScale, game.getMultiplier() * fullScale);
    }

    private void drawHead(Snake snek) {
        SpriteRegistry.SnakeSprites view = sprites.spritesFor(snek);
        view.head().setRotate(snek.getSnakeDir());
        SnapshotParameters params = new SnapshotParameters();
        params.setFill(Color.TRANSPARENT);
        Image rotatedImage = view.head().snapshot(params, null);
        gc.drawImage(rotatedImage, (snek.getHead().x * game.getMultiplier()) * fullScale, (snek.getHead().y * game.getMultiplier()) * fullScale, game.getMultiplier() * fullScale, game.getMultiplier() * fullScale);
    }
}
