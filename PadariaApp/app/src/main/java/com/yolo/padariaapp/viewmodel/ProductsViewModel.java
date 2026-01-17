package com.yolo.padariaapp.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.yolo.padariaapp.entities.Product;
import com.yolo.padariaapp.repository.ProductRepository;

import java.util.ArrayList;
import java.util.List;

public class ProductsViewModel extends ViewModel {

    private ProductRepository repository;
    private MutableLiveData<String> searchQuery = new MutableLiveData<>("");

    public ProductsViewModel() {
        repository = new ProductRepository();
    }

    public LiveData<List<Product>> getProducts() {
        return repository.getProducts();
    }

    public LiveData<String> getErrorMessage() {
        return repository.getErrorMessage();
    }

    public LiveData<Boolean> getIsLoading() {
        return repository.getIsLoading();
    }

    // Produits filtrés selon la recherche
    public LiveData<List<Product>> getFilteredProducts() {
        MutableLiveData<List<Product>> filtered = new MutableLiveData<>();

        repository.getProducts().observeForever(products -> {
            if (products != null) {
                String query = searchQuery.getValue();
                if (query == null || query.isEmpty()) {
                    filtered.setValue(products);
                } else {
                    List<Product> filteredList = new ArrayList<>();
                    for (Product product : products) {
                        if (product.getName().toLowerCase().contains(query.toLowerCase()) ||
                                product.getPrice().contains(query)) {
                            filteredList.add(product);
                        }
                    }
                    filtered.setValue(filteredList);
                }
            }
        });

        return filtered;
    }

    public void setSearchQuery(String query) {
        searchQuery.setValue(query);
    }

    public void addProduct(Product product) {
        repository.addProduct(product);
    }

    public void updateProduct(Product product) {
        repository.updateProduct(product);
    }

    public void deleteProduct(String productId) {
        repository.deleteProduct(productId);
    }
}