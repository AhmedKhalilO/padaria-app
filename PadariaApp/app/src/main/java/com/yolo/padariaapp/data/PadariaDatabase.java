package com.yolo.padariaapp.data;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import android.content.Context;

import com.yolo.padariaapp.data.dao.BasketDao;
import com.yolo.padariaapp.entities.BasketItem;

@Database(entities = {BasketItem.class}, version = 1, exportSchema = false)
public abstract class PadariaDatabase extends RoomDatabase {

    public abstract BasketDao basketDao();

    private static volatile PadariaDatabase INSTANCE;

    public static PadariaDatabase getDatabase(final Context context) {
        if (INSTANCE == null) {
            synchronized (PadariaDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                                    PadariaDatabase.class, "padaria_database")
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}