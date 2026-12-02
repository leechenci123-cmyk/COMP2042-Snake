package com.comp2042.controller;

import com.comp2042.model.*;
import com.comp2042.view.GameView;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;
import javafx.util.Duration;
import java.util.ArrayList;
import java.util.List;

public class GameController {
    private Snake snek;
    private List<Coin> coins;
    private GameView gameView;
    private Game game;
    private Stage stage;
    private Obstacle obstacle;
    private final CoinFactory coinFactory = new CoinFactory();
    private Direction currentDirection = Direction.LEFT;
    private Direction lastDirection = Direction.LEFT;
    private boolean keyPressed = false;

    public GameController(Snake snek, List<Coin> coins, Game game, GameView gameView, Obstacle obstacle, Stage stage) {
        this.snek = snek;
        this.coins = coins;
        this.gameView = gameView;
        this.game = game;
        this.stage = stage;

        this.obstacle = obstacle;
        animation.setCycleCount(Animation.INDEFINITE);
        animation.setRate(game.getSpeed());
    }

    private final Timeline animation = new Timeline(new KeyFrame(Duration.seconds(1), event -> {
        if (snek.getDead()) {
            return;
        } else {

            snek.move(currentDirection);

            if (!snek.getDead()) {
                Coin eatenCoin = snek.ateCoin(coins);
                if (eatenCoin != null) {
                    coins.remove(eatenCoin);
                    powerCoin(eatenCoin);
                    game.incScore();
                    if (game.gameWon()) {
                        gameView.drawGrid(coins, snek, obstacle);
                        return;
                    }
                    if (coins.isEmpty()) {
                        spawnNewCoin();
                    }
                }
            }

            keyPressed = false;

            if (!snek.getDead() || snek.hitSelf()) {
                gameView.drawGrid(coins, snek, obstacle);
            }

            gameView.gameWon();
            gameView.gameOver(snek);
            gameView.updateScoreLabel();
        }
    }));

    public void handle(KeyEvent event) {

        Direction requestedDirection = mapKeyToDirection(event.getCode());
        if (requestedDirection != null) {
            animation.play();
            if (!keyPressed && !currentDirection.isOpposite(requestedDirection)) {
                lastDirection = currentDirection;
                currentDirection = requestedDirection;
                keyPressed = true;
                gameView.turnDir(snek, lastDirection, currentDirection);
            }
        }

        if (event.getCode().equals(KeyCode.P)) {
            animation.stop();
        }

        if (event.getCode().equals(KeyCode.TAB)) {
            reset();
            gameView.scoreLabel.setText("Score: " + game.getScorePoints());
        }

        if (event.getCode().equals(KeyCode.PLUS)) {
            gameView.scaleToFullscreen(true, stage, obstacle, snek, coins);
            gameView.gameOverLabel.setStyle("-fx-font-size: 50;");
            gameView.gameWonLabel.setStyle("-fx-font-size: 50;");
            gameView.scoreLabel.setStyle("-fx-font-size: 35;");
        }

        if (event.getCode().equals(KeyCode.MINUS)) {
            gameView.scaleToFullscreen(false, stage, obstacle, snek, coins);
            gameView.gameOverLabel.setStyle("-fx-font-size: 15;");
            gameView.gameWonLabel.setStyle("-fx-font-size: 15;");
            gameView.scoreLabel.setStyle("-fx-font-size: 15;");
        }

        if (event.getCode().equals(KeyCode.ESCAPE)) {
            animation.stop();
            MainMenuController mainMenuController = new MainMenuController();
            mainMenuController.getViewManager().getPrimaryStage().show();
            mainMenuController.getViewManager().getGameStage().close();
        }
    }

    private Direction mapKeyToDirection(KeyCode code) {
        return switch (code) {
            case UP -> Direction.UP;
            case DOWN -> Direction.DOWN;
            case LEFT -> Direction.LEFT;
            case RIGHT -> Direction.RIGHT;
            default -> null;
        };
    }

    private void reset() {

        animation.jumpTo(Duration.ZERO);
        animation.stop();

        snek = new Snake(game.getWidth(), game.getHeight(), game.isNoBorder(), obstacle);
        coins = new ArrayList<>();
        coins.add(new Coin(game.getWidth(), game.getHeight(), snek, obstacle));

        animation.setRate(game.getSpeed());
        currentDirection = Direction.LEFT;
        lastDirection = Direction.LEFT;
        keyPressed = false;
        game.resetScore();
        obstacle.reset();

        gameView.gameWon();
        gameView.gameOver(snek);
        gameView.updateScoreLabel();

        gameView.drawGrid(coins, snek, obstacle);
    }

    private void powerCoin(Coin eatenCoin) {
        snek.ignoreBorders(false);
        eatenCoin.applyEffect(game, snek, obstacle);
        animation.setRate(game.getSpeed() + eatenCoin.getSpeedBonus());
    }

    private void spawnNewCoin() {
        coins.add(coinFactory.createCoin(game, snek, obstacle));
    }

}
