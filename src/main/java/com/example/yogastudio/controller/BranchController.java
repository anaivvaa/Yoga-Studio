package com.example.yogastudio.controller;

import com.example.yogastudio.model.FileManager;
import com.example.yogastudio.model.YogaBranch;
import com.example.yogastudio.model.YogaServiceManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;

import java.util.List;
import java.util.regex.Pattern;

public class BranchController {

    @FXML private TableView<YogaBranch> tableView;
    @FXML private TableColumn<YogaBranch, String> nameColumn;
    @FXML private TableColumn<YogaBranch, String> addressColumn;
    @FXML private TableColumn<YogaBranch, String> phoneColumn;
    @FXML private TableColumn<YogaBranch, String> contactPersonColumn;
    @FXML private TableColumn<YogaBranch, String> cityColumn;

    @FXML private TextField nameField;
    @FXML private TextField addressField;
    @FXML private TextField phoneField;
    @FXML private TextField contactPersonField;
    @FXML private TextField cityField;
    @FXML private TextField searchField;

    private final ObservableList<YogaBranch> branchList = FXCollections.observableArrayList();
    private final FilteredList<YogaBranch> filteredList = new FilteredList<>(branchList);
    private final Pattern phonePattern = Pattern.compile("^\\+?[0-9\\s()-]{7,20}$");
    private final Pattern namePattern = Pattern.compile("^[a-zA-Zа-яА-ЯЁё\\s-]{2,50}$");

    @FXML
    public void initialize() {
        nameColumn.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getName()));
        addressColumn.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getAddress()));
        phoneColumn.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getPhone()));
        contactPersonColumn.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getContactPerson()));
        cityColumn.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getCity()));

        loadBranches();
        tableView.setOnMouseClicked(this::onRowClick);
        searchField.textProperty().addListener((obs, oldVal, newVal) -> filterBranches(newVal));
    }

    private void loadBranches() {
        List<YogaBranch> branches = FileManager.readBranches();
        branchList.setAll(branches);
        tableView.setItems(filteredList);
    }

    @FXML
    private void addBranch() {
        YogaBranch newBranch = getValidatedBranchFromInput();
        if (newBranch != null) {
            if (isBranchExists(newBranch)) {
                showAlert("Ошибка", "Филиал с таким названием уже существует");
                return;
            }
            if (isPhoneExists(newBranch.getPhone())) {
                showAlert("Ошибка", "Филиал с таким номером телефона уже существует");
                return;
            }

            FileManager.addBranch(newBranch);
            branchList.add(newBranch);
            clearInputs();
            showAlert("Успех", "Филиал успешно добавлен");
        }
    }

    @FXML
    private void deleteBranch() {
        YogaBranch selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Ошибка", "Выберите филиал для удаления");
            return;
        }

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Подтверждение удаления");
        confirmation.setHeaderText("Вы точно хотите удалить филиал?");
        confirmation.setContentText(selected.getName() + " - " + selected.getAddress());

        confirmation.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                FileManager.deleteBranch(selected);
                branchList.remove(selected);
                clearInputs();
                showAlert("Успех", "Филиал успешно удален");
            }
        });
    }

    @FXML
    private void editBranch() {
        YogaBranch selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Ошибка", "Выберите филиал для редактирования");
            return;
        }

        YogaBranch updated = getValidatedBranchFromInput();
        if (updated != null) {
            if (!selected.getName().equalsIgnoreCase(updated.getName()) && isBranchExists(updated)) {
                showAlert("Ошибка", "Филиал с таким названием уже существует");
                return;
            }

            if (!selected.getPhone().equals(updated.getPhone()) && isPhoneExists(updated.getPhone())) {
                showAlert("Ошибка", "Филиал с таким номером телефона уже существует");
                return;
            }

            FileManager.editBranch(selected, updated);
            YogaServiceManager.renameBranch(selected.getName(), updated.getName());
            FileManager.renameAccessoryBranch(selected.getName(), updated.getName());
            int index = branchList.indexOf(selected);
            branchList.set(index, updated);
            clearInputs();
            showAlert("Успех", "Филиал успешно обновлен");
        }
    }

    private boolean isBranchExists(YogaBranch branch) {
        return branchList.stream()
                .anyMatch(b -> b.getName().equalsIgnoreCase(branch.getName()));
    }

    private boolean isPhoneExists(String phone) {
        return branchList.stream()
                .anyMatch(b -> b.getPhone().equalsIgnoreCase(phone));
    }

    private void filterBranches(String keyword) {
        String query = keyword == null ? "" : keyword.toLowerCase();
        filteredList.setPredicate(branch -> query.isEmpty()
                || branch.getName().toLowerCase().contains(query)
                || branch.getCity().toLowerCase().contains(query)
                || branch.getContactPerson().toLowerCase().contains(query));
    }

    private void onRowClick(MouseEvent event) {
        YogaBranch selected = tableView.getSelectionModel().getSelectedItem();
        if (selected != null) {
            nameField.setText(selected.getName());
            addressField.setText(selected.getAddress());
            phoneField.setText(selected.getPhone());
            contactPersonField.setText(selected.getContactPerson());
            cityField.setText(selected.getCity());
        }
    }

    private YogaBranch getValidatedBranchFromInput() {
        String name = nameField.getText().trim();
        String address = addressField.getText().trim();
        String phone = phoneField.getText().trim();
        String contact = contactPersonField.getText().trim();
        String city = cityField.getText().trim();

        if (name.isEmpty() || address.isEmpty() || phone.isEmpty() || contact.isEmpty() || city.isEmpty()) {
            showAlert("Ошибка", "Все поля должны быть заполнены");
            return null;
        }

        if (address.contains("|") || city.contains("|")) {
            showAlert("Ошибка", "Символ | использовать нельзя");
            return null;
        }

        if (!namePattern.matcher(name).matches()) {
            showAlert("Ошибка", "Название филиала должно содержать только буквы и быть от 2 до 50 символов");
            return null;
        }

        if (!namePattern.matcher(contact).matches()) {
            showAlert("Ошибка", "Имя контактного лица должно содержать только буквы и быть от 2 до 50 символов");
            return null;
        }

        if (!phonePattern.matcher(phone).matches()) {
            showAlert("Ошибка", "Некорректный формат телефона. Пример: +7 123 456-7890");
            return null;
        }

        long digitCount = phone.chars().filter(Character::isDigit).count();
        if (digitCount < 10) {
            showAlert("Ошибка", "Номер телефона должен содержать минимум 10 цифр");
            return null;
        }

        return new YogaBranch(name, address, phone, contact, city);
    }


    private void clearInputs() {
        nameField.clear();
        addressField.clear();
        phoneField.clear();
        contactPersonField.clear();
        cityField.clear();
        tableView.getSelectionModel().clearSelection();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
