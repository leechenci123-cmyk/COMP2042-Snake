package com.comp2042.controller;

import com.comp2042.Main;
import com.comp2042.model.coin.*;
import com.comp2042.model.game.*;
import com.comp2042.model.snake.*;
import com.comp2042.view.game.GameView;
import com.comp2042.view.ViewManager;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;

/**
 * FXML controller for the main menu. Handles mode selection (Level 1, Level 2, and local PvP),
 * opens the settings panel, and launches gameplay sessions.
 * <p>
 * The settings panel has its own controller, {@link SettingsController}, which FXML injects
 * here because {@code MainMenu.fxml} includes {@code SettingsPanel.fxml}.
 */
public class MainMenuController {

    private static final int X_VALUE = 20;
    private static final int Y_VALUE = 20;
    private static final boolean POWER_UP = true;

    @FXML
    private AnchorPane mainMenuPane;
    @FXML
    private Button btn_level1;
    @FXML
    private Button btn_level2;
    @FXML
    private Button btn_pvp;
    @FXML
    private Label lbl_selectedLevel;
    @FXML
    private Label lbl_controlsHint;

    /** Controller of the included settings panel (injected from {@code fx:id="settings"}). */
    @FXML
    private SettingsController settingsController;

    private int selectedLevel = 1;
    private boolean pvpSelected = false;

    private Scene gameScene;
    private final ViewManager viewManager = Main.getViewManager();

    /** Default constructor invoked by JavaFX {@code FXMLLoader}. */
    public MainMenuController() {
    }

    /** Initializes the main menu summary and connects the settings panel's Back button. */
    @FXML
    public void initialize() {
        settingsController.setOnClose(() -> {
            mainMenuPane.setVisible(true);
            updateMainMenuSummary();
        });
        updateMainMenuSummary();
    }

    /** Selects Level 1 (Classic) as the starting single-player mode. */
    @FXML
    public void selectLevel1() {
        selectedLevel = 1;
        pvpSelected = false;
        updateMainMenuSummary();
    }

    /** Selects Level 2 (Rival Arena) as the starting single-player mode. */
    @FXML
    public void selectLevel2() {
        selectedLevel = 2;
        pvpSelected = false;
        updateMainMenuSummary();
    }

    /** Selects local 2-player PvP mode (race to 200 points). */
    @FXML
    public void selectPvp() {
        selectedLevel = 2;
        pvpSelected = true;
        updateMainMenuSummary();
    }

    /** Switches from the main menu view to the settings panel. */
    @FXML
    public void openSettings() {
        mainMenuPane.setVisible(false);
        settingsController.open();
    }

    private void updateMainMenuSummary() {
        Difficulty difficulty = settingsController.getSelectedDifficulty();
        KeyBindings keyBindings = settingsController.getKeyBindings();

        btn_level1.getStyleClass().remove("levelBtnSelected");
        btn_level2.getStyleClass().remove("levelBtnSelected");
        btn_pvp.getStyleClass().remove("levelBtnSelected");
        String levelText;
        if (pvpSelected) {
            btn_pvp.getStyleClass().add("levelBtnSelected");
            lbl_selectedLevel.setText("PvP (Race to 200) | " + difficulty.getDisplayName());
            lbl_controlsHint.setText("P1: Arrows | P2: WASD | Pause: P | Mute: M");
            return;
        } else if (selectedLevel == 1) {
            btn_level1.getStyleClass().add("levelBtnSelected");
            levelText = "Lv.1 (Classic)";
        } else {
            btn_level2.getStyleClass().add("levelBtnSelected");
            levelText = "Lv.2 (Rival Arena)";
        }
        lbl_selectedLevel.setText(levelText + " | " + difficulty.getDisplayName()
                + " | " + keyBindings.getControlSummary());
        lbl_controlsHint.setText("Boost: " + keyBindings.getKey(KeyBindings.Action.BOOST).getName()
                + " | Pause: P | Mute: M | Menu: ESC");
    }

    /** Initializes a fresh gameplay stage and launches the selected game mode. */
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
        Game game = new Game(X_VALUE, Y_VALUE, !pvpSelected && POWER_UP, settingsController.getSelectedDifficulty());
        Obstacle obstacle = new Obstacle(game.getWidth(), game.getHeight());
        obstacle.addFixedObstacles(levelManager.getCurrentLevel().getFixedObstacles());

        Snake snek = new Snake(game.getWidth(), game.getHeight(), game.isNoBorder(), obstacle);
        List<Coin> coins = new ArrayList<>();
        coins.add(new Coin(game.getWidth(), game.getHeight(), snek, obstacle));

        GameView gameView = new GameView(game, levelManager);
        gameView.setPvpMode(pvpSelected);
        GameController controller = new GameController(
                snek, coins, game, gameView, obstacle, levelManager,
                settingsController.getKeyBindings(), gameStage, pvpSelected
        );

        StackPane gamePane = new StackPane();
        gameScene = new Scene(gamePane, game.getWidth() * game.getMultiplier(), game.getHeight() * game.getMultiplier());

        gameScene.setOnKeyPressed(controller::handle);
        gameStage.setOnCloseRequest(event -> controller.stopGameLoop());

        gameView.makeScene(gameScene, snek, coins, obstacle, controller.getEnemySnake());
        controller.initPvpOverlayIfNeeded();
        gameView.attachTo(gamePane);
        gamePane.setPadding(new Insets(20));
    }
}
