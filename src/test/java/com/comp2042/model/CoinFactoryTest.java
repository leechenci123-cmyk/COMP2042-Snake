package com.comp2042.model;

import javafx.application.Platform;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.concurrent.CountDownLatch;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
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
}