package com.comp2042.view.game;

import com.comp2042.model.snake.Direction;

import java.awt.Point;

/**
 * Pure geometry helper that works out how each snake sprite should be rotated.
 * <p>
 * It only compares grid coordinates and never touches JavaFX, so {@link GameView} keeps the
 * drawing work while this class keeps the maths, and the maths can be unit-tested on its own.
 * Board size is needed because a snake that wraps across an edge has neighbouring segments on
 * opposite sides of the board.
 */
public class SnakeSegmentGeometry {

    /** Rotation used for a tail whose direction cannot be determined. */
    static final int DEFAULT_TAIL_ROTATION = 90;

    private final int boardWidth;
    private final int boardHeight;

    /**
     * Creates a geometry helper for a board of the given size.
     *
     * @param boardWidth  number of columns on the board
     * @param boardHeight number of rows on the board
     */
    public SnakeSegmentGeometry(int boardWidth, int boardHeight) {
        this.boardWidth = boardWidth;
        this.boardHeight = boardHeight;
    }

    /**
     * Returns the direction of a one-cell step from {@code from} to {@code to}, treating a jump
     * across the board edge (wrap-around) as a single step.
     *
     * @param from starting cell
     * @param to   neighbouring cell
     * @return the step direction, or {@code null} if the cells are not neighbours
     */
    public Direction directionBetween(Point from, Point to) {
        int dx = normaliseWrap(to.x - from.x, boardWidth);
        int dy = normaliseWrap(to.y - from.y, boardHeight);
        for (Direction direction : Direction.values()) {
            if (direction.getDx() == dx && direction.getDy() == dy) {
                return direction;
            }
        }
        return null;
    }

    /**
     * Returns the sprite rotation for the tail segment so that it points towards the next segment.
     *
     * @param tail the last body segment
     * @param next the segment in front of the tail
     * @return rotation angle in degrees
     */
    public int tailRotation(Point tail, Point next) {
        Direction direction = directionBetween(tail, next);
        return direction != null ? direction.getRotationAngle() : DEFAULT_TAIL_ROTATION;
    }

    /**
     * Returns which corner sprite a body segment needs, as a quarter-turn code.
     * The sprite is rotated by {@code 90 * code} degrees; {@code 0} means the segment is straight.
     *
     * @param prev the segment behind {@code curr} (closer to the tail)
     * @param curr the segment being drawn
     * @param next the segment in front of {@code curr} (closer to the head)
     * @return {@code 0} for a straight segment, otherwise a corner code from {@code 1} to {@code 4}
     */
    public int turnCode(Point prev, Point curr, Point next) {
        Direction from = directionBetween(prev, curr);
        Direction to = directionBetween(curr, next);
        if (from == null || to == null || from == to) {
            return 0;
        }
        if ((from == Direction.RIGHT && to == Direction.UP) || (from == Direction.DOWN && to == Direction.LEFT)) {
            return 1;
        }
        if ((from == Direction.LEFT && to == Direction.UP) || (from == Direction.DOWN && to == Direction.RIGHT)) {
            return 2;
        }
        if ((from == Direction.LEFT && to == Direction.DOWN) || (from == Direction.UP && to == Direction.RIGHT)) {
            return 3;
        }
        if ((from == Direction.UP && to == Direction.LEFT) || (from == Direction.RIGHT && to == Direction.DOWN)) {
            return 4;
        }
        return 0;
    }

    private static int normaliseWrap(int delta, int size) {
        if (delta == size - 1) {
            return -1;
        }
        if (delta == -(size - 1)) {
            return 1;
        }
        return delta;
    }
}
