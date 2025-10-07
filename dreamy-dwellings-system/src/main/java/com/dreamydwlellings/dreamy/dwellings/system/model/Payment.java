package com.dreamydwlellings.dreamy.dwellings.system.model;

import java.sql.Timestamp;

public class Payment {
    private int paymentId;
    private Integer bookingId; // Can be null
    private Integer orderId; // Can be null
    private double amount;
    private String paymentType;
    private Timestamp date;

    // For display purposes
    private String customerName;
    private String roomNumber;

    public Payment() {}

    public Payment(int paymentId, Integer bookingId, Integer orderId, double amount, String paymentType, Timestamp date) {
        this.paymentId = paymentId;
        this.bookingId = bookingId;
        this.orderId = orderId;
        this.amount = amount;
        this.paymentType = paymentType;
        this.date = date;
    }

    // Getters and Setters
    public int getPaymentId() { return paymentId; }
    public void setPaymentId(int paymentId) { this.paymentId = paymentId; }
    
    public Integer getBookingId() { return bookingId; }
    public void setBookingId(Integer bookingId) { this.bookingId = bookingId; }
    
    public Integer getOrderId() { return orderId; }
    public void setOrderId(Integer orderId) { this.orderId = orderId; }
    
    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }
    
    public String getPaymentType() { return paymentType; }
    public void setPaymentType(String paymentType) { this.paymentType = paymentType; }
    
    public Timestamp getDate() { return date; }
    public void setDate(Timestamp date) { this.date = date; }
    
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    
    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }
}