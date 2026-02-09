package com.mahdi.ui;

import com.mahdi.AppContext;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;

public class FinancialMenu {
    public Scene createScene() {
        BorderPane rootWindow = new BorderPane();
        rootWindow.setPadding(new Insets(15));
        rootWindow.getStyleClass().add("financial-page");

        HBox topBar = new HBox(10);
        topBar.setAlignment(Pos.CENTER_LEFT);

        Button backButton = new Button("Tillbaka");
        Label title = new Label("Ekonomi");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");

        backButton.setOnAction(e -> SceneNavigator.switchTo(new MainMenu().createScene()));

        topBar.getChildren().addAll(backButton, title);
        rootWindow.setTop(topBar);

        double totalRevenue = AppContext.rentalService.calculateTotalRevenue();

        Label revenueLabel = new Label(String.format("Total intäkter: %.2f kr", totalRevenue));
        revenueLabel.setStyle("-fx-font-size: 26px; -fx-font-weght: bold;");
        BorderPane.setAlignment(revenueLabel, Pos.CENTER);

        rootWindow.setCenter(revenueLabel);
        return new Scene(rootWindow, 600, 300);
    }
}
