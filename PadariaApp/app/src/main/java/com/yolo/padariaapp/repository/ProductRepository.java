package com.yolo.padariaapp.repository;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.google.firebase.FirebaseApp;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.yolo.padariaapp.entities.Product;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ProductRepository {

    private DatabaseReference productsRef;
    private ExecutorService executor;

    private MutableLiveData<List<Product>> products = new MutableLiveData<>();
    private MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private MutableLiveData<Boolean> isLoading = new MutableLiveData<>(true);

    public ProductRepository() {
        executor = Executors.newSingleThreadExecutor();

        // Start initialization in a separate thread
        initializeFirebaseAsync();
    }

    private void initializeFirebaseAsync() {
        executor.execute(() -> {
            System.out.println("🔄 Repository: Starting Firebase initialization...");

            int maxAttempts = 10; // 10 max attempts
            int attempt = 0;
            boolean firebaseReady = false;

            // Wait for Firebase to be ready
            while (attempt < maxAttempts && !firebaseReady) {
                try {
                    Thread.sleep(500); // Wait 500ms between each attempt
                    attempt++;

                    // Test if Firebase is initialized
                    FirebaseApp.getInstance(); // Throws exception if not ready

                    // If we reach here, Firebase is initialized
                    firebaseReady = true;
                    System.out.println("✅ Firebase ready after " + attempt + " attempts");

                } catch (IllegalStateException e) {
                    // Firebase not ready yet, continue waiting
                    System.out.println("⏳ Attempt " + attempt + ": Firebase not ready yet...");
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    errorMessage.postValue("Firebase wait error");
                    return;
                }
            }

            if (firebaseReady) {
                // Firebase is ready, load the data
                loadProductsFromFirebase();
            } else {
                // Firebase is still not ready after all attempts
                errorMessage.postValue("Firebase could not initialize. Please restart the app.");
                isLoading.postValue(false);
                System.out.println("❌ Firebase initialization failed after " + maxAttempts + " attempts");
            }
        });
    }

    private void loadProductsFromFirebase() {
        try {
            FirebaseDatabase database = FirebaseDatabase.getInstance("https://padaria-9e5a2-default-rtdb.europe-west1.firebasedatabase.app");
            productsRef = database.getReference("products");

            System.out.println("🔥 Connection to Firebase established");
            System.out.println("📡 Path: " + productsRef.toString());

            productsRef.addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(DataSnapshot snapshot) {
                    executor.execute(() -> {
                        System.out.println("✅ Firebase data received");

                        List<Product> productList = new ArrayList<>();

                        if (snapshot.exists()) {
                            System.out.println("📊 Number of items: " + snapshot.getChildrenCount());

                            for (DataSnapshot productSnapshot : snapshot.getChildren()) {
                                Product product = productSnapshot.getValue(Product.class);
                                if (product != null) {
                                    product.setId(productSnapshot.getKey());
                                    productList.add(product);

                                    // Debug
                                    System.out.println("   - " + product.getName() + " (" + product.getId() + ")");
                                }
                            }
                        } else {
                            System.out.println("📭 No data found in 'products'");
                        }

                        products.postValue(productList);
                        isLoading.postValue(false);

                        System.out.println("🎯 " + productList.size() + " products loaded successfully");
                    });
                }

                @Override
                public void onCancelled(DatabaseError error) {
                    errorMessage.postValue("Firebase Error: " + error.getMessage());
                    isLoading.postValue(false);
                    System.out.println("❌ Firebase Error: " + error.getMessage());
                }
            });

        } catch (Exception e) {
            errorMessage.postValue("Firebase Error: " + e.getMessage());
            isLoading.postValue(false);
            System.out.println("💥 Firebase Exception: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public LiveData<List<Product>> getProducts() {
        return products;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public void addProduct(Product product) {
        if (productsRef != null) {
            String key = productsRef.push().getKey();
            if (key != null) {
                product.setId(key);
                productsRef.child(key).setValue(product);
            }
        }
    }

    public void updateProduct(Product product) {
        if (productsRef != null) {
            productsRef.child(product.getId()).setValue(product);
        }
    }

    public void deleteProduct(String productId) {
        if (productsRef != null) {
            productsRef.child(productId).removeValue();
        }
    }
}