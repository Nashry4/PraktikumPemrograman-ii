package com.example.module07.controller;

import com.example.module07.model.Sale;
import com.example.module07.service.SaleService;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

import java.time.LocalDate;


public class SaleController {
    @FXML private TextField quantityField;
    @FXML private TextField totalPriceField;
    @FXML private TextField dateField;
    @FXML private TextField customerIdField;
    @FXML private TextField bookIdField;

    @FXML private TableView<Sale> saleTable;
    @FXML private TableColumn<Sale, Integer> quantityColumn;
    @FXML private TableColumn<Sale, Double> totalPriceColumn;
    @FXML private TableColumn<Sale, LocalDate> dateColumn;
    @FXML private TableColumn<Sale, Integer> customerIdColumn;
    @FXML private TableColumn<Sale, Integer> bookIdColumn;

    private final SaleService saleService = new SaleService();

    @FXML public void initialize() {
        quantityColumn.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        totalPriceColumn.setCellValueFactory(new PropertyValueFactory<>("totalPrice"));
        dateColumn.setCellValueFactory(new PropertyValueFactory<>("date"));
        customerIdColumn.setCellValueFactory(new PropertyValueFactory<>("customerId"));
        bookIdColumn.setCellValueFactory(new PropertyValueFactory<>("bookId"));

        loadSales();

        saleTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSale, selectedSale) -> {
            if (selectedSale != null) {
                quantityField.setText(String.valueOf(selectedSale.getQuantity()));
                totalPriceField.setText(String.valueOf(selectedSale.getTotalPrice()));
                dateField.setText(selectedSale.getDate().toString());
                customerIdField.setText(String.valueOf(selectedSale.getCustomerId()));
                bookIdField.setText(String.valueOf(selectedSale.getBookId()));
            }
        });
    }

    private void loadSales() {
        saleTable.setItems(saleService.findAllSale());
    }

    private void clearFields() {
        quantityField.clear();
        totalPriceField.clear();
        dateField.clear();
        customerIdField.clear();
        bookIdField.clear();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML private void handleAddSale() {
        try {
            Sale sale = new Sale(0, Integer.parseInt(quantityField.getText()), Double.parseDouble(totalPriceField.getText()),
                    LocalDate.parse(dateField.getText()), Integer.parseInt(customerIdField.getText()),Integer.parseInt(bookIdField.getText()));
            saleService.addSale(sale);
            loadSales();
            clearFields();
        } catch (IllegalArgumentException e) {
            showAlert("Validation Error", e.getMessage());
        }
    }

    @FXML private void handleEditSale() {
        Sale selected = saleTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Selection Error", "Please select a sale from the table to edit.");
            return;
        }
        try {
            selected.setQuantity(Integer.parseInt(quantityField.getText()));
            selected.setTotalPrice(Double.parseDouble(totalPriceField.getText()));
            selected.setDate(LocalDate.parse(dateField.getText()));
            selected.setCustomerId(Integer.parseInt(customerIdField.getText()));
            selected.setBookId(Integer.parseInt(bookIdField.getText()));

            saleService.updateSale(selected);
            loadSales();
            clearFields();
        } catch (IllegalArgumentException e) {
            showAlert("Validation Error", e.getMessage());
        }
    }

    @FXML private void handleDeleteSale() {
        Sale selected = saleTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Selection Error", "Please select a sale from the table to delete");
            return;
        }
        saleService.deleteSale(selected.getSaleId());
        loadSales();
        clearFields();
    }
}
