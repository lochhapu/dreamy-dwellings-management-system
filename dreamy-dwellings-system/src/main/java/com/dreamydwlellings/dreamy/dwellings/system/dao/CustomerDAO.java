package com.dreamydwlellings.dreamy.dwellings.system.dao;

import com.dreamydwlellings.dreamy.dwellings.system.database.DatabaseConnection;
import com.dreamydwlellings.dreamy.dwellings.system.model.Customer;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class CustomerDAO {
    private static final Logger logger = Logger.getLogger(CustomerDAO.class.getName());
    
    public List<Customer> getAllCustomers() {
        List<Customer> customers = new ArrayList<>();
        String sql = "SELECT * FROM customers ORDER BY name";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                Customer customer = new Customer();
                customer.setCustomerId(rs.getInt("customer_id"));
                customer.setName(rs.getString("name"));
                customer.setPhone(rs.getString("phone"));
                customer.setEmail(rs.getString("email"));
                customers.add(customer);
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error retrieving all customers", e);
        }
        return customers;
    }
    
    public boolean addCustomer(Customer customer) {
        String sql = "INSERT INTO customers (name, phone, email) VALUES (?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, customer.getName());
            stmt.setString(2, customer.getPhone());
            stmt.setString(3, customer.getEmail());
            
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error adding customer", e);
            return false;
        }
    }
    
    public boolean updateCustomer(Customer customer) {
        String sql = "UPDATE customers SET name = ?, phone = ?, email = ? WHERE customer_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, customer.getName());
            stmt.setString(2, customer.getPhone());
            stmt.setString(3, customer.getEmail());
            stmt.setInt(4, customer.getCustomerId());
            
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error updating customer with ID: " + customer.getCustomerId(), e);
            return false;
        }
    }
    
    public boolean deleteCustomer(int customerId) {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false); // Start transaction

            // 1. First delete payments linked to this customer's orders
            String deleteOrderPaymentsSQL = "DELETE p FROM payments p " +
                                          "INNER JOIN orders o ON p.order_id = o.order_id " +
                                          "WHERE o.customer_id = ?";
            try (PreparedStatement stmt = conn.prepareStatement(deleteOrderPaymentsSQL)) {
                stmt.setInt(1, customerId);
                stmt.executeUpdate();
            }

            // 2. Delete payments linked to this customer's bookings
            String deleteBookingPaymentsSQL = "DELETE p FROM payments p " +
                                            "INNER JOIN bookings b ON p.booking_id = b.booking_id " +
                                            "WHERE b.customer_id = ?";
            try (PreparedStatement stmt = conn.prepareStatement(deleteBookingPaymentsSQL)) {
                stmt.setInt(1, customerId);
                stmt.executeUpdate();
            }

            // 3. Delete orders for this customer
            String deleteOrdersSQL = "DELETE FROM orders WHERE customer_id = ?";
            try (PreparedStatement stmt = conn.prepareStatement(deleteOrdersSQL)) {
                stmt.setInt(1, customerId);
                stmt.executeUpdate();
            }

            // 4. Delete bookings for this customer
            String deleteBookingsSQL = "DELETE FROM bookings WHERE customer_id = ?";
            try (PreparedStatement stmt = conn.prepareStatement(deleteBookingsSQL)) {
                stmt.setInt(1, customerId);
                stmt.executeUpdate();
            }

            // 5. Finally delete the customer
            String deleteCustomerSQL = "DELETE FROM customers WHERE customer_id = ?";
            try (PreparedStatement stmt = conn.prepareStatement(deleteCustomerSQL)) {
                stmt.setInt(1, customerId);
                int rowsAffected = stmt.executeUpdate();

                conn.commit(); // Commit transaction
                return rowsAffected > 0;
            }

        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback(); // Rollback on error
                } catch (SQLException ex) {
                    logger.log(Level.SEVERE, "Error rolling back transaction", ex);
                }
            }
            logger.log(Level.SEVERE, "Error deleting customer with ID: " + customerId, e);
            return false;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true); // Reset auto-commit
                    conn.close();
                } catch (SQLException e) {
                    logger.log(Level.SEVERE, "Error closing connection", e);
                }
            }
        }
    }
    
    public List<Customer> searchCustomers(String searchTerm) {
        List<Customer> customers = new ArrayList<>();
        String sql = "SELECT * FROM customers WHERE name LIKE ? OR phone LIKE ? OR email LIKE ? ORDER BY name";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            String likeTerm = "%" + searchTerm + "%";
            stmt.setString(1, likeTerm);
            stmt.setString(2, likeTerm);
            stmt.setString(3, likeTerm);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Customer customer = new Customer();
                    customer.setCustomerId(rs.getInt("customer_id"));
                    customer.setName(rs.getString("name"));
                    customer.setPhone(rs.getString("phone"));
                    customer.setEmail(rs.getString("email"));
                    customers.add(customer);
                }
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error searching customers with term: " + searchTerm, e);
        }
        return customers;
    }
    
    public Customer getCustomerById(int customerId) {
        String sql = "SELECT * FROM customers WHERE customer_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, customerId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Customer customer = new Customer();
                    customer.setCustomerId(rs.getInt("customer_id"));
                    customer.setName(rs.getString("name"));
                    customer.setPhone(rs.getString("phone"));
                    customer.setEmail(rs.getString("email"));
                    return customer;
                }
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error getting customer with ID: " + customerId, e);
        }
        return null;
    }
}