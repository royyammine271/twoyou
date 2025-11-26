package com.example.twoyou.data;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "messages")
public class MessageEntity {
    @PrimaryKey(autoGenerate = true) public long id;
    public long orderId;
    public String sender; // "You" or provider name
    public String text;
    public long ts;
}
