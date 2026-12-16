package com.example.yogastudio.controller;

import com.example.yogastudio.model.*;
import javafx.beans.binding.Bindings;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.Alert.AlertType;
import java.util.regex.Pattern;

public class TrainerController {

    private static final Pattern PHONE_PATTERN = Pattern.compile("^\\+?[0-9\\s-]{10,15}$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");
    private static final Pattern NAME_PATTERN = Pattern.compile("^[\\p{L} .'-]+$");
    private static final double MIN_RATE = 5.0;
    private static final double MAX_RATE = 10000.0;

    @FXML private TableView<Trainer> trainerTable;
    @FXML private TableColumn<Trainer, String> nameColumn;
    @FXML private TableColumn<Trainer, String> phoneColumn;
    @FXML private TableColumn<Trainer, String> emailColumn;
    @FXML private TableColumn<Trainer, String> specializationColumn;
    @FXML private TableColumn<Trainer, Double> rateColumn;

    @FXML private TextField nameField, phoneField, emailField, rateField, searchField;
    @FXML private ComboBox<YogaService.YogaType> specializationComboBox;
    @FXML private Button addButton, editButton, deleteButton;

    private ObservableList<Trainer> trainerList;
    private FilteredList<Trainer> filteredList;

    @FXML
    public void initialize() {
        setupTableColumns();
        setupSpecializationComboBox();
        loadTrainers();
        setupSearch();
        setupSelectionListener();
    }

    private void setupTableColumns() {
        nameColumn.setCellValueFactory(data -> Bindings.createStringBinding(data.getValue()::getName));
        phoneColumn.setCellValueFactory(data -> Bindings.createStringBinding(data.getValue()::getPhone));
        emailColumn.setCellValueFactory(data -> Bindings.createStringBinding(data.getValue()::getEmail));
        specializationColumn.setCellValueFactory(data ->
                Bindings.createStringBinding(() -> data.getValue().getSpecialization().name()));
        rateColumn.setCellValueFactory(data -> Bindings.createObjectBinding(() -> data.getValue().getRatePerHour()));
    }

