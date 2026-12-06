package com.comp2042.controller;

import com.comp2042.Main;
import com.comp2042.model.coin.*;
import com.comp2042.model.game.*;
import com.comp2042.model.snake.*;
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

/**
 * Main gameplay controller coordinating the JavaFX {@link Timeline} game loop,
 * keyboard input handling, level progression, speed boost, AI rival updates,
 * local 2-player PvP matches, audio triggers, and view refreshes.
 */
public class GameController {
    private static final int PVP_TARGET_SCORE = 200;
    private static final int PVP_INITIAL_LENGTH = 2;

    private Snake snek;
    private EnemySnake enemySnake;
    private List<Coin> coins;
    private final GameView gameView;
    private final Game game;
    private final Stage stage;
    private final Obstacle obstacle;
    private final LevelManager levelManager;
    private final KeyBindings keyBindings;
    private final boolean pvpMode;
    private final CoinFactory coinFactory = new CoinFactory();
    private final PlayerMovementStrategy movementStrategy = new PlayerMovementStrategy();
    private final PlayerMovementStrategy p2MovementStrategy = new PlayerMovementStrategy();
    private final GreedyCoinStrategy enemyStrategy = new GreedyCoinStrategy();
    private final SpeedBoost speedBoost = new SpeedBoost();
    private double coinSpeedBonus = 0;
    private double enemyStepProgress = 0;
    /** In-game time in milliseconds; only advances while the game loop runs, so pausing freezes it. */
    private double gameClockMillis = 0;
    private int player2Score = 0;
    private boolean gameWon = false;

    /**
     * Constructs a single-player {@link GameController}.
     *
     * @param snek         player snake model
     * @param coins        active coin list
     * @param game         game configuration and score state
     * @param gameView     gameplay view renderer
     * @param obstacle     board obstacle manager
     * @param levelManager level progression manager
     * @param keyBindings  customizable single-player key bindings
     * @param stage        gameplay window stage
     */
    public GameController(Snake snek, List<Coin> coins, Game game, GameView gameView,
                          Obstacle obstacle, LevelManager levelManager, KeyBindings keyBindings, Stage stage) {
        this(snek, coins, game, gameView, obstacle, levelManager, keyBindings, stage, false);
    }

    /**
     * Constructs a {@link GameController} for either single-player or local 2-player PvP mode.
     *
     * @param snek         Player 1 snake model
     * @param coins        active coin list
     * @param game         game configuration and Player 1 score state
     * @param gameView     gameplay view renderer
     * @param obstacle     board obstacle manager
     * @param levelManager level progression manager
     * @param keyBindings  customizable single-player key bindings (ignored in PvP mode)
     * @param stage        gameplay window stage
     * @param pvpMode      {@code true} to run local 2-player PvP mode; {@code false} for single-player
     */
    public GameController(Snake snek, List<Coin> coins, Game game, GameView gameView,
                          Obstacle obstacle, LevelManager levelManager, KeyBindings keyBindings,
                          Stage stage, boolean pvpMode) {
        this.snek = snek;
        this.coins = coins;
        this.gameView = gameView;
        this.game = game;
        this.obstacle = obstacle;
        this.levelManager = levelManager;
        this.keyBindings = keyBindings != null ? keyBindings : new KeyBindings();
        this.stage = stage;
        this.pvpMode = pvpMode;

        syncEnemyForCurrentLevel();

        animation.setCycleCount(Animation.INDEFINITE);
        updateAnimationRate();

        gameView.setOnRestart(this::reset);
        gameView.setOnMainMenu(this::returnToMainMenu);
    }

    /**
     * Initializes the PvP scoreboard HUD and start banner when running in PvP mode.
     */
    public void initPvpOverlayIfNeeded() {
        if (pvpMode) {
            gameView.updatePvpScoreLabel(game.getScorePoints(), player2Score, PVP_TARGET_SCORE);
            gameView.showLevelBanner("PvP Race to " + PVP_TARGET_SCORE + "!\nP1 (Green): Arrows | P2 (Red): WASD");
        }
    }

