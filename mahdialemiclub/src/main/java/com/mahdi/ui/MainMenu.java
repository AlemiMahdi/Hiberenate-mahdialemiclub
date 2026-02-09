package com.mahdi.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;

import javafx.scene.layout.VBox;

public class MainMenu {

        public Scene createScene() {
                BorderPane mainMenuRoot = new BorderPane();
                mainMenuRoot.setPadding(new Insets(10));
                mainMenuRoot.getStyleClass().add("main-borderpane");

                HBox menuBox = new HBox(20);
                menuBox.setAlignment(Pos.CENTER);

                VBox membersPanel = createMenuPanel(
                                "Medlemsmenyn",
                                "/icons/members.jpg",
                                "#4a90e2",
                                () -> SceneNavigator.switchTo(new MemberMenu().createScene()));

                VBox itemPanel = createMenuPanel(
                                "Utrustningsmenyn",
                                "/icons/item.jpg",
                                "#4caf50",
                                () -> SceneNavigator.switchTo(new ItemMenu().createScene()));

                VBox rentalPanel = createMenuPanel(
                                "Uthyrningsmenyn",
                                "/icons/rental.jpg",
                                "#ff9800",
                                () -> SceneNavigator.switchTo(new RentalMenu().createScene()));

                VBox financialPanel = createMenuPanel(
                                "Ekonomimenyn",
                                "/icons/financial.jpg",
                                "#BDB76B",
                                () -> SceneNavigator.switchTo(new FinancialMenu().createScene()));

                menuBox.getChildren().addAll(membersPanel, itemPanel, rentalPanel, financialPanel);
                mainMenuRoot.setCenter(menuBox);

                Scene scene = new Scene(mainMenuRoot, 900, 500);
                scene.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());
                return scene;
        }

        private VBox createMenuPanel(String title, String imagePath, String color, Runnable action) {
                VBox panel = new VBox();
                panel.setSpacing(10);
                panel.setAlignment(Pos.CENTER);
                panel.setPrefSize(200, 250);
                panel.setStyle("-fx-background-color: " + color + "; -fx-background-radius: 12;");

                ImageView icon = new ImageView(new Image(getClass().getResource(imagePath).toExternalForm()));
                icon.setFitWidth(200);
                icon.setFitHeight(250);
                icon.setStyle("-fx-background-radius: 12;");

                Label label = new Label(title);
                label.setStyle("-fx-text-fill: white; -fx-font-size: 18px; -fx-font-weight: bold;");

                Button btn = new Button("Öppna");

                btn.setOnAction(e -> action.run());
                btn.getStyleClass().add("menu-button");

                VBox.setMargin(btn, new Insets(20, 0, 0, 0));

                panel.getChildren().addAll(icon, label, btn);
                return panel;
        }

}
