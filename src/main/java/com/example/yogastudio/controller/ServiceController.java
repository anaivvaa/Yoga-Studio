package com.example.yogastudio.controller;

import com.example.yogastudio.model.*;
import javafx.beans.property.*;
import javafx.collections.*;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

public class ServiceController {

    @FXML private TableView<YogaService> serviceTable;
    @FXML private TableColumn<YogaService, String> nameColumn;
    @FXML private TableColumn<YogaService, String> typeColumn;
    @FXML private TableColumn<YogaService, String> locationColumn;
    @FXML private TableColumn<YogaService, Double> priceColumn;
    @FXML private TableColumn<YogaService, String> trainerColumn;
    @FXML private TableColumn<YogaService, Integer> maxParticipantsColumn;
    @FXML private TableColumn<YogaService, String> dateTimeColumn;
    @FXML private TableColumn<YogaService, Double> durationColumn;
    @FXML private TableColumn<YogaService, String> branchColumn;


    @FXML private TextField nameField;
    @FXML private TextField locationField;
    @FXML private TextField priceField;
    @FXML private TextField searchField;
    @FXML private DatePicker datePicker;
    @FXML private ComboBox<YogaService.YogaType> typeComboBox;
    @FXML private ComboBox<Trainer> trainerComboBox;
    @FXML private ComboBox<YogaBranch> branchComboBox;
    @FXML private ComboBox<String> timeComboBox;
    @FXML private TextField maxParticipantsField;
    @FXML private TextField durationField;


    @FXML private ComboBox<Client> clientComboBox;
    @FXML private Button unenrollClientButton;


    @FXML private Button addButton;
    @FXML private Button editButton;
    @FXML private Button deleteButton;
    @FXML private Button availableSpotsButton;
    @FXML private Button availableTrainersButton;
    @FXML private Button enrollClientButton;

    private ObservableList<YogaService> serviceList;
    private ObservableList<Client> clientList;
    private FilteredList<YogaService> filteredList;
    private List<Trainer> trainerList;
    private List<YogaBranch> branchList;

