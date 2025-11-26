package com.example.twoyou.data;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(entities = {OrderEntity.class, MessageEntity.class}, version = 1)
public abstract class AppDatabase extends RoomDatabase {
    public abstract OrderDao dao();
    private static volatile AppDatabase I;
    public static AppDatabase get(Context c) {
        if (I == null) {
            synchronized (AppDatabase.class) {
                if (I == null)
                    I = Room.databaseBuilder(c.getApplicationContext(), AppDatabase.class, "twoyou.db").build();
            }
        }
        return I;
    }
}
