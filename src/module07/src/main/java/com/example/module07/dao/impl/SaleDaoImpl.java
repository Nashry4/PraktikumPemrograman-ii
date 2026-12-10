package com.example.module07.dao.impl;

import com.example.module07.config.DatabaseConnection;
import com.example.module07.dao.SaleDao;
import com.example.module07.model.Sale;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.sql.*;

public class SaleDaoImpl implements SaleDao {

    @Override
    public void addSale(Sale sale) {
        String query = "INSERT INTO sales (quantity, total_price, sale_date, customer_id, book_id) VALUES(?, ?, ?, ?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setInt(1, sale.getQuantity());
            statement.setDouble(2, sale.getTotalPrice());
            statement.setDate(3, Date.valueOf(sale.getDate()));
            statement.setInt(4, sale.getCustomerId());
            statement.setInt(5, sale.getBookId());

            statement.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public ObservableList<Sale> findAllSale() {
        ObservableList<Sale> list = FXCollections.observableArrayList();
        String query = "SELECT * FROM sales";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                list.add(new Sale(
                        resultSet.getInt("sale_id"),
                        resultSet.getInt("quantity"),
                        resultSet.getDouble("total_price"),
                        resultSet.getDate("sale_date").toLocalDate(),
                        resultSet.getInt("customer_id"),
                        resultSet.getInt("book_id")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public void updateSale(Sale sale) {
        String query = "UPDATE sales SET quantity = ?, total_price = ?, sale_date = ?, customer_id = ?, book_id = ? WHERE sale_id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setInt(1, sale.getQuantity());
            statement.setDouble(2, sale.getTotalPrice());
            statement.setDate(3, Date.valueOf(sale.getDate()));
            statement.setInt(4, sale.getCustomerId());
            statement.setInt(5, sale.getBookId());
            statement.setInt(6, sale.getSaleId());

            statement.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void deleteSale(int saleId) {
        String query = "DELETE FROM sales WHERE sale_id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setInt(1, saleId);
            statement.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
