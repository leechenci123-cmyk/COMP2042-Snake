package com.comp2042.model.snake;

import com.comp2042.model.coin.Coin;
import com.comp2042.model.game.Game;
import com.comp2042.model.game.Obstacle;
import javafx.application.Platform;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.awt.Point;
import java.util.List;
import java.util.concurrent.CountDownLatch;

import static org.junit.jupiter.api.Assertions.*;

class EnemySnakeTest {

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
    void greedyStrategyMovesTowardNearestCoin() {
        Game game = new Game(20, 20, true, 'N');
        Obstacle obstacle = new Obstacle(20, 20);
        EnemySnake enemy = new EnemySnake(
                20, 20,
                new Point(5, 5),
                List.of(new Point(2, 5), new Point(3, 5), new Point(4, 5)),
                Direction.RIGHT,
                obstacle
        );
        GreedyCoinStrategy strategy = new GreedyCoinStrategy();

        List<Coin> coins = List.of(new Coin(new Point(5, 2)), new Coin(new Point(18, 18)));
        Direction chosen = strategy.nextDirection(enemy, coins, obstacle, game);

        assertEquals(Direction.UP, chosen, "AI should move UP toward the nearest coin at (5, 2)");
    }

    @Test
    void greedyStrategyAvoidsWallObstacleAndPlayerBody() {
        Game game = new Game(10, 10, true, 'N');
        Obstacle obstacle = new Obstacle(10, 10);
        obstacle.addFixedObstacles(List.of(new Point(9, 1)));

        Snake player = new Snake(10, 10, false, obstacle);
        EnemySnake enemy = new EnemySnake(
                10, 10,
                new Point(9, 0),
                List.of(new Point(6, 0), new Point(7, 0), new Point(8, 0)),
                Direction.RIGHT,
                obstacle
        );

        GreedyCoinStrategy strategy = new GreedyCoinStrategy(player);
        Direction chosen = strategy.nextDirection(enemy, List.of(new Coin(new Point(9, 5))), obstacle, game);
        assertEquals(Direction.RIGHT, chosen, "AI should keep moving forward when completely trapped");

        EnemySnake nearPlayer = new EnemySnake(
                10, 10,
                new Point(5, 4),
                List.of(new Point(2, 4), new Point(3, 4), new Point(4, 4)),
                Direction.RIGHT,
                obstacle
        );
        List<Coin> behindPlayer = List.of(new Coin(new Point(5, 6)));
        Direction detour = strategy.nextDirection(nearPlayer, behindPlayer, obstacle, game);
        assertNotEquals(Direction.DOWN, detour, "AI must avoid moving into player head at (5, 5)");
    }

    @Test
    void greedyStrategyNeverReverses180Degrees() {
        Game game = new Game(20, 20, true, 'N');
        Obstacle obstacle = new Obstacle(20, 20);
        EnemySnake enemy = new EnemySnake(
                20, 20,
                new Point(10, 10),
                List.of(new Point(7, 10), new Point(8, 10), new Point(9, 10)),
                Direction.RIGHT,
                obstacle
        );
        GreedyCoinStrategy strategy = new GreedyCoinStrategy();

        Direction chosen = strategy.nextDirection(enemy, List.of(new Coin(new Point(1, 10))), obstacle, game);
        assertNotEquals(Direction.LEFT, chosen, "AI must never reverse 180 degrees from RIGHT to LEFT");
    }

    @Test
    void enemyDeathDropsCoinsAndRespawnsAfterFiveSeconds() {
        Obstacle obstacle = new Obstacle(20, 20);
        Snake player = new Snake(20, 20, false, obstacle);
        EnemySnake enemy = new EnemySnake(
                20, 20,
                new Point(5, 2),
                List.of(new Point(2, 2), new Point(3, 2), new Point(4, 2)),
                Direction.RIGHT,
                obstacle
        );

        enemy.markDead(1000L);
        assertTrue(enemy.getDead(), "Enemy should be dead after markDead");

        List<Point> drops = enemy.collectDropPositions(obstacle, player, List.of());
        assertEquals(4, drops.size(), "All 4 enemy segments should convert into coin drop positions");

        assertFalse(enemy.tryRespawn(5999L, obstacle, player, List.of()), "Should not respawn 1ms early");
        assertTrue(enemy.getDead());

        assertTrue(enemy.tryRespawn(6000L, obstacle, player, List.of()), "Should respawn at exactly 5000ms");
        assertFalse(enemy.getDead(), "Enemy should be alive after respawn");
        assertEquals(EnemySnake.INITIAL_LENGTH, enemy.getLength(), "Respawned enemy should restore initial length");
    }

    @Test
    void enemySafeSpawnAvoidsObstaclesAndPlayer() {
        Obstacle obstacle = new Obstacle(20, 20);
        obstacle.addFixedObstacles(List.of(new Point(4, 4), new Point(15, 4), new Point(4, 15), new Point(15, 15)));
        Snake player = new Snake(20, 20, false, obstacle);
        List<Coin> coins = List.of(new Coin(new Point(1, 1)));

        EnemySnake enemy = EnemySnake.spawnSafely(20, 20, obstacle, player, coins);
        assertNotNull(enemy, "Safe spawn should succeed on a 20x20 board");
        assertEquals(EnemySnake.INITIAL_LENGTH, enemy.getLength());

        assertFalse(player.occupies(enemy.getHead()), "Enemy head must not overlap player");
        assertFalse(obstacle.getObstacles().contains(enemy.getHead()), "Enemy head must not overlap obstacle");
        for (Point segment : enemy.getBody()) {
            assertFalse(player.occupies(segment), "Enemy body must not overlap player");
            assertFalse(obstacle.getObstacles().contains(segment), "Enemy body must not overlap obstacle");
        }
    }

    @Test
    void safeSpawnSupportsCustomInitialLengthForPvp() {
        Obstacle obstacle = new Obstacle(20, 20);
        Snake player = new Snake(20, 20, false, obstacle);

        EnemySnake playerTwo = EnemySnake.spawnSafely(20, 20, obstacle, player, List.of(), 2);
        assertNotNull(playerTwo, "PvP safe spawn should succeed");
        assertEquals(2, playerTwo.getLength(), "PvP second snake should start with length 2 to match Player 1");
    }

    @Test
    void greedyStrategyUsesRealHeadingOfAnySnakeType() {
        Game game = new Game(10, 10, true, 'N');
        Obstacle obstacle = new Obstacle(10, 10);
        Snake plainSnake = new Snake(10, 10, false, obstacle);
        GreedyCoinStrategy strategy = new GreedyCoinStrategy();

        assertEquals(Direction.LEFT, plainSnake.getCurrentDirection(), "A new player snake starts heading LEFT");
        assertEquals(Direction.LEFT, strategy.nextDirection(plainSnake, List.of(), obstacle, game),
                "With no coins the AI should keep a plain Snake's real heading instead of assuming RIGHT");

        plainSnake.move(Direction.UP);
        plainSnake.ateCoin(List.of());
        assertEquals(Direction.UP, plainSnake.getCurrentDirection(), "Moving should update the current direction");
        assertEquals(Direction.UP, strategy.nextDirection(plainSnake, List.of(), obstacle, game),
                "The AI should follow the snake's updated heading");
    }
}
