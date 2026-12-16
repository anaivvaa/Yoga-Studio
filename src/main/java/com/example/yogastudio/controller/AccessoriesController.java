package com.example.yogastudio.controller;

import com.example.yogastudio.model.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.cell.PropertyValueFactory;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

public class AccessoriesController {

    // Константы для валидации
    private static final Pattern NAME_PATTERN = Pattern.compile("^[\\p{L}0-9 .'-]{2,50}$");
    private static final double MIN_PRICE = 0.01;
    private static final double MAX_PRICE = 10000.0;
    private static final int MIN_QUANTITY = 1;
    private static final int MAX_QUANTITY = 1000;

    @FXML private TableView<Accessory> accessoryTable;
    @FXML private TableColumn<Accessory, String> nameColumn;
    @FXML private TableColumn<Accessory, Double> priceColumn;
    @FXML private TableColumn<Accessory, Integer> quantityColumn;
    @FXML private TableColumn<Accessory, LocalDate> purchaseDateColumn;
    @FXML private TableColumn<Accessory, String> branchColumn;

    @FXML private TextField searchField;
    @FXML private TextField nameField;
    @FXML private TextField priceField;
    @FXML private TextField quantityField;
    @FXML private TextField dateField;
    @FXML private TextField branchField;

    private ObservableList<Accessory> accessories;
    private Accessory selectedAccessory;

