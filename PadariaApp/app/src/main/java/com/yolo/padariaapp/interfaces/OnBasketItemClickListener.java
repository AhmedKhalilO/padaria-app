package com.yolo.padariaapp.interfaces;

import com.yolo.padariaapp.entities.BasketItem;

public interface OnBasketItemClickListener {
    void onQuantityDecrease(BasketItem item);
    void onQuantityIncrease(BasketItem item);
    void onDeleteItem(BasketItem item);
}