    private void setupSpecializationComboBox() {
        specializationComboBox.setItems(FXCollections.observableArrayList(YogaService.YogaType.values()));
        specializationComboBox.setButtonCell(new ListCell<>() {
            @Override protected void updateItem(YogaService.YogaType item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.toString());
            }
        });
    }

    private void loadTrainers() {
        trainerList = FXCollections.observableArrayList(FileManager.readTrainers());
        filteredList = new FilteredList<>(trainerList, p -> true);
        trainerTable.setItems(filteredList);
    }

    private void setupSearch() {
        searchField.textProperty().addListener((obs, oldVal, newVal) -> {
            filteredList.setPredicate(trainer ->
                    trainer.getName().toLowerCase().contains(newVal.toLowerCase()) ||
                            trainer.getPhone().contains(newVal) ||
                            trainer.getEmail().toLowerCase().contains(newVal.toLowerCase()));
        });
    }

    private void setupSelectionListener() {
        trainerTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                fillFields(newSel);
                setButtonsDisabled(false);
            } else {
                clearFields();
                setButtonsDisabled(true);
            }
        });
    }

    private void fillFields(Trainer trainer) {
        nameField.setText(trainer.getName());
        phoneField.setText(trainer.getPhone());
        emailField.setText(trainer.getEmail());
        specializationComboBox.setValue(trainer.getSpecialization());
        rateField.setText(String.valueOf(trainer.getRatePerHour()));
    }

    private void setButtonsDisabled(boolean disabled) {
        editButton.setDisable(disabled);
        deleteButton.setDisable(disabled);
    }

    @FXML
    private void addTrainer() {
        try {
            Trainer newTrainer = validateAndCreateTrainer();

            if (trainerList.contains(newTrainer)) {
                throw new DuplicateTrainerException("Такой тренер уже существует в системе.");
            }

            FileManager.addTrainer(newTrainer);
            trainerList.add(newTrainer);
            clearFields();
            showSuccess("Тренер добавлен", "Тренер успешно добавлен в систему!");
        } catch (ValidationException | DuplicateTrainerException e) {
            showAlert("Ошибка", e.getMessage());
        } catch (Exception e) {
            showAlert("Ошибка", "Не удалось добавить тренера: " + e.getMessage());
        }
    }


    @FXML
    private void editTrainer() {
        Trainer selected = trainerTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Ошибка", "Сначала выберите тренера для редактирования.");
            return;
        }

        try {
            Trainer updatedTrainer = validateAndCreateTrainer();
            boolean duplicate = trainerList.stream()
                    .anyMatch(t -> t != selected && t.equals(updatedTrainer));
            if (duplicate) {
                throw new DuplicateTrainerException("Такой тренер уже существует в системе.");
            }
            if (!FileManager.editTrainer(selected, updatedTrainer)) {
                throw new IllegalStateException("Тренер не найден в файле. Откройте окно заново.");
            }
            YogaServiceManager.renameTrainer(selected.getName(), updatedTrainer.getName());
            trainerList.set(trainerList.indexOf(selected), updatedTrainer);
            showSuccess("Изменения сохранены", "Данные тренера успешно обновлены!");
        } catch (ValidationException e) {
            showAlert("Ошибка валидации", e.getMessage());
        } catch (Exception e) {
            showAlert("Ошибка", "Не удалось обновить данные: " + e.getMessage());
        }
    }

    @FXML
    private void deleteTrainer() {
        Trainer selected = trainerTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Ошибка", "Сначала выберите тренера для удаления.");
            return;
        }

        Alert confirmation = new Alert(AlertType.CONFIRMATION);
        confirmation.setTitle("Подтверждение удаления");
        confirmation.setHeaderText("Удаление тренера");
        confirmation.setContentText("Вы уверены, что хотите удалить тренера " + selected.getName() + "?");

        confirmation.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    FileManager.removeTrainer(selected);
                    trainerList.remove(selected);
                    showSuccess("Тренер удален", "Тренер " + selected.getName() + " успешно удален из системы.");
                } catch (Exception e) {
                    showAlert("Ошибка", "Не удалось удалить тренера: " + e.getMessage());
                }
            }
        });
    }

    private Trainer validateAndCreateTrainer() throws ValidationException {
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            throw new ValidationException("Имя тренера не может быть пустым.");
        }
        if (!NAME_PATTERN.matcher(name).matches()) {
            throw new ValidationException("Имя содержит недопустимые символы.");
        }

        String phone = phoneField.getText().trim();
        if (phone.isEmpty()) {
            throw new ValidationException("Телефон не может быть пустым.");
        }
        if (!PHONE_PATTERN.matcher(phone).matches()) {
            throw new ValidationException("Неверный формат телефона. Пример: +7 123 456-78-90");
        }

        String email = emailField.getText().trim();
        if (email.isEmpty()) {
            throw new ValidationException("Email не может быть пустым.");
        }
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            throw new ValidationException("Неверный формат email. Пример: example@domain.com");
        }

        YogaService.YogaType specialization = specializationComboBox.getValue();
        if (specialization == null) {
            throw new ValidationException("Необходимо выбрать специализацию.");
        }
        double rate;
        try {
            rate = Double.parseDouble(rateField.getText().trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new ValidationException("Ставка должна быть числом.");
        }
        if (rate < MIN_RATE || rate > MAX_RATE) {
            throw new ValidationException(String.format("Ставка должна быть между %.2f и %.2f", MIN_RATE, MAX_RATE));
        }

        return new Trainer(name, phone, email, specialization, rate);
    }

    private void clearFields() {
        nameField.clear();
        phoneField.clear();
        emailField.clear();
        rateField.clear();
        specializationComboBox.setValue(null);
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showSuccess(String title, String message) {
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private static class ValidationException extends Exception {
        public ValidationException(String message) {
            super(message);
        }
    }
}