    /**
     * Returns the active rival AI snake (Level 2) or Player 2 snake (PvP), or {@code null} if inactive.
     *
     * @return active {@link EnemySnake}, or {@code null}
     */
    public EnemySnake getEnemySnake() {
        return enemySnake;
    }

    private final Timeline animation = new Timeline(new KeyFrame(Duration.seconds(1), event -> onTick()));

    private void onTick() {
        if (snek.getDead() || gameWon) {
            return;
        }
        // One KeyFrame lasts 1 second at rate 1, so each tick covers 1000 / rate real milliseconds.
        gameClockMillis += 1000.0 / animation.getRate();
        if (pvpMode) {
            onPvpTick();
            return;
        }

        if (speedBoost.update(now())) {
            updateAnimationRate();
            gameView.setBoostVisible(false);
        }

        if (enemySnake != null && enemySnake.getDead()) {
            enemySnake.tryRespawn(now(), obstacle, snek, coins);
        }

        Direction nextDirection = movementStrategy.nextDirection(snek, coins, obstacle, game);
        Point playerNextHead = snek.peekNextHead(nextDirection);
        if (enemySnake != null && !enemySnake.getDead() && enemySnake.occupies(playerNextHead)) {
            snek.face(nextDirection);
            snek.kill();
        } else {
            snek.move(nextDirection);
        }

        if (!snek.getDead()) {
            Coin eatenCoin = snek.ateCoin(coins);
            if (eatenCoin != null) {
                coins.remove(eatenCoin);
                powerCoin(eatenCoin);
                gameView.updateScoreLabel();

                if (levelManager.shouldAdvance(game.getScorePoints())) {
                    SoundManager.getInstance().play(SoundEffect.LEVEL_UP);
                    advanceToNextLevel();
                    return;
                }

                if (levelManager.isFinalLevelWon(game.getScorePoints())) {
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
            double enemyRate = getEffectiveBaseSpeed() * game.getDifficulty().getEnemySpeedFactor();
            enemyStepProgress += enemyRate / getEffectiveRate();
            if (enemyStepProgress >= 1.0 - 1e-9) {
                enemyStepProgress -= 1.0;
                updateEnemySnake();
            }
        }

        gameView.drawGrid(coins, snek, obstacle, enemySnake);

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
        Point enemyNextHead = enemySnake.peekNextHead(enemyDir);
        if (enemyNextHead.equals(snek.getHead())) {
            enemySnake.face(enemyDir);
            snek.kill();
            return;
        }
        if (snek.getBody().contains(enemyNextHead)) {
            enemySnake.face(enemyDir);
            killEnemyAndBurstCoins();
            return;
        }
        enemySnake.move(enemyDir);

        if (enemySnake.getDead()) {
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
        enemySnake.markDead(now());
        SoundManager.getInstance().play(SoundEffect.ENEMY_KILL);
        List<Point> drops = enemySnake.collectDropPositions(obstacle, snek, coins);
        for (Point drop : drops) {
            coins.add(new Coin(drop));
        }
        if (coins.isEmpty()) {
            spawnNewCoin();
        }
    }

    private void onPvpTick() {
        MovementStrategy secondStrategy = p2MovementStrategy;
        Direction p1Dir = movementStrategy.nextDirection(snek, coins, obstacle, game);
        Direction p2Dir = secondStrategy.nextDirection(enemySnake, coins, obstacle, game);

        Point p1Next = snek.peekNextHead(p1Dir);
        Point p2Next = enemySnake.peekNextHead(p2Dir);

        boolean headOn = p1Next.equals(p2Next)
                || (p1Next.equals(enemySnake.getHead()) && p2Next.equals(snek.getHead()));
        if (headOn) {
            snek.face(p1Dir);
            enemySnake.face(p2Dir);
            finishPvpMatch("DRAW!", false);
            return;
        }

        boolean p1HitsP2 = enemySnake.occupies(p1Next);
        boolean p2HitsP1 = snek.occupies(p2Next);

        if (p1HitsP2) {
            snek.face(p1Dir);
            snek.kill();
        } else {
            snek.move(p1Dir);
        }

        if (p2HitsP1) {
            enemySnake.face(p2Dir);
            enemySnake.kill();
        } else {
            enemySnake.move(p2Dir);
        }

        if (snek.getDead() && enemySnake.getDead()) {
            finishPvpMatch("DRAW!", false);
            return;
        }
        if (snek.getDead()) {
            trimTailIfNotOnCoin(enemySnake);
            finishPvpMatch("PLAYER 2 WINS!", true);
            return;
        }
        if (enemySnake.getDead()) {
            trimTailIfNotOnCoin(snek);
            finishPvpMatch("PLAYER 1 WINS!", true);
            return;
        }

        Coin p1Eaten = snek.ateCoin(coins);
        if (p1Eaten != null) {
            coins.remove(p1Eaten);
            game.addPoints(p1Eaten.getPoints());
            SoundManager.getInstance().play(SoundEffect.COIN);
        }

        Coin p2Eaten = enemySnake.ateCoin(coins);
        if (p2Eaten != null) {
            coins.remove(p2Eaten);
            player2Score += p2Eaten.getPoints();
            SoundManager.getInstance().play(SoundEffect.COIN);
        }

        if (coins.isEmpty()) {
            spawnNewCoin();
        }

        gameView.drawGrid(coins, snek, obstacle, enemySnake);
        gameView.updatePvpScoreLabel(game.getScorePoints(), player2Score, PVP_TARGET_SCORE);

        if (game.getScorePoints() >= PVP_TARGET_SCORE && player2Score >= PVP_TARGET_SCORE) {
            finishPvpMatch("DRAW!", false);
        } else if (game.getScorePoints() >= PVP_TARGET_SCORE) {
            finishPvpMatch("PLAYER 1 WINS!", true);
        } else if (player2Score >= PVP_TARGET_SCORE) {
            finishPvpMatch("PLAYER 2 WINS!", true);
        }
    }

    private void trimTailIfNotOnCoin(Snake snake) {
        for (Coin coin : coins) {
            if (snake.getHead().equals(coin.getPos())) {
                return;
            }
        }
        snake.shrinkTail();
    }

    private void finishPvpMatch(String title, boolean hasWinner) {
        gameWon = true;
        SoundManager.getInstance().play(hasWinner ? SoundEffect.GAME_WIN : SoundEffect.GAME_OVER);
        clearBoostState();
        animation.stop();
        gameView.drawGrid(coins, snek, obstacle, enemySnake);
        gameView.updatePvpScoreLabel(game.getScorePoints(), player2Score, PVP_TARGET_SCORE);
        gameView.showCustomEndGame(title, "P1: " + game.getScorePoints() + " | P2: " + player2Score, hasWinner);
    }

    private Direction mapArrowKey(KeyCode code) {
        return switch (code) {
            case UP -> Direction.UP;
            case DOWN -> Direction.DOWN;
            case LEFT -> Direction.LEFT;
            case RIGHT -> Direction.RIGHT;
            default -> null;
        };
    }

    private Direction mapWasdKey(KeyCode code) {
        return switch (code) {
            case W -> Direction.UP;
            case S -> Direction.DOWN;
            case A -> Direction.LEFT;
            case D -> Direction.RIGHT;
            default -> null;
        };
    }

    /**
     * Handles keyboard press events during gameplay, routing movement, boost,
     * mute ({@code M}), pause ({@code P}), restart ({@code TAB} or {@code SPACE} on end-game),
     * fullscreen ({@code =}/{@code -}), and return to menu ({@code ESC}).
     *
     * @param event the JavaFX {@link KeyEvent}
     */
    public void handle(KeyEvent event) {
        if (event.getCode().equals(KeyCode.SPACE) && (snek.getDead() || gameWon)) {
            reset();
            return;
        }

        if (pvpMode) {
            if (!snek.getDead() && !gameWon) {
                Direction p1Dir = mapArrowKey(event.getCode());
                if (p1Dir != null) {
                    gameView.hideLevelBanner();
                    animation.play();
                    movementStrategy.requestDirection(p1Dir);
                }
                Direction p2Dir = mapWasdKey(event.getCode());
                if (p2Dir != null) {
                    gameView.hideLevelBanner();
                    animation.play();
                    p2MovementStrategy.requestDirection(p2Dir);
                }
            }
        } else {
            Direction requestedDirection = keyBindings.toDirection(event.getCode());
            if (requestedDirection != null && !snek.getDead() && !gameWon) {
                gameView.hideLevelBanner();
                animation.play();
                movementStrategy.requestDirection(requestedDirection);
            }

            if (keyBindings.isBoostKey(event.getCode())
                    && !snek.getDead()
                    && !gameWon
                    && animation.getStatus() == Animation.Status.RUNNING) {
                if (speedBoost.tryActivate(snek, now())) {
                    SoundManager.getInstance().play(SoundEffect.BOOST);
                    updateAnimationRate();
                    gameView.setBoostVisible(true);
                    gameView.drawGrid(coins, snek, obstacle, enemySnake);
                }
            }
        }

        if (event.getCode().equals(KeyCode.M)) {
            SoundManager.getInstance().toggleMute();
            gameView.setMutedVisible(SoundManager.getInstance().isMuted());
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

    /**
     * Stops the underlying {@link Timeline} game loop (called when closing the game window).
     */
    public void stopGameLoop() {
        animation.stop();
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

    /**
     * Returns the current in-game time used by the speed-boost and rival-respawn timers.
     *
     * @return in-game time in whole milliseconds
     */
    private long now() {
        return (long) gameClockMillis;
    }

    private void clearBoostState() {
        speedBoost.reset();
        coinSpeedBonus = 0;
        gameView.setBoostVisible(false);
        gameView.setCoinEffect(null);
    }

    private void syncEnemyForCurrentLevel() {
        enemyStepProgress = 0;
        enemyStrategy.setRivalSnake(snek);
        enemyStrategy.setPlayerAvoidanceChance(game.getDifficulty().getEnemyDodgeChance());
        if (pvpMode || levelManager.getCurrentLevel().isEnemyEnabled()) {
            int spawnLength = pvpMode ? PVP_INITIAL_LENGTH : EnemySnake.INITIAL_LENGTH;
            enemySnake = EnemySnake.spawnSafely(game.getWidth(), game.getHeight(), obstacle, snek, coins, spawnLength);
            if (pvpMode && enemySnake != null) {
                enemySnake.ignoreBorders(game.isNoBorder());
                p2MovementStrategy.reset(enemySnake.getCurrentDirection());
            }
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
        updateAnimationRate();

        gameView.updateScoreLabel();
        gameView.drawGrid(coins, snek, obstacle, enemySnake);
        gameView.showLevelBanner(levelManager.getCurrentLevel().getName() + "\nPress a move key to start");
    }

    private void reset() {
        animation.jumpTo(Duration.ZERO);
        animation.stop();

        gameWon = false;
        player2Score = 0;
        clearBoostState();
        gameClockMillis = 0;
        levelManager.resetToStartingLevel();
        game.resetScore();
        obstacle.reset();
        obstacle.addFixedObstacles(levelManager.getCurrentLevel().getFixedObstacles());

        snek = new Snake(game.getWidth(), game.getHeight(), game.isNoBorder(), obstacle);
        coins = new ArrayList<>();
        coins.add(new Coin(game.getWidth(), game.getHeight(), snek, obstacle));
        syncEnemyForCurrentLevel();

        updateAnimationRate();
        movementStrategy.reset();
        gameView.hideEndGameOverlay();
        gameView.hideLevelBanner();
        if (pvpMode) {
            initPvpOverlayIfNeeded();
        } else {
            gameView.updateScoreLabel();
        }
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
        gameView.setCoinEffect(eatenCoin.getEffectLabel());
        updateAnimationRate();
    }

    private void spawnNewCoin() {
        coins.add(coinFactory.createCoin(game, snek, obstacle, enemySnake));
    }
}
