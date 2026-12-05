package com.comp2042.model.coin;

import com.comp2042.model.game.Game;
import com.comp2042.model.game.Obstacle;
import com.comp2042.model.snake.Snake;

import java.util.Random;

/**
 * Factory class responsible for instantiating standard and power-up {@link Coin}
 * variants based on game settings and random or deterministic roll values.
 */
public class CoinFactory {
    private static final int ROLL_BOUND = 12;
    private static final int GOLD_ROLL = 1;
    private static final int RAINBOW_ROLL = 2;
    private static final int BLUE_ROLL = 3;
    private static final int SILVER_ROLL = 4;

    private final Random random = new Random();

    /** Creates a new {@link CoinFactory} with a default random number generator. */
    public CoinFactory() {
    }

    /**
     * Creates a randomly selected coin avoiding the player snake and obstacles.
     *
     * @param game     current game configuration
     * @param snake    player snake to avoid
     * @param obstacle board obstacles to avoid
     * @return a newly spawned {@link Coin} or power-up subclass
     */
    public Coin createCoin(Game game, Snake snake, Obstacle obstacle) {
        return createCoin(game, snake, obstacle, null, random.nextInt(ROLL_BOUND));
    }

    /**
     * Creates a randomly selected coin avoiding both snakes and obstacles.
     *
     * @param game       current game configuration
     * @param snake      player snake to avoid
     * @param obstacle   board obstacles to avoid
     * @param enemySnake optional rival or second-player snake to avoid while alive
     * @return a newly spawned {@link Coin} or power-up subclass
     */
    public Coin createCoin(Game game, Snake snake, Obstacle obstacle, Snake enemySnake) {
        return createCoin(game, snake, obstacle, enemySnake, random.nextInt(ROLL_BOUND));
    }

    /**
     * Creates a coin for a deterministic roll value (used for unit testing).
     *
     * @param game     current game configuration
     * @param snake    player snake to avoid
     * @param obstacle board obstacles to avoid
     * @param roll     deterministic roll index ({@code 1}=Gold, {@code 2}=Rainbow, {@code 3}=Blue, {@code 4}=Silver)
     * @return the corresponding {@link Coin} instance
     */
    public Coin createCoin(Game game, Snake snake, Obstacle obstacle, int roll) {
        return createCoin(game, snake, obstacle, null, roll);
    }

    /**
     * Creates a coin for a deterministic roll value while avoiding both snakes and obstacles.
     *
     * @param game       current game configuration
     * @param snake      player snake to avoid
     * @param obstacle   board obstacles to avoid
     * @param enemySnake optional second snake to avoid while alive
     * @param roll       deterministic roll index
     * @return the corresponding {@link Coin} instance
     */
    public Coin createCoin(Game game, Snake snake, Obstacle obstacle, Snake enemySnake, int roll) {
        int width = game.getWidth();
        int height = game.getHeight();
        if (!game.isPowerUp()) {
            return new Coin(width, height, snake, obstacle, enemySnake);
        }
        return switch (roll) {
            case GOLD_ROLL -> new GoldCoin(width, height, snake, obstacle, enemySnake);
            case RAINBOW_ROLL -> new RainbowCoin(width, height, snake, obstacle, enemySnake);
            case BLUE_ROLL -> new BlueCoin(width, height, snake, obstacle, enemySnake);
            case SILVER_ROLL -> obstacle.getObstacles().isEmpty()
                    ? new SilverCoin(width, height, snake, obstacle, enemySnake)
                    : new Coin(width, height, snake, obstacle, enemySnake);
            default -> new Coin(width, height, snake, obstacle, enemySnake);
        };
    }
}