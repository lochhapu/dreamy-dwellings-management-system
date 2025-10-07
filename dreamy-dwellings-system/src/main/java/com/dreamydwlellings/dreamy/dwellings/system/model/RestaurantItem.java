package com.dreamydwlellings.dreamy.dwellings.system.model;

import java.math.BigDecimal;

public class RestaurantItem {
    private int itemId;
    private String name;
    private String category;
    private BigDecimal price;

    public RestaurantItem() {}

    public RestaurantItem(int itemId, String name, String category, BigDecimal price) {
        this.itemId = itemId;
        this.name = name;
        this.category = category;
        this.price = price;
    }

    // Getters and Setters
    public int getItemId() { return itemId; }
    public void setItemId(int itemId) { this.itemId = itemId; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
}