    @FXML
    public void initialize() {

        trainerList = FileManager.readTrainers();
        branchList = FileManager.readBranches();
        clientList = FXCollections.observableArrayList(FileManager.readClients());

        typeComboBox.setItems(FXCollections.observableArrayList(YogaService.YogaType.values()));
        trainerComboBox.setItems(FXCollections.observableArrayList(trainerList));
        branchComboBox.setItems(FXCollections.observableArrayList(branchList));
        clientComboBox.setItems(clientList);

        ObservableList<String> times = FXCollections.observableArrayList();
        for (int hour = 7; hour < 22; hour++) {
            times.add(String.format("%02d:00", hour));
            times.add(String.format("%02d:30", hour));
        }
        timeComboBox.setItems(times);


        setupTable();


        serviceList = FXCollections.observableArrayList(
                YogaServiceManager.readServices(trainerList, branchList)
        );

        filteredList = new FilteredList<>(serviceList, p -> true);
        searchField.textProperty().addListener((obs, oldVal, newVal) -> {
            filteredList.setPredicate(service -> {
                if (newVal == null || newVal.isEmpty()) return true;
                return service.getName().toLowerCase().contains(newVal.toLowerCase());
            });
        });


        serviceTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                populateForm(newSelection);
            }
        });

        serviceTable.setItems(filteredList);
    }

    private void setupTable() {
        nameColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getName()));
        typeColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getType().toString()));
        locationColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getLocation()));
        priceColumn.setCellValueFactory(data -> new SimpleDoubleProperty(data.getValue().getPricePerHour()).asObject());
        trainerColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTrainer().getName()));
        maxParticipantsColumn.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().getMaxParticipants()).asObject());
        dateTimeColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDateTime().toString()));
        durationColumn.setCellValueFactory(data -> new SimpleDoubleProperty(data.getValue().getDurationInHours()).asObject());
        branchColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getBranch().getName()));
    }

    @FXML
    private void handleAdd() {
        YogaService service = createServiceFromForm();
        if (service == null) return;
        if (isDuplicate(service, null)) {
            showAlert("Ошибка", "Такое занятие уже есть: то же название, время и филиал");
            return;
        }
        YogaServiceManager.addService(service);
        serviceList.add(service);
        clearForm();
        showAlert("Успех", "Услуга успешно добавлена");
    }

    @FXML
    private void handleEdit() {
        YogaService selected = serviceTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Ошибка", "Выберите услугу для редактирования");
            return;
        }
        YogaService updated = createServiceFromForm();
        if (updated == null) return;
        if (isDuplicate(updated, selected)) {
            showAlert("Ошибка", "Такое занятие уже есть: то же название, время и филиал");
            return;
        }
        if (selected.getParticipants().size() > updated.getMaxParticipants()) {
            showAlert("Ошибка", "Уже записано клиентов: " + selected.getParticipants().size()
                    + ". Мест не может быть меньше.");
            return;
        }
        updated.getParticipants().addAll(selected.getParticipants());
        try {
            YogaServiceManager.editService(selected, updated);
        } catch (IllegalStateException e) {
            showAlert("Ошибка", e.getMessage());
            return;
        }
        if (!hasOtherServiceNamed(selected)) {
            ContractManager.renameService(selected.getName(), updated.getName());
        }
        serviceList.set(indexOf(selected), updated);
        clearForm();
        showAlert("Успех", "Услуга успешно обновлена");
    }

    @FXML
    private void handleDelete() {
        YogaService selected = serviceTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Ошибка", "Выберите услугу для удаления");
            return;
        }
        if (!hasOtherServiceNamed(selected) && ContractManager.hasContractsForService(selected.getName())) {
            showAlert("Ошибка", "На эту услугу есть договоры. Сначала удалите их в разделе Contracts.");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Удалить выбранную услугу?", ButtonType.YES, ButtonType.NO);
        confirm.setTitle("Подтверждение удаления");
        confirm.setHeaderText(null);
        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.YES) {
                YogaServiceManager.deleteService(selected);
                serviceList.remove(indexOf(selected));
                clearForm();
                showAlert("Успех", "Услуга успешно удалена");
            }
        });
    }

    // equals у YogaService не различает филиалы, поэтому ищем именно этот объект
    private int indexOf(YogaService service) {
        for (int i = 0; i < serviceList.size(); i++) {
            if (serviceList.get(i) == service) return i;
        }
        return -1;
    }

    private boolean hasOtherServiceNamed(YogaService service) {
        return serviceList.stream()
                .anyMatch(s -> s != service && s.getName().equals(service.getName()));
    }

    private boolean isDuplicate(YogaService service, YogaService ignore) {
        return serviceList.stream().anyMatch(s -> s != ignore
                && s.getName().equals(service.getName())
                && s.getDateTime().equals(service.getDateTime())
                && s.getBranch().getName().equals(service.getBranch().getName()));
    }

    @FXML
    private void handleEnrollClient() {
        try {
            YogaService selectedService = serviceTable.getSelectionModel().getSelectedItem();
            Client selectedClient = clientComboBox.getSelectionModel().getSelectedItem();

            if (selectedService == null || selectedClient == null) {
                showAlert("Ошибка", "Выберите услугу и клиента");
                return;
            }

            LocalDate serviceDate = selectedService.getDateTime().toLocalDate();

            if (selectedService.getParticipants().contains(selectedClient)) {
                showAlert("Информация", "Клиент уже записан на это занятие");
                return;
            }

            if (selectedService.getParticipants().size() >= selectedService.getMaxParticipants()) {
                showAlert("Ошибка", "Нет свободных мест");
                return;
            }

            if (!hasValidContract(selectedClient, selectedService, serviceDate)) {
                showAlert("Ошибка", "Нет действующего абонемента или разовой оплаты");
                return;
            }

            if (isClientBooked(selectedClient, selectedService.getDateTime(),
                    selectedService.getDurationInHours())) {
                showAlert("Ошибка", "Клиент уже записан на другое занятие в это время");
                return;
            }

            selectedService.getParticipants().add(selectedClient);
            YogaServiceManager.updateService(selectedService);
            showAlert("Успех", "Клиент " + selectedClient.getName() +
                    " успешно записан на " + selectedService.getName());

        } catch (Exception e) {
            showAlert("Ошибка", "Произошла ошибка: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleUnenrollClient() {
        try {
            YogaService selectedService = serviceTable.getSelectionModel().getSelectedItem();
            Client selectedClient = clientComboBox.getSelectionModel().getSelectedItem();

            if (selectedService == null || selectedClient == null) {
                showAlert("Ошибка", "Выберите услугу и клиента");
                return;
            }


            if (!selectedService.getParticipants().contains(selectedClient)) {
                showAlert("Информация", "Клиент не записан на это занятие");
                return;
            }

            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                    "Отменить запись клиента " + selectedClient.getName() + " на занятие " + selectedService.getName() + "?",
                    ButtonType.YES, ButtonType.NO);
            confirm.showAndWait().ifPresent(response -> {
                if (response == ButtonType.YES) {
                    selectedService.getParticipants().remove(selectedClient);
                    YogaServiceManager.updateService(selectedService);
                    showAlert("Успех", "Запись клиента отменена");
                }
            });
        } catch (Exception e) {
            showAlert("Ошибка", "Произошла ошибка: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private boolean hasValidContract(Client client, YogaService service, LocalDate date) {
        List<Contract> allContracts = ContractManager.readContracts(
                FileManager.readClients(),
                YogaServiceManager.readServices(trainerList, branchList)
        );
        return allContracts.stream()
                .filter(c -> c.getClient().getName().equals(client.getName()))
                .filter(c -> c.isPaid())
                .filter(c -> !date.isBefore(c.getStartDate()) && !date.isAfter(c.getEndDate()))
                .anyMatch(c -> {
                    if (c.getPaymentType() == Contract.PaymentType.SUBSCRIPTION) {
                        // Для абонемента проверяем тип йоги
                        return c.getService().getType() == service.getType();
                    } else {
                        // Для разового посещения проверяем точное совпадение услуги
                        return c.getService().getName().equals(service.getName());
                    }
                });
    }

    private boolean isClientBooked(Client client, LocalDateTime newDateTime, double newDuration) {
        return serviceList.stream()
                .filter(s -> s.getParticipants().contains(client))
                .anyMatch(s -> {
                    LocalDateTime existingDateTime = s.getDateTime();
                    double existingDuration = s.getDurationInHours();
                    return isTimeOverlapping(existingDateTime, existingDuration, newDateTime, newDuration);
                });
    }

    private boolean isTimeOverlapping(LocalDateTime start1, double duration1,
                                      LocalDateTime start2, double duration2) {
        LocalDateTime end1 = start1.plusMinutes((long)(duration1 * 60));
        LocalDateTime end2 = start2.plusMinutes((long)(duration2 * 60));
        return start1.isBefore(end2) && end1.isAfter(start2);
    }

    @FXML
    private void handleAvailableTrainers() {
        LocalDate selectedDate = datePicker.getValue();
        YogaService.YogaType selectedType = typeComboBox.getValue();

        if (selectedDate == null || selectedType == null) {
            showAlert("Ошибка", "Выберите дату и тип йоги");
            return;
        }

        // занятые в этот день берём из расписания
        List<Trainer> available = trainerList.stream()
                .filter(t -> t.getSpecialization() == selectedType)
                .filter(t -> serviceList.stream().noneMatch(s ->
                        s.getTrainer().getName().equals(t.getName())
                                && s.getDateTime().toLocalDate().equals(selectedDate)))
                .collect(Collectors.toList());

        if (available.isEmpty()) {
            showAlert("Информация", "Нет свободных тренеров на выбранную дату");
        } else {
            String list = available.stream()
                    .map(Trainer::getName)
                    .collect(Collectors.joining("\n"));
            showAlert("Доступные тренеры", list);
        }
    }

    @FXML
    private void handleAvailableSpots() {
        YogaService selected = serviceTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Ошибка", "Выберите услугу из таблицы");
            return;
        }

        int available = selected.getMaxParticipants() - selected.getParticipants().size();
        showAlert("Свободные места", "Доступно мест: " + available + " из " + selected.getMaxParticipants());
    }

    /** Возвращает null и показывает причину, если форма заполнена неверно. */
    private YogaService createServiceFromForm() {
        String name = nameField.getText().trim();
        String location = locationField.getText().trim();
        YogaService.YogaType type = typeComboBox.getValue();
        Trainer trainer = trainerComboBox.getValue();
        YogaBranch branch = branchComboBox.getValue();
        LocalDate date = datePicker.getValue();
        String time = timeComboBox.getValue();

        if (name.isEmpty() || location.isEmpty() || type == null || trainer == null
                || branch == null || date == null || time == null) {
            showAlert("Ошибка", "Заполните все поля: название, адрес, тип, тренер, филиал, дата и время");
            return null;
        }
        if (name.contains("|") || location.contains("|")) {
            showAlert("Ошибка", "Символ | использовать нельзя");
            return null;
        }
        if (trainer.getSpecialization() != type) {
            showAlert("Ошибка", "Выбранный тренер не специализируется на " + type);
            return null;
        }

        double price;
        double duration;
        int maxParticipants;
        try {
            price = Double.parseDouble(priceField.getText().trim().replace(',', '.'));
            duration = Double.parseDouble(durationField.getText().trim().replace(',', '.'));
            maxParticipants = Integer.parseInt(maxParticipantsField.getText().trim());
        } catch (NumberFormatException e) {
            showAlert("Ошибка", "Цена и длительность должны быть числами, количество мест — целым числом");
            return null;
        }
        if (!(price > 0) || !(duration > 0) || maxParticipants < 1) {
            showAlert("Ошибка", "Цена, длительность и количество мест должны быть больше нуля");
            return null;
        }

        return new YogaService(name, type, location, price, trainer, maxParticipants,
                LocalDateTime.of(date, LocalTime.parse(time)), branch, duration);
    }

    private void populateForm(YogaService service) {
        nameField.setText(service.getName());
        typeComboBox.setValue(service.getType());
        locationField.setText(service.getLocation());
        priceField.setText(String.valueOf(service.getPricePerHour()));
        trainerComboBox.setValue(service.getTrainer());
        maxParticipantsField.setText(String.valueOf(service.getMaxParticipants()));
        datePicker.setValue(service.getDateTime().toLocalDate());
        timeComboBox.setValue(service.getDateTime().toLocalTime().toString());
        branchComboBox.setValue(service.getBranch());
        durationField.setText(String.valueOf(service.getDurationInHours()));
    }

    private void clearForm() {
        nameField.clear();
        locationField.clear();
        priceField.clear();
        maxParticipantsField.clear();
        durationField.clear();
        typeComboBox.setValue(null);
        trainerComboBox.setValue(null);
        branchComboBox.setValue(null);
        datePicker.setValue(null);
        timeComboBox.setValue(null);
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}