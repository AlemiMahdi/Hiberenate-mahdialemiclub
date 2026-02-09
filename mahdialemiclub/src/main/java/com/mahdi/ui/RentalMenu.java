package com.mahdi.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

import com.mahdi.AppContext;
import com.mahdi.entity.*;

import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;

public class RentalMenu {
    public Scene createScene() {
        BorderPane rootWindow = new BorderPane();
        rootWindow.setPadding(new Insets(10));
        rootWindow.getStyleClass().add("rental-page");

        BorderPane topBar = new BorderPane();
        topBar.setPadding(new Insets(10));
        Button backButton = new Button("Tillbaka");
        Label title = new Label("Uthyrningsmenyn");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        topBar.setLeft(backButton);
        topBar.setCenter(title);

        backButton.setOnAction(e -> SceneNavigator.switchTo(new MainMenu().createScene()));
        rootWindow.setTop(topBar);

        TableView<Rental> table = new TableView<>();

        TableColumn<Rental, Long> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<Rental, String> colMember = new TableColumn<>("Medlem");
        colMember.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getMember().getName()));

        TableColumn<Rental, String> colItemType = new TableColumn<>("Typ");
        colItemType.setCellValueFactory(
                cellData -> new SimpleStringProperty(cellData.getValue().getRentalType().toString()));

        TableColumn<Rental, String> colItemId = new TableColumn<>("Utrustnings-ID");
        colItemId.setCellValueFactory(
                cellData -> new SimpleStringProperty(cellData.getValue().getRentalObjectId().toString()));

        TableColumn<Rental, LocalDate> colStartDate = new TableColumn<>("Startdatum");
        colStartDate.setCellValueFactory(new PropertyValueFactory<>("startDate"));

        TableColumn<Rental, LocalDate> colEndDate = new TableColumn<>("Slutdatum");
        colEndDate.setCellValueFactory(new PropertyValueFactory<>("endDate"));

        table.getColumns().add(colId);
        table.getColumns().add(colMember);
        table.getColumns().add(colItemType);
        table.getColumns().add(colItemId);
        table.getColumns().add(colStartDate);
        table.getColumns().add(colEndDate);
        rootWindow.setCenter(table);

        refreshTable(table);

        HBox btnBox = new HBox(10);
        btnBox.setAlignment(Pos.CENTER);
        btnBox.setPadding(new Insets(10));

        Button createRentalButton = new Button("Börja hyra");
        Button completeRentalButton = new Button("Avsluta uthyrning");
        Button rentalHistoryButton = new Button("Se uthyrningshistoriken");

        Button[] rentalButtons = {
                createRentalButton,
                completeRentalButton,
                rentalHistoryButton,
                backButton
        };

        for (Button b : rentalButtons) {
            b.getStyleClass().addAll("default-grafik-button", "orange-button");
        }

        btnBox.getChildren().addAll(createRentalButton, completeRentalButton, rentalHistoryButton);
        rootWindow.setBottom(btnBox);

        createRentalButton.setOnAction(e -> showCreateRentalDialog(table));
        completeRentalButton.setOnAction(e -> showCompleteRentalDialog(table));
        rentalHistoryButton.setOnAction(e -> showHistoryDialog());

        Scene scene = new Scene(rootWindow, 900, 500);
        scene.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());
        return scene;
    }

    private void showCreateRentalDialog(TableView<Rental> table) {
        Dialog<Rental> dialog = new Dialog<>();
        dialog.setTitle("Skapa uthyrning");

        TextField memberField = new TextField();
        memberField.setPromptText("Tryck på sök för att välja medlem");
        memberField.setPrefWidth(250);
        memberField.setEditable(false);

        Button memberSearchBtn = new Button("Sök");
        memberSearchBtn.setOnAction(e -> showMemberSearchDialog(memberField));

        HBox memberBox = new HBox(5, memberField, memberSearchBtn);

        ChoiceBox<RentalType> itemTypeChoice = new ChoiceBox<>();
        itemTypeChoice.getItems().addAll(RentalType.values());
        itemTypeChoice.setValue(RentalType.CAMERA);

        TextField itemField = new TextField();
        itemField.setPromptText("Tryck på sök för att välja utrustning");
        itemField.setPrefWidth(250);
        itemField.setEditable(false);

        Button itemSearchBtn = new Button("Sök");
        itemSearchBtn.setOnAction(e -> showItemSearchDialog(itemField, itemTypeChoice.getValue()));

        HBox itemBox = new HBox(5, itemField, itemSearchBtn);

        DatePicker startDate = new DatePicker();
        startDate.setValue(LocalDate.now());

        DatePicker endDate = new DatePicker();
        endDate.setValue(LocalDate.now().plusDays(1));

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(10));

        grid.add(new Label("Medlem:"), 0, 0);
        grid.add(memberBox, 1, 0);
        grid.add(new Label("Typ av utrustning:"), 0, 1);
        grid.add(itemTypeChoice, 1, 1);
        grid.add(new Label("Utrustning:"), 0, 2);
        grid.add(itemBox, 1, 2);
        grid.add(new Label("Startdatum:"), 0, 3);
        grid.add(startDate, 1, 3);
        grid.add(new Label("Slutdatum:"), 0, 4);
        grid.add(endDate, 1, 4);

        dialog.getDialogPane().setContent(grid);

        ButtonType createBtn = new ButtonType("Skapa", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(createBtn, ButtonType.CANCEL);

        Button okButton = (Button) dialog.getDialogPane().lookupButton(createBtn);
        okButton.addEventFilter(ActionEvent.ACTION, event -> {
            try {

                if (memberField.getText().isEmpty() || itemField.getText().isEmpty()
                        || startDate.getValue() == null || endDate.getValue() == null) {
                    showAlert("Fel", "Alla fält måste fyllas i!");
                    event.consume();
                    return;
                }

                if (startDate.getValue().isBefore(LocalDate.now())) {
                    showAlert("Fel", "Startdatum kan ej vara innan nuvarande dagen!");
                    event.consume();
                    return;
                }

                Long memberId = Long.parseLong(memberField.getText().split(" - ")[0].trim());
                Long itemId = Long.parseLong(itemField.getText().split(" - ")[0].trim());
                RentalType type = itemTypeChoice.getValue();

                AppContext.rentalService.createRental(
                        memberId,
                        type,
                        itemId,
                        startDate.getValue(),
                        endDate.getValue());

                showAlert("Klart", "Uthyrning skapad!");
                refreshTable(table);

            } catch (NumberFormatException e) {
                showAlert("Fel", "Ogiltigt ID-format");
                event.consume();
            } catch (Exception e) {
                showAlert("Fel", e.getMessage());
                event.consume();
            }
        });

        dialog.showAndWait();
    }

    private void showMemberSearchDialog(TextField targetField) {
        Dialog<String> searchDialog = new Dialog<>();
        searchDialog.setTitle("Välj medlem");
        searchDialog.setHeaderText("Sök och välj en medlem");

        TextField searchField = new TextField();
        searchField.setPromptText("Sök efter namn eller ID...");

        ListView<String> listView = new ListView<>();
        listView.setPrefHeight(300);

        List<String> allMembers = AppContext.memberService.getAllMembers()
                .stream()
                .map(member -> member.getId() + " - " + member.getName() + " (" + member.getLevel() + ")")
                .collect(Collectors.toList());

        listView.getItems().setAll(allMembers);

        searchField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal == null || newVal.isEmpty()) {
                listView.getItems().setAll(allMembers);
            } else {
                List<String> filtered = allMembers.stream()
                        .filter(m -> m.toLowerCase().contains(newVal.toLowerCase()))
                        .collect(Collectors.toList());
                listView.getItems().setAll(filtered);
            }
        });

        listView.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2 && listView.getSelectionModel().getSelectedItem() != null) {
                String selected = listView.getSelectionModel().getSelectedItem();
                targetField.setText(selected);
                searchDialog.close();
            }
        });

        VBox content = new VBox(10, searchField, listView);
        content.setPadding(new Insets(10));
        searchDialog.getDialogPane().setContent(content);

        ButtonType selectBtn = new ButtonType("Välj", ButtonBar.ButtonData.OK_DONE);
        searchDialog.getDialogPane().getButtonTypes().addAll(selectBtn, ButtonType.CANCEL);

        searchDialog.setResultConverter(button -> {
            if (button == selectBtn) {
                return listView.getSelectionModel().getSelectedItem();
            }
            return null;
        });

        Platform.runLater(() -> searchField.requestFocus());

        searchDialog.showAndWait().ifPresent(selected -> targetField.setText(selected));
    }

    private void showItemSearchDialog(TextField targetField, RentalType type) {
        Dialog<String> searchDialog = new Dialog<>();
        searchDialog.setTitle("Välj utrustning");
        searchDialog.setHeaderText("Sök och välj " + type + " utrustning");

        TextField searchField = new TextField();
        searchField.setPromptText("Sök efter namn eller ID...");

        ListView<String> listView = new ListView<>();
        listView.setPrefHeight(300);

        List<?> items = AppContext.itemService.filterByType(type);

        List<String> availableItems = new ArrayList<>();
        List<String> unavailableItems = new ArrayList<>();

        for (Object item : items) {
            String itemStr = formatItemString(item);
            if (isItemAvailable(item)) {
                availableItems.add(itemStr + " - Tillgänglig");
            } else {
                unavailableItems.add(itemStr + " - Ej tillgänglig");
            }
        }

        List<String> allItems = new ArrayList<>();
        allItems.addAll(availableItems);
        if (!unavailableItems.isEmpty()) {
            allItems.add("──────── Ej tillgängliga ────────");
            allItems.addAll(unavailableItems);
        }

        listView.getItems().setAll(allItems);

        searchField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal == null || newVal.isEmpty()) {
                listView.getItems().setAll(allItems);
            } else {
                List<String> filtered = allItems.stream()
                        .filter(i -> !i.startsWith("───"))
                        .filter(i -> i.toLowerCase().contains(newVal.toLowerCase()))
                        .collect(Collectors.toList());
                listView.getItems().setAll(filtered);
            }
        });

        listView.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2 && listView.getSelectionModel().getSelectedItem() != null) {
                String selected = listView.getSelectionModel().getSelectedItem();
                if (!selected.startsWith("───")) {
                    targetField.setText(selected);
                    searchDialog.close();
                }
            }
        });

        VBox content = new VBox(10, searchField, listView);
        content.setPadding(new Insets(10));
        searchDialog.getDialogPane().setContent(content);

        ButtonType selectBtn = new ButtonType("Välj", ButtonBar.ButtonData.OK_DONE);
        searchDialog.getDialogPane().getButtonTypes().addAll(selectBtn, ButtonType.CANCEL);

        searchDialog.setResultConverter(button -> {
            if (button == selectBtn) {
                return listView.getSelectionModel().getSelectedItem();
            }
            return null;
        });

        Platform.runLater(() -> searchField.requestFocus());

        searchDialog.showAndWait().ifPresent(selected -> {
            if (!selected.startsWith("───")) {
                targetField.setText(selected);
            }
        });
    }

    private String formatItemString(Object item) {
        if (item instanceof Camera) {
            Camera c = (Camera) item;
            return c.getId() + " - " + c.getName();
        } else if (item instanceof Drone) {
            Drone d = (Drone) item;
            return d.getId() + " - " + d.getName();
        } else if (item instanceof GoPro) {
            GoPro g = (GoPro) item;
            return g.getId() + " - " + g.getName();
        }
        return "";
    }

    private boolean isItemAvailable(Object item) {
        if (item instanceof Camera)
            return ((Camera) item).isAvailable();
        if (item instanceof Drone)
            return ((Drone) item).isAvailable();
        if (item instanceof GoPro)
            return ((GoPro) item).isAvailable();
        return false;
    }

    private void showCompleteRentalDialog(TableView<Rental> table) {
        Dialog<Rental> dialog = new Dialog<>();
        dialog.setTitle("Avsluta uthyrning");

        TextField searchField = new TextField();
        searchField.setPromptText("Sök uthyrnings-ID");

        ListView<Rental> listView = new ListView<>();
        listView.setPrefHeight(250);

        listView.setCellFactory(param -> new ListCell<Rental>() {
            @Override
            protected void updateItem(Rental rental, boolean empty) {
                super.updateItem(rental, empty);
                if (empty || rental == null) {
                    setText(null);
                } else {
                    setText("ID: " + rental.getId() + " - " +
                            rental.getMember().getName() + " - " +
                            rental.getRentalType() + " #" + rental.getRentalObjectId());
                }
            }
        });

        List<Rental> allRentals = AppContext.rentalService.getActiveRentals();
        listView.getItems().setAll(allRentals);

        searchField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal == null || newVal.isEmpty()) {
                listView.getItems().setAll(allRentals);
            } else {
                String lower = newVal.toLowerCase();
                listView.getItems().setAll(
                        allRentals.stream()
                                .filter(rental -> String.valueOf(rental.getId()).contains(lower) ||
                                        rental.getMember().getName().toLowerCase().contains(lower))
                                .collect(Collectors.toList()));
            }
        });

        Label infoLabel = new Label("Välj en uthyrning för att se info.");
        infoLabel.setWrapText(true);
        infoLabel.setMinWidth(250);

        DatePicker actualReturnDatePicker = new DatePicker();
        actualReturnDatePicker.setValue(LocalDate.now());
        actualReturnDatePicker.setPromptText("Återlämningsdatum");

        listView.getSelectionModel().selectedItemProperty().addListener((obs, old, selected) -> {
            if (selected != null) {
                actualReturnDatePicker.setDayCellFactory(picker -> new DateCell() {
                    @Override
                    public void updateItem(LocalDate date, boolean empty) {
                        super.updateItem(date, empty);
                        setDisable(empty || date.isBefore(selected.getStartDate()));
                    }
                });

                infoLabel.setText(
                        "Uthyrnings-ID: " + selected.getId() + "\n" +
                                "Medlem: " + selected.getMember().getName() + "\n" +
                                "Typ: " + selected.getRentalType() + "\n" +
                                "Utrustnings-ID: " + selected.getRentalObjectId() + "\n" +
                                "Startdatum: " + selected.getStartDate() + "\n" +
                                "Slutdatum: " + selected.getEndDate());
            }
        });

        VBox leftPanel = new VBox(10, new Label("Sök"), searchField, listView);
        leftPanel.setPadding(new Insets(10));

        VBox rightPanel = new VBox(10,
                new Label("Information"),
                infoLabel,
                new Label("Återlämningsdatum:"),
                actualReturnDatePicker);
        rightPanel.setPadding(new Insets(10));

        HBox root = new HBox(15, leftPanel, rightPanel);
        dialog.getDialogPane().setContent(root);

        ButtonType completeButton = new ButtonType("Avsluta uthyrning", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(completeButton, ButtonType.CANCEL);

        dialog.setResultConverter(button -> {
            if (button == completeButton) {
                Rental selected = listView.getSelectionModel().getSelectedItem();
                if (selected == null) {
                    showAlert("Fel", "Du måste välja en uthyrning");
                    return null;
                }

                LocalDate returnDate = actualReturnDatePicker.getValue();
                if (returnDate == null) {
                    showAlert("Fel", "Du måste välja återlämningsdatum");
                    return null;
                }

                Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
                confirm.setTitle("Bekräfta avslut");
                confirm.setHeaderText("Är du säker att du vill avsluta uthyrningen?");
                confirm.setContentText("Detta kommer att markera utrustningen som återlämnad");

                var result = confirm.showAndWait();
                if (result.isEmpty() || result.get() != ButtonType.OK) {
                    return null;
                }

                try {
                    double cost = AppContext.rentalService.completeRental(selected.getId(), returnDate);

                    long actualDays = ChronoUnit.DAYS.between(selected.getStartDate(), returnDate) + 1;
                    long plannedDays = ChronoUnit.DAYS.between(selected.getStartDate(), selected.getEndDate()) + 1;

                    String message = String.format(
                            "Uthyrning avslutad!\n\n" +
                                    "Planerad period: %d dagar\n" +
                                    "Faktisk period: %d dagar\n" +
                                    "Total kostnad: %.2f kr",
                            plannedDays, actualDays, cost);

                    showAlert("Klart", message);
                    refreshTable(table);
                    return selected;

                } catch (Exception e) {
                    showAlert("Fel", "Kunde inte avsluta uthyrning: " + e.getMessage());
                    return null;
                }
            }
            return null;
        });

        dialog.showAndWait();
    }

    private void showHistoryDialog() {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Uthyrningshistorik");
        dialog.setHeaderText("Avslutade uthyrningar");

        TextField searchField = new TextField();
        searchField.setPromptText("Sök efter ID eller medlemsnamn");

        ListView<Rental> listView = new ListView<>();
        listView.setPrefHeight(250);

        listView.setCellFactory(param -> new ListCell<Rental>() {
            @Override
            protected void updateItem(Rental rental, boolean empty) {
                super.updateItem(rental, empty);
                if (empty || rental == null) {
                    setText(null);
                } else {
                    setText(String.format("ID: %d - %s (%s) - %.2f kr",
                            rental.getId(),
                            rental.getMember().getName(),
                            rental.getRentalType(),
                            rental.getTotalCost()));
                }
            }
        });

        List<Rental> completedRentals = AppContext.rentalService.getCompletedRentals();
        listView.getItems().setAll(completedRentals);

        searchField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal == null || newVal.isEmpty()) {
                listView.getItems().setAll(completedRentals);
            } else {
                String lower = newVal.toLowerCase();
                listView.getItems().setAll(
                        completedRentals.stream()
                                .filter(rental -> String.valueOf(rental.getId()).contains(lower) ||
                                        rental.getMember().getName().toLowerCase().contains(lower))
                                .collect(Collectors.toList()));
            }
        });

        Label infoLabel = new Label("Välj en uthyrning för att se detaljer.");
        infoLabel.setWrapText(true);
        infoLabel.setMinWidth(250);

        listView.getSelectionModel().selectedItemProperty().addListener((obs, old, selected) -> {
            if (selected != null) {
                long days = ChronoUnit.DAYS.between(selected.getStartDate(),
                        selected.getActualReturnDate()) + 1;

                infoLabel.setText(String.format(
                        "Uthyrnings-ID: %d\n" +
                                "Medlem: %s (%s)\n" +
                                "Typ: %s\n" +
                                "Utrustnings-ID: %d\n" +
                                "Startdatum: %s\n" +
                                "Slutdatum: %s\n" +
                                "Återlämnad: %s\n" +
                                "Antal dagar: %d\n" +
                                "Total kostnad: %.2f kr",
                        selected.getId(),
                        selected.getMember().getName(),
                        selected.getMember().getLevel(),
                        selected.getRentalType(),
                        selected.getRentalObjectId(),
                        selected.getStartDate(),
                        selected.getEndDate(),
                        selected.getActualReturnDate(),
                        days,
                        selected.getTotalCost()));
            }
        });

        double totalRevenue = AppContext.rentalService.calculateTotalRevenue();
        Label totalRevenueLabel = new Label(String.format("Total intäkt: %.2f kr", totalRevenue));
        totalRevenueLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 20px;");

        VBox leftPanel = new VBox(10, new Label("Sök"), searchField, listView, totalRevenueLabel);
        leftPanel.setPadding(new Insets(10));

        VBox rightPanel = new VBox(10, new Label("Information"), infoLabel);
        rightPanel.setPadding(new Insets(10));

        HBox root = new HBox(15, leftPanel, rightPanel);
        dialog.getDialogPane().setContent(root);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);

        Platform.runLater(() -> searchField.requestFocus());

        dialog.showAndWait();
    }

    private void refreshTable(TableView<Rental> table) {
        List<Rental> activeRentals = AppContext.rentalService.getActiveRentals();
        table.setItems(FXCollections.observableArrayList(activeRentals));
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}