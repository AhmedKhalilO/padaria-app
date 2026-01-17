package com.yolo.padariaapp.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;

import com.yolo.padariaapp.data.repository.BasketRepository;
import com.yolo.padariaapp.entities.Product;
import com.yolo.padariaapp.repository.ProductRepository;

import java.util.ArrayList;
import java.util.List;

public class HomeViewModel extends AndroidViewModel {

    private final BasketRepository basketRepository;
    private final ProductRepository productRepository;

    private final LiveData<Integer> basketItemCount;
    private final LiveData<Double> basketTotal;

    private final MediatorLiveData<Integer> firebaseProductCount = new MediatorLiveData<>();
    private final MediatorLiveData<List<Product>> latestProducts = new MediatorLiveData<>();

    public HomeViewModel(@NonNull Application application) {
        super(application);
        basketRepository = new BasketRepository(application);
        productRepository = new ProductRepository();

        basketItemCount = basketRepository.getItemCount();
        basketTotal = basketRepository.getTotalPrice();

        setupProductsLogic();
    }

    private void setupProductsLogic() {
        LiveData<List<Product>> repoProducts = productRepository.getProducts();


        firebaseProductCount.addSource(repoProducts, products -> {
            if (products != null) {
                firebaseProductCount.setValue(products.size());
            } else {
                firebaseProductCount.setValue(0);
            }
        });

        latestProducts.addSource(repoProducts, products -> {
            if (products != null && !products.isEmpty()) {
                List<Product> limitedList = new ArrayList<>();
                // On ne prend que les 4 premiers produits
                for (int i = 0; i < Math.min(products.size(), 4); i++) {
                    limitedList.add(products.get(i));
                }
                latestProducts.setValue(limitedList);
            } else {
                latestProducts.setValue(new ArrayList<>());
            }
        });
    }

    public LiveData<Integer> getFirebaseProductCount() { return firebaseProductCount; }
    public LiveData<List<Product>> getLatestProducts() { return latestProducts; }
    public LiveData<Boolean> getIsLoading() { return productRepository.getIsLoading(); }
    public LiveData<Integer> getBasketItemCount() { return basketItemCount; }
    public LiveData<Double> getBasketTotal() { return basketTotal; }

    public void refreshData() {

    }
}