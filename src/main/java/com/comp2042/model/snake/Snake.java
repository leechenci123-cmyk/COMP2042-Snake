package com.comp2042.model.snake;

import com.comp2042.model.coin.BlueCoin;
import com.comp2042.model.coin.Coin;
import com.comp2042.model.game.Obstacle;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Core snake model managing head/body grid coordinates, border wrap-around,
 * collision detection, coin consumption, tail shrinking, and sprite views.
 */
public class Snake {
    private boolean dead = false;
    private final Point head = new Point();
    private final ArrayList<Point> body = new ArrayList<>();
    private final int gx;
    private final int gy;
    private boolean ignoreBorders = false;
    private boolean noBorder;
    private Obstacle obstacle;
    private Image imgInputHead = new Image("resources/views/res/snakehead.png");
    private ImageView imageHead = new ImageView(imgInputHead);
    private Image imgInputBody = new Image("resources/views/res/snakebody.png");
    private ImageView imageBody = new ImageView(imgInputBody);
    private Image imgInputTurn = new Image("resources/views/res/snaketurnleft.png");
    private ImageView imageTurn = new ImageView(imgInputTurn);
    private Image imgInputTail = new Image("resources/views/res/snaketail.png");
    private ImageView imageTail = new ImageView(imgInputTail);
    private int snakeDir = 270;
    private Direction currentDirection = Direction.LEFT;

    /**
     * Spawns a standard 2-segment player snake near the center of the board facing left.
     *
     * @param x        board width in grid cells
     * @param y        board height in grid cells
     * @param noBorder whether border wrap-around is enabled by difficulty
     * @param obstacle obstacle container checked on movement
     */
    public Snake(int x, int y, boolean noBorder, Obstacle obstacle) {
        this.obstacle = obstacle;
        this.noBorder = noBorder;
        this.head.setLocation(x / 2, y / 2);
        this.body.add(new Point(x / 2 + 1, y / 2));
        this.gx = x;
        this.gy = y;
    }

    /**
     * Protected constructor for subclasses spawning with a custom head and body layout.
     *
     * @param x         board width in grid cells
     * @param y         board height in grid cells
     * @param startHead initial head coordinate
     * @param startBody initial ordered body coordinates (tail at index 0)
     * @param noBorder  whether border wrap-around is enabled
     * @param obstacle  obstacle container checked on movement
     */
    protected Snake(int x, int y, Point startHead, List<Point> startBody, boolean noBorder, Obstacle obstacle) {
        this.obstacle = obstacle;
        this.noBorder = noBorder;
        this.gx = x;
        this.gy = y;
        resetSegments(startHead, startBody);
    }

    /**
     * Replaces the snake's head and body segments with defensive copies.
     *
     * @param newHead new head coordinate
     * @param newBody new ordered body coordinates
     */
    protected void resetSegments(Point newHead, List<Point> newBody) {
        this.head.setLocation(newHead);
        this.body.clear();
        for (Point segment : newBody) {
            this.body.add(new Point(segment));
        }
    }

    /** Marks a dead snake as alive again (used during rival respawn). */
    protected void revive() {
        this.dead = false;
    }

    /**
     * Returns the direction this snake last moved in (or its starting direction before its first move).
     * Movement strategies use it to avoid choosing an illegal 180-degree reversal.
     *
     * @return current travel {@link Direction}
     */
    public Direction getCurrentDirection() {
        return currentDirection;
    }

    /**
     * Sets the travel direction and the matching head sprite rotation, used when a
     * subclass spawns or respawns the snake with a custom heading.
     *
     * @param dir new travel direction; ignored if {@code null}
     */
    protected void setCurrentDirection(Direction dir) {
        if (dir != null) {
            this.currentDirection = dir;
            this.snakeDir = dir.getRotationAngle();
        }
    }

    /**
     * Returns the board width in grid cells.
     *
     * @return grid width
     */
    protected int getBoardWidth() {
        return gx;
    }

    /**
     * Returns the board height in grid cells.
     *
     * @return grid height
     */
    protected int getBoardHeight() {
        return gy;
    }

    /**
     * Advances the snake one cell in the given direction, applying border wrapping
     * and wall, obstacle, and self-collision checks without overlapping head onto body on death.
     *
     * @param dir the {@link Direction} to move
     */
    public void move(Direction dir) {
        currentDirection = dir;
        snakeDir = dir.getRotationAngle();
        Point nextHead = new Point(head.x + dir.getDx(), head.y + dir.getDy());
        boolean outOfBounds = isOutOfBounds(nextHead);

        if (outOfBounds && !ignoreBorders && !noBorder) {
            dead = true;
            return;
        }
        if (outOfBounds) {
            nextHead.setLocation((nextHead.x + gx) % gx, (nextHead.y + gy) % gy);
        }
        if (obstacle.getObstacles().contains(nextHead)) {
            dead = true;
            return;
        }

        body.add(new Point(head));
        head.setLocation(nextHead);

        if (body.size() > 4 && hitSelf() && !body.get(0).equals(head)) {
            dead = true;
        }
    }

