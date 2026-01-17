package com.yolo.padariaapp.data.dao;


import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.yolo.padariaapp.entities.BasketItem;

import java.util.List;

@Dao
public interface BasketDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(BasketItem item);

    @Update
    void update(BasketItem item);

    @Query("DELETE FROM basket WHERE productId = :productId")
    void delete(String productId);

    @Query("DELETE FROM basket")
    void deleteAll();

    @Query("SELECT * FROM basket ORDER BY addedAt DESC")
    LiveData<List<BasketItem>> getAllItems();

    @Query("SELECT * FROM basket WHERE productId = :productId")
    BasketItem getItemById(String productId);

    @Query("SELECT COUNT(*) FROM basket")
    LiveData<Integer> getItemCount();

    @Query("SELECT SUM(CAST(price AS REAL) * quantity) FROM basket")
    LiveData<Double> getTotalPrice();

}