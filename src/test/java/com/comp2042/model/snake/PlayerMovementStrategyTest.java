package com.comp2042.model.snake;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlayerMovementStrategyTest {

    @Test
    void allowsValidTurnAndRejectsOppositeDirection() {
        PlayerMovementStrategy strategy = new PlayerMovementStrategy();

        assertFalse(strategy.requestDirection(Direction.RIGHT), "Should reject 180-degree reversal from LEFT to RIGHT");
        assertEquals(Direction.LEFT, strategy.getCurrentDirection());

        assertTrue(strategy.requestDirection(Direction.UP), "Should allow 90-degree turn from LEFT to UP");
        assertEquals(Direction.LEFT, strategy.getLastDirection());
        assertEquals(Direction.UP, strategy.getCurrentDirection());
    }

    @Test
    void locksSecondTurnUntilNextStepAdvances() {
        PlayerMovementStrategy strategy = new PlayerMovementStrategy();

        assertTrue(strategy.requestDirection(Direction.UP));
        assertFalse(strategy.requestDirection(Direction.RIGHT), "Second turn in same tick should be locked");
        assertEquals(Direction.UP, strategy.nextDirection(null, List.of(), null, null));

        assertTrue(strategy.requestDirection(Direction.RIGHT), "Turn should unlock after nextDirection is consumed");
        assertEquals(Direction.RIGHT, strategy.getCurrentDirection());
    }

    @Test
    void rejectsNullDirectionRequest() {
        PlayerMovementStrategy strategy = new PlayerMovementStrategy();

        assertFalse(strategy.requestDirection(null), "Null direction request should be rejected");
        assertEquals(Direction.LEFT, strategy.getCurrentDirection());
    }

    @Test
    void resetRestoresDefaultLeftDirectionAndUnlocks() {
        PlayerMovementStrategy strategy = new PlayerMovementStrategy();
        strategy.requestDirection(Direction.UP);

        strategy.reset();

        assertEquals(Direction.LEFT, strategy.getCurrentDirection());
        assertEquals(Direction.LEFT, strategy.getLastDirection());
        assertTrue(strategy.requestDirection(Direction.DOWN), "Strategy should be unlocked after reset");
    }

    @Test
    void resetWithCustomDirectionSupportsPlayerTwoSpawn() {
        PlayerMovementStrategy p2Strategy = new PlayerMovementStrategy();
        p2Strategy.reset(Direction.RIGHT);

        assertEquals(Direction.RIGHT, p2Strategy.getCurrentDirection());
        assertFalse(p2Strategy.requestDirection(Direction.LEFT), "Should reject 180-degree reversal from RIGHT to LEFT");
        assertTrue(p2Strategy.requestDirection(Direction.DOWN), "Should allow perpendicular turn from RIGHT to DOWN");
    }
}
