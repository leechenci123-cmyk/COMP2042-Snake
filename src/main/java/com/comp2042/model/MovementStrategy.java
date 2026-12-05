package com.comp2042.model;

import java.util.List;

/**
 * Strategy interface for determining a snake's next movement direction on each game tick.
 * Enables interchangeable control schemes such as keyboard-driven players
 * ({@link PlayerMovementStrategy}) and greedy AI rivals ({@link GreedyCoinStrategy}).
 */
public interface MovementStrategy {

    /**
     * Selects the next {@link Direction} for the given snake based on the current board state.
     *
     * @param snake    the snake being moved
     * @param coins    active coins currently on the board
     * @param obstacle board obstacle container
     * @param game     current game configuration and state
     * @return the chosen {@link Direction} for the next tick
     */
    Direction nextDirection(Snake snake, List<Coin> coins, Obstacle obstacle, Game game);
}
