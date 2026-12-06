package com.comp2042.controller;

import com.comp2042.model.game.Difficulty;
import com.comp2042.model.game.KeyBindings;
import com.comp2042.view.audio.SoundManager;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.VBox;

/**
 * FXML controller for the settings panel ({@code SettingsPanel.fxml}), which is included in the
 * main menu. It owns the chosen {@link Difficulty} and the single-player {@link KeyBindings},
 * handles key rebinding and the sound toggle, and tells the main menu when the panel closes.
 */
public class SettingsController {

    @FXML
    private VBox settingsPane;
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

    private Difficulty selectedDifficulty = Difficulty.NORMAL;
    private final KeyBindings keyBindings = new KeyBindings();
    private KeyBindings.Action pendingRebindAction = null;
    private boolean keyFilterInstalled = false;
    private Runnable onClose;

    /** Default constructor invoked by JavaFX {@code FXMLLoader}. */
    public SettingsController() {
    }

    /** Fills in the settings controls after FXML injection. */
    @FXML
    public void initialize() {
        updateSettingsUI();
    }

    /**
     * Registers the callback run after the panel is closed with the Back button.
     *
     * @param onClose action that shows the main menu again
     */
    public void setOnClose(Runnable onClose) {
        this.onClose = onClose;
    }

    /**
     * Returns the difficulty currently chosen in the panel.
     *
     * @return selected {@link Difficulty}
     */
    public Difficulty getSelectedDifficulty() {
        return selectedDifficulty;
    }

    /**
     * Returns the single-player key bindings edited by this panel.
     *
     * @return the shared {@link KeyBindings} instance
     */
    public KeyBindings getKeyBindings() {
        return keyBindings;
    }

    /** Shows the settings panel with a fresh status message and up-to-date controls. */
    public void open() {
        installKeyFilterIfNeeded();
        pendingRebindAction = null;
        setRebindStatus("Click a key button to customize", "");
        updateSettingsUI();
        settingsPane.setVisible(true);
    }

    /** Hides the settings panel and notifies the main menu. */
    @FXML
    public void closeSettings() {
        pendingRebindAction = null;
        settingsPane.setVisible(false);
        if (onClose != null) {
            onClose.run();
        }
    }

    /** Selects {@link Difficulty#EASY}. */
    @FXML
    public void selectEasy() {
        selectDifficulty(Difficulty.EASY);
    }

    /** Selects {@link Difficulty#NORMAL}. */
    @FXML
    public void selectNormal() {
        selectDifficulty(Difficulty.NORMAL);
    }

    /** Selects {@link Difficulty#HARD}. */
    @FXML
    public void selectHard() {
        selectDifficulty(Difficulty.HARD);
    }

    private void selectDifficulty(Difficulty difficulty) {
        selectedDifficulty = difficulty;
        updateSettingsUI();
    }

    /** Applies the Arrow keys preset to single-player key bindings. */
    @FXML
    public void applyArrowsPreset() {
        pendingRebindAction = null;
        keyBindings.applyArrowPreset();
        setRebindStatus("Preset applied: Arrow Keys", "");
        updateSettingsUI();
    }

    /** Applies the WASD preset to single-player key bindings. */
    @FXML
    public void applyWasdPreset() {
        pendingRebindAction = null;
        keyBindings.applyWasdPreset();
        setRebindStatus("Preset applied: WASD", "");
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

    /** Toggles global sound mute state and updates the sound button label. */
    @FXML
    public void toggleSound() {
        SoundManager.getInstance().toggleMute();
        updateSoundButton();
    }

    private void beginRebind(KeyBindings.Action action) {
        installKeyFilterIfNeeded();
        pendingRebindAction = action;
        setRebindStatus("Press a key for " + action.name() + "...", "-fx-text-fill: #2563eb;");
        updateKeyButtonLabels();
    }

    /**
     * Listens for key presses on the whole scene while a rebind is pending. The filter is
     * installed once, the first time the panel is used, because the scene does not exist yet
     * when {@link #initialize()} runs.
     */
    private void installKeyFilterIfNeeded() {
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
                setRebindStatus(action.name() + " bound to " + pressed.getName(), "-fx-text-fill: #2eb872;");
            } else {
                setRebindStatus("Key " + pressed.getName() + " is reserved or already used", "-fx-text-fill: #d9534f;");
            }
            updateKeyButtonLabels();
        });
    }

    private void setRebindStatus(String text, String style) {
        lbl_rebindStatus.setText(text);
        lbl_rebindStatus.setStyle(style);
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
}
