package com.comp2042.model;

import java.util.List;

public class PlayerMovementStrategy implements MovementStrategy {
    private Direction currentDirection = Direction.LEFT;
    private Direction lastDirection = Direction.LEFT;
    private boolean turnLocked = false;

    public boolean requestDirection(Direction requested) {
        if (turnLocked || requested == null || currentDirection.isOpposite(requested)) {
            return false;
        }
        lastDirection = currentDirection;
        currentDirection = requested;
        turnLocked = true;
        return true;
    }

    @Override
    public Direction nextDirection(Snake snake, List<Coin> coins, Obstacle obstacle, Game game) {
        turnLocked = false;
        return currentDirection;
    }

    public void reset() {
        reset(Direction.LEFT);
    }

    public void reset(Direction initialDirection) {
        Direction start = initialDirection != null ? initialDirection : Direction.LEFT;
        currentDirection = start;
        lastDirection = start;
        turnLocked = false;
    }

    public Direction getCurrentDirection() {
        return currentDirection;
    }

    public Direction getLastDirection() {
        return lastDirection;
    }
}
