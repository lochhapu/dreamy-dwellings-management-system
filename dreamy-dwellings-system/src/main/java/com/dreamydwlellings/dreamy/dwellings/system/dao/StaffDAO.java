package com.dreamydwlellings.dreamy.dwellings.system.dao;

import com.dreamydwlellings.dreamy.dwellings.system.database.DatabaseConnection;
import com.dreamydwlellings.dreamy.dwellings.system.model.Staff;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Data Access Object for Staff operations
 */
public class StaffDAO {
    
    private static final Logger logger = Logger.getLogger(StaffDAO.class.getName());
    
    /**
     * Authenticate staff member with username and password
     * @param username Staff username
     * @param password Staff password
     * @return Staff object if authentication successful, null otherwise
     */
    public Staff authenticateStaff(String username, String password) {
        Staff staff = null;
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        String query = "SELECT * FROM staff WHERE username = ? AND password = ? AND status = 'active'";
        
        try {
            conn = DatabaseConnection.getConnection();
            
            if (conn == null) {
                logger.log(Level.SEVERE, "Failed to get database connection");
                return null;
            }
            
            pstmt = conn.prepareStatement(query);
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                staff = new Staff();
                staff.setStaffId(rs.getInt("staff_id"));
                staff.setName(rs.getString("name"));
                staff.setUsername(rs.getString("username"));
                staff.setRole(rs.getString("role"));
                staff.setEmail(rs.getString("email"));
                staff.setPhone(rs.getString("phone"));
                staff.setStatus(rs.getString("status"));
                
                logger.log(Level.INFO, "Staff authenticated successfully: " + username);
            } else {
                logger.log(Level.WARNING, "Authentication failed for username: " + username);
            }
            
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error during staff authentication", e);
        } finally {
            // Close resources
            try {
                if (rs != null) rs.close();
                if (pstmt != null) pstmt.close();
                if (conn != null) DatabaseConnection.closeConnection(conn);
            } catch (SQLException e) {
                logger.log(Level.SEVERE, "Error closing database resources", e);
            }
        }
        
