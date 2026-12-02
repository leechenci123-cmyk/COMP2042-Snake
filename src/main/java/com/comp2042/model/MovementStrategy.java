package com.comp2042.model;

import java.util.List;

public interface MovementStrategy {
    Direction nextDirection(Snake snake, List<Coin> coins, Obstacle obstacle, Game game);
}
