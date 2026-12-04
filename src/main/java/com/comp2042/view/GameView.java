package com.comp2042.view;

import com.comp2042.model.Coin;
import com.comp2042.model.Direction;
import com.comp2042.model.EnemySnake;
import com.comp2042.model.Game;
import com.comp2042.model.LevelConfig;
import com.comp2042.model.LevelManager;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.SnapshotParameters;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.TextAlignment;
import javafx.stage.Screen;
import javafx.stage.Stage;

import java.awt.*;
import java.util.List;

public class GameView {

    private static final String CSS_PATH = "resources/views/styling.css";

    private Canvas gridCanvas;
    private GraphicsContext gc;

    private Label scoreLabel;
    private Label boostLabel;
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
    private int[][] turnArray;

    public GameView(Game game, LevelManager levelManager) {
        this.game = game;
        this.levelManager = levelManager;
        this.turnArray = new int[game.getWidth()][game.getHeight()];
    }

    public void makeScene(Scene scene, Snake snek, List<Coin> coins, Obstacle obstacle) {
        makeScene(scene, snek, coins, obstacle, null);
    }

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

    public void setOnRestart(Runnable onRestart) {
        this.onRestart = onRestart;
    }

    public void setOnMainMenu(Runnable onMainMenu) {
        this.onMainMenu = onMainMenu;
    }

