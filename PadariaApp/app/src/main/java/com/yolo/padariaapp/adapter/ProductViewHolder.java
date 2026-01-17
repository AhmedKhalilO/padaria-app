package com.yolo.padariaapp.adapter;


import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions;
import com.yolo.padariaapp.R;
import com.yolo.padariaapp.entities.Product;
import com.yolo.padariaapp.interfaces.OnProductClickListener;

public class ProductViewHolder extends RecyclerView.ViewHolder {

    public ImageView productImage;
    public TextView productName;
    public TextView productPrice;
    public Button productAddButton;

    public ProductViewHolder(@NonNull View itemView) {
        super(itemView);

        productImage = itemView.findViewById(R.id.product_image);
        productName = itemView.findViewById(R.id.product_title);
        productPrice = itemView.findViewById(R.id.product_price);
        productAddButton = itemView.findViewById(R.id.product_add_btn);
    }

    public void bind(Product product, OnProductClickListener listener) {
        // Texte
        productName.setText(product.getName());
        productPrice.setText(product.getPrice() + " €");

        // Image avec Glide
        if (product.getImageUrl() != null && !product.getImageUrl().isEmpty()) {
            Glide.with(itemView.getContext())
                    .load(product.getImageUrl())
                    .placeholder(R.drawable.placeholder)
                    .error(R.drawable.error)
                    .transition(DrawableTransitionOptions.withCrossFade(300))
                    .centerCrop()
                    .into(productImage);
        } else {
            productImage.setImageResource(R.drawable.placeholder);
        }

        // Clic
        itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onProductClick(product);
            }
        });

        productAddButton.setOnClickListener(view -> {
            if (listener != null) {
                listener.onAddToCartClick(product);
            }
        });
    }


}
