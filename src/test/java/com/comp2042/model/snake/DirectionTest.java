package com.comp2042.model.snake;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DirectionTest {

    @Test
    void oppositeDirectionsAreDetected() {
        assertTrue(Direction.UP.isOpposite(Direction.DOWN), "UP and DOWN should be opposite");
        assertTrue(Direction.DOWN.isOpposite(Direction.UP), "DOWN and UP should be opposite");
        assertTrue(Direction.LEFT.isOpposite(Direction.RIGHT), "LEFT and RIGHT should be opposite");
        assertTrue(Direction.RIGHT.isOpposite(Direction.LEFT), "RIGHT and LEFT should be opposite");
    }

    @Test
    void nonOppositeAndNullDirectionsReturnFalse() {
        assertFalse(Direction.UP.isOpposite(Direction.UP), "Same direction should not be opposite");
        assertFalse(Direction.UP.isOpposite(Direction.LEFT), "Perpendicular directions should not be opposite");
        assertFalse(Direction.DOWN.isOpposite(Direction.RIGHT), "Perpendicular directions should not be opposite");
        assertFalse(Direction.LEFT.isOpposite(null), "Null direction should not be opposite");
    }

    @Test
    void directionVectorsAndRotationAnglesAreCorrect() {
        assertEquals(0, Direction.UP.getDx());
        assertEquals(-1, Direction.UP.getDy());
        assertEquals(0, Direction.UP.getRotationAngle());

        assertEquals(0, Direction.DOWN.getDx());
        assertEquals(1, Direction.DOWN.getDy());
        assertEquals(180, Direction.DOWN.getRotationAngle());

        assertEquals(-1, Direction.LEFT.getDx());
        assertEquals(0, Direction.LEFT.getDy());
        assertEquals(270, Direction.LEFT.getRotationAngle());

        assertEquals(1, Direction.RIGHT.getDx());
        assertEquals(0, Direction.RIGHT.getDy());
        assertEquals(90, Direction.RIGHT.getRotationAngle());
    }
}