        return staff;
    }
    
    /**
     * Get staff by ID
     * @param staffId Staff ID
     * @return Staff object if found, null otherwise
     */
    public Staff getStaffById(int staffId) {
        Staff staff = null;
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        String query = "SELECT * FROM staff WHERE staff_id = ?";
        
        try {
            conn = DatabaseConnection.getConnection();
            pstmt = conn.prepareStatement(query);
            pstmt.setInt(1, staffId);
            
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                staff = new Staff();
                staff.setStaffId(rs.getInt("staff_id"));
                staff.setName(rs.getString("name"));
                staff.setUsername(rs.getString("username"));
                staff.setRole(rs.getString("role"));
                staff.setEmail(rs.getString("email"));
                staff.setPhone(rs.getString("phone"));
                staff.setStatus(rs.getString("status"));
            }
            
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error getting staff by ID", e);
        } finally {
            try {
                if (rs != null) rs.close();
                if (pstmt != null) pstmt.close();
                if (conn != null) DatabaseConnection.closeConnection(conn);
            } catch (SQLException e) {
                logger.log(Level.SEVERE, "Error closing database resources", e);
            }
        }
        
        return staff;
    }
    
    /**
     * Get all staff members
     * @return List of all staff
     */
    public java.util.List<Staff> getAllStaff() {
        java.util.List<Staff> staffList = new java.util.ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        String query = "SELECT * FROM staff ORDER BY staff_id DESC";
        
        try {
            conn = DatabaseConnection.getConnection();
            pstmt = conn.prepareStatement(query);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Staff staff = new Staff();
                staff.setStaffId(rs.getInt("staff_id"));
                staff.setName(rs.getString("name"));
                staff.setUsername(rs.getString("username"));
                staff.setRole(rs.getString("role"));
                staff.setEmail(rs.getString("email"));
                staff.setPhone(rs.getString("phone"));
                staff.setStatus(rs.getString("status"));
                staffList.add(staff);
            }
            
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error getting all staff", e);
        } finally {
            try {
                if (rs != null) rs.close();
                if (pstmt != null) pstmt.close();
                if (conn != null) DatabaseConnection.closeConnection(conn);
            } catch (SQLException e) {
                logger.log(Level.SEVERE, "Error closing database resources", e);
            }
        }
        
        return staffList;
    }
    
    /**
     * Add new staff member
     * @param staff Staff object to add
     * @return true if successful
     */
    public boolean addStaff(Staff staff) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        String query = "INSERT INTO staff (name, username, password, role, email, phone, status) VALUES (?, ?, ?, ?, ?, ?, 'active')";
        
        try {
            conn = DatabaseConnection.getConnection();
            pstmt = conn.prepareStatement(query);
            pstmt.setString(1, staff.getName());
            pstmt.setString(2, staff.getUsername());
            pstmt.setString(3, staff.getPassword());
            pstmt.setString(4, staff.getRole());
            pstmt.setString(5, staff.getEmail());
            pstmt.setString(6, staff.getPhone());
            
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected > 0) {
                logger.log(Level.INFO, "Staff added successfully: " + staff.getUsername());
                return true;
            }
            
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error adding staff", e);
        } finally {
            try {
                if (pstmt != null) pstmt.close();
                if (conn != null) DatabaseConnection.closeConnection(conn);
            } catch (SQLException e) {
                logger.log(Level.SEVERE, "Error closing database resources", e);
            }
        }
        
        return false;
    }
    
    /**
     * Update existing staff member
     * @param staff Staff object with updated data
     * @return true if successful
     */
    public boolean updateStaff(Staff staff) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        String query = "UPDATE staff SET name = ?, username = ?, password = ?, role = ?, email = ?, phone = ?, status = ? WHERE staff_id = ?";
        
        try {
            conn = DatabaseConnection.getConnection();
            pstmt = conn.prepareStatement(query);
            pstmt.setString(1, staff.getName());
            pstmt.setString(2, staff.getUsername());
            pstmt.setString(3, staff.getPassword());
            pstmt.setString(4, staff.getRole());
            pstmt.setString(5, staff.getEmail());
            pstmt.setString(6, staff.getPhone());
            pstmt.setString(7, staff.getStatus());
            pstmt.setInt(8, staff.getStaffId());
            
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected > 0) {
                logger.log(Level.INFO, "Staff updated successfully: " + staff.getStaffId());
                return true;
            }
            
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error updating staff", e);
        } finally {
            try {
                if (pstmt != null) pstmt.close();
                if (conn != null) DatabaseConnection.closeConnection(conn);
            } catch (SQLException e) {
                logger.log(Level.SEVERE, "Error closing database resources", e);
            }
        }
        
        return false;
    }
    
    /**
     * Delete staff member
     * @param staffId Staff ID to delete
     * @return true if successful
     */
    public boolean deleteStaff(int staffId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        String query = "DELETE FROM staff WHERE staff_id = ?";
        
        try {
            conn = DatabaseConnection.getConnection();
            pstmt = conn.prepareStatement(query);
            pstmt.setInt(1, staffId);
            
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected > 0) {
                logger.log(Level.INFO, "Staff deleted successfully: " + staffId);
                return true;
            }
            
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error deleting staff", e);
        } finally {
            try {
                if (pstmt != null) pstmt.close();
                if (conn != null) DatabaseConnection.closeConnection(conn);
            } catch (SQLException e) {
                logger.log(Level.SEVERE, "Error closing database resources", e);
            }
        }
        
        return false;
    }
    
    /**
     * Search staff by name or username
     * @param searchTerm Search term
     * @return List of matching staff
     */
    public java.util.List<Staff> searchStaff(String searchTerm) {
        java.util.List<Staff> staffList = new java.util.ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        String query = "SELECT * FROM staff WHERE name LIKE ? OR username LIKE ? ORDER BY staff_id DESC";
        
        try {
            conn = DatabaseConnection.getConnection();
            pstmt = conn.prepareStatement(query);
            String searchPattern = "%" + searchTerm + "%";
            pstmt.setString(1, searchPattern);
            pstmt.setString(2, searchPattern);
            
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Staff staff = new Staff();
                staff.setStaffId(rs.getInt("staff_id"));
                staff.setName(rs.getString("name"));
                staff.setUsername(rs.getString("username"));
                staff.setRole(rs.getString("role"));
                staff.setEmail(rs.getString("email"));
                staff.setPhone(rs.getString("phone"));
                staff.setStatus(rs.getString("status"));
                staffList.add(staff);
            }
            
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error searching staff", e);
        } finally {
            try {
                if (rs != null) rs.close();
                if (pstmt != null) pstmt.close();
                if (conn != null) DatabaseConnection.closeConnection(conn);
            } catch (SQLException e) {
                logger.log(Level.SEVERE, "Error closing database resources", e);
            }
        }
        
        return staffList;
    }
}