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
        double cellSize = game.getMultiplier() * fullScale;
        double arc = cellSize * 0.35;
        double inset = cellSize * 0.08;

        for (Point segment : enemySnake.getBody()) {
            double x = segment.x * cellSize + inset;
            double y = segment.y * cellSize + inset;
            double size = cellSize - 2 * inset;
            gc.setFill(Color.web("#8e44ad"));
            gc.fillRoundRect(x, y, size, size, arc, arc);
            gc.setStroke(Color.web("#5b2c6f"));
            gc.setLineWidth(Math.max(1.0, fullScale));
            gc.strokeRoundRect(x, y, size, size, arc, arc);
        }

        Point head = enemySnake.getHead();
        double hx = head.x * cellSize + inset * 0.5;
        double hy = head.y * cellSize + inset * 0.5;
        double hsize = cellSize - inset;
        gc.setFill(Color.web("#e74c3c"));
        gc.fillRoundRect(hx, hy, hsize, hsize, arc, arc);
        gc.setStroke(Color.web("#922b21"));
        gc.setLineWidth(Math.max(1.0, fullScale));
        gc.strokeRoundRect(hx, hy, hsize, hsize, arc, arc);

        drawEnemyEyes(head, enemySnake.getCurrentDirection(), cellSize);
    }

    private void drawEnemyEyes(Point head, Direction dir, double cellSize) {
        double baseX = head.x * cellSize;
        double baseY = head.y * cellSize;
        double eyeSize = cellSize * 0.24;
        double pupilSize = cellSize * 0.12;

        double e1x;
        double e1y;
        double e2x;
        double e2y;
        switch (dir) {
            case UP -> {
                e1x = baseX + cellSize * 0.2;
                e1y = baseY + cellSize * 0.18;
                e2x = baseX + cellSize * 0.56;
                e2y = baseY + cellSize * 0.18;
            }
            case DOWN -> {
                e1x = baseX + cellSize * 0.2;
                e1y = baseY + cellSize * 0.58;
                e2x = baseX + cellSize * 0.56;
                e2y = baseY + cellSize * 0.58;
            }
            case LEFT -> {
                e1x = baseX + cellSize * 0.18;
                e1y = baseY + cellSize * 0.2;
                e2x = baseX + cellSize * 0.18;
                e2y = baseY + cellSize * 0.56;
            }
            default -> {
                e1x = baseX + cellSize * 0.58;
                e1y = baseY + cellSize * 0.2;
                e2x = baseX + cellSize * 0.58;
                e2y = baseY + cellSize * 0.56;
            }
        }

        gc.setFill(Color.WHITE);
        gc.fillOval(e1x, e1y, eyeSize, eyeSize);
        gc.fillOval(e2x, e2y, eyeSize, eyeSize);
        gc.setFill(Color.BLACK);
        double offset = (eyeSize - pupilSize) / 2.0;
        gc.fillOval(e1x + offset, e1y + offset, pupilSize, pupilSize);
        gc.fillOval(e2x + offset, e2y + offset, pupilSize, pupilSize);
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
