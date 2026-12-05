package com.comp2042.model.game;

import com.comp2042.model.coin.Coin;
import com.comp2042.model.snake.Direction;
import com.comp2042.model.snake.Snake;
import javafx.application.Platform;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.awt.Point;
import java.util.List;
import java.util.concurrent.CountDownLatch;

import static org.junit.jupiter.api.Assertions.*;

class SpeedBoostTest {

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

    private Snake createSnakeWithLength(int targetLength) {
        Obstacle obstacle = new Obstacle(20, 20);
        Snake snake = new Snake(20, 20, false, obstacle);
        while (snake.getLength() < targetLength) {
            Point nextHead = new Point(snake.getHead().x - 1, snake.getHead().y);
            Coin food = new Coin(nextHead);
            snake.move(Direction.LEFT);
            snake.ateCoin(List.of(food));
        }
        return snake;
    }

    @Test
    void boostIsDisabledWhenSnakeLengthIsTwoOrLess() {
        Snake snake = createSnakeWithLength(2);
        SpeedBoost boost = new SpeedBoost();

        assertFalse(boost.tryActivate(snake, 1000L), "Boost should not activate when snake length is 2");
        assertFalse(boost.isActive(), "Boost should remain inactive");
        assertEquals(1.0, boost.getSpeedMultiplier(), "Speed multiplier should remain 1.0");
        assertEquals(2, snake.getLength(), "Snake length should stay unchanged");
    }

    @Test
    void boostActivatesWhenLengthIsAtLeastThreeAndConsumesOneTailSegment() {
        Snake snake = createSnakeWithLength(3);
        SpeedBoost boost = new SpeedBoost();

        assertTrue(boost.tryActivate(snake, 1000L), "Boost should activate when snake length is 3");
        assertTrue(boost.isActive(), "Boost should be active after activation");
        assertEquals(SpeedBoost.BOOST_MULTIPLIER, boost.getSpeedMultiplier(), "Speed multiplier should be 2.0");
        assertEquals(2, snake.getLength(), "Boost should consume one tail segment");
    }

    @Test
    void cannotReactivateWhileBoostIsAlreadyActive() {
        Snake snake = createSnakeWithLength(5);
        SpeedBoost boost = new SpeedBoost();

        assertTrue(boost.tryActivate(snake, 1000L));
        assertEquals(4, snake.getLength());

        assertFalse(boost.tryActivate(snake, 1500L), "Second activation while active should be ignored");
        assertEquals(4, snake.getLength(), "Tail should not shrink a second time while already boosting");
    }

    @Test
    void boostExpiresAfterDurationAndCanBeResetEarly() {
        Snake snake = createSnakeWithLength(4);
        SpeedBoost boost = new SpeedBoost();

        assertTrue(boost.tryActivate(snake, 1000L));
        assertFalse(boost.update(3999L), "Boost should still be active 1ms before expiration");
        assertTrue(boost.isActive());

        assertTrue(boost.update(4000L), "Boost should expire at exactly 3000ms");
        assertFalse(boost.isActive());
        assertEquals(1.0, boost.getSpeedMultiplier());

        assertTrue(boost.tryActivate(snake, 5000L));
        boost.reset();
        assertFalse(boost.isActive(), "Reset should immediately cancel an active boost");
        assertEquals(1.0, boost.getSpeedMultiplier());
    }
}