    @FXML
    public void initialize() {
        nameColumn.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getName()));
        priceColumn.setCellValueFactory(cellData -> new javafx.beans.property.SimpleObjectProperty<>(cellData.getValue().getPrice()));
        quantityColumn.setCellValueFactory(cellData -> new javafx.beans.property.SimpleObjectProperty<>(cellData.getValue().getQuantity()));
        purchaseDateColumn.setCellValueFactory(cellData -> new javafx.beans.property.SimpleObjectProperty<>(cellData.getValue().getPurchaseDate()));
        branchColumn.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(
                cellData.getValue().getBranch() != null ? cellData.getValue().getBranch().getName() : "—"
        ));

        loadAccessories();

        // выбор мышью и стрелками; если строка скрыта поиском, выбор снимается
        accessoryTable.getSelectionModel().selectedItemProperty()
                .addListener((obs, oldValue, newValue) -> showAccessory(newValue));

        searchField.textProperty().addListener((obs, oldText, newText) -> filterAccessories(newText));
    }

    private void loadAccessories() {
        List<Accessory> list = FileManager.readAccessories();
        accessories = FXCollections.observableArrayList(list);
        // после обновления списка оставляем действующий поиск
        filterAccessories(searchField.getText());
    }

    private void filterAccessories(String keyword) {
        if (keyword == null || keyword.isEmpty()) {
            accessoryTable.setItems(accessories);
        } else {
            accessoryTable.setItems(accessories.filtered(a -> a.getName().toLowerCase().contains(keyword.toLowerCase())));
        }
    }

    private void showAccessory(Accessory accessory) {
        selectedAccessory = accessory;
        if (selectedAccessory != null) {
            nameField.setText(selectedAccessory.getName());
            priceField.setText(String.valueOf(selectedAccessory.getPrice()));
            quantityField.setText(String.valueOf(selectedAccessory.getQuantity()));
            dateField.setText(selectedAccessory.getPurchaseDate().toString());
            branchField.setText(selectedAccessory.getBranch() != null ? selectedAccessory.getBranch().getName() : "");
        }
    }

    @FXML
    private void handleAdd() {
        try {
            validateInputFields();
            Accessory newAccessory = getAccessoryFromForm();
            FileManager.addAccessory(newAccessory);
            loadAccessories();
            clearForm();
            showSuccess("Аксессуар успешно добавлен!");
        } catch (ValidationException e) {
            showAlert("Ошибка валидации", e.getMessage());
        } catch (Exception e) {
            showAlert("Ошибка при добавлении аксессуара", e.getMessage());
        }
    }

    @FXML
    private void handleEdit() {
        if (selectedAccessory == null) {
            showAlert("Не выбран аксессуар", "Пожалуйста, выберите аксессуар для редактирования.");
            return;
        }

        try {
            validateInputFields();
            Accessory updatedAccessory = getAccessoryFromForm();
            FileManager.editAccessory(selectedAccessory, updatedAccessory);
            loadAccessories();
            clearForm();
            showSuccess("Аксессуар успешно обновлен!");
        } catch (ValidationException e) {
            showAlert("Ошибка валидации", e.getMessage());
        } catch (Exception e) {
            showAlert("Ошибка при редактировании аксессуара", e.getMessage());
        }
    }

    @FXML
    private void handleDelete() {
        if (selectedAccessory == null) {
            showAlert("Не выбран аксессуар", "Пожалуйста, выберите аксессуар для удаления.");
            return;
        }

        Alert alert = new Alert(AlertType.CONFIRMATION);
        alert.setTitle("Подтверждение удаления");
        alert.setHeaderText("Вы уверены, что хотите удалить этот аксессуар?");
        alert.setContentText(selectedAccessory.getName() + " (Количество: " + selectedAccessory.getQuantity() + ")");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            FileManager.deleteAccessory(selectedAccessory);
            loadAccessories();
            clearForm();
            showSuccess("Аксессуар успешно удален!");
        }
    }

    private Accessory getAccessoryFromForm() throws Exception {
        String name = nameField.getText().trim();
        double price = Double.parseDouble(priceField.getText().trim().replace(',', '.'));
        int quantity = Integer.parseInt(quantityField.getText());
        LocalDate date = LocalDate.parse(dateField.getText());
        String branchName = branchField.getText().trim();

        YogaBranch branch = new YogaBranch();
        branch.setName(branchName);

        return new Accessory(name, price, quantity, date, branch);
    }

    private void validateInputFields() throws ValidationException {
        // Валидация названия
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            throw new ValidationException("Название аксессуара не может быть пустым");
        }
        if (!NAME_PATTERN.matcher(name).matches()) {
            throw new ValidationException("Название должно содержать от 2 до 50 символов (буквы, цифры, пробелы, дефисы)");
        }

        String branchName = branchField.getText().trim();
        if (branchName.isEmpty() || branchName.contains("|")) {
            throw new ValidationException("Укажите название филиала (без символа |)");
        }

        // Валидация цены
        try {
            double price = Double.parseDouble(priceField.getText().trim().replace(',', '.'));
            if (price < MIN_PRICE || price > MAX_PRICE) {
                throw new ValidationException(String.format("Цена должна быть от %.2f до %.2f", MIN_PRICE, MAX_PRICE));
            }
        } catch (NumberFormatException e) {
            throw new ValidationException("Цена должна быть числом");
        }

        // Валидация количества
        try {
            int quantity = Integer.parseInt(quantityField.getText());
            if (quantity < MIN_QUANTITY || quantity > MAX_QUANTITY) {
                throw new ValidationException(String.format("Количество должно быть от %d до %d", MIN_QUANTITY, MAX_QUANTITY));
            }
        } catch (NumberFormatException e) {
            throw new ValidationException("Количество должно быть целым числом");
        }

        // Валидация даты
        try {
            LocalDate date = LocalDate.parse(dateField.getText());
            if (date.isAfter(LocalDate.now())) {
                throw new ValidationException("Дата покупки не может быть в будущем");
            }
        } catch (DateTimeParseException e) {
            throw new ValidationException("Неверный формат даты. Используйте формат ГГГГ-ММ-ДД");
        }
    }

    private void clearForm() {
        nameField.clear();
        priceField.clear();
        quantityField.clear();
        dateField.clear();
        branchField.clear();
        selectedAccessory = null;
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(AlertType.ERROR);
        alert.setTitle(title);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showSuccess(String message) {
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle("Успех");
        alert.setContentText(message);
        alert.showAndWait();
    }

    private static class ValidationException extends Exception {
        public ValidationException(String message) {
            super(message);
        }
    }
}