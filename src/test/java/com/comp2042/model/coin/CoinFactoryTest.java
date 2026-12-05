package com.comp2042.model.coin;

import com.comp2042.model.game.Game;
import com.comp2042.model.game.Obstacle;
import com.comp2042.model.snake.Direction;
import com.comp2042.model.snake.EnemySnake;
import com.comp2042.model.snake.Snake;
import javafx.application.Platform;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.awt.Point;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CoinFactoryTest {

    @BeforeAll
    static void initJavaFx() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        try {
            Platform.startup(latch::countDown);
        } catch (IllegalStateException alreadyStarted) {
            latch.countDown();
        }
        latch.await();
    }

    @Test
    void factoryCreatesExpectedCoinTypesWhenPowerUpsEnabled() {
        Game game = new Game(10, 10, true, 'N');
        Obstacle obstacle = new Obstacle(10, 10);
        Snake snake = new Snake(10, 10, false, obstacle);
        CoinFactory factory = new CoinFactory();

        assertInstanceOf(GoldCoin.class, factory.createCoin(game, snake, obstacle, 1));
        assertInstanceOf(RainbowCoin.class, factory.createCoin(game, snake, obstacle, 2));
        assertInstanceOf(BlueCoin.class, factory.createCoin(game, snake, obstacle, 3));
        assertInstanceOf(SilverCoin.class, factory.createCoin(game, snake, obstacle, 4));
        assertEquals(Coin.class, factory.createCoin(game, snake, obstacle, 0).getClass());
    }

    @Test
    void factoryReturnsRegularCoinWhenPowerUpsDisabledOrObstaclesExist() {
        Game noPowerUpGame = new Game(10, 10, false, 'N');
        Obstacle obstacle = new Obstacle(10, 10);
        Snake snake = new Snake(10, 10, false, obstacle);
        CoinFactory factory = new CoinFactory();

        assertEquals(Coin.class, factory.createCoin(noPowerUpGame, snake, obstacle, 2).getClass());

        Game powerUpGame = new Game(10, 10, true, 'N');
        Coin seedCoin = new Coin(10, 10, snake, obstacle);
        obstacle.newObstacles(snake, seedCoin, 3);
        assertEquals(Coin.class, factory.createCoin(powerUpGame, snake, obstacle, 4).getClass());
    }

    @Test
    void coinPolymorphicEffectsApplyPointsSpeedAndObstacles() {
        Game game = new Game(10, 10, true, 'N');
        Obstacle obstacle = new Obstacle(10, 10);
        Snake snake = new Snake(10, 10, false, obstacle);

        GoldCoin goldCoin = new GoldCoin(10, 10, snake, obstacle);
        goldCoin.applyEffect(game, snake, obstacle);
        assertEquals(15, game.getScorePoints(), "GoldCoin should award 15 points");
        assertEquals(0, goldCoin.getSpeedBonus(), "GoldCoin should not add speed bonus");

        RainbowCoin rainbowCoin = new RainbowCoin(10, 10, snake, obstacle);
        assertEquals(5, rainbowCoin.getSpeedBonus(), "RainbowCoin should add speed bonus of 5");

        SilverCoin silverCoin = new SilverCoin(10, 10, snake, obstacle);
        silverCoin.applyEffect(game, snake, obstacle);
        assertTrue(obstacle.getObstacles().size() >= 3, "SilverCoin should spawn at least 3 obstacles");
    }
    @Test
    void snakeEatsMatchingCoinFromListAndGrows() {
        Obstacle obstacle = new Obstacle(10, 10);
        Snake snake = new Snake(10, 10, false, obstacle);
        Coin targetCoin = new Coin(new Point(4, 5));
        Coin otherCoin = new Coin(new Point(1, 1));
        List<Coin> coins = new ArrayList<>(List.of(targetCoin, otherCoin));

        snake.move(Direction.LEFT);
        Coin eaten = snake.ateCoin(coins);
        assertSame(targetCoin, eaten, "Snake should eat the coin at its new head position");
        assertEquals(2, snake.getBody().size(), "Snake body should grow by 1 after eating a coin");

        coins.remove(eaten);
        snake.move(Direction.LEFT);
        Coin missed = snake.ateCoin(coins);
        assertNull(missed, "Snake should return null when no coin is at its head");
        assertEquals(2, snake.getBody().size(), "Snake body size should stay unchanged when not eating");
    }

    @Test
    void factoryAvoidsAliveEnemySnakeWhenSpawningCoins() {
        Game game = new Game(6, 6, true, 'N');
        Obstacle obstacle = new Obstacle(6, 6);
        Snake player = new Snake(6, 6, false, obstacle);
        EnemySnake enemy = new EnemySnake(
                6,
                6,
                new Point(1, 1),
                List.of(new Point(2, 1), new Point(2, 2), new Point(1, 2)),
                Direction.LEFT,
                obstacle
        );
        CoinFactory factory = new CoinFactory();

        for (int i = 0; i < 30; i++) {
            Coin spawned = factory.createCoin(game, player, obstacle, enemy, 0);
            assertFalse(enemy.occupies(spawned.getPos()), "Spawned coin must not overlap alive enemy snake");
            assertFalse(player.occupies(spawned.getPos()), "Spawned coin must not overlap player snake");
        }
    }

    @Test
    void coinEffectLabelsReflectPersistentPowerUps() {
        Obstacle obstacle = new Obstacle(10, 10);
        Snake snake = new Snake(10, 10, false, obstacle);

        assertNull(new Coin(new Point(0, 0)).getEffectLabel());
        assertNull(new GoldCoin(10, 10, snake, obstacle).getEffectLabel());
        assertNull(new SilverCoin(10, 10, snake, obstacle).getEffectLabel());
        assertEquals("RAINBOW SPEED+", new RainbowCoin(10, 10, snake, obstacle).getEffectLabel());
        assertEquals("NO BORDER", new BlueCoin(10, 10, snake, obstacle).getEffectLabel());
    }
}
