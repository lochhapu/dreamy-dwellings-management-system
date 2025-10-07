package com.dreamydwlellings.dreamy.dwellings.system.dao;

import com.dreamydwlellings.dreamy.dwellings.system.database.DatabaseConnection;
import com.dreamydwlellings.dreamy.dwellings.system.model.Order;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class OrderDAO {
    private static final Logger logger = Logger.getLogger(OrderDAO.class.getName());
    
    public List<Order> getAllOrders() {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT o.order_id, o.customer_id, o.item_id, o.quantity, o.total, o.order_status, " +
                     "c.name as customer_name, ri.name as item_name, ri.category as item_category " +
                     "FROM orders o " +
                     "LEFT JOIN customers c ON o.customer_id = c.customer_id " +
                     "LEFT JOIN restaurant_items ri ON o.item_id = ri.item_id " +
                     "ORDER BY o.order_id DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                Order order = new Order();
                order.setOrderId(rs.getInt("order_id"));
                order.setCustomerId(rs.getInt("customer_id"));
                order.setItemId(rs.getInt("item_id"));
                order.setQuantity(rs.getInt("quantity"));
                order.setTotal(rs.getBigDecimal("total"));
                order.setOrderStatus(rs.getString("order_status"));
                order.setCustomerName(rs.getString("customer_name"));
                order.setItemName(rs.getString("item_name"));
                order.setItemCategory(rs.getString("item_category"));
                
                orders.add(order);
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error retrieving all orders", e);
        }
        return orders;
    }
    
public boolean deleteOrder(int orderId) {
    Connection conn = null;
    try {
        conn = DatabaseConnection.getConnection();
        conn.setAutoCommit(false); // Start transaction
        
        // First, check if there are any payments linked to this order
        String checkPaymentsSQL = "SELECT COUNT(*) FROM payments WHERE order_id = ?";
        try (PreparedStatement checkStmt = conn.prepareStatement(checkPaymentsSQL)) {
            checkStmt.setInt(1, orderId);
            ResultSet rs = checkStmt.executeQuery();
            if (rs.next() && rs.getInt(1) > 0) {
                // If payments exist, delete them first
                String deletePaymentsSQL = "DELETE FROM payments WHERE order_id = ?";
                try (PreparedStatement deletePaymentsStmt = conn.prepareStatement(deletePaymentsSQL)) {
                    deletePaymentsStmt.setInt(1, orderId);
                    deletePaymentsStmt.executeUpdate();
                }
            }
        }
        
        // Now delete the order
        String deleteOrderSQL = "DELETE FROM orders WHERE order_id = ?";
        try (PreparedStatement deleteOrderStmt = conn.prepareStatement(deleteOrderSQL)) {
            deleteOrderStmt.setInt(1, orderId);
            int rowsAffected = deleteOrderStmt.executeUpdate();
            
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
        logger.log(Level.SEVERE, "Error deleting order with ID: " + orderId, e);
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
    
    public List<Order> searchOrders(String searchTerm) {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT o.order_id, o.customer_id, o.item_id, o.quantity, o.total, o.order_status, " +
                     "c.name as customer_name, ri.name as item_name, ri.category as item_category " +
                     "FROM orders o " +
                     "LEFT JOIN customers c ON o.customer_id = c.customer_id " +
                     "LEFT JOIN restaurant_items ri ON o.item_id = ri.item_id " +
                     "WHERE c.name LIKE ? OR ri.name LIKE ? OR o.order_status LIKE ? " +
                     "ORDER BY o.order_id DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            String likeTerm = "%" + searchTerm + "%";
            stmt.setString(1, likeTerm);
            stmt.setString(2, likeTerm);
            stmt.setString(3, likeTerm);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Order order = new Order();
                    order.setOrderId(rs.getInt("order_id"));
                    order.setCustomerId(rs.getInt("customer_id"));
                    order.setItemId(rs.getInt("item_id"));
                    order.setQuantity(rs.getInt("quantity"));
                    order.setTotal(rs.getBigDecimal("total"));
                    order.setOrderStatus(rs.getString("order_status"));
                    order.setCustomerName(rs.getString("customer_name"));
                    order.setItemName(rs.getString("item_name"));
                    order.setItemCategory(rs.getString("item_category"));
                    
                    orders.add(order);
                }
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error searching orders with term: " + searchTerm, e);
        }
        return orders;
    }
}