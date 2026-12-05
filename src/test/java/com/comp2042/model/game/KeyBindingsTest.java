package com.comp2042.model.game;

import com.comp2042.model.snake.Direction;
import javafx.scene.input.KeyCode;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class KeyBindingsTest {

    @Test
    void defaultsToArrowKeysAndSpaceForBoost() {
        KeyBindings bindings = new KeyBindings();

        assertEquals(Direction.UP, bindings.toDirection(KeyCode.UP));
        assertEquals(Direction.DOWN, bindings.toDirection(KeyCode.DOWN));
        assertEquals(Direction.LEFT, bindings.toDirection(KeyCode.LEFT));
        assertEquals(Direction.RIGHT, bindings.toDirection(KeyCode.RIGHT));
        assertTrue(bindings.isBoostKey(KeyCode.SPACE));
        assertEquals("Arrows", bindings.getControlSummary());
    }

    @Test
    void wasdPresetMapsMovementKeysCleanly() {
        KeyBindings bindings = new KeyBindings();
        bindings.applyWasdPreset();

        assertEquals(Direction.UP, bindings.toDirection(KeyCode.W));
        assertEquals(Direction.DOWN, bindings.toDirection(KeyCode.S));
        assertEquals(Direction.LEFT, bindings.toDirection(KeyCode.A));
        assertEquals(Direction.RIGHT, bindings.toDirection(KeyCode.D));
        assertNull(bindings.toDirection(KeyCode.UP));
        assertEquals("WASD", bindings.getControlSummary());
    }

    @Test
    void customRebindUpdatesBindingAndSummary() {
        KeyBindings bindings = new KeyBindings();

        assertTrue(bindings.rebind(KeyBindings.Action.UP, KeyCode.I));
        assertTrue(bindings.rebind(KeyBindings.Action.BOOST, KeyCode.SHIFT));

        assertEquals(Direction.UP, bindings.toDirection(KeyCode.I));
        assertTrue(bindings.isBoostKey(KeyCode.SHIFT));
        assertFalse(bindings.isBoostKey(KeyCode.SPACE));
        assertEquals("Custom", bindings.getControlSummary());
    }

    @Test
    void rebindRejectsDuplicateKeyAndKeepsPreviousBinding() {
        KeyBindings bindings = new KeyBindings();

        assertFalse(bindings.rebind(KeyBindings.Action.BOOST, KeyCode.UP),
                "Should reject key already assigned to another action");
        assertTrue(bindings.isBoostKey(KeyCode.SPACE), "Original boost binding should remain unchanged");
        assertEquals(Direction.UP, bindings.toDirection(KeyCode.UP));
    }

    @Test
    void rebindRejectsReservedSystemKeysAndNull() {
        KeyBindings bindings = new KeyBindings();

        assertFalse(bindings.rebind(KeyBindings.Action.BOOST, KeyCode.ESCAPE));
        assertFalse(bindings.rebind(KeyBindings.Action.BOOST, KeyCode.TAB));
        assertFalse(bindings.rebind(KeyBindings.Action.BOOST, KeyCode.P));
        assertFalse(bindings.rebind(KeyBindings.Action.BOOST, KeyCode.M));
        assertFalse(bindings.rebind(KeyBindings.Action.BOOST, null));
        assertFalse(bindings.rebind(null, KeyCode.SHIFT));
        assertTrue(bindings.isBoostKey(KeyCode.SPACE));
    }

    @Test
    void difficultyEnumProvidesExpectedSpeedBorderAndEnemyTuning() {
        assertTrue(Difficulty.EASY.isNoBorder());
        assertTrue(Difficulty.EASY.getEnemySpeedFactor() < Difficulty.NORMAL.getEnemySpeedFactor());
        assertTrue(Difficulty.EASY.getEnemyDodgeChance() < Difficulty.HARD.getEnemyDodgeChance());
        assertEquals(1.0, Difficulty.HARD.getEnemyDodgeChance());
        assertEquals(Difficulty.HARD, Difficulty.fromCode('H'));
        assertEquals(Difficulty.NORMAL, Difficulty.fromCode('X'));
    }
}
