package com.mahdi.ui;

import javafx.scene.control.TableColumn;
import java.util.List;

import com.mahdi.AppContext;
import com.mahdi.entity.Member;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class MemberMenu {
    private ObservableList<Member> memberList = FXCollections.observableArrayList();

    public Scene createScene() {
        BorderPane rootWindow = new BorderPane();
        rootWindow.setPadding(new Insets(10));
        rootWindow.getStyleClass().add("member-page");

        BorderPane topBar = new BorderPane();
        topBar.setPadding(new Insets(10));
        Button backButton = new Button("Tillbaka");
        Label title = new Label("Medlemsmenyn");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        topBar.setLeft(backButton);
        topBar.setCenter(title);

        backButton.setOnAction(e -> SceneNavigator.switchTo(new MainMenu().createScene()));
        rootWindow.setTop(topBar);

        TableView<Member> table = new TableView<>();
        TableColumn<Member, Long> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<Member, String> colName = new TableColumn<>("Name");
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));

        TableColumn<Member, String> colLevel = new TableColumn<>("Medlemsnivå");
        colLevel.setCellValueFactory(new PropertyValueFactory<>("level"));

        table.getColumns().add(colId);
        table.getColumns().add(colName);
        table.getColumns().add(colLevel);

        refreshTable(table);
        rootWindow.setCenter(table);

        HBox buttonBox = new HBox(10);
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.setPadding(new Insets(10));

        Button addMemberButton = new Button("Lägg till en medlem");
        Button searchMemberButton = new Button("Sök efter en medlem");
        Button updateMemberButton = new Button("Uppdatera en medlem");
        Button removeMemberButton = new Button("Ta bort en medlem");
        Button resetFilter = new Button("Återställ filtret");

        Button[] memberButtons = {
                addMemberButton,
                searchMemberButton,
                updateMemberButton,
                removeMemberButton,
                resetFilter,
                backButton
        };

        for (Button b : memberButtons) {
            b.getStyleClass().addAll("default-grafik-button", "blue-button");
        }
        buttonBox.getChildren().addAll(addMemberButton, searchMemberButton, updateMemberButton, removeMemberButton,
                resetFilter);
        rootWindow.setBottom(buttonBox);

        addMemberButton.setOnAction(e -> showAddMemberDialog(table));
        searchMemberButton.setOnAction(e -> showSearchMemberDialog(table));
        updateMemberButton.setOnAction(e -> showUpdateMemberDialog(table));
        removeMemberButton.setOnAction(e -> showRemoveMemberDialog(table));
        resetFilter.setOnAction(e -> refreshTable(table));

        Scene scene = new Scene(rootWindow, 900, 500);
        scene.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());
        return scene;
    }

    private void refreshTable(TableView<Member> table) {

        memberList.setAll(AppContext.memberService.getAllMembers());
        table.setItems(memberList);
    }

    private void showAddMemberDialog(TableView<Member> table) {
        Dialog<Member> dialog = new Dialog<>();
        dialog.setTitle("Lägg till medlem");
        Label nameLabel = new Label("Namn");
        TextField nameField = new TextField();
        Label levelLabel = new Label("Välj medlemsnivån");
        ChoiceBox<Member.MemberLevel> levelChoice = new ChoiceBox<>();
        levelChoice.getItems().addAll(Member.MemberLevel.STANDARD, Member.MemberLevel.PREMIUM,
                Member.MemberLevel.STUDENT);
        levelChoice.setValue(Member.MemberLevel.STANDARD);

        VBox form = new VBox(10, nameLabel, nameField, levelLabel, levelChoice);
        dialog.getDialogPane().setContent(form);

        ButtonType addBtn = new ButtonType("Lägg till", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(addBtn, ButtonType.CANCEL);

        dialog.setResultConverter(button -> {
            if (button == addBtn) {
                try {
                    Member member = AppContext.memberService.addMember(
                            nameField.getText().trim(),
                            levelChoice.getValue());
                    refreshTable(table);
                    showAlert("Klart", "Medlem tillagd med ID: " + member.getId());
                    return member;
                } catch (Exception e) {
                    showAlert("Fel", "Det gick ej att lägga till medlem: " + e.getMessage());
                }
            }
            return null;
        });
        dialog.showAndWait();
    }

    private void showSearchMemberDialog(TableView<Member> table) {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Sök medlem");
        dialog.setHeaderText("Ange namn till medlem som du söker efter:");
        dialog.showAndWait().ifPresent(name -> {
            List<Member> members = AppContext.memberService.searchMembersByName(name);
            if (members.isEmpty()) {
                showAlert("Sökresultat", "Inga medlemmar med det namnet hittades");
            } else {
                memberList.setAll(members);
                table.setItems(memberList);
            }
        });
    }

    private void showUpdateMemberDialog(TableView<Member> table) {
        TextInputDialog idDialog = new TextInputDialog();
        idDialog.setTitle("Uppdatera medlem");
        idDialog.setHeaderText("Ange ID för medlem att uppdatera");
        idDialog.showAndWait().ifPresent(idStr -> {
            try {
                Long id = Long.parseLong(idStr);
                Member member = AppContext.memberService.findMemberById(id);

                Dialog<Member> dialog = new Dialog<>();
                dialog.setTitle("Uppdatera medlem");

                TextField nameField = new TextField(member.getName());
                ChoiceBox<Member.MemberLevel> levelChoice = new ChoiceBox<>();
                levelChoice.getItems().addAll(Member.MemberLevel.STANDARD, Member.MemberLevel.PREMIUM,
                        Member.MemberLevel.STUDENT);
                levelChoice.setValue(member.getLevel());

                VBox form = new VBox(10, new Label("Namn:"), nameField, new Label("Medlemsnivå"), levelChoice);
                dialog.getDialogPane().setContent(form);

                ButtonType updateBtn = new ButtonType("Uppdatera", ButtonBar.ButtonData.OK_DONE);
                dialog.getDialogPane().getButtonTypes().addAll(updateBtn, ButtonType.CANCEL);

                dialog.setResultConverter(button -> {
                    if (button == updateBtn) {
                        AppContext.memberService.updateMember(id, nameField.getText().trim(),
                                levelChoice.getValue());
                        refreshTable(table);
                        showAlert("Klart", "Medlem uppdaterad!");
                        return member;
                    }
                    return null;
                });
                dialog.showAndWait();
            } catch (NumberFormatException e) {
                showAlert("Fel", "Ogiltigt ID-format");
            } catch (Exception e) {
                showAlert("Fel", "Medlem hittades ej: " + e.getMessage());
            }
        });
    }

    private void showRemoveMemberDialog(TableView<Member> table) {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Ta bort medlem");
        dialog.setHeaderText("Ange ID för medlemmen som du vill ta bort");
        dialog.showAndWait().ifPresent(idStr -> {
            try {
                Long id = Long.parseLong(idStr);
                boolean removed = AppContext.memberService.removeMember(id);
                if (removed) {
                    showAlert("Klart", "Medlemmen borttagen");
                    refreshTable(table);
                } else {
                    showAlert("Fel", "Kunde ej hitta medlemmen");
                }
            } catch (NumberFormatException e) {
                showAlert("Fel", "Ogiltigt ID-format");
            } catch (Exception e) {
                showAlert("Fel", "Kunde inte ta bort medlem: " + e.getMessage());
            }
        });
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}