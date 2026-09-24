package com.example.yogastudio.controller;

import com.example.yogastudio.model.*;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.collections.*;
import javafx.scene.control.Alert.AlertType;

import java.util.*;
import java.util.stream.Collectors;

public class RaportController {

    // Константы для валидации
    private static final double MIN_CURRENCY_AMOUNT = 0.01;
    private static final double MAX_CURRENCY_AMOUNT = 1000000.0;
    private static final double MDL_TO_EUR_RATE = 0.051;

    @FXML
    private TableView<CityIncome> incomeTable;
    @FXML
    private TableColumn<CityIncome, String> cityColumn;
    @FXML
    private TableColumn<CityIncome, Double> incomeColumn;

    @FXML
    private TableView<Accessory> accessoryTable;
    @FXML
    private TableColumn<Accessory, String> accessoryNameColumn;
    @FXML
    private TableColumn<Accessory, Integer> quantityColumn;
    @FXML
    private TableColumn<Accessory, Double> unitPriceColumn;
    @FXML
    private TableColumn<Accessory, Double> totalColumn;


    @FXML
    private TableView<LocationPopularity> locationTable;
    @FXML
    private TableColumn<LocationPopularity, String> locationColumn;
    @FXML
    private TableColumn<LocationPopularity, Integer> serviceCountColumn;
    @FXML
    private TableColumn<LocationPopularity, Integer> clientCountColumn;

    @FXML
    private TextField fromCurrencyField;
    @FXML
    private TextField toCurrencyField;

    private List<Client> allClients;
    private List<Trainer> allTrainers;
    private List<YogaBranch> allBranches;
    private List<YogaService> allServices;
    private List<Contract> allContracts;

    @FXML
    public void initialize() {
        allClients = FileManager.readClients();
        allBranches = FileManager.readBranches();
        allTrainers = FileManager.readTrainers();
        allServices = YogaServiceManager.readServices(allTrainers, allBranches);
        allContracts = ContractManager.readContracts(allClients, allServices);
        allContracts = ContractManager.readContracts(allClients, allServices);

        for (Contract c : allContracts) {
            c.setService(c.getService());
        }

        cityColumn.setCellValueFactory(new PropertyValueFactory<>("city"));
        incomeColumn.setCellValueFactory(new PropertyValueFactory<>("totalIncome"));

        accessoryNameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        quantityColumn.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        unitPriceColumn.setCellValueFactory(new PropertyValueFactory<>("price"));
        totalColumn.setCellValueFactory(cellData ->
                new ReadOnlyObjectWrapper<>(cellData.getValue().getTotalCost()));

        locationColumn.setCellValueFactory(new PropertyValueFactory<>("location"));
        serviceCountColumn.setCellValueFactory(new PropertyValueFactory<>("serviceCount"));
        clientCountColumn.setCellValueFactory(new PropertyValueFactory<>("clientCount"));
    }

    @FXML
    public void incomeByCityButton() {
        Map<String, Double> incomeByCity = new HashMap<>();

        for (Contract contract : allContracts) {
            String city = contract.getService().getBranch().getCity();
            double cost = contract.getTotalCost();
            incomeByCity.merge(city, cost, Double::sum);//суммирует значения для одинаковых городоа
        }

        List<CityIncome> rows = incomeByCity.entrySet().stream()//поток пар значений
                .map(e -> new CityIncome(e.getKey(), e.getValue()))
                .collect(Collectors.toList());

        incomeTable.setItems(FXCollections.observableArrayList(rows));
    }

    @FXML
    public void fillAccessories() {
        List<Accessory> accessories = FileManager.readAccessories();
        accessoryTable.setItems(FXCollections.observableArrayList(accessories));
    }


    @FXML
    public void popularLocationsButton() {
        Map<String, Integer> serviceCountByLocation = new HashMap<>();
        Map<String, Set<String>> clientsByLocation = new HashMap<>();

        for (YogaService service : allServices) {
            String location = service.getLocation();
            serviceCountByLocation.merge(location, 1, Integer::sum);//Увеличиваем счетчик для этой локации
        }

        for (Contract contract : allContracts) {
            String location = contract.getService().getLocation();
            clientsByLocation
                    .computeIfAbsent(location, k -> new HashSet<>())
                    .add(contract.getClient().getName());
        }

        List<LocationPopularity> rows = serviceCountByLocation.entrySet().stream()//поток пар локация-количество занятий
                .map(e -> new LocationPopularity(
                        e.getKey(),
                        e.getValue(),
                        clientsByLocation.getOrDefault(e.getKey(), Collections.emptySet()).size()))
                .sorted(Comparator.comparingInt(LocationPopularity::getClientCount).reversed())
                .collect(Collectors.toList());

        locationTable.setItems(FXCollections.observableArrayList(rows));
    }

    @FXML
    public void convertButtonHandler() {
        try {
            String input = fromCurrencyField.getText().trim();
            if (input.isEmpty()) {
                toCurrencyField.setText("Введите сумму");
                return;
            }
            double mdlAmount = Double.parseDouble(input);
            if (mdlAmount < 0) {
                toCurrencyField.setText("Сумма не может быть отрицательной");
                showAlert("Ошибка конвертации", "Пожалуйста, введите положительное число");
                return;
            }
            if (mdlAmount < MIN_CURRENCY_AMOUNT) {
                toCurrencyField.setText(String.format("Минимум %.2f MDL", MIN_CURRENCY_AMOUNT));
                return;
            }
            if (mdlAmount > MAX_CURRENCY_AMOUNT) {
                toCurrencyField.setText(String.format("Максимум %.2f MDL", MAX_CURRENCY_AMOUNT));
                return;
            }
            double euroAmount = mdlAmount * MDL_TO_EUR_RATE;
            toCurrencyField.setText(String.format("%.2f EUR", euroAmount));

        } catch (NumberFormatException e) {
            toCurrencyField.setText("Некорректная сумма");
            showAlert("Ошибка конвертации", "Пожалуйста, введите числовое значение");
        }
    }
    private void showAlert(String title, String message) {
        Alert alert = new Alert(AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
















        public static class LocationPopularity {
            private String location;
            private int serviceCount;
            private int clientCount;

            public LocationPopularity(String location, int serviceCount, int clientCount) {
                this.location = location;
                this.serviceCount = serviceCount;
                this.clientCount = clientCount;
            }

            public String getLocation() { return location; }
            public int getServiceCount() { return serviceCount; }
            public int getClientCount() { return clientCount; }
        }

        public static class CityIncome {
            private String city;
            private double totalIncome;

            public CityIncome(String city, double totalIncome) {
                this.city = city;
                this.totalIncome = totalIncome;
            }

            public String getCity() { return city; }
            public double getTotalIncome() { return totalIncome; }
        }
    }

