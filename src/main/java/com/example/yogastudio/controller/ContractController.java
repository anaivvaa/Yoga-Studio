package com.example.yogastudio.controller;

import com.example.yogastudio.model.*;
import javafx.beans.binding.Bindings;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;

import java.time.LocalDate;
import java.util.List;

public class ContractController {
    @FXML private TableView<Contract> contractTable;
    @FXML private TableColumn<Contract, String> nameColumn;
    @FXML private TableColumn<Contract, String> serviceColumn;
    @FXML private TableColumn<Contract, LocalDate> startDateColumn;
    @FXML private TableColumn<Contract, LocalDate> endDateColumn;
    @FXML private TableColumn<Contract, String> paymentTypeColumn;
    @FXML private TableColumn<Contract, Boolean> paidColumn;
    @FXML private TableColumn<Contract, Double> totalCostColumn;

    @FXML private TextField searchField;
    @FXML private ComboBox<Contract.PaymentType> paymentTypeComboBox;
    @FXML private ComboBox<YogaService> serviceComboBox;
    @FXML private DatePicker startDatePicker;
    @FXML private DatePicker endDatePicker;
    @FXML private CheckBox paidCheckBox;
    @FXML private TextField totalCostField;
    @FXML private TextField nameField;

    private ObservableList<Contract> contractList;
    private FilteredList<Contract> filteredContracts;

    private List<Client> clients;
    private List<YogaService> services;

