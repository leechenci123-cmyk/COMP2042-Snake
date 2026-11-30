package com.comp2042;

import javafx.application.Platform;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.awt.Point;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.CountDownLatch;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ObstacleTest {

    @BeforeAll
    static void initJavaFx() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        try {
            Platform.startup(latch::countDown);
        } catch (IllegalStateException alreadyStarted) {
            latch.countDown();
        }
        latch.await();
    }

    @Test
    void newObstaclesStayWithinBoardAndHaveNoDuplicates() {
        // 1. Arrange（准备）：10×10 棋盘
        int width = 10;
        int height = 10;
        Obstacle obstacle = new Obstacle(width, height);
        Snake snek = new Snake(width, height, false, obstacle);
        Coin coin = new Coin(width, height, snek, obstacle);

        // 2. Act（执行）：一次生成 40 个障碍物（数量较大，容易暴露越界或重复）
        obstacle.newObstacles(snek, coin, 40);

        // 3. Assert（检查）
        // 3.1 检查数量和去重后数量是否一致（验证 Bug 4：绝不重复）
        Set<Point> uniquePoints = new HashSet<>(obstacle.getObstacles());
        assertEquals(40, obstacle.getObstacles().size(), "应生成 40 个障碍物");
        assertEquals(40, uniquePoints.size(), "障碍物坐标不应有重复");

        // 3.2 检查每一个障碍物都在合法棋盘内，且不与蛇或食物重叠（验证 Bug 3）
        for (Point p : obstacle.getObstacles()) {
            assertTrue(p.x >= 0 && p.x < width, "横坐标越界: " + p.x);
            assertTrue(p.y >= 0 && p.y < height, "纵坐标越界: " + p.y);
            assertFalse(p.equals(snek.getHead()), "障碍物不能压在蛇头上");
            assertFalse(snek.getBody().contains(p), "障碍物不能压在蛇身上");
            assertFalse(p.equals(coin.getPos()), "障碍物不能压在食物上");
        }
    }
}