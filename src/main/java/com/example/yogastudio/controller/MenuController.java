package com.example.yogastudio.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.stage.Stage;

import java.io.IOException;

public class MenuController {

    @FXML
    private Button clientsButton;
    @FXML
    private Button trainersButton;
    @FXML
    private Button servicesButton;
    @FXML
    private Button contractsButton;
    @FXML
    private Button accessoriesButton;
    @FXML
    private Button reportsButton;
    @FXML
    private Button branchesButton;

    @FXML
    void initialize() {
        clientsButton.setOnAction(this::openClientsWindow);
        trainersButton.setOnAction(this::openTrainersWindow);
        servicesButton.setOnAction(this::openServicesWindow);
        contractsButton.setOnAction(this::openContractsWindow);
        accessoriesButton.setOnAction(this::openAccessoriesWindow);
        reportsButton.setOnAction(this::openReportsWindow);
        branchesButton.setOnAction(this::openBranchesWindow);
    }

    private void openWindow(String fxmlPath, String title) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.setTitle(title);
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void openClientsWindow(ActionEvent event) {
        openWindow("/com/example/yogastudio/client_view.fxml", "Clients");
    }
    @FXML
    private void openTrainersWindow(ActionEvent event) {
        openWindow("/com/example/yogastudio/trainer_view.fxml", "Trainers");
    }
    @FXML
    private void openServicesWindow(ActionEvent event) {
        openWindow("/com/example/yogastudio/service_view.fxml", "Services");
    }
    @FXML
    private void openContractsWindow(ActionEvent event) {
        openWindow("/com/example/yogastudio/contract_view.fxml", "Contracts");
    }
    @FXML
    private void openAccessoriesWindow(ActionEvent event) {
        openWindow("/com/example/yogastudio/accessories_view.fxml", "Accessories");
    }
    @FXML
    private void openReportsWindow(ActionEvent event) {
        openWindow("/com/example/yogastudio/raport.fxml", "Reports");
    }
    @FXML
    private void openBranchesWindow(ActionEvent event) {
        openWindow("/com/example/yogastudio/branch_view.fxml", "Branches");
    }
}
