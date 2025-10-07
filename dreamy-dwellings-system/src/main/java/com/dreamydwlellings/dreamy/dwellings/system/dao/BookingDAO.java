package com.dreamydwlellings.dreamy.dwellings.system.dao;

import com.dreamydwlellings.dreamy.dwellings.system.database.DatabaseConnection;
import com.dreamydwlellings.dreamy.dwellings.system.model.Booking;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Data Access Object for Booking operations
 */
public class BookingDAO {
    
    private static final Logger logger = Logger.getLogger(BookingDAO.class.getName());
    
    /**
     * Get all bookings with customer and room details
     * @return List of all bookings
     */
    public List<Booking> getAllBookings() {
        List<Booking> bookings = new ArrayList<>();
        String query = "SELECT b.booking_id, b.customer_id, c.name as customer_name, " +
                       "b.room_id, r.room_number, b.check_in, b.check_out, " +
                       "b.total_amount, b.status " +
                       "FROM bookings b " +
                       "JOIN customers c ON b.customer_id = c.customer_id " +
                       "JOIN rooms r ON b.room_id = r.room_id " +
                       "ORDER BY b.check_in DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            while (rs.next()) {
                Booking booking = extractBookingFromResultSet(rs);
                bookings.add(booking);
            }
            logger.log(Level.INFO, "Retrieved {0} bookings from database", bookings.size());
            
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error retrieving bookings", e);
        }
        
        return bookings;
    }
    
    /**
     * Get booking by ID
     * @param bookingId Booking ID
     * @return Booking object or null if not found
     */
    public Booking getBookingById(int bookingId) {
        String query = "SELECT b.booking_id, b.customer_id, c.name as customer_name, " +
                       "b.room_id, r.room_number, b.check_in, b.check_out, " +
                       "b.total_amount, b.status " +
                       "FROM bookings b " +
                       "JOIN customers c ON b.customer_id = c.customer_id " +
                       "JOIN rooms r ON b.room_id = r.room_id " +
                       "WHERE b.booking_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setInt(1, bookingId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return extractBookingFromResultSet(rs);
                }
            }
            
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error retrieving booking by ID", e);
        }
        
        return null;
    }
    
    /**
     * Search bookings by customer name, room number, or status
     * @param searchTerm Search term
     * @return List of matching bookings
     */
    public List<Booking> searchBookings(String searchTerm) {
        List<Booking> bookings = new ArrayList<>();
        String query = "SELECT b.booking_id, b.customer_id, c.name as customer_name, " +
                       "b.room_id, r.room_number, b.check_in, b.check_out, " +
                       "b.total_amount, b.status " +
                       "FROM bookings b " +
                       "JOIN customers c ON b.customer_id = c.customer_id " +
                       "JOIN rooms r ON b.room_id = r.room_id " +
                       "WHERE c.name LIKE ? OR r.room_number LIKE ? OR b.status LIKE ? " +
                       "ORDER BY b.check_in DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            String searchPattern = "%" + searchTerm + "%";
            pstmt.setString(1, searchPattern);
            pstmt.setString(2, searchPattern);
            pstmt.setString(3, searchPattern);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Booking booking = extractBookingFromResultSet(rs);
                    bookings.add(booking);
                }
            }
            
            logger.log(Level.INFO, "Found {0} bookings matching search term", bookings.size());
            
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error searching bookings", e);
        }
        
        return bookings;
    }
    
    /**
     * Delete booking from database (Admin function)
     * Also updates room status back to available
     * @param bookingId Booking ID to delete
     * @return true if successful
     */
    public boolean deleteBooking(int bookingId) {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false); // Start transaction

            // First, check if there are any payments linked to this booking
            String checkPaymentsSQL = "SELECT COUNT(*) FROM payments WHERE booking_id = ?";
            try (PreparedStatement checkStmt = conn.prepareStatement(checkPaymentsSQL)) {
                checkStmt.setInt(1, bookingId);
                ResultSet rs = checkStmt.executeQuery();
                if (rs.next() && rs.getInt(1) > 0) {
                    // If payments exist, delete them first
                    String deletePaymentsSQL = "DELETE FROM payments WHERE booking_id = ?";
                    try (PreparedStatement deletePaymentsStmt = conn.prepareStatement(deletePaymentsSQL)) {
                        deletePaymentsStmt.setInt(1, bookingId);
                        deletePaymentsStmt.executeUpdate();
                    }
                }
            }

            // Get the room_id before deleting the booking so we can update room status
            String getRoomIdSQL = "SELECT room_id FROM bookings WHERE booking_id = ?";
            int roomId = -1;
            try (PreparedStatement getRoomStmt = conn.prepareStatement(getRoomIdSQL)) {
                getRoomStmt.setInt(1, bookingId);
                ResultSet rs = getRoomStmt.executeQuery();
                if (rs.next()) {
                    roomId = rs.getInt("room_id");
                }
            }

            // Now delete the booking
            String deleteBookingSQL = "DELETE FROM bookings WHERE booking_id = ?";
            try (PreparedStatement deleteBookingStmt = conn.prepareStatement(deleteBookingSQL)) {
                deleteBookingStmt.setInt(1, bookingId);
                int rowsAffected = deleteBookingStmt.executeUpdate();

                if (rowsAffected > 0 && roomId != -1) {
                    // Update room status back to 'available'
                    String updateRoomSQL = "UPDATE rooms SET status = 'available' WHERE room_id = ?";
                    try (PreparedStatement updateRoomStmt = conn.prepareStatement(updateRoomSQL)) {
                        updateRoomStmt.setInt(1, roomId);
                        updateRoomStmt.executeUpdate();
                    }
                }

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
            logger.log(Level.SEVERE, "Error deleting booking with ID: " + bookingId, e);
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
    
    /**
     * Get bookings by status
     * @param status Status to filter by (active, cancelled, completed)
     * @return List of bookings with specified status
     */
    public List<Booking> getBookingsByStatus(String status) {
        List<Booking> bookings = new ArrayList<>();
        String query = "SELECT b.booking_id, b.customer_id, c.name as customer_name, " +
                       "b.room_id, r.room_number, b.check_in, b.check_out, " +
                       "b.total_amount, b.status " +
                       "FROM bookings b " +
                       "JOIN customers c ON b.customer_id = c.customer_id " +
                       "JOIN rooms r ON b.room_id = r.room_id " +
                       "WHERE b.status = ? " +
                       "ORDER BY b.check_in DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, status);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Booking booking = extractBookingFromResultSet(rs);
                    bookings.add(booking);
                }
            }
            
            logger.log(Level.INFO, "Retrieved {0} bookings with status: {1}", 
                      new Object[]{bookings.size(), status});
            
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error retrieving bookings by status", e);
        }
        
        return bookings;
    }
    
    /**
     * Extract Booking object from ResultSet
     * @param rs ResultSet
     * @return Booking object
     * @throws SQLException if error occurs
     */
    private Booking extractBookingFromResultSet(ResultSet rs) throws SQLException {
        return new Booking(
            rs.getInt("booking_id"),
            rs.getInt("customer_id"),
            rs.getString("customer_name"),
            rs.getInt("room_id"),
            rs.getString("room_number"),
            rs.getDate("check_in"),
            rs.getDate("check_out"),
            rs.getDouble("total_amount"),
            rs.getString("status")
        );
    }
}