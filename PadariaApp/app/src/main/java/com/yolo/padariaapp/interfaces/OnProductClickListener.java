package com.yolo.padariaapp.interfaces;

import com.yolo.padariaapp.entities.Product;

public interface OnProductClickListener {
    void onProductClick(Product product);
    void onAddToCartClick(Product product);


    void onFavoriteClick(Product product);
    void onShareClick(Product product);
}