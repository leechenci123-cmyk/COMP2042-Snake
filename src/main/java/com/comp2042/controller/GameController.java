package com.comp2042.controller;

import com.comp2042.Main;
import com.comp2042.model.*;
import com.comp2042.view.GameView;
import com.comp2042.view.SoundEffect;
import com.comp2042.view.SoundManager;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.awt.Point;
import java.util.ArrayList;
import java.util.List;

public class GameController {
    private Snake snek;
    private EnemySnake enemySnake;
    private List<Coin> coins;
    private final GameView gameView;
    private final Game game;
    private final Stage stage;
    private final Obstacle obstacle;
    private final LevelManager levelManager;
    private final CoinFactory coinFactory = new CoinFactory();
    private final PlayerMovementStrategy movementStrategy = new PlayerMovementStrategy();
    private final GreedyCoinStrategy enemyStrategy = new GreedyCoinStrategy();
    private final SpeedBoost speedBoost = new SpeedBoost();
    private double coinSpeedBonus = 0;
    private double enemyStepProgress = 0;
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

        syncEnemyForCurrentLevel();

        animation.setCycleCount(Animation.INDEFINITE);
        updateAnimationRate();

        gameView.setOnRestart(this::reset);
        gameView.setOnMainMenu(this::returnToMainMenu);
    }

    public EnemySnake getEnemySnake() {
        return enemySnake;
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

        if (enemySnake != null && enemySnake.getDead()) {
            enemySnake.tryRespawn(obstacle, snek, coins);
        }

        Direction nextDirection = movementStrategy.nextDirection(snek, coins, obstacle, game);
        snek.move(nextDirection);

        if (!snek.getDead() && enemySnake != null && !enemySnake.getDead() && enemySnake.occupies(snek.getHead())) {
            snek.kill();
        }

        if (!snek.getDead()) {
            Coin eatenCoin = snek.ateCoin(coins);
            if (eatenCoin != null) {
                coins.remove(eatenCoin);
                powerCoin(eatenCoin);
                game.incScore();
                gameView.updateScoreLabel();

                if (levelManager.shouldAdvance(game.getScorePoints())) {
                    SoundManager.getInstance().play(SoundEffect.LEVEL_UP);
                    advanceToNextLevel();
                    return;
                }

                if (game.gameWon() || levelManager.isFinalLevelWon(game.getScorePoints())) {
                    gameWon = true;
                    SoundManager.getInstance().play(SoundEffect.GAME_WIN);
                    clearBoostState();
                    animation.stop();
                    gameView.drawGrid(coins, snek, obstacle, enemySnake);
                    gameView.showGameWon();
                    return;
                }

                SoundManager.getInstance().play(SoundEffect.COIN);

                if (coins.isEmpty()) {
                    spawnNewCoin();
                }
            }
        }

        if (!snek.getDead() && !gameWon && enemySnake != null && !enemySnake.getDead()) {
            enemyStepProgress += getEffectiveBaseSpeed() / getEffectiveRate();
            if (enemyStepProgress >= 1.0 - 1e-9) {
                enemyStepProgress -= 1.0;
                updateEnemySnake();
            }
        }

        if (!snek.getDead() || snek.hitSelf()) {
            gameView.drawGrid(coins, snek, obstacle, enemySnake);
        }

        if (snek.getDead()) {
            SoundManager.getInstance().play(SoundEffect.GAME_OVER);
            clearBoostState();
            animation.stop();
            gameView.showGameOver();
        }

        gameView.updateScoreLabel();
    }

    private void updateEnemySnake() {
        if (enemySnake == null || enemySnake.getDead()) {
            return;
        }

        Direction enemyDir = enemyStrategy.nextDirection(enemySnake, coins, obstacle, game);
        enemySnake.move(enemyDir);

        if (enemySnake.getHead().equals(snek.getHead())) {
            snek.kill();
            return;
        }

        boolean hitPlayerBody = snek.getBody().contains(enemySnake.getHead());
        if (enemySnake.getDead() || hitPlayerBody) {
            killEnemyAndBurstCoins();
            return;
        }

        Coin enemyEaten = enemySnake.ateCoin(coins);
        if (enemyEaten != null) {
            coins.remove(enemyEaten);
            if (coins.isEmpty()) {
                spawnNewCoin();
            }
        }
    }

    private void killEnemyAndBurstCoins() {
        enemySnake.markDead();
        SoundManager.getInstance().play(SoundEffect.ENEMY_KILL);
        List<Point> drops = enemySnake.collectDropPositions(obstacle, snek, coins);
        for (Point drop : drops) {
            coins.add(new Coin(drop));
        }
        if (coins.isEmpty()) {
            spawnNewCoin();
        }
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
                SoundManager.getInstance().play(SoundEffect.BOOST);
                updateAnimationRate();
                gameView.setBoostVisible(true);
                gameView.drawGrid(coins, snek, obstacle, enemySnake);
            }
        }

        if (event.getCode().equals(KeyCode.M)) {
            SoundManager.getInstance().toggleMute();
        }

        if (event.getCode().equals(KeyCode.P) && !snek.getDead() && !gameWon) {
            animation.stop();
        }

        if (event.getCode().equals(KeyCode.TAB)) {
            reset();
        }

        if (event.getCode().equals(KeyCode.EQUALS)) {
            gameView.scaleToFullscreen(true, stage, obstacle, snek, coins, enemySnake);
        }

        if (event.getCode().equals(KeyCode.MINUS)) {
            gameView.scaleToFullscreen(false, stage, obstacle, snek, coins, enemySnake);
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

    private double getEffectiveRate() {
        return (getEffectiveBaseSpeed() + coinSpeedBonus) * speedBoost.getSpeedMultiplier();
    }

    private void updateAnimationRate() {
        animation.setRate(getEffectiveRate());
    }

    private void clearBoostState() {
        speedBoost.reset();
        coinSpeedBonus = 0;
        gameView.setBoostVisible(false);
    }

    private void syncEnemyForCurrentLevel() {
        enemyStepProgress = 0;
        enemyStrategy.setRivalSnake(snek);
        if (levelManager.getCurrentLevel().isEnemyEnabled()) {
            enemySnake = EnemySnake.spawnSafely(game.getWidth(), game.getHeight(), obstacle, snek, coins);
        } else {
            enemySnake = null;
        }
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
        syncEnemyForCurrentLevel();

        movementStrategy.reset();
        gameView.clearTurnArray();
        updateAnimationRate();

        gameView.updateScoreLabel();
        gameView.drawGrid(coins, snek, obstacle, enemySnake);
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
        syncEnemyForCurrentLevel();

        updateAnimationRate();
        movementStrategy.reset();
        gameView.clearTurnArray();
        gameView.hideEndGameOverlay();
        gameView.hideLevelBanner();
        gameView.updateScoreLabel();
        gameView.drawGrid(coins, snek, obstacle, enemySnake);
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
