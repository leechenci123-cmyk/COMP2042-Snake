package com.comp2042.model.game;

import com.comp2042.model.snake.Direction;
import javafx.scene.input.KeyCode;

import java.util.EnumMap;
import java.util.Map;
import java.util.Set;

/**
 * Stores customizable single-player keyboard bindings for movement and speed boost,
 * supporting Arrow/WASD presets as well as duplicate-key and reserved-key validation.
 */
public class KeyBindings {

    /**
     * Rebindable single-player gameplay actions.
     */
    public enum Action {
        /** Move snake upward. */
        UP,
        /** Move snake downward. */
        DOWN,
        /** Move snake left. */
        LEFT,
        /** Move snake right. */
        RIGHT,
        /** Activate active speed boost. */
        BOOST
    }

    private static final Set<KeyCode> RESERVED_KEYS = Set.of(
            KeyCode.ESCAPE,
            KeyCode.TAB,
            KeyCode.P,
            KeyCode.M,
            KeyCode.EQUALS,
            KeyCode.MINUS
    );

    private final Map<Action, KeyCode> bindings = new EnumMap<>(Action.class);

    /**
     * Initializes default bindings using Arrow keys for movement and {@link KeyCode#SPACE} for boost.
     */
    public KeyBindings() {
        applyArrowPreset();
        bindings.put(Action.BOOST, KeyCode.SPACE);
    }

    /**
     * Applies the standard Arrow keys preset for movement while resolving any boost-key conflict.
     */
    public void applyArrowPreset() {
        bindings.put(Action.UP, KeyCode.UP);
        bindings.put(Action.DOWN, KeyCode.DOWN);
        bindings.put(Action.LEFT, KeyCode.LEFT);
        bindings.put(Action.RIGHT, KeyCode.RIGHT);
        ensureBoostDoesNotConflict();
    }

    /**
     * Applies the WASD preset for movement while resolving any boost-key conflict.
     */
    public void applyWasdPreset() {
        bindings.put(Action.UP, KeyCode.W);
        bindings.put(Action.DOWN, KeyCode.S);
        bindings.put(Action.LEFT, KeyCode.A);
        bindings.put(Action.RIGHT, KeyCode.D);
        ensureBoostDoesNotConflict();
    }

    private void ensureBoostDoesNotConflict() {
        KeyCode boostKey = bindings.get(Action.BOOST);
        if (boostKey == null) {
            bindings.put(Action.BOOST, KeyCode.SPACE);
            return;
        }
        for (Action action : Action.values()) {
            if (action != Action.BOOST && boostKey.equals(bindings.get(action))) {
                bindings.put(Action.BOOST, KeyCode.SPACE);
                return;
            }
        }
    }

    /**
     * Attempts to assign a new {@link KeyCode} to the specified action.
     * Rejects {@code null} inputs, reserved system keys, and keys already bound to another action.
     *
     * @param action the gameplay action to rebind
     * @param newKey the desired keyboard key
     * @return {@code true} if the binding was updated; {@code false} if rejected
     */
    public boolean rebind(Action action, KeyCode newKey) {
        if (action == null || newKey == null || RESERVED_KEYS.contains(newKey)) {
            return false;
        }
        for (Map.Entry<Action, KeyCode> entry : bindings.entrySet()) {
            if (entry.getKey() != action && newKey.equals(entry.getValue())) {
                return false;
            }
        }
        bindings.put(action, newKey);
        return true;
    }

    /**
     * Returns the {@link KeyCode} currently assigned to the given action.
     *
     * @param action the action to look up
     * @return the bound {@link KeyCode}
     */
    public KeyCode getKey(Action action) {
        return bindings.get(action);
    }

    /**
     * Translates a pressed {@link KeyCode} into its bound movement {@link Direction}.
     *
     * @param code the pressed key code
     * @return matching {@link Direction}, or {@code null} if not bound to movement
     */
    public Direction toDirection(KeyCode code) {
        if (code == null) {
            return null;
        }
        if (code.equals(bindings.get(Action.UP))) {
            return Direction.UP;
        }
        if (code.equals(bindings.get(Action.DOWN))) {
            return Direction.DOWN;
        }
        if (code.equals(bindings.get(Action.LEFT))) {
            return Direction.LEFT;
        }
        if (code.equals(bindings.get(Action.RIGHT))) {
            return Direction.RIGHT;
        }
        return null;
    }

    /**
     * Checks whether the pressed key matches the configured speed-boost binding.
     *
     * @param code the pressed key code
     * @return {@code true} if {@code code} triggers speed boost
     */
    public boolean isBoostKey(KeyCode code) {
        return code != null && code.equals(bindings.get(Action.BOOST));
    }

    /**
     * Returns a short summary label describing the active movement scheme
     * ({@code "Arrows"}, {@code "WASD"}, or {@code "Custom"}).
     *
     * @return control scheme summary string
     */
    public String getControlSummary() {
        if (bindings.get(Action.UP) == KeyCode.UP
                && bindings.get(Action.DOWN) == KeyCode.DOWN
                && bindings.get(Action.LEFT) == KeyCode.LEFT
                && bindings.get(Action.RIGHT) == KeyCode.RIGHT) {
            return "Arrows";
        }
        if (bindings.get(Action.UP) == KeyCode.W
                && bindings.get(Action.DOWN) == KeyCode.S
                && bindings.get(Action.LEFT) == KeyCode.A
                && bindings.get(Action.RIGHT) == KeyCode.D) {
            return "WASD";
        }
        return "Custom";
    }
}
