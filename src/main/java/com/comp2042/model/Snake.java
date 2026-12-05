package com.comp2042.model;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.paint.Color;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class Snake {
    private Color headColor = Color.web("2eb872");
    private Color bodyColor = Color.web("a3de83");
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

    public Snake(int x, int y, boolean noBorder, Obstacle obstacle) {
        this.obstacle = obstacle;
        this.noBorder = noBorder;
        this.head.setLocation(x / 2, y / 2);
        this.body.add(new Point(x / 2 + 1, y / 2));
        this.gx = x;
        this.gy = y;
    }

    protected Snake(int x, int y, Point startHead, List<Point> startBody, boolean noBorder, Obstacle obstacle) {
        this.obstacle = obstacle;
        this.noBorder = noBorder;
        this.gx = x;
        this.gy = y;
        resetSegments(startHead, startBody);
    }

    protected void resetSegments(Point newHead, List<Point> newBody) {
        this.head.setLocation(newHead);
        this.body.clear();
        for (Point segment : newBody) {
            this.body.add(new Point(segment));
        }
    }

    protected void revive() {
        this.dead = false;
    }

    protected void setSnakeDir(int angle) {
        this.snakeDir = angle;
    }

    protected int getBoardWidth() {
        return gx;
    }

    protected int getBoardHeight() {
        return gy;
    }

    public void move(Direction dir) {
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

    public void face(Direction dir) {
        if (dir != null) {
            snakeDir = dir.getRotationAngle();
        }
    }

    public Point peekNextHead(Direction dir) {
        Point nextHead = new Point(head.x + dir.getDx(), head.y + dir.getDy());
        if (isOutOfBounds(nextHead) && (ignoreBorders || noBorder)) {
            nextHead.setLocation((nextHead.x + gx) % gx, (nextHead.y + gy) % gy);
        }
        return nextHead;
    }

    public int getBodyDir(int bodyCount) {
        if (bodyCount == 0) {
            return 0;
        } else if (body.get(bodyCount).getY() == body.get(bodyCount - 1).getY()) {
            return 270;
        } else {
            return 0;
        }
    }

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

    public boolean hitSelf() {
        return body.contains(head);
    }

    public ArrayList<Point> getBody() {
        return new ArrayList<>(body);
    }

    public int getLength() {
        return body.size() + 1;
    }

    public boolean shrinkTail() {
        if (body.size() <= 1) {
            return false;
        }
        body.remove(0);
        return true;
    }

    public Point getHead() {
        return new Point(head);
    }

    public Color getHeadColor() {
        return headColor;
    }

    public Color getBodyColor() {
        return bodyColor;
    }

    public boolean getDead() {
        return dead;
    }

    public void kill() {
        this.dead = true;
    }

    public boolean occupies(Point point) {
        return head.equals(point) || body.contains(point);
    }

    public void ignoreBorders(boolean ign) {
        ignoreBorders = ign;
    }

    public ImageView getImageViewHead() {
        return imageHead;
    }

    public ImageView getImageViewBody() {
        return imageBody;
    }

    public ImageView getImageViewTurn() {
        return imageTurn;
    }

    public int getSnakeDir() {
        return snakeDir;
    }

    public ImageView getImageViewTail() {
        return imageTail;
    }
}
