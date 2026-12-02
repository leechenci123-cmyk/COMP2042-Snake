package com.comp2042.model;

import java.util.Random;

public class CoinFactory {
    private static final int ROLL_BOUND = 12;
    private static final int GOLD_ROLL = 1;
    private static final int RAINBOW_ROLL = 2;
    private static final int BLUE_ROLL = 3;
    private static final int SILVER_ROLL = 4;

    private final Random random = new Random();

    public Coin createCoin(Game game, Snake snake, Obstacle obstacle) {
        return createCoin(game, snake, obstacle, random.nextInt(ROLL_BOUND));
    }

    public Coin createCoin(Game game, Snake snake, Obstacle obstacle, int roll) {
        int width = game.getWidth();
        int height = game.getHeight();
        if (!game.isPowerUp()) {
            return new Coin(width, height, snake, obstacle);
        }
        return switch (roll) {
            case GOLD_ROLL -> new GoldCoin(width, height, snake, obstacle);
            case RAINBOW_ROLL -> new RainbowCoin(width, height, snake, obstacle);
            case BLUE_ROLL -> new BlueCoin(width, height, snake, obstacle);
            case SILVER_ROLL -> obstacle.getObstacles().isEmpty()
                    ? new SilverCoin(width, height, snake, obstacle)
                    : new Coin(width, height, snake, obstacle);
            default -> new Coin(width, height, snake, obstacle);
        };
    }
}