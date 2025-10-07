package com.dreamydwlellings.dreamy.dwellings.system.dao;

import com.dreamydwlellings.dreamy.dwellings.system.database.DatabaseConnection;
import com.dreamydwlellings.dreamy.dwellings.system.model.RestaurantItem;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class RestaurantItemDAO {
    private static final Logger logger = Logger.getLogger(RestaurantItemDAO.class.getName());
    
    public List<RestaurantItem> getAllItems() {
        List<RestaurantItem> items = new ArrayList<>();
        String sql = "SELECT * FROM restaurant_items ORDER BY category, name";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                RestaurantItem item = new RestaurantItem();
                item.setItemId(rs.getInt("item_id"));
                item.setName(rs.getString("name"));
                item.setCategory(rs.getString("category"));
                item.setPrice(rs.getBigDecimal("price"));
                
                items.add(item);
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error retrieving all restaurant items", e);
        }
        return items;
    }
    
    public boolean addItem(RestaurantItem item) {
        String sql = "INSERT INTO restaurant_items (name, category, price) VALUES (?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, item.getName());
            stmt.setString(2, item.getCategory());
            stmt.setBigDecimal(3, item.getPrice());
            
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error adding restaurant item", e);
            return false;
        }
    }
    
    public boolean updateItem(RestaurantItem item) {
        String sql = "UPDATE restaurant_items SET name = ?, category = ?, price = ? WHERE item_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, item.getName());
            stmt.setString(2, item.getCategory());
            stmt.setBigDecimal(3, item.getPrice());
            stmt.setInt(4, item.getItemId());
            
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error updating restaurant item with ID: " + item.getItemId(), e);
            return false;
        }
    }
    
    public boolean deleteItem(int itemId) {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false); // Start transaction
            
            // First check if item is used in any orders
            String checkOrdersSQL = "SELECT COUNT(*) FROM orders WHERE item_id = ?";
            try (PreparedStatement checkStmt = conn.prepareStatement(checkOrdersSQL)) {
                checkStmt.setInt(1, itemId);
                ResultSet rs = checkStmt.executeQuery();
                if (rs.next() && rs.getInt(1) > 0) {
                    // If orders exist, we can't delete the item
                    return false;
                }
            }
            
            // Delete the item
            String deleteItemSQL = "DELETE FROM restaurant_items WHERE item_id = ?";
            try (PreparedStatement deleteStmt = conn.prepareStatement(deleteItemSQL)) {
                deleteStmt.setInt(1, itemId);
                int rowsAffected = deleteStmt.executeUpdate();
                
                conn.commit();
                return rowsAffected > 0;
            }
            
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    logger.log(Level.SEVERE, "Error rolling back transaction", ex);
                }
            }
            logger.log(Level.SEVERE, "Error deleting restaurant item with ID: " + itemId, e);
            return false;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    logger.log(Level.SEVERE, "Error closing connection", e);
                }
            }
        }
    }
    
    public List<RestaurantItem> searchItems(String searchTerm) {
        List<RestaurantItem> items = new ArrayList<>();
        String sql = "SELECT * FROM restaurant_items WHERE name LIKE ? OR category LIKE ? ORDER BY category, name";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            String likeTerm = "%" + searchTerm + "%";
            stmt.setString(1, likeTerm);
            stmt.setString(2, likeTerm);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    RestaurantItem item = new RestaurantItem();
                    item.setItemId(rs.getInt("item_id"));
                    item.setName(rs.getString("name"));
                    item.setCategory(rs.getString("category"));
                    item.setPrice(rs.getBigDecimal("price"));
                    
                    items.add(item);
                }
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error searching restaurant items with term: " + searchTerm, e);
        }
        return items;
    }
    
    public RestaurantItem getItemById(int itemId) {
        String sql = "SELECT * FROM restaurant_items WHERE item_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, itemId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    RestaurantItem item = new RestaurantItem();
                    item.setItemId(rs.getInt("item_id"));
                    item.setName(rs.getString("name"));
                    item.setCategory(rs.getString("category"));
                    item.setPrice(rs.getBigDecimal("price"));
                    return item;
                }
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error getting restaurant item with ID: " + itemId, e);
        }
        return null;
    }
}