    @FXML
    public void initialize() {
        clients = FileManager.readClients();
        List<Trainer> trainers = FileManager.readTrainers();
        List<YogaBranch> branches = FileManager.readBranches();
        services = YogaServiceManager.readServices(trainers, branches);


        contractList = FXCollections.observableArrayList(ContractManager.readContracts(clients, services));
        filteredContracts = new FilteredList<>(contractList, p -> true);
        contractTable.setItems(filteredContracts);
        startDatePicker.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                if (!empty && date != null && date.isBefore(LocalDate.now())) {
                    setDisable(true);
                    setStyle("-fx-background-color: #EEEEEE;");
                }
            }
        });

        endDatePicker.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                if (!empty && date != null && date.isBefore(LocalDate.now())) {
                    setDisable(true);
                    setStyle("-fx-background-color: #EEEEEE;");
                }
            }
        });



        nameColumn.setCellValueFactory(data -> Bindings.createStringBinding(() -> data.getValue().getClient().getName()));
        serviceColumn.setCellValueFactory(data -> Bindings.createStringBinding(() -> data.getValue().getService().getName()));
        startDateColumn.setCellValueFactory(new PropertyValueFactory<>("startDate"));
        endDateColumn.setCellValueFactory(new PropertyValueFactory<>("endDate"));
        paymentTypeColumn.setCellValueFactory(data -> Bindings.createStringBinding(() -> data.getValue().getPaymentType().name()));
        paidColumn.setCellValueFactory(new PropertyValueFactory<>("paid"));
        totalCostColumn.setCellValueFactory(new PropertyValueFactory<>("totalCost"));

        paymentTypeComboBox.setItems(FXCollections.observableArrayList(Contract.PaymentType.values()));
        serviceComboBox.setItems(FXCollections.observableArrayList(services));
        serviceComboBox.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(YogaService item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getName());
            }
        });
        serviceComboBox.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(YogaService item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getName());
            }
        });

        contractTable.setOnMouseClicked(this::onContractSelected);

        searchField.textProperty().addListener((obs, oldText, newText) -> {
            String query = newText.toLowerCase().trim();
            filteredContracts.setPredicate(contract -> contract.getClient().getName().toLowerCase().contains(query));
        });
    }

    private void onContractSelected(MouseEvent event) {
        Contract selected = contractTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            nameField.setText(selected.getClient().getName());
            startDatePicker.setValue(selected.getStartDate());
            endDatePicker.setValue(selected.getEndDate());
            paymentTypeComboBox.setValue(selected.getPaymentType());
            paidCheckBox.setSelected(selected.isPaid());
            totalCostField.setText(String.valueOf(selected.getTotalCost()));
            serviceComboBox.setValue(selected.getService());
        }
    }

    @FXML
    private void addContract() {
        // клиент мог быть добавлен, пока окно договоров было открыто
        clients = FileManager.readClients();
        String name = nameField.getText();
        Client client = findClientByName(name);
        LocalDate start = startDatePicker.getValue();
        LocalDate end = endDatePicker.getValue();
        Contract.PaymentType paymentType = paymentTypeComboBox.getValue();
        YogaService service = serviceComboBox.getValue();
        boolean paid = paidCheckBox.isSelected();

        if (name == null || name.trim().isEmpty()) {
            showAlert("Имя клиента не может быть пустым.");
            return;
        }
        if (client == null) {
            showAlert("Клиент с таким именем не найден.");
            return;
        }
        if (start == null || end == null || end.isBefore(start)) {
            showAlert("Проверьте даты начала и окончания.");
            return;
        }
        if (paymentType == null || service == null) {
            showAlert("Выберите тип оплаты и услугу.");
            return;
        }
        if (start.equals(end) && paymentType != Contract.PaymentType.PER_SESSION) {
            showAlert("Контракт на один день может быть только с типом оплаты PER_SESSION.");
            return;
        }

        Contract contract = new Contract(client, service, start, end, paymentType);
        contract.setPaid(paid);
        ContractManager.addContract(contract);
        contractList.add(contract);
        clearFields();
        showInfo("Контракт успешно добавлен.");
    }


    @FXML
    private void deleteContract() {
        Contract selected = contractTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            boolean confirmed = showConfirmation("Вы действительно хотите удалить выбранный контракт?");
            if (confirmed) {
                ContractManager.deleteContract(selected);
                contractList.remove(selected);
                showInfo("Контракт удалён.");
            }
        } else {
            showAlert("Сначала выберите контракт.");
        }
    }

    @FXML
    private void editContract() {
        Contract old = contractTable.getSelectionModel().getSelectedItem();
        if (old == null) {
            showAlert("Сначала выберите контракт.");
            return;
        }

        clients = FileManager.readClients();
        Client client = findClientByName(nameField.getText());
        LocalDate start = startDatePicker.getValue();
        LocalDate end = endDatePicker.getValue();
        Contract.PaymentType paymentType = paymentTypeComboBox.getValue();
        YogaService service = serviceComboBox.getValue();
        boolean paid = paidCheckBox.isSelected();

        if (client == null || start == null || end == null || paymentType == null || service == null || end.isBefore(start)) {
            showAlert("Проверьте корректность всех данных.");
            return;
        }
        if (start.equals(end) && paymentType != Contract.PaymentType.PER_SESSION) {
            showAlert("Контракт на один день может быть только с типом оплаты PER_SESSION.");
            return;
        }

        Contract updated = new Contract(client, service, start, end, paymentType);
        updated.setPaid(paid);
        if (replaceContract(old, updated)) {
            showInfo("Контракт обновлён.");
        }
    }

    @FXML
    private void markAsPaid() {
        Contract selected = contractTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Сначала выберите контракт.");
            return;
        }
        if (selected.isPaid()) {
            showInfo("Контракт уже оплачен.");
            return;
        }
        Contract paidContract = new Contract(selected.getClient(), selected.getService(), selected.getStartDate(),
                selected.getEndDate(), selected.getPaymentType(), selected.getTotalCost(), true);
        if (replaceContract(selected, paidContract)) {
            showInfo("Контракт помечен как оплаченный.");
        }
    }

    @FXML
    private void calculateCost() {
        Contract selected = contractTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Сначала выберите контракт.");
            return;
        }
        LocalDate start = startDatePicker.getValue();
        LocalDate end = endDatePicker.getValue();
        YogaService service = serviceComboBox.getValue();
        Contract.PaymentType paymentType = paymentTypeComboBox.getValue();

        if (start == null || end == null || service == null || paymentType == null || end.isBefore(start)) {
            showAlert("Проверьте дату начала, окончания, услугу и тип оплаты.");
            return;
        }
        if (start.equals(end) && paymentType != Contract.PaymentType.PER_SESSION) {
            showAlert("Контракт на один день может быть только с типом оплаты PER_SESSION.");
            return;
        }

        // новый объект вместо поочерёдной смены дат: иначе перенос на более поздний период вызывал ошибку
        Contract recalculated = new Contract(selected.getClient(), service, start, end, paymentType);
        recalculated.setPaid(paidCheckBox.isSelected());
        if (replaceContract(selected, recalculated)) {
            totalCostField.setText(String.valueOf(recalculated.getTotalCost()));
        }
    }

    private boolean replaceContract(Contract old, Contract updated) {
        int index = contractList.indexOf(old);
        try {
            ContractManager.editContract(old, updated);
        } catch (IllegalStateException e) {
            showAlert(e.getMessage());
            return false;
        }
        contractList.set(index, updated);
        // при активном поиске отредактированная строка может скрыться
        if (filteredContracts.contains(updated)) {
            contractTable.getSelectionModel().select(updated);
        }
        return true;
    }


    private Client findClientByName(String name) {
        return clients.stream()
                .filter(c -> c.getName().equalsIgnoreCase(name.trim()))
                .findFirst()
                .orElse(null);
    }

    private void clearFields() {
        nameField.clear();
        startDatePicker.setValue(null);
        endDatePicker.setValue(null);
        paymentTypeComboBox.setValue(null);
        serviceComboBox.setValue(null);
        paidCheckBox.setSelected(false);
        totalCostField.clear();
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Внимание");
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showInfo(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Информация");
        alert.setContentText(message);
        alert.showAndWait();
    }

    private boolean showConfirmation(String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Подтверждение");
        alert.setContentText(message);
        return alert.showAndWait().filter(button -> button == ButtonType.OK).isPresent();
    }
}
