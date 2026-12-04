package com.comp2042.controller;

import com.comp2042.Main;
import com.comp2042.model.*;
import com.comp2042.view.GameView;
import com.comp2042.view.ViewManager;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;

public class MainMenuController {

    private static final int X_VALUE = 20;
    private static final int Y_VALUE = 20;
    private static final boolean POWER_UP = true;
    private static final char DIFFICULTY = 'N';

    @FXML
    private Button btn_level1;
    @FXML
    private Button btn_level2;
    @FXML
    private Label lbl_selectedLevel;

    private int selectedLevel = 1;
    private Scene gameScene;
    private final ViewManager viewManager = Main.getViewManager();

    @FXML
    public void selectLevel1() {
        selectedLevel = 1;
        updateLevelSelectionUI();
    }

    @FXML
    public void selectLevel2() {
        selectedLevel = 2;
        updateLevelSelectionUI();
    }

    private void updateLevelSelectionUI() {
        btn_level1.getStyleClass().remove("levelBtnSelected");
        btn_level2.getStyleClass().remove("levelBtnSelected");
        if (selectedLevel == 1) {
            btn_level1.getStyleClass().add("levelBtnSelected");
            lbl_selectedLevel.setText("Selected: Level 1 (Classic - 50 pts)");
        } else {
            btn_level2.getStyleClass().add("levelBtnSelected");
            lbl_selectedLevel.setText("Selected: Level 2 (Rival Arena - 200 pts)");
        }
    }

    public void handleStart() {
        viewManager.initGameStage();

        Stage gameStage = viewManager.getGameStage();
        launchSnake(gameStage);
        gameStage.setScene(gameScene);
        viewManager.getPrimaryStage().close();
        gameStage.show();
    }

    private void launchSnake(Stage gameStage) {
        LevelManager levelManager = new LevelManager(selectedLevel);
        Game game = new Game(X_VALUE, Y_VALUE, POWER_UP, DIFFICULTY);
        Obstacle obstacle = new Obstacle(game.getWidth(), game.getHeight());
        obstacle.addFixedObstacles(levelManager.getCurrentLevel().getFixedObstacles());
        game.decMaxScore(obstacle.getObstacles().size());

        Snake snek = new Snake(game.getWidth(), game.getHeight(), game.isNoBorder(), obstacle);
        List<Coin> coins = new ArrayList<>();
        coins.add(new Coin(game.getWidth(), game.getHeight(), snek, obstacle));

        GameView gameView = new GameView(game, levelManager);
        GameController controller = new GameController(snek, coins, game, gameView, obstacle, levelManager, gameStage);

        StackPane gamePane = new StackPane();
        gameScene = new Scene(gamePane, game.getWidth() * game.getMultiplier(), game.getHeight() * game.getMultiplier());

        gameScene.setOnKeyPressed(controller::handle);
        gameStage.setOnCloseRequest(event -> controller.stopGameLoop());

        gameView.makeScene(gameScene, snek, coins, obstacle, controller.getEnemySnake());
        gamePane.getChildren().addAll(
                gameView.getGridCanvas(),
                gameView.getScoreLabel(),
                gameView.getBoostLabel(),
                gameView.getLevelBannerLabel(),
                gameView.getEndGameOverlay()
        );
        gamePane.setPadding(new Insets(20));
        StackPane.setAlignment(gameView.getScoreLabel(), Pos.BOTTOM_CENTER);
        StackPane.setAlignment(gameView.getBoostLabel(), Pos.TOP_CENTER);
        StackPane.setAlignment(gameView.getLevelBannerLabel(), Pos.CENTER);
        StackPane.setAlignment(gameView.getEndGameOverlay(), Pos.CENTER);
    }

    public ViewManager getViewManager() {
        return viewManager;
    }

    public static int getxValue() {
        return X_VALUE;
    }

    public static int getyValue() {
        return Y_VALUE;
    }
}
