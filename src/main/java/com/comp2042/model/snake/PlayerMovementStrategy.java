package com.comp2042.model.snake;

import com.comp2042.model.coin.Coin;
import com.comp2042.model.game.Game;
import com.comp2042.model.game.Obstacle;

import java.util.List;

/**
 * Keyboard-driven {@link MovementStrategy} that validates player turn requests,
 * prevents illegal 180-degree reversals, and locks turns to one change per tick.
 * Used for both Player 1 in single-player/PvP and Player 2 in local PvP mode.
 */
public class PlayerMovementStrategy implements MovementStrategy {
    private Direction currentDirection = Direction.LEFT;
    private Direction lastDirection = Direction.LEFT;
    private boolean turnLocked = false;

    /** Creates a new player movement strategy starting in {@link Direction#LEFT}. */
    public PlayerMovementStrategy() {
    }

    /**
     * Queues a direction change requested by user input if it is valid and unlocked for this tick.
     *
     * @param requested the desired new {@link Direction}
     * @return {@code true} if the turn was accepted; {@code false} if locked, {@code null}, or opposite
     */
    public boolean requestDirection(Direction requested) {
        if (turnLocked || requested == null || currentDirection.isOpposite(requested)) {
            return false;
        }
        lastDirection = currentDirection;
        currentDirection = requested;
        turnLocked = true;
        return true;
    }

    /**
     * Consumes the current movement direction for the tick and unlocks input for the next tick.
     *
     * @param snake    the controlled snake
     * @param coins    active coins on the board
     * @param obstacle board obstacle container
     * @param game     current game state
     * @return the active {@link Direction} to apply
     */
    @Override
    public Direction nextDirection(Snake snake, List<Coin> coins, Obstacle obstacle, Game game) {
        turnLocked = false;
        return currentDirection;
    }

    /**
     * Resets the strategy to the default initial direction ({@link Direction#LEFT}) and unlocks input.
     */
    public void reset() {
        reset(Direction.LEFT);
    }

    /**
     * Resets the strategy to a specific starting direction and unlocks input.
     *
     * @param initialDirection the starting direction (defaults to {@link Direction#LEFT} if {@code null})
     */
    public void reset(Direction initialDirection) {
        Direction start = initialDirection != null ? initialDirection : Direction.LEFT;
        currentDirection = start;
        lastDirection = start;
        turnLocked = false;
    }

    /**
     * Returns the currently queued movement direction.
     *
     * @return the current {@link Direction}
     */
    public Direction getCurrentDirection() {
        return currentDirection;
    }

    /**
     * Returns the direction active prior to the most recent accepted turn.
     *
     * @return the previous {@link Direction}
     */
    public Direction getLastDirection() {
        return lastDirection;
    }
}
