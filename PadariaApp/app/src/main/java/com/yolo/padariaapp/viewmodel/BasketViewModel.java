package com.yolo.padariaapp.viewmodel;

import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.annotation.NonNull;

import com.yolo.padariaapp.data.repository.BasketRepository;
import com.yolo.padariaapp.entities.BasketItem;

import java.util.List;

public class BasketViewModel extends AndroidViewModel {
    private BasketRepository basketRepository;
    private LiveData<List<BasketItem>> allBasketItems;
    private MutableLiveData<Double> totalPrice = new MutableLiveData<>(0.0);
    private MutableLiveData<Boolean> isLoading = new MutableLiveData<>(true);

    public BasketViewModel(@NonNull Application application) {
        super(application);
        basketRepository = new BasketRepository(application);
        allBasketItems = basketRepository.getAllItems();
        isLoading.setValue(true);
    }

    public LiveData<List<BasketItem>> getAllBasketItems() {
        return allBasketItems;
    }

    public LiveData<Double> getTotalPrice() {
        return totalPrice;
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }


    public void calculateTotal(List<BasketItem> items) {
        isLoading.setValue(false);
        double total = 0.0;
        for (BasketItem item : items) {
            total += parsePrice(item.getPrice()) * item.getQuantity();
        }
        totalPrice.setValue(total);
    }

    private double parsePrice(String priceStr) {
        try {
            return Double.parseDouble(priceStr.replace(",", "."));
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }


    public void increaseQuantity(BasketItem item) {
        int newQty = item.getQuantity() + 1;

        BasketItem updatedItem = new BasketItem(
                item.getProductId(),
                item.getName(),
                item.getPrice(),
                item.getImageUrl(),
                newQty,
                item.getAddedAt()
        );
        basketRepository.updateItem(updatedItem);
    }


    public void decreaseQuantity(BasketItem item) {
        if (item.getQuantity() > 1) {

            BasketItem updatedItem = new BasketItem(
                    item.getProductId(),
                    item.getName(),
                    item.getPrice(),
                    item.getImageUrl(),
                    item.getQuantity() - 1,
                    item.getAddedAt()
            );
            basketRepository.updateItem(updatedItem);
        } else {
            deleteItem(item);
        }
    }


    public void deleteItem(BasketItem item) {
        basketRepository.deleteItem(item.getProductId());
    }


    public void clearBasket() {
        basketRepository.clearAll();
    }

    public void addItem(BasketItem item) {
        basketRepository.insert(item);
    }
}