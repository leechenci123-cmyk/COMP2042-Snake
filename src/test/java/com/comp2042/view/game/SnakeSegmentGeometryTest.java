package com.comp2042.view.game;

import com.comp2042.model.snake.Direction;
import org.junit.jupiter.api.Test;

import java.awt.Point;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * Tests for {@link SnakeSegmentGeometry}. No JavaFX platform is needed because the class only
 * works with grid coordinates.
 */
class SnakeSegmentGeometryTest {

    private final SnakeSegmentGeometry geometry = new SnakeSegmentGeometry(20, 20);

    @Test
    void directionBetweenNeighboursAndAcrossTheBorder() {
        assertEquals(Direction.RIGHT, geometry.directionBetween(new Point(5, 5), new Point(6, 5)));
        assertEquals(Direction.UP, geometry.directionBetween(new Point(5, 5), new Point(5, 4)));
        assertEquals(Direction.LEFT, geometry.directionBetween(new Point(0, 5), new Point(19, 5)),
                "Stepping from column 0 to column 19 is a wrap to the left");
        assertEquals(Direction.DOWN, geometry.directionBetween(new Point(5, 19), new Point(5, 0)),
                "Stepping from row 19 to row 0 is a wrap downwards");
        assertNull(geometry.directionBetween(new Point(5, 5), new Point(7, 5)),
                "Cells two apart are not neighbours");
    }

    @Test
    void tailRotationPointsTowardsNextSegment() {
        assertEquals(Direction.RIGHT.getRotationAngle(), geometry.tailRotation(new Point(3, 3), new Point(4, 3)));
        assertEquals(Direction.DOWN.getRotationAngle(), geometry.tailRotation(new Point(3, 3), new Point(3, 4)));
        assertEquals(SnakeSegmentGeometry.DEFAULT_TAIL_ROTATION,
                geometry.tailRotation(new Point(3, 3), new Point(3, 3)),
                "Unknown direction falls back to the default rotation");
    }

    @Test
    void turnCodeIsZeroForStraightSegmentsAndOneToFourForCorners() {
        assertEquals(0, geometry.turnCode(new Point(4, 5), new Point(5, 5), new Point(6, 5)), "Straight line");
        assertEquals(1, geometry.turnCode(new Point(4, 5), new Point(5, 5), new Point(5, 4)), "Right then up");
        assertEquals(2, geometry.turnCode(new Point(6, 5), new Point(5, 5), new Point(5, 4)), "Left then up");
        assertEquals(3, geometry.turnCode(new Point(6, 5), new Point(5, 5), new Point(5, 6)), "Left then down");
        assertEquals(4, geometry.turnCode(new Point(4, 5), new Point(5, 5), new Point(5, 6)), "Right then down");
        assertEquals(2, geometry.turnCode(new Point(0, 5), new Point(19, 5), new Point(19, 4)),
                "A corner right after wrapping across the left edge is still detected");
    }
}
