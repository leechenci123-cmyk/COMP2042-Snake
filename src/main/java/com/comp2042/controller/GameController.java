package com.comp2042.controller;

import com.comp2042.Main;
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
    private final GameView gameView;
    private final Game game;
    private final Stage stage;
    private final Obstacle obstacle;
    private final LevelManager levelManager;
    private final CoinFactory coinFactory = new CoinFactory();
    private final PlayerMovementStrategy movementStrategy = new PlayerMovementStrategy();
    private final SpeedBoost speedBoost = new SpeedBoost();
    private double coinSpeedBonus = 0;
    private boolean gameWon = false;

    public GameController(Snake snek, List<Coin> coins, Game game, GameView gameView,
                          Obstacle obstacle, LevelManager levelManager, Stage stage) {
        this.snek = snek;
        this.coins = coins;
        this.gameView = gameView;
        this.game = game;
        this.obstacle = obstacle;
        this.levelManager = levelManager;
        this.stage = stage;

        animation.setCycleCount(Animation.INDEFINITE);
        updateAnimationRate();

        gameView.setOnRestart(this::reset);
        gameView.setOnMainMenu(this::returnToMainMenu);
    }

    private final Timeline animation = new Timeline(new KeyFrame(Duration.seconds(1), event -> onTick()));

    private void onTick() {
        if (snek.getDead() || gameWon) {
            return;
        }

        if (speedBoost.update()) {
            updateAnimationRate();
            gameView.setBoostVisible(false);
        }

        Direction nextDirection = movementStrategy.nextDirection(snek, coins, obstacle, game);
        snek.move(nextDirection);

        if (!snek.getDead()) {
            Coin eatenCoin = snek.ateCoin(coins);
            if (eatenCoin != null) {
                coins.remove(eatenCoin);
                powerCoin(eatenCoin);
                game.incScore();
                gameView.updateScoreLabel();

                if (levelManager.shouldAdvance(game.getScorePoints())) {
                    advanceToNextLevel();
                    return;
                }

                if (game.gameWon() || levelManager.isFinalLevelWon(game.getScorePoints())) {
                    gameWon = true;
                    clearBoostState();
                    animation.stop();
                    gameView.drawGrid(coins, snek, obstacle);
                    gameView.showGameWon();
                    return;
                }

                if (coins.isEmpty()) {
                    spawnNewCoin();
                }
            }
        }

        if (!snek.getDead() || snek.hitSelf()) {
            gameView.drawGrid(coins, snek, obstacle);
        }

        if (snek.getDead()) {
            clearBoostState();
            animation.stop();
            gameView.showGameOver();
        }

        gameView.updateScoreLabel();
    }

    public void handle(KeyEvent event) {
        Direction requestedDirection = mapKeyToDirection(event.getCode());
        if (requestedDirection != null && !snek.getDead() && !gameWon) {
            gameView.hideLevelBanner();
            animation.play();
            if (movementStrategy.requestDirection(requestedDirection)) {
                gameView.turnDir(snek, movementStrategy.getLastDirection(), movementStrategy.getCurrentDirection());
            }
        }

        if (event.getCode().equals(KeyCode.SPACE)
                && !snek.getDead()
                && !gameWon
                && animation.getStatus() == Animation.Status.RUNNING) {
            if (speedBoost.tryActivate(snek)) {
                updateAnimationRate();
                gameView.setBoostVisible(true);
                gameView.drawGrid(coins, snek, obstacle);
            }
        }

        if (event.getCode().equals(KeyCode.P) && !snek.getDead() && !gameWon) {
            animation.stop();
        }

        if (event.getCode().equals(KeyCode.TAB)) {
            reset();
        }

        if (event.getCode().equals(KeyCode.EQUALS)) {
            gameView.scaleToFullscreen(true, stage, obstacle, snek, coins);
        }

        if (event.getCode().equals(KeyCode.MINUS)) {
            gameView.scaleToFullscreen(false, stage, obstacle, snek, coins);
        }

        if (event.getCode().equals(KeyCode.ESCAPE)) {
            returnToMainMenu();
        }
    }

    public void stopGameLoop() {
        animation.stop();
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

    private double getEffectiveBaseSpeed() {
        return game.getSpeed() * levelManager.getCurrentLevel().getSpeedMultiplier();
    }

    private void updateAnimationRate() {
        double effectiveRate = (getEffectiveBaseSpeed() + coinSpeedBonus) * speedBoost.getSpeedMultiplier();
        animation.setRate(effectiveRate);
    }

    private void clearBoostState() {
        speedBoost.reset();
        coinSpeedBonus = 0;
        gameView.setBoostVisible(false);
    }

    private void advanceToNextLevel() {
        animation.jumpTo(Duration.ZERO);
        animation.stop();

        clearBoostState();
        levelManager.advanceToNextLevel();
        obstacle.reset();
        obstacle.addFixedObstacles(levelManager.getCurrentLevel().getFixedObstacles());

        snek = new Snake(game.getWidth(), game.getHeight(), game.isNoBorder(), obstacle);
        coins = new ArrayList<>();
        coins.add(new Coin(game.getWidth(), game.getHeight(), snek, obstacle));

        movementStrategy.reset();
        gameView.clearTurnArray();
        updateAnimationRate();

        gameView.updateScoreLabel();
        gameView.drawGrid(coins, snek, obstacle);
        gameView.showLevelBanner(levelManager.getCurrentLevel().getName() + "\nPress a move key to start");
    }

    private void reset() {
        animation.jumpTo(Duration.ZERO);
        animation.stop();

        gameWon = false;
        clearBoostState();
        levelManager.resetToStartingLevel();
        game.resetScore();
        obstacle.reset();
        obstacle.addFixedObstacles(levelManager.getCurrentLevel().getFixedObstacles());
        game.decMaxScore(obstacle.getObstacles().size());

        snek = new Snake(game.getWidth(), game.getHeight(), game.isNoBorder(), obstacle);
        coins = new ArrayList<>();
        coins.add(new Coin(game.getWidth(), game.getHeight(), snek, obstacle));

        updateAnimationRate();
        movementStrategy.reset();
        gameView.clearTurnArray();
        gameView.hideEndGameOverlay();
        gameView.hideLevelBanner();
        gameView.updateScoreLabel();
        gameView.drawGrid(coins, snek, obstacle);
    }

    private void returnToMainMenu() {
        animation.stop();
        Main.getViewManager().getPrimaryStage().show();
        Main.getViewManager().getGameStage().close();
    }

    private void powerCoin(Coin eatenCoin) {
        snek.ignoreBorders(false);
        eatenCoin.applyEffect(game, snek, obstacle);
        coinSpeedBonus = eatenCoin.getSpeedBonus();
        updateAnimationRate();
    }

    private void spawnNewCoin() {
        coins.add(coinFactory.createCoin(game, snek, obstacle));
    }
}
