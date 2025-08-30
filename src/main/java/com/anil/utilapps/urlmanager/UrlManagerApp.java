package com.anil.utilapps.urlmanager;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Main JavaFX application class for URL Manager
 * Provides desktop GUI for managing URL entries with metadata
 */
public class UrlManagerApp extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/url-manager-main.fxml"));
        Parent root = loader.load();
        
        primaryStage.setTitle("URL Manager - Desktop Application");
        primaryStage.setScene(new Scene(root, 1000, 700));
        primaryStage.setMinWidth(800);
        primaryStage.setMinHeight(600);
        primaryStage.show();
    }

    @Override
    public void stop() throws Exception {
        // Clean up database connection when app closes
        com.anil.utilapps.urlmanager.util.DatabaseHelper.getInstance().closeConnection();
        super.stop();
    }

    public static void main(String[] args) {
        launch(args);
    }
}