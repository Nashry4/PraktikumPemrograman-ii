package com.example.module07.dao;

import javafx.collections.ObservableList;
import com.example.module07.model.Customer;

public interface CustomerDao {
    void addCustomer(Customer customer);
    ObservableList<Customer> findAllCustomer();
    void updateCustomer(Customer customer);
    void deleteCustomer(int customerId);
}
