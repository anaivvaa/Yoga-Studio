package com.example.yogastudio.controller;

import com.example.yogastudio.model.Client;
import com.example.yogastudio.model.ContractManager;
import com.example.yogastudio.model.FileManager;
import com.example.yogastudio.model.YogaServiceManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class ClientController {

    @FXML private TextField nameField;
    @FXML private TextField addressField;
    @FXML private TextField emailField;
    @FXML private TextField phoneField;
    @FXML private TextField searchField;

    @FXML private TableView<Client> clientTable;
    @FXML private TableColumn<Client, String> nameColumn;
    @FXML private TableColumn<Client, String> addressColumn;
    @FXML private TableColumn<Client, String> phoneColumn;
    @FXML private TableColumn<Client, String> emailColumn;

    private ObservableList<Client> clientList;

    @FXML
    public void initialize() {
        nameColumn.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getName()));
        addressColumn.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getAddress()));
        phoneColumn.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getPhone()));
        emailColumn.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getEmail()));

        List<Client> clientsFromFile = FileManager.readClients();
        clientList = FXCollections.observableArrayList(clientsFromFile);
        clientTable.setItems(clientList);

        clientTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                fillFormWithClient(newSelection);
            }
        });

        clientTable.setPlaceholder(new Label("No clients found\n"));
    }

    private void fillFormWithClient(Client client) {
        nameField.setText(client.getName());
        addressField.setText(client.getAddress());
        emailField.setText(client.getEmail());
        phoneField.setText(client.getPhone());
    }

    @FXML
    private void onAdd() {
        try {
            Client newClient = validateClientForm();
            if (newClient == null) return;
            // проверяем по всему списку, а не только по результатам поиска
            boolean exists = FileManager.readClients().stream().anyMatch(c ->
                    c.getName().equalsIgnoreCase(newClient.getName()) &&
                            (c.getPhone().equals(newClient.getPhone()) || c.getEmail().equalsIgnoreCase(newClient.getEmail()))
            );
            if (exists) {
                showAlert("Duplicate client\n", "Please enter a valid email information");
                return;
            }

            FileManager.addClient(newClient);
            clientList.add(newClient);
            clearForm();
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "Failed to add client\n");
        }
    }

    @FXML
    private void onDelete() {
        Client selected = clientTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
            confirmAlert.setTitle("Подтверждение удаления");
            confirmAlert.setHeaderText(null);
            confirmAlert.setContentText("Вы уверены, что хотите удалить клиента " + selected.getName() + "?");

            if (confirmAlert.showAndWait().filter(b -> b == ButtonType.OK).isPresent()) {
                if (ContractManager.hasContractsForClient(selected.getName())
                        && FileManager.readClients().stream()
                        .filter(c -> c.getName().equals(selected.getName())).count() == 1) {
                    showAlert("Ошибка", "У клиента есть договоры. Сначала удалите их в разделе Contracts.");
                    return;
                }
                FileManager.deleteClient(selected);
                YogaServiceManager.renameParticipant(selected, null);
                clientList.remove(selected);
                clearForm();
                showInfo("Клиент удалён", "Клиент успешно удалён");
            }
        } else {
            showAlert("Ошибка", "Сначала выберите клиента");
        }
    }

    private void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML
    private void onEdit() {
        Client selected = clientTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Ошибка", "Сначала выберите клиента для редактирования");
            return;
        }

        try {
            Client updatedClient = validateClientForm();
            if (updatedClient == null) return;

            // поля даты рождения в форме нет, поэтому сохраняем прежнюю
            updatedClient.setBirthDate(selected.getBirthDate());

            boolean duplicate = FileManager.readClients().stream()
                    .filter(c -> !c.equals(selected))
                    .anyMatch(c ->
                            c.getName().equalsIgnoreCase(updatedClient.getName()) &&
                                    (c.getPhone().equals(updatedClient.getPhone()) || c.getEmail().equalsIgnoreCase(updatedClient.getEmail()))
                    );
            if (duplicate) {
                showAlert("Дубликат", "Клиент с такими данными уже существует");
                return;
            }

            if (selected.equals(updatedClient)) {
                showInfo("Без изменений", "Вы не внесли изменений в данные клиента");
                return;
            }
            FileManager.updateClient(selected, updatedClient);
            ContractManager.renameClient(selected.getName(), updatedClient.getName());
            YogaServiceManager.renameParticipant(selected, updatedClient);
            int index = clientList.indexOf(selected);
            clientList.set(index, updatedClient);
            clearForm();
            showInfo("Успех", "Данные клиента успешно обновлены");

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Ошибка", "Не удалось обновить данные клиента");
        }
    }

    @FXML
    private void onSearch() {
        String query = searchField.getText().toLowerCase();
        List<Client> allClients = FileManager.readClients();
        clientList.setAll(allClients.stream()
                .filter(c -> c.getName().toLowerCase().contains(query))
                .toList());
    }

    private void clearForm() {
        nameField.clear();
        addressField.clear();
        emailField.clear();
        phoneField.clear();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private Client validateClientForm() {
        String name = nameField.getText().trim();
        String address = addressField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();

        if (name.isEmpty() || address.isEmpty() || email.isEmpty() || phone.isEmpty()) {
            showAlert("Error", "All fields must be filled");
            return null;
        }

        if (!name.matches("[А-Яа-яЁёA-Za-z\\-\\s]{2,}")) {
            showAlert("Error", "Name must contain only letters");
            return null;
        }

        if (!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]{2,}$")) {
            showAlert("Error", "Please enter a valid email address");
            return null;
        }

        String phoneDigits = phone.replaceAll("[^0-9]", "");
        if (phoneDigits.length() < 10 || (!phone.startsWith("+7") && !phone.startsWith("8"))) {
            showAlert("Error", "Please enter a valid phone number");
            return null;
        }

        if (address.contains("|") || email.contains("|") || phone.contains("|")) {
            showAlert("Error", "The character | is not allowed");
            return null;
        }

        if (address.length() < 5) {
            showAlert("Error", "Please enter a valid address");
            return null;
        }

        Date birthDate;
        try {
            birthDate = new SimpleDateFormat("yyyy-MM-dd").parse("2000-01-01");
        } catch (Exception e) {
            showAlert("Error", "Failed to process birth date");
            return null;
        }

        return new Client(name, phone, email, address, birthDate);
    }
}