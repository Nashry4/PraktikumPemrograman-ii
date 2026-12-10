package com.example.module07.controller;

import com.example.module07.model.Sale;
import com.example.module07.model.Book;
import com.example.module07.model.Customer;
import com.example.module07.service.SaleService;
import com.example.module07.service.BookService;
import com.example.module07.service.CustomerService;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.DatePicker;
import javafx.scene.control.ComboBox;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.util.StringConverter;

import java.time.LocalDate;

public class SaleController {

    @FXML private TextField quantityField;
    @FXML private TextField totalPriceField;
    @FXML private DatePicker datePicker;

    @FXML private ComboBox<Customer> customerComboBox;
    @FXML private ComboBox<Book> bookComboBox;

    @FXML private TableView<Sale> saleTable;
    @FXML private TableColumn<Sale, Integer> quantityColumn;
    @FXML private TableColumn<Sale, Double> totalPriceColumn;
    @FXML private TableColumn<Sale, LocalDate> dateColumn;
    @FXML private TableColumn<Sale, Integer> customerIdColumn;
    @FXML private TableColumn<Sale, Integer> bookIdColumn;

    private final SaleService saleService = new SaleService();
    private final BookService bookService = new BookService();
    private final CustomerService customerService = new CustomerService();

    @FXML
    public void initialize() {

        quantityColumn.setCellValueFactory(
                new PropertyValueFactory<>("quantity"));
        totalPriceColumn.setCellValueFactory(
                new PropertyValueFactory<>("totalPrice"));
        dateColumn.setCellValueFactory(
                new PropertyValueFactory<>("date"));
        customerIdColumn.setCellValueFactory(
                new PropertyValueFactory<>("customerId"));
        bookIdColumn.setCellValueFactory(
                new PropertyValueFactory<>("bookId"));

        customerComboBox.setConverter(new StringConverter<Customer>() {
            @Override
            public String toString(Customer customer) {
                return customer == null ? "" : customer.getName();
            }

            @Override
            public Customer fromString(String string) {
                return null;
            }
        });

        // Menampilkan judul buku pada ComboBox
        bookComboBox.setConverter(new StringConverter<Book>() {
            @Override
            public String toString(Book book) {
                return book == null ? "" : book.getTitle();
            }

            @Override
            public Book fromString(String string) {
                return null;
            }
        });

        loadCustomers();
        loadBooks();
        loadSales();

        quantityField.textProperty().addListener(
                (obs, oldValue, newValue) -> calculateTotalPrice());

        bookComboBox.valueProperty().addListener(
                (obs, oldValue, newValue) -> calculateTotalPrice());

        saleTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSale, selectedSale) -> {

                    if (selectedSale != null) {

                        quantityField.setText(
                                String.valueOf(selectedSale.getQuantity()));

                        datePicker.setValue(selectedSale.getDate());

                        customerComboBox.getSelectionModel().select(
                                customerComboBox.getItems().stream()
                                        .filter(c -> c.getCustomerId()
                                                == selectedSale.getCustomerId())
                                        .findFirst()
                                        .orElse(null));

                        bookComboBox.getSelectionModel().select(
                                bookComboBox.getItems().stream()
                                        .filter(b -> b.getBookId()
                                                == selectedSale.getBookId())
                                        .findFirst()
                                        .orElse(null));

                        calculateTotalPrice();
                    }
                });
    }

    private void loadCustomers() {
        customerComboBox.setItems(customerService.findAllCustomer());
    }

    private void loadBooks() {
        bookComboBox.setItems(bookService.findAllBook());
    }

    private void loadSales() {
        saleTable.setItems(saleService.findAllSale());
    }

    private void calculateTotalPrice() {

        Book selectedBook = bookComboBox.getValue();
        String quantityText = quantityField.getText();

        if (selectedBook == null || quantityText == null
                || quantityText.isBlank()) {
            totalPriceField.clear();
            return;
        }

        try {
            int quantity = Integer.parseInt(quantityText);

            if (quantity <= 0) {
                totalPriceField.clear();
                return;
            }

            double totalPrice = selectedBook.getPrice() * quantity;

            totalPriceField.setText(String.valueOf(totalPrice));

        } catch (NumberFormatException e) {
            totalPriceField.clear();
        }
    }

    private void clearFields() {
        quantityField.clear();
        totalPriceField.clear();
        datePicker.setValue(null);
        customerComboBox.getSelectionModel().clearSelection();
        bookComboBox.getSelectionModel().clearSelection();
        saleTable.getSelectionModel().clearSelection();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML
    private void handleAddSale() {
        try {

            if (customerComboBox.getValue() == null
                    || bookComboBox.getValue() == null
                    || datePicker.getValue() == null) {
                showAlert("Validation Error",
                        "Please select a customer, book, and date.");
                return;
            }

            int quantity = Integer.parseInt(quantityField.getText());

            Customer selectedCustomer = customerComboBox.getValue();
            Book selectedBook = bookComboBox.getValue();

            double totalPrice =
                    selectedBook.getPrice() * quantity;

            Sale sale = new Sale(
                    0,
                    quantity,
                    totalPrice,
                    datePicker.getValue(),
                    selectedCustomer.getCustomerId(),
                    selectedBook.getBookId()
            );

            saleService.addSale(sale);

            loadSales();
            clearFields();

        } catch (IllegalArgumentException e) {
            showAlert("Validation Error", e.getMessage());
        }
    }

    @FXML
    private void handleEditSale() {

        Sale selected = saleTable.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showAlert("Selection Error",
                    "Please select a sale from the table to edit.");
            return;
        }

        try {

            if (customerComboBox.getValue() == null
                    || bookComboBox.getValue() == null
                    || datePicker.getValue() == null) {
                showAlert("Validation Error",
                        "Please select a customer, book, and date.");
                return;
            }

            int quantity = Integer.parseInt(quantityField.getText());

            Book selectedBook = bookComboBox.getValue();
            Customer selectedCustomer = customerComboBox.getValue();

            double totalPrice = selectedBook.getPrice() * quantity;

            selected.setQuantity(quantity);
            selected.setTotalPrice(totalPrice);
            selected.setDate(datePicker.getValue());
            selected.setCustomerId(selectedCustomer.getCustomerId());
            selected.setBookId(selectedBook.getBookId());

            saleService.updateSale(selected);

            loadSales();
            clearFields();

        } catch (IllegalArgumentException e) {
            showAlert("Validation Error", e.getMessage());
        }
    }

    @FXML
    private void handleDeleteSale() {

        Sale selected = saleTable.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showAlert("Selection Error",
                    "Please select a sale from the table to delete.");
            return;
        }

        saleService.deleteSale(selected.getSaleId());

        loadSales();
        clearFields();
    }
}