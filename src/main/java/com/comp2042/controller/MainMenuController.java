package com.comp2042.controller;

import com.comp2042.Main;
import com.comp2042.model.coin.*;
import com.comp2042.model.game.*;
import com.comp2042.model.snake.*;
import com.comp2042.view.GameView;
import com.comp2042.view.SoundManager;
import com.comp2042.view.ViewManager;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;

/**
 * FXML controller for the main menu and in-window settings panel.
 * Handles mode selection (Level 1, Level 2, and local PvP), difficulty configuration,
 * single-player key rebinding, global audio muting, and launching gameplay sessions.
 */
public class MainMenuController {

    private static final int X_VALUE = 20;
    private static final int Y_VALUE = 20;
    private static final boolean POWER_UP = true;

    @FXML
    private AnchorPane mainMenuPane;
    @FXML
    private VBox settingsPane;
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

    @FXML
    private Button btn_easy;
    @FXML
    private Button btn_normal;
    @FXML
    private Button btn_hard;
    @FXML
    private Label lbl_difficultyDesc;
    @FXML
    private Button btn_keyUp;
    @FXML
    private Button btn_keyDown;
    @FXML
    private Button btn_keyLeft;
    @FXML
    private Button btn_keyRight;
    @FXML
    private Button btn_keyBoost;
    @FXML
    private Label lbl_rebindStatus;
    @FXML
    private Button btn_soundToggle;

    private int selectedLevel = 1;
    private boolean pvpSelected = false;
    private Difficulty selectedDifficulty = Difficulty.NORMAL;
    private final KeyBindings keyBindings = new KeyBindings();
    private KeyBindings.Action pendingRebindAction = null;
    private boolean keyFilterInstalled = false;

    private Scene gameScene;
    private final ViewManager viewManager = Main.getViewManager();

    /** Default constructor invoked by JavaFX {@code FXMLLoader}. */
    public MainMenuController() {
    }

    /** Initializes main menu summary labels and settings controls after FXML injection. */
    @FXML
    public void initialize() {
        updateMainMenuSummary();
        updateSettingsUI();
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
        installSettingsKeyFilterIfNeeded();
        pendingRebindAction = null;
        lbl_rebindStatus.setText("Click a key button to customize");
        lbl_rebindStatus.setStyle("");
        updateSettingsUI();
        mainMenuPane.setVisible(false);
        settingsPane.setVisible(true);
    }

    /** Closes the settings panel and returns to the main menu view. */
    @FXML
    public void closeSettings() {
        pendingRebindAction = null;
        settingsPane.setVisible(false);
        mainMenuPane.setVisible(true);
        updateMainMenuSummary();
    }

    /** Selects {@link Difficulty#EASY}. */
    @FXML
    public void selectEasy() {
        selectedDifficulty = Difficulty.EASY;
        updateSettingsUI();
    }

    /** Selects {@link Difficulty#NORMAL}. */
    @FXML
    public void selectNormal() {
        selectedDifficulty = Difficulty.NORMAL;
        updateSettingsUI();
    }

    /** Selects {@link Difficulty#HARD}. */
    @FXML
    public void selectHard() {
        selectedDifficulty = Difficulty.HARD;
        updateSettingsUI();
    }

    /** Applies the Arrow keys preset to single-player key bindings. */
    @FXML
    public void applyArrowsPreset() {
        pendingRebindAction = null;
        keyBindings.applyArrowPreset();
        lbl_rebindStatus.setText("Preset applied: Arrow Keys");
        lbl_rebindStatus.setStyle("");
        updateSettingsUI();
    }

    /** Applies the WASD preset to single-player key bindings. */
    @FXML
    public void applyWasdPreset() {
        pendingRebindAction = null;
        keyBindings.applyWasdPreset();
        lbl_rebindStatus.setText("Preset applied: WASD");
        lbl_rebindStatus.setStyle("");
        updateSettingsUI();
    }

    /** Begins listening for a new key binding for {@link KeyBindings.Action#UP}. */
    @FXML
    public void startRebindUp() {
        beginRebind(KeyBindings.Action.UP);
    }

    /** Begins listening for a new key binding for {@link KeyBindings.Action#DOWN}. */
    @FXML
    public void startRebindDown() {
        beginRebind(KeyBindings.Action.DOWN);
    }

    /** Begins listening for a new key binding for {@link KeyBindings.Action#LEFT}. */
    @FXML
    public void startRebindLeft() {
        beginRebind(KeyBindings.Action.LEFT);
    }

    /** Begins listening for a new key binding for {@link KeyBindings.Action#RIGHT}. */
    @FXML
    public void startRebindRight() {
        beginRebind(KeyBindings.Action.RIGHT);
    }

    /** Begins listening for a new key binding for {@link KeyBindings.Action#BOOST}. */
    @FXML
    public void startRebindBoost() {
        beginRebind(KeyBindings.Action.BOOST);
    }

    /** Toggles global sound mute state and updates the settings sound button label. */
    @FXML
    public void toggleSound() {
        SoundManager.getInstance().toggleMute();
        updateSoundButton();
    }

    private void beginRebind(KeyBindings.Action action) {
        installSettingsKeyFilterIfNeeded();
        pendingRebindAction = action;
        lbl_rebindStatus.setText("Press a key for " + action.name() + "...");
        lbl_rebindStatus.setStyle("-fx-text-fill: #2563eb;");
        updateKeyButtonLabels();
    }

