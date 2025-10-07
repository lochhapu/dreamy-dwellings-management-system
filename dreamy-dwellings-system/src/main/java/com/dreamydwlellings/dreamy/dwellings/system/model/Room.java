package com.dreamydwlellings.dreamy.dwellings.system.model;

/**
 * Room Model class
 */
public class Room {
    private int roomId;
    private String roomNumber;
    private String roomType;
    private double price;
    private String status;
    private int floorNumber;
    private int capacity;

    // Default constructor
    public Room() {
    }

    // Constructor with all fields except roomId (for insertion)
    public Room(String roomNumber, String roomType, double price, String status, int floorNumber, int capacity) {
        this.roomNumber = roomNumber;
        this.roomType = roomType;
        this.price = price;
        this.status = status;
        this.floorNumber = floorNumber;
        this.capacity = capacity;
    }

    // Constructor with all fields (for retrieval)
    public Room(int roomId, String roomNumber, String roomType, double price, String status, int floorNumber, int capacity) {
        this.roomId = roomId;
        this.roomNumber = roomNumber;
        this.roomType = roomType;
        this.price = price;
        this.status = status;
        this.floorNumber = floorNumber;
        this.capacity = capacity;
    }

    // Getters and Setters
    public int getRoomId() {
        return roomId;
    }

    public void setRoomId(int roomId) {
        this.roomId = roomId;
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public void setRoomNumber(String roomNumber) {
        this.roomNumber = roomNumber;
    }

    public String getRoomType() {
        return roomType;
    }

    public void setRoomType(String roomType) {
        this.roomType = roomType;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getFloorNumber() {
        return floorNumber;
    }

    public void setFloorNumber(int floorNumber) {
        this.floorNumber = floorNumber;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    @Override
    public String toString() {
        return "Room{" +
                "roomId=" + roomId +
                ", roomNumber='" + roomNumber + '\'' +
                ", roomType='" + roomType + '\'' +
                ", price=" + price +
                ", status='" + status + '\'' +
                ", floorNumber=" + floorNumber +
                ", capacity=" + capacity +
                '}';
    }
}