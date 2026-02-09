package com.mahdi.ui;

import com.mahdi.AppContext;
import com.mahdi.entity.*;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;

import java.util.*;

public class ItemMenu {
        public Scene createScene() {
                BorderPane rootWindow = new BorderPane();
                rootWindow.setPadding(new Insets(10));
                rootWindow.getStyleClass().add("item-page");

                BorderPane topBar = new BorderPane();
                topBar.setPadding(new Insets(10));
                Button backButton = new Button("Tillbaka");
                Label title = new Label("Utrustningsmenyn");
                title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
                topBar.setLeft(backButton);
                topBar.setCenter(title);

                backButton.setOnAction(e -> SceneNavigator.switchTo(new MainMenu().createScene()));
                rootWindow.setTop(topBar);

                TableView<Object> table = new TableView<>();

                TableColumn<Object, Long> colId = new TableColumn<>("ID");
                colId.setCellValueFactory(cellData -> {
                        Object item = cellData.getValue();
                        if (item instanceof Camera)
                                return new javafx.beans.property.SimpleLongProperty(((Camera) item).getId()).asObject();
                        if (item instanceof Drone)
                                return new javafx.beans.property.SimpleLongProperty(((Drone) item).getId()).asObject();
                        if (item instanceof GoPro)
                                return new javafx.beans.property.SimpleLongProperty(((GoPro) item).getId()).asObject();
                        return null;
                });

                TableColumn<Object, String> colName = new TableColumn<>("Name");
                colName.setCellValueFactory(cellData -> {
                        Object item = cellData.getValue();
                        if (item instanceof Camera)
                                return new SimpleStringProperty(((Camera) item).getName());
                        if (item instanceof Drone)
                                return new SimpleStringProperty(((Drone) item).getName());
                        if (item instanceof GoPro)
                                return new SimpleStringProperty(((GoPro) item).getName());
                        return null;
                });

                TableColumn<Object, Double> colBasePricePerDay = new TableColumn<>("Pris/dag (kr)");
                colBasePricePerDay.setCellValueFactory(cellData -> {
                        Object item = cellData.getValue();
                        if (item instanceof Camera)
                                return new javafx.beans.property.SimpleDoubleProperty(
                                                ((Camera) item).getBasePricePerDay()).asObject();
                        if (item instanceof Drone)
                                return new javafx.beans.property.SimpleDoubleProperty(
                                                ((Drone) item).getBasePricePerDay()).asObject();
                        if (item instanceof GoPro)
                                return new javafx.beans.property.SimpleDoubleProperty(
                                                ((GoPro) item).getBasePricePerDay()).asObject();
                        return null;
                });

                TableColumn<Object, String> colDetails = new TableColumn<>("Detaljer");
                colDetails.setCellValueFactory(cellData -> {
                        Object item = cellData.getValue();
                        if (item instanceof Camera)
                                return new SimpleStringProperty(((Camera) item).getItemDetails());
                        if (item instanceof Drone)
                                return new SimpleStringProperty(((Drone) item).getItemDetails());
                        if (item instanceof GoPro)
                                return new SimpleStringProperty(((GoPro) item).getItemDetails());
                        return null;
                });

                TableColumn<Object, String> colAvailable = new TableColumn<>("Tillgänglighet");
                colAvailable.setCellValueFactory(cellData -> {
                        Object item = cellData.getValue();
                        boolean available = false;
                        if (item instanceof Camera)
                                available = ((Camera) item).isAvailable();
                        if (item instanceof Drone)
                                available = ((Drone) item).isAvailable();
                        if (item instanceof GoPro)
                                available = ((GoPro) item).isAvailable();
                        return new SimpleStringProperty(available ? "Tillgänglig" : "Ej tillgänglig");
                });

                table.getColumns().add(colId);
                table.getColumns().add(colName);
                table.getColumns().add(colBasePricePerDay);
                table.getColumns().add(colDetails);
                table.getColumns().add(colAvailable);

                showAllItems(table);
                rootWindow.setCenter(table);

                HBox btnBox = new HBox(10);
                btnBox.setAlignment(Pos.CENTER);
                btnBox.setPadding(new Insets(10));

                Button availableButton = new Button("Tillgänglig utrustning");
                Button filterButton = new Button("Filtrera efter type");
                Button resetFilterButton = new Button("Återställ filtret");

                Button[] itemButtons = {
                                availableButton,
                                filterButton,
                                resetFilterButton,
                                backButton
                };

                for (Button b : itemButtons) {
                        b.getStyleClass().addAll("default-grafik-button", "green-button");
                }

                btnBox.getChildren().addAll(availableButton, filterButton, resetFilterButton);
                rootWindow.setBottom(btnBox);

                availableButton.setOnAction(e -> showAvailableItems(table));
                filterButton.setOnAction(e -> showFilterDialog(table));
                resetFilterButton.setOnAction(e -> showAllItems(table));

                Scene scene = new Scene(rootWindow, 900, 500);
                scene.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());
                return scene;
        }

        private void showAllItems(TableView<Object> table) {
                Map<String, List<?>> allItems = AppContext.itemService.getAllItems();
                List<Object> combined = new ArrayList<>();
                combined.addAll(allItems.get("cameras"));
                combined.addAll(allItems.get("drones"));
                combined.addAll(allItems.get("gopros"));
                table.setItems(FXCollections.observableArrayList(combined));
        }

        private void showAvailableItems(TableView<Object> table) {
                Map<String, List<?>> availableItems = AppContext.itemService.getAvailableItems();
                List<Object> combined = new ArrayList<>();
                combined.addAll(availableItems.get("cameras"));
                combined.addAll(availableItems.get("drones"));
                combined.addAll(availableItems.get("gopros"));
                table.setItems(FXCollections.observableArrayList(combined));
        }

        private void showFilterDialog(TableView<Object> table) {
                ChoiceDialog<String> dialog = new ChoiceDialog<>("Kameror", "Kameror", "Drönare", "GoPros");
                dialog.setTitle("Filtrera");
                dialog.setHeaderText("Välj en vara att filtrera");

                dialog.showAndWait().ifPresent(choice -> {
                        List<?> filtered = switch (choice) {
                                case "Kameror" -> AppContext.itemService.filterByType(RentalType.CAMERA);
                                case "Drönare" -> AppContext.itemService.filterByType(RentalType.DRONE);
                                case "GoPros" -> AppContext.itemService.filterByType(RentalType.GOPRO);
                                default -> new ArrayList<>();
                        };
                        table.setItems(FXCollections.observableArrayList(filtered));
                });
        }
}