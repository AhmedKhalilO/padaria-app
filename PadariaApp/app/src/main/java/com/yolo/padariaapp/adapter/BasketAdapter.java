package com.yolo.padariaapp.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.yolo.padariaapp.R;
import com.yolo.padariaapp.entities.BasketItem;
import com.yolo.padariaapp.interfaces.OnBasketItemClickListener;

import java.util.List;

public class BasketAdapter extends RecyclerView.Adapter<BasketAdapter.BasketViewHolder> {

    private List<BasketItem> basketItems;
    private OnBasketItemClickListener listener;

    public BasketAdapter(List<BasketItem> basketItems) {
        this.basketItems = basketItems;
    }

    // Méthode pour récupérer les items
    public List<BasketItem> getBasketItems() {
        return basketItems;
    }

    // Méthode pour compatibilité
    public List<BasketItem> getCurrentList() {
        return basketItems;
    }

    public void setBasketItems(List<BasketItem> basketItems) {
        this.basketItems = basketItems;
        notifyDataSetChanged();
    }

    public void setOnBasketItemClickListener(OnBasketItemClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public BasketViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_basket, parent, false);
        return new BasketViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BasketViewHolder holder, int position) {
        holder.bind(basketItems.get(position));
    }

    @Override
    public int getItemCount() {
        return basketItems != null ? basketItems.size() : 0;
    }

    // ViewHolder
    class BasketViewHolder extends RecyclerView.ViewHolder {
        private TextView itemName, unitPrice, quantityText, totalPrice;
        private ImageButton deleteButton, decreaseButton, increaseButton;



        private BasketItem currentItem;

        public BasketViewHolder(@NonNull View itemView) {
            super(itemView);
            findViews();
        }

        private void findViews() {
            itemName = itemView.findViewById(R.id.basket_item_name);
            unitPrice = itemView.findViewById(R.id.basket_item_unit_price);
            quantityText = itemView.findViewById(R.id.quantity_text);
            totalPrice = itemView.findViewById(R.id.basket_item_total_price);
            decreaseButton = itemView.findViewById(R.id.decrease_button);
            increaseButton = itemView.findViewById(R.id.increase_button);
            deleteButton = itemView.findViewById(R.id.delete_button);
        }

        public void bind(BasketItem item) {
            this.currentItem = item;

            updateDisplay(item);

            setupClickListeners();
        }

        private void setupClickListeners() {

            decreaseButton.setOnClickListener(null);
            increaseButton.setOnClickListener(null);
            deleteButton.setOnClickListener(null);

            increaseButton.setOnClickListener(v -> {
                if (currentItem != null && listener != null) {

                    listener.onQuantityIncrease(currentItem);
                }
            });

            decreaseButton.setOnClickListener(v -> {
                if (currentItem != null && listener != null) {
                    listener.onQuantityDecrease(currentItem);
                }
            });


            deleteButton.setOnClickListener(v -> {
                if (listener != null && currentItem != null) {
                    listener.onDeleteItem(currentItem);
                }
            });
        }

        private void updateDisplay(BasketItem item) {
            itemName.setText(item.getName());
            unitPrice.setText("Unit price: " + item.getPrice() + " €");
            quantityText.setText(String.valueOf(item.getQuantity()));

            double price = parsePrice(item.getPrice());
            double total = price * item.getQuantity();
            totalPrice.setText(String.format("%.2f €", total));
        }

        private double parsePrice(String priceStr) {
            try {
                return Double.parseDouble(priceStr.replace(",", "."));
            } catch (NumberFormatException e) {
                return 0.0;
            }
        }
    }
}