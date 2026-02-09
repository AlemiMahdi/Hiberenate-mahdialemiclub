package com.mahdi.ui;

import javafx.scene.Scene;
import javafx.stage.Stage;

public class SceneNavigator {
    private static Stage mainStage;

    public static void setStage(Stage stage) {
        mainStage = stage;
    }

    public static void switchTo(Scene scene) {
        mainStage.setScene(scene);
    }
}
