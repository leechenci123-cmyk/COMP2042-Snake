package com.comp2042.model;

public enum Direction {
    UP(0, -1, 0),
    DOWN(0, 1, 180),
    LEFT(-1, 0, 270),
    RIGHT(1, 0, 90);

    private final int dx;
    private final int dy;
    private final int rotationAngle;

    Direction(int dx, int dy, int rotationAngle) {
        this.dx = dx;
        this.dy = dy;
        this.rotationAngle = rotationAngle;
    }

    public int getDx() {
        return dx;
    }

    public int getDy() {
        return dy;
    }

    public int getRotationAngle() {
        return rotationAngle;
    }

    public boolean isOpposite(Direction other) {
        if (other == null) {
            return false;
        }
        return this.dx + other.dx == 0 && this.dy + other.dy == 0;
    }
}