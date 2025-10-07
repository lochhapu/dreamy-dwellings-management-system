package com.dreamydwlellings.dreamy.dwellings.system.dao;

import com.dreamydwlellings.dreamy.dwellings.system.database.DatabaseConnection;
import com.dreamydwlellings.dreamy.dwellings.system.model.Payment;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class PaymentDAO {
    private static final Logger logger = Logger.getLogger(PaymentDAO.class.getName());
    
    public boolean addPayment(Payment payment) {
        String sql = "INSERT INTO payments (booking_id, order_id, amount, payment_type, date) VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            // Handle null values for booking_id and order_id
            if (payment.getBookingId() != null) {
                stmt.setInt(1, payment.getBookingId());
            } else {
                stmt.setNull(1, Types.INTEGER);
            }
            
            if (payment.getOrderId() != null) {
                stmt.setInt(2, payment.getOrderId());
            } else {
                stmt.setNull(2, Types.INTEGER);
            }
            
            stmt.setDouble(3, payment.getAmount());
            stmt.setString(4, payment.getPaymentType());
            stmt.setTimestamp(5, new Timestamp(System.currentTimeMillis()));
            
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error adding payment", e);
            return false;
        }
    }
    
    public List<Payment> getPaymentsByBooking(int bookingId) {
        List<Payment> payments = new ArrayList<>();
        String sql = "SELECT p.*, c.name as customer_name, r.room_number " +
                     "FROM payments p " +
                     "LEFT JOIN bookings b ON p.booking_id = b.booking_id " +
                     "LEFT JOIN customers c ON b.customer_id = c.customer_id " +
                     "LEFT JOIN rooms r ON b.room_id = r.room_id " +
                     "WHERE p.booking_id = ? " +
                     "ORDER BY p.date DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, bookingId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Payment payment = new Payment();
                    payment.setPaymentId(rs.getInt("payment_id"));
                    payment.setBookingId(rs.getInt("booking_id"));
                    payment.setOrderId(rs.getInt("order_id"));
                    payment.setAmount(rs.getDouble("amount"));
                    payment.setPaymentType(rs.getString("payment_type"));
                    payment.setDate(rs.getTimestamp("date"));
                    payment.setCustomerName(rs.getString("customer_name"));
                    payment.setRoomNumber(rs.getString("room_number"));
                    
                    payments.add(payment);
                }
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error retrieving payments for booking ID: " + bookingId, e);
        }
        return payments;
    }
    
    public double getTotalPaidForBooking(int bookingId) {
        String sql = "SELECT COALESCE(SUM(amount), 0) as total_paid FROM payments WHERE booking_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, bookingId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("total_paid");
                }
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error calculating total paid for booking ID: " + bookingId, e);
        }
        return 0.0;
    }
}