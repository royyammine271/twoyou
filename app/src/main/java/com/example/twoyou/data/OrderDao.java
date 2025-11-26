package com.example.twoyou.data;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface OrderDao {
    @Insert long insert(OrderEntity o);
    @Insert void insertMessage(MessageEntity m);

    @Query("SELECT * FROM orders ORDER BY createdAt DESC")
    List<OrderEntity> allOrders();

    @Query("SELECT * FROM messages WHERE orderId=:oid ORDER BY ts ASC")
    List<MessageEntity> messages(long oid);

    @Query("UPDATE orders SET status=:status WHERE id=:oid")
    void setStatus(long oid, String status);
}
