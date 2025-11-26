package com.example.twoyou.data;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "orders")
public class OrderEntity {
    @PrimaryKey(autoGenerate = true) public long id;
    public String service;
    public String providerName;
    public int pricePerHour;
    public String status;     // Pending/Confirmed/Cancelled/Done
    public long createdAt;    // System.currentTimeMillis()
}
