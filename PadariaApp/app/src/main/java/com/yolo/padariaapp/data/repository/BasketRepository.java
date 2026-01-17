package com.yolo.padariaapp.data.repository;


import android.app.Application;
import androidx.lifecycle.LiveData;

import com.yolo.padariaapp.data.PadariaDatabase;
import com.yolo.padariaapp.data.dao.BasketDao;
import com.yolo.padariaapp.entities.BasketItem;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class BasketRepository {
    private BasketDao basketDao;
    private ExecutorService executor;

    public BasketRepository(Application application) {
        PadariaDatabase database = PadariaDatabase.getDatabase(application);
        basketDao = database.basketDao();
        executor = Executors.newSingleThreadExecutor();
    }

    public void insert(BasketItem item) {
        executor.execute(() -> {
            basketDao.insert(item);
        });
    }

    public void addToBasket(String productId, String name, String price, String imageUrl) {
        executor.execute(() -> {
            BasketItem existingItem = basketDao.getItemById(productId);
            if (existingItem != null) {
                // Augmenter la quantité
                existingItem.setQuantity(existingItem.getQuantity() + 1);
                basketDao.update(existingItem);
            } else {
                // Nouvel item
                BasketItem newItem = new BasketItem(
                        productId, name, price, imageUrl, 1, System.currentTimeMillis()
                );
                basketDao.insert(newItem);
            }
        });
    }

    public LiveData<List<BasketItem>> getAllItems() {
        return basketDao.getAllItems();
    }

    public LiveData<Integer> getItemCount() {
        return basketDao.getItemCount();
    }

    public LiveData<Double> getTotalPrice() {
        return basketDao.getTotalPrice();
    }

    public void deleteItem(String productId) {
        executor.execute(() -> {
            basketDao.delete(productId);
        });
    }

    public void updateItem(BasketItem item) {
        executor.execute(() -> {
            basketDao.update(item);
        });
    }

    public void clearAll() {
        executor.execute(() -> {
            basketDao.deleteAll();
        });
    }
}