    /**
     * Rotates the snake head to face the specified direction without moving its coordinates.
     *
     * @param dir direction to face
     */
    public void face(Direction dir) {
        if (dir != null) {
            snakeDir = dir.getRotationAngle();
        }
    }

    /**
     * Computes the next head coordinate for one step in the given direction without mutating state.
     *
     * @param dir candidate movement {@link Direction}
     * @return predicted next head {@link Point} (wrapped if border wrap-around is active)
     */
    public Point peekNextHead(Direction dir) {
        Point nextHead = new Point(head.x + dir.getDx(), head.y + dir.getDy());
        if (isOutOfBounds(nextHead) && (ignoreBorders || noBorder)) {
            nextHead.setLocation((nextHead.x + gx) % gx, (nextHead.y + gy) % gy);
        }
        return nextHead;
    }

    /**
     * Returns the sprite rotation angle for a straight body segment at the given index.
     *
     * @param bodyCount index in the body list
     * @return {@code 270} for horizontal segments or {@code 0} for vertical segments
     */
    public int getBodyDir(int bodyCount) {
        if (bodyCount == 0) {
            return 0;
        } else if (body.get(bodyCount).getY() == body.get(bodyCount - 1).getY()) {
            return 270;
        } else {
            return 0;
        }
    }

    /**
     * Checks whether the snake's head landed on any active coin.
     * If no coin was eaten, removes the tail segment to preserve snake length.
     *
     * @param coins active coins on the board
     * @return the eaten {@link Coin}, or {@code null} if none matched
     */
    public Coin ateCoin(List<Coin> coins) {
        for (Coin coin : coins) {
            if (head.equals(coin.getPos())) {
                return coin;
            }
        }
        body.remove(0);
        return null;
    }

    private boolean isOutOfBounds(Point point) {
        return point.x < 0 || point.y < 0 || point.x >= gx || point.y >= gy;
    }

    /**
     * Checks whether the head currently overlaps any body segment.
     *
     * @return {@code true} if the snake collided with itself
     */
    public boolean hitSelf() {
        return body.contains(head);
    }

    /**
     * Returns a shallow defensive copy of the snake's body coordinates.
     *
     * @return list of body segment positions (tail at index 0)
     */
    public ArrayList<Point> getBody() {
        return new ArrayList<>(body);
    }

    /**
     * Returns total snake length including the head and all body segments.
     *
     * @return total segment count
     */
    public int getLength() {
        return body.size() + 1;
    }

    /**
     * Removes one segment from the tail if the snake has more than one body segment.
     *
     * @return {@code true} if a tail segment was removed; {@code false} if already at minimum length
     */
    public boolean shrinkTail() {
        if (body.size() <= 1) {
            return false;
        }
        body.remove(0);
        return true;
    }

    /**
     * Returns a defensive copy of the snake's head coordinate.
     *
     * @return current head {@link Point}
     */
    public Point getHead() {
        return new Point(head);
    }

    /**
     * Indicates whether the snake is dead.
     *
     * @return {@code true} if dead
     */
    public boolean getDead() {
        return dead;
    }

    /**
     * Marks the snake as dead.
     */
    public void kill() {
        this.dead = true;
    }

    /**
     * Checks whether the specified grid cell is occupied by the snake's head or body.
     *
     * @param point grid coordinate to test
     * @return {@code true} if occupied by this snake
     */
    public boolean occupies(Point point) {
        return head.equals(point) || body.contains(point);
    }

    /**
     * Enables or disables temporary border wrap-around (e.g., from {@link BlueCoin} or PvP Easy mode).
     *
     * @param ign {@code true} to wrap across borders; {@code false} to enforce default border rules
     */
    public void ignoreBorders(boolean ign) {
        ignoreBorders = ign;
    }

    /**
     * Returns the {@link ImageView} used to render the snake head sprite.
     *
     * @return head sprite view
     */
    public ImageView getImageViewHead() {
        return imageHead;
    }

    /**
     * Returns the {@link ImageView} used to render straight body segments.
     *
     * @return body sprite view
     */
    public ImageView getImageViewBody() {
        return imageBody;
    }

    /**
     * Returns the {@link ImageView} used to render corner turn segments.
     *
     * @return turn sprite view
     */
    public ImageView getImageViewTurn() {
        return imageTurn;
    }

    /**
     * Returns the current head rotation angle in degrees.
     *
     * @return head rotation angle
     */
    public int getSnakeDir() {
        return snakeDir;
    }

    /**
     * Returns the {@link ImageView} used to render the tail segment.
     *
     * @return tail sprite view
     */
    public ImageView getImageViewTail() {
        return imageTail;
    }
}