    public void scaleToFullscreen(boolean fullScreen, Stage primaryStage, Obstacle obstacle, Snake snek, List<Coin> coins) {
        scaleToFullscreen(fullScreen, primaryStage, obstacle, snek, coins, null);
    }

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
            levelBannerLabel.setStyle("-fx-font-size: 28;");
            levelBannerLabel.setMaxWidth(680);
        } else {
            endGameTitleLabel.setStyle("-fx-font-size: 28;");
            endGameScoreLabel.setStyle("-fx-font-size: 16;");
            scoreLabel.setStyle("-fx-font-size: 16;");
            boostLabel.setStyle("-fx-font-size: 16;");
            levelBannerLabel.setStyle("-fx-font-size: 16;");
            levelBannerLabel.setMaxWidth(340);
        }
        drawGrid(coins, snek, obstacle, enemySnake);
    }

    public void drawGrid(List<Coin> coins, Snake snek, Obstacle obstacle) {
        drawGrid(coins, snek, obstacle, null);
    }

    public void drawGrid(List<Coin> coins, Snake snek, Obstacle obstacle, EnemySnake enemySnake) {
        gc.setFill(Color.web(levelManager.getCurrentLevel().getBoardColorHex()));
        gc.fillRect(0, 0, gridCanvas.getWidth(), gridCanvas.getHeight());

        for (Coin coin : coins) {
            gc.drawImage(coin.getImage(), (coin.getPos().x * game.getMultiplier()) * fullScale, (coin.getPos().y * game.getMultiplier()) * fullScale, game.getMultiplier() * fullScale - 3 * fullScale, game.getMultiplier() * fullScale - 3 * fullScale);
        }
        int bodyIndex = 0;
        for (Point point : snek.getBody()) {
            drawBody(snek, point, bodyIndex);
            bodyIndex++;
        }

        drawHead(snek);
        drawEnemySnake(enemySnake);
        if(obstacle !=null) {
            gc.setFill(obstacle.getColor());
            for (Point point : obstacle.getObstacles()) {
                gc.fillRect(point.x * game.getMultiplier() * fullScale, point.y * game.getMultiplier() * fullScale, game.getMultiplier() * fullScale, game.getMultiplier() * fullScale);
            }
        }
    }

    private void drawEnemySnake(EnemySnake enemySnake) {
        if (enemySnake == null || enemySnake.getDead()) {
            return;
        }
        List<Point> body = enemySnake.getBody();
        for (int i = 0; i < body.size(); i++) {
            drawEnemyBodySegment(enemySnake, body, i);
        }
        drawHead(enemySnake);
    }

    private void drawEnemyBodySegment(EnemySnake enemySnake, List<Point> body, int index) {
        Point current = body.get(index);
        Image rotatedImage;
        SnapshotParameters params = new SnapshotParameters();
        params.setFill(Color.TRANSPARENT);

        if (body.size() <= 1) {
            enemySnake.getImageViewTail().setRotate(enemySnake.getSnakeDir());
            rotatedImage = enemySnake.getImageViewTail().snapshot(params, null);
        } else if (index == 0) {
            int rotateTail = computeTailRotation(body.get(0), body.get(1));
            enemySnake.getImageViewTail().setRotate(rotateTail);
            rotatedImage = enemySnake.getImageViewTail().snapshot(params, null);
        } else {
            Point prev = body.get(index - 1);
            Point next = (index + 1 < body.size()) ? body.get(index + 1) : enemySnake.getHead();
            int turnCode = computeTurnCode(prev, current, next);
            if (turnCode != 0) {
                enemySnake.getImageViewTurn().setRotate(90 * turnCode);
                rotatedImage = enemySnake.getImageViewTurn().snapshot(params, null);
            } else {
                enemySnake.getImageViewBody().setRotate(enemySnake.getBodyDir(index));
                rotatedImage = enemySnake.getImageViewBody().snapshot(params, null);
            }
        }

        gc.drawImage(rotatedImage, (current.x * game.getMultiplier()) * fullScale,
                (current.y * game.getMultiplier()) * fullScale,
                game.getMultiplier() * fullScale, game.getMultiplier() * fullScale);
    }

    private int computeTailRotation(Point tail, Point next) {
        if (next.x == tail.x && next.y == tail.y - 1) {
            return 0;
        } else if (next.x == tail.x && next.y == tail.y + 1) {
            return 180;
        } else if (next.x == tail.x - 1 && next.y == tail.y) {
            return 270;
        }
        return 90;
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
        gc.drawImage(rotatedImage, (snek.getHead().x * game.getMultiplier()) * fullScale, (snek.getHead().y * game.getMultiplier()) * fullScale, game.getMultiplier() * fullScale , game.getMultiplier() * fullScale);
    }

    private void drawBody(Snake snek, Point point, int index) {
        Image rotatedImage;
        if (snek.getBody().size() <= 1) {
            snek.getImageViewTail().setRotate(snek.getSnakeDir());
            SnapshotParameters params = new SnapshotParameters();
            params.setFill(Color.TRANSPARENT);
            rotatedImage = snek.getImageViewTail().snapshot(params, null);
        } else if (index == 0) {
            int rotateTail;
            if (snek.getBody().get(1).getX() == snek.getBody().get(0).getX() && snek.getBody().get(1).getY() == snek.getBody().get(0).getY() - 1) {
                rotateTail = 0;
            } else if (snek.getBody().get(1).getX() == snek.getBody().get(0).getX() && snek.getBody().get(1).getY() == snek.getBody().get(0).getY() + 1) {
                rotateTail = 180;
            } else if (snek.getBody().get(1).getX() == snek.getBody().get(0).getX() - 1 && snek.getBody().get(1).getY() == snek.getBody().get(0).getY()) {
                rotateTail = 270;
            } else {
                rotateTail = 90;
            }
            snek.getImageViewTail().setRotate(rotateTail);
            SnapshotParameters params = new SnapshotParameters();
            params.setFill(Color.TRANSPARENT);
            rotatedImage = snek.getImageViewTail().snapshot(params, null);
        } else if (index > 0 && (turnArray[(int) snek.getBody().get(index).getX()][(int) snek.getBody().get(index).getY()] != 0)) {
            snek.getImageViewTurn().setRotate(90 * turnArray[(int) snek.getBody().get(index).getX()][(int) snek.getBody().get(index).getY()]);
            SnapshotParameters params = new SnapshotParameters();
            params.setFill(Color.TRANSPARENT);
            rotatedImage = snek.getImageViewTurn().snapshot(params, null);
        } else {
            snek.getImageViewBody().setRotate(snek.getBodyDir(index));
            SnapshotParameters params = new SnapshotParameters();
            params.setFill(Color.TRANSPARENT);
            rotatedImage = snek.getImageViewBody().snapshot(params, null);
        }

        if (turnArray[(int) snek.getBody().get(0).getX()][(int) snek.getBody().get(0).getY()] != 0) {
            turnArray[(int) snek.getBody().get(0).getX()][(int) snek.getBody().get(0).getY()] = 0;
        }

        gc.drawImage(rotatedImage, (point.x * game.getMultiplier()) * fullScale, (point.y * game.getMultiplier()) * fullScale, game.getMultiplier() * fullScale , game.getMultiplier() * fullScale );
    }

    public void turnDir(Snake snek, Direction lastDir, Direction currentDir) {
        if ((lastDir == Direction.LEFT && currentDir == Direction.UP) || (lastDir == Direction.DOWN && currentDir == Direction.RIGHT)) {
            turnArray[(int) snek.getHead().getX()][(int) snek.getHead().getY()] = 2;
        } else if ((lastDir == Direction.LEFT && currentDir == Direction.DOWN) || (lastDir == Direction.UP && currentDir == Direction.RIGHT)) {
            turnArray[(int) snek.getHead().getX()][(int) snek.getHead().getY()] = 3;
        } else if ((lastDir == Direction.RIGHT && currentDir == Direction.UP) || (lastDir == Direction.DOWN && currentDir == Direction.LEFT)) {
            turnArray[(int) snek.getHead().getX()][(int) snek.getHead().getY()] = 1;
        } else if ((lastDir == Direction.UP && currentDir == Direction.LEFT) || (lastDir == Direction.RIGHT && currentDir == Direction.DOWN)) {
            turnArray[(int) snek.getHead().getX()][(int) snek.getHead().getY()] = 4;
        } else {
            turnArray[(int) snek.getHead().getX()][(int) snek.getHead().getY()] = 0;
        }
    }

    public void clearTurnArray() {
        this.turnArray = new int[game.getWidth()][game.getHeight()];
    }

    public void showGameOver() {
        endGameTitleLabel.setText("GAME OVER");
        endGameTitleLabel.setId("gameOverLabel");
        endGameScoreLabel.setText("Final Score: " + game.getScorePoints());
        endGameOverlay.setVisible(true);
    }

    public void showGameWon() {
        endGameTitleLabel.setText("YOU WON!");
        endGameTitleLabel.setId("gameWonLabel");
        endGameScoreLabel.setText("Final Score: " + game.getScorePoints());
        endGameOverlay.setVisible(true);
    }

    public void hideEndGameOverlay() {
        endGameOverlay.setVisible(false);
    }

    public void showLevelBanner(String message) {
        levelBannerLabel.setText(message);
        levelBannerLabel.setVisible(true);
    }

    public void hideLevelBanner() {
        levelBannerLabel.setVisible(false);
    }

    public void setBoostVisible(boolean visible) {
        boostLabel.setVisible(visible);
    }

    public void updateScoreLabel() {
        LevelConfig level = levelManager.getCurrentLevel();
        scoreLabel.setText("Lv." + level.getLevelNumber()
                + " | Score: " + game.getScorePoints()
                + " / " + level.getTargetScore());
    }

    public Canvas getGridCanvas() {
        return gridCanvas;
    }

    public Label getScoreLabel() {
        return scoreLabel;
    }

    public Label getBoostLabel() {
        return boostLabel;
    }

    public Label getLevelBannerLabel() {
        return levelBannerLabel;
    }

    public VBox getEndGameOverlay() {
        return endGameOverlay;
    }

}
