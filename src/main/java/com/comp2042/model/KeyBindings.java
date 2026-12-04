package com.comp2042.model;

import javafx.scene.input.KeyCode;

import java.util.EnumMap;
import java.util.Map;
import java.util.Set;

public class KeyBindings {

    public enum Action {
        UP,
        DOWN,
        LEFT,
        RIGHT,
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

    public KeyBindings() {
        applyArrowPreset();
        bindings.put(Action.BOOST, KeyCode.SPACE);
    }

    public void applyArrowPreset() {
        bindings.put(Action.UP, KeyCode.UP);
        bindings.put(Action.DOWN, KeyCode.DOWN);
        bindings.put(Action.LEFT, KeyCode.LEFT);
        bindings.put(Action.RIGHT, KeyCode.RIGHT);
        ensureBoostDoesNotConflict();
    }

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

    public KeyCode getKey(Action action) {
        return bindings.get(action);
    }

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

    public boolean isBoostKey(KeyCode code) {
        return code != null && code.equals(bindings.get(Action.BOOST));
    }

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
