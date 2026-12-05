package com.comp2042;

import com.comp2042.view.ViewManager;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 * Entry point for the JavaFX Snake game application.
 * Initializes the shared {@link ViewManager} and displays the main menu stage.
 */
public class Main extends Application {

    private static ViewManager viewManager;

    /** Creates the JavaFX application instance. */
    public Main() {
    }

    /**
     * Starts the JavaFX application and initializes the main menu window.
     *
     * @param primaryStage the primary stage supplied by the JavaFX runtime
     */
    @Override
    public void start(Stage primaryStage) {
        viewManager = new ViewManager();
        viewManager.initializeMainMenu();
    }

    /**
     * Launches the JavaFX application.
     *
     * @param args command-line arguments passed to the application
     */
    public static void main(String[] args) {
        launch(args);
    }

    /**
     * Returns the shared {@link ViewManager} instance managing application stages.
     *
     * @return the active {@link ViewManager}
     */
    public static ViewManager getViewManager() {
        return viewManager;
    }
}
