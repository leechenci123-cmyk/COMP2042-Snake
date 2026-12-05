package com.comp2042.model.snake;

/**
 * Cardinal movement directions on the game grid, encapsulating coordinate deltas
 * and sprite rotation angles to decouple game logic from raw keyboard codes.
 */
public enum Direction {
    /** Move upward (negative Y). */
    UP(0, -1, 0),
    /** Move downward (positive Y). */
    DOWN(0, 1, 180),
    /** Move left (negative X). */
    LEFT(-1, 0, 270),
    /** Move right (positive X). */
    RIGHT(1, 0, 90);

    private final int dx;
    private final int dy;
    private final int rotationAngle;

    Direction(int dx, int dy, int rotationAngle) {
        this.dx = dx;
        this.dy = dy;
        this.rotationAngle = rotationAngle;
    }

    /**
     * Returns the horizontal grid offset for one step in this direction.
     *
     * @return {@code -1}, {@code 0}, or {@code 1}
     */
    public int getDx() {
        return dx;
    }

    /**
     * Returns the vertical grid offset for one step in this direction.
     *
     * @return {@code -1}, {@code 0}, or {@code 1}
     */
    public int getDy() {
        return dy;
    }

    /**
     * Returns the sprite rotation angle in degrees corresponding to this direction.
     *
     * @return rotation angle in degrees ({@code 0}, {@code 90}, {@code 180}, or {@code 270})
     */
    public int getRotationAngle() {
        return rotationAngle;
    }

    /**
     * Checks whether the given direction is the exact 180-degree opposite of this direction.
     *
     * @param other the direction to compare against, may be {@code null}
     * @return {@code true} if {@code other} is directly opposite; {@code false} otherwise
     */
    public boolean isOpposite(Direction other) {
        if (other == null) {
            return false;
        }
        return this.dx + other.dx == 0 && this.dy + other.dy == 0;
    }
}