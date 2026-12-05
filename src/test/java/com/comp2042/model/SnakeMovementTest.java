package com.comp2042.model;

import javafx.application.Platform;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.awt.Point;
import java.util.List;
import java.util.concurrent.CountDownLatch;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SnakeMovementTest {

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
    void wallCollisionMarksDeadWithoutOverlappingHeadOnBody() {
        Obstacle obstacle = new Obstacle(4, 4);
        Snake snake = new Snake(4, 4, false, obstacle);

        snake.move(Direction.LEFT);
        snake.ateCoin(List.of());
        snake.move(Direction.LEFT);
        snake.ateCoin(List.of());
        assertFalse(snake.getDead(), "Snake should still be alive at left edge");
        assertEquals(new Point(0, 2), snake.getHead());

        snake.move(Direction.LEFT);

        assertTrue(snake.getDead(), "Snake should die when moving into wall");
        assertEquals(new Point(0, 2), snake.getHead(), "Head should stay at last valid cell on wall collision");
        assertFalse(snake.hitSelf(), "Head must not overlap body on wall collision");
        assertEquals(1, snake.getBody().size(), "Body should not gain an extra segment on wall collision");
    }

    @Test
    void obstacleCollisionMarksDeadWithoutOverlappingHeadOnBody() {
        Obstacle obstacle = new Obstacle(6, 6);
        obstacle.addFixedObstacles(List.of(new Point(2, 3)));
        Snake snake = new Snake(6, 6, false, obstacle);

        snake.move(Direction.LEFT);

        assertTrue(snake.getDead(), "Snake should die when moving into an obstacle");
        assertEquals(new Point(3, 3), snake.getHead(), "Head should stay at last valid cell on obstacle collision");
        assertFalse(snake.hitSelf(), "Head must not overlap body on obstacle collision");
        assertEquals(1, snake.getBody().size(), "Body should not gain an extra segment on obstacle collision");
    }

    @Test
    void wrapAroundIntoObstacleMarksDead() {
        Obstacle obstacle = new Obstacle(6, 6);
        obstacle.addFixedObstacles(List.of(new Point(5, 3)));
        Snake snake = new Snake(6, 6, true, obstacle);

        for (int i = 0; i < 3; i++) {
            snake.move(Direction.LEFT);
            snake.ateCoin(List.of());
        }
        assertFalse(snake.getDead(), "Snake should reach x = 0 alive");
        assertEquals(new Point(0, 3), snake.getHead());

        snake.move(Direction.LEFT);

        assertTrue(snake.getDead(), "Snake wrapping across border into an obstacle should die");
        assertEquals(new Point(0, 3), snake.getHead(), "Head should not enter the obstacle cell");
        assertFalse(snake.hitSelf(), "Head must not overlap body on wrapped obstacle collision");
    }

    @Test
    void fatalCollisionFacesImpactDirectionWithoutOverlappingBody() {
        Obstacle obstacle = new Obstacle(6, 6);
        obstacle.addFixedObstacles(List.of(new Point(3, 2)));
        Snake snake = new Snake(6, 6, false, obstacle);

        snake.move(Direction.UP);

        assertTrue(snake.getDead(), "Snake should die when turning into obstacle above head");
        assertEquals(Direction.UP.getRotationAngle(), snake.getSnakeDir(), "Head should face impact direction");
        assertEquals(new Point(3, 3), snake.getHead(), "Head should remain at last valid cell");
        assertFalse(snake.hitSelf(), "Head must not overlap body on fatal collision");
    }
}
