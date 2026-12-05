package com.comp2042.model.game;

import com.comp2042.model.coin.Coin;
import com.comp2042.model.snake.Snake;
import javafx.application.Platform;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.awt.Point;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.CountDownLatch;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ObstacleTest {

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
    void newObstaclesStayWithinBoardAndHaveNoDuplicates() {
        // Arrange: 10x10 board
        int width = 10;
        int height = 10;
        Obstacle obstacle = new Obstacle(width, height);
        Snake snek = new Snake(width, height, false, obstacle);
        Coin coin = new Coin(width, height, snek, obstacle);

        // Act: generate 40 obstacles
        obstacle.newObstacles(snek, coin, 40);

        // Assert: exact count with no duplicate coordinates
        Set<Point> uniquePoints = new HashSet<>(obstacle.getObstacles());
        assertEquals(40, obstacle.getObstacles().size(), "Should generate 40 obstacles");
        assertEquals(40, uniquePoints.size(), "Obstacle coordinates should be unique");

        // Assert: all obstacles within bounds and not overlapping snake or coin
        for (Point p : obstacle.getObstacles()) {
            assertTrue(p.x >= 0 && p.x < width, "Obstacle x out of bounds: " + p.x);
            assertTrue(p.y >= 0 && p.y < height, "Obstacle y out of bounds: " + p.y);
            assertFalse(p.equals(snek.getHead()), "Obstacle should not overlap snake head");
            assertFalse(snek.getBody().contains(p), "Obstacle should not overlap snake body");
            assertFalse(p.equals(coin.getPos()), "Obstacle should not overlap coin");
        }
    }

    @Test
    void newObstaclesTerminatesSafelyWhenBoardIsAlmostFull() {
        int width = 3;
        int height = 3;
        Obstacle obstacle = new Obstacle(width, height);
        Snake snek = new Snake(width, height, false, obstacle);
        Coin coin = new Coin(width, height, snek, obstacle);

        obstacle.newObstacles(snek, coin, 20);

        Set<Point> uniquePoints = new HashSet<>(obstacle.getObstacles());
        assertEquals(obstacle.getObstacles().size(), uniquePoints.size(), "Generated obstacles should remain unique");
        assertTrue(obstacle.getObstacles().size() <= width * height - 3, "Obstacle count should not exceed available free cells");
        for (Point p : obstacle.getObstacles()) {
            assertFalse(snek.occupies(p), "Obstacle should not overlap snake");
            assertFalse(p.equals(coin.getPos()), "Obstacle should not overlap coin");
        }
    }
}