    private void installSettingsKeyFilterIfNeeded() {
        if (keyFilterInstalled || settingsPane.getScene() == null) {
            return;
        }
        keyFilterInstalled = true;
        settingsPane.getScene().addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (!settingsPane.isVisible() || pendingRebindAction == null) {
                return;
            }
            event.consume();
            KeyCode pressed = event.getCode();
            KeyBindings.Action action = pendingRebindAction;
            pendingRebindAction = null;

            if (keyBindings.rebind(action, pressed)) {
                lbl_rebindStatus.setText(action.name() + " bound to " + pressed.getName());
                lbl_rebindStatus.setStyle("-fx-text-fill: #2eb872;");
            } else {
                lbl_rebindStatus.setText("Key " + pressed.getName() + " is reserved or already used");
                lbl_rebindStatus.setStyle("-fx-text-fill: #d9534f;");
            }
            updateKeyButtonLabels();
        });
    }

    private void updateMainMenuSummary() {
        btn_level1.getStyleClass().remove("levelBtnSelected");
        btn_level2.getStyleClass().remove("levelBtnSelected");
        btn_pvp.getStyleClass().remove("levelBtnSelected");
        String levelText;
        if (pvpSelected) {
            btn_pvp.getStyleClass().add("levelBtnSelected");
            lbl_selectedLevel.setText("PvP (Race to 200) | " + selectedDifficulty.getDisplayName());
            lbl_controlsHint.setText("P1: Arrows | P2: WASD | Pause: P | Mute: M");
            return;
        } else if (selectedLevel == 1) {
            btn_level1.getStyleClass().add("levelBtnSelected");
            levelText = "Lv.1 (Classic)";
        } else {
            btn_level2.getStyleClass().add("levelBtnSelected");
            levelText = "Lv.2 (Rival Arena)";
        }
        lbl_selectedLevel.setText(levelText + " | " + selectedDifficulty.getDisplayName()
                + " | " + keyBindings.getControlSummary());
        lbl_controlsHint.setText("Boost: " + keyBindings.getKey(KeyBindings.Action.BOOST).getName()
                + " | Pause: P | Mute: M | Menu: ESC");
    }

    private void updateSettingsUI() {
        btn_easy.getStyleClass().remove("choiceSelected");
        btn_normal.getStyleClass().remove("choiceSelected");
        btn_hard.getStyleClass().remove("choiceSelected");

        switch (selectedDifficulty) {
            case EASY -> {
                btn_easy.getStyleClass().add("choiceSelected");
                lbl_difficultyDesc.setText("Easy: Wrap Walls | Slow AI (35% Dodge)");
            }
            case NORMAL -> {
                btn_normal.getStyleClass().add("choiceSelected");
                lbl_difficultyDesc.setText("Normal: Solid Walls | Balanced AI (75% Dodge)");
            }
            case HARD -> {
                btn_hard.getStyleClass().add("choiceSelected");
                lbl_difficultyDesc.setText("Hard: Fast Speed | Full AI (100% Dodge)");
            }
        }

        updateKeyButtonLabels();
        updateSoundButton();
    }

    private void updateKeyButtonLabels() {
        btn_keyUp.setText(formatKeyButton("Up", KeyBindings.Action.UP));
        btn_keyDown.setText(formatKeyButton("Down", KeyBindings.Action.DOWN));
        btn_keyLeft.setText(formatKeyButton("Left", KeyBindings.Action.LEFT));
        btn_keyRight.setText(formatKeyButton("Right", KeyBindings.Action.RIGHT));
        btn_keyBoost.setText(formatKeyButton("Boost", KeyBindings.Action.BOOST));
    }

    private String formatKeyButton(String label, KeyBindings.Action action) {
        if (pendingRebindAction == action) {
            return label + ": ...";
        }
        return label + ": " + keyBindings.getKey(action).getName();
    }

    private void updateSoundButton() {
        btn_soundToggle.setText(SoundManager.getInstance().isMuted() ? "Sound: OFF" : "Sound: ON");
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
        Game game = new Game(X_VALUE, Y_VALUE, !pvpSelected && POWER_UP, selectedDifficulty);
        Obstacle obstacle = new Obstacle(game.getWidth(), game.getHeight());
        obstacle.addFixedObstacles(levelManager.getCurrentLevel().getFixedObstacles());

        Snake snek = new Snake(game.getWidth(), game.getHeight(), game.isNoBorder(), obstacle);
        List<Coin> coins = new ArrayList<>();
        coins.add(new Coin(game.getWidth(), game.getHeight(), snek, obstacle));

        GameView gameView = new GameView(game, levelManager);
        gameView.setPvpMode(pvpSelected);
        GameController controller = new GameController(
                snek, coins, game, gameView, obstacle, levelManager, keyBindings, gameStage, pvpSelected
        );

        StackPane gamePane = new StackPane();
        gameScene = new Scene(gamePane, game.getWidth() * game.getMultiplier(), game.getHeight() * game.getMultiplier());

        gameScene.setOnKeyPressed(controller::handle);
        gameStage.setOnCloseRequest(event -> controller.stopGameLoop());

        gameView.makeScene(gameScene, snek, coins, obstacle, controller.getEnemySnake());
        controller.initPvpOverlayIfNeeded();
        gamePane.getChildren().addAll(
                gameView.getGridCanvas(),
                gameView.getScoreLabel(),
                gameView.getStatusBar(),
                gameView.getLevelBannerLabel(),
                gameView.getEndGameOverlay()
        );
        gamePane.setPadding(new Insets(20));
        StackPane.setAlignment(gameView.getScoreLabel(), Pos.BOTTOM_CENTER);
        StackPane.setAlignment(gameView.getStatusBar(), Pos.TOP_CENTER);
        StackPane.setAlignment(gameView.getLevelBannerLabel(), Pos.CENTER);
        StackPane.setAlignment(gameView.getEndGameOverlay(), Pos.CENTER);
    }
}
