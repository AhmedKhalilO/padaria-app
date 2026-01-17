package com.yolo.padariaapp;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.android.material.snackbar.Snackbar;
import com.yolo.padariaapp.adapter.ProductAdapter;
import com.yolo.padariaapp.data.repository.BasketRepository;
import com.yolo.padariaapp.databinding.FragmentProductsBinding;
import com.yolo.padariaapp.entities.Product;
import com.yolo.padariaapp.interfaces.OnProductClickListener;
import com.yolo.padariaapp.viewmodel.ProductsViewModel;
import java.util.List;

public class ProductsFragment extends Fragment {

    private FragmentProductsBinding binding;
    private ProductsViewModel viewModel;
    private ProductAdapter adapter;
    private BasketRepository basketRepository;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentProductsBinding.inflate(inflater, container, false);
        basketRepository = new BasketRepository(requireActivity().getApplication());
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        System.out.println("🏪 ProductsFragment started!");

        // 1. Initialize ViewModel
        viewModel = new ViewModelProvider(this).get(ProductsViewModel.class);

        // 2. Setup RecyclerView
        setupRecyclerView();

        // 3. Setup Observers
        setupObservers();
    }

    private void setupRecyclerView() {
        // Create the adapter
        adapter = new ProductAdapter();

        // Setup the layout manager
        LinearLayoutManager layoutManager = new GridLayoutManager(getContext(), 2);
        binding.recyclerView.setLayoutManager(layoutManager);

        // Attach the adapter
        binding.recyclerView.setAdapter(adapter);

        // Handle clicks
        adapter.setOnProductClickListener(new OnProductClickListener() {
            @Override
            public void onProductClick(Product product) {
                showProductDetails(product);
            }

            @Override
            public void onAddToCartClick(Product product) {
                addProductToCart(product);
            }

            @Override
            public void onFavoriteClick(Product product) {
                // Handle favorite click
            }

            @Override
            public void onShareClick(Product product) {
                // Handle share click
            }
        });
    }

    private void setupObservers() {
        // Observe products
        viewModel.getProducts().observe(getViewLifecycleOwner(), new Observer<List<Product>>() {
            @Override
            public void onChanged(List<Product> products) {
                System.out.println("📦 Fragment: Data received - " + (products != null ? products.size() : 0) + " products");

                if (products == null || products.isEmpty()) {
                    // Show empty state
                    binding.emptyState.setText("No products available");
                    binding.emptyState.setVisibility(View.VISIBLE);
                    binding.recyclerView.setVisibility(View.GONE);
                    binding.progressBar.setVisibility(View.GONE);
                } else {
                    // Show products
                    binding.emptyState.setVisibility(View.GONE);
                    binding.recyclerView.setVisibility(View.VISIBLE);
                    binding.progressBar.setVisibility(View.GONE);

                    // Submit list to adapter
                    adapter.submitList(products);

                    // Debug
                    if (!products.isEmpty()) {
                        Product first = products.get(0);
                        System.out.println("🥐 First product: " + first.getName() + " - " + first.getPrice() + "€");
                    }
                }
            }
        });

        // Observe loading state
        viewModel.getIsLoading().observe(getViewLifecycleOwner(), new Observer<Boolean>() {
            @Override
            public void onChanged(Boolean isLoading) {
                if (isLoading != null) {
                    binding.progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
                    System.out.println("⏳ Loading state: " + isLoading);
                }
            }
        });

        // Observe errors
        viewModel.getErrorMessage().observe(getViewLifecycleOwner(), new Observer<String>() {
            @Override
            public void onChanged(String error) {
                if (error != null && !error.isEmpty()) {
                    binding.emptyState.setText("Error: " + error);
                    binding.emptyState.setVisibility(View.VISIBLE);
                    binding.recyclerView.setVisibility(View.GONE);
                    binding.progressBar.setVisibility(View.GONE);
                    System.out.println("❌ Error message: " + error);
                }
            }
        });
    }

    private void addProductToCart(Product product) {
        basketRepository.addToBasket(
                product.getId(),
                product.getName(),
                product.getPrice(),
                product.getImageUrl()
        );

        Toast.makeText(
                requireContext(),
                product.getName() + " added to basket!",
                Toast.LENGTH_SHORT
        ).show();

        showAddToCartAnimation();
    }

    private void showProductDetails(Product product) {
        // Create ImageView with limited dimensions
        ImageView imageView = new ImageView(requireContext());

        // Define parameters with WRAP_CONTENT
        imageView.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        imageView.setAdjustViewBounds(true); // Important!
        imageView.setMaxHeight(400); // Max height in pixels
        imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);

        // Load image
        if (product.getImageUrl() != null && !product.getImageUrl().isEmpty()) {
            Glide.with(requireContext())
                    .load(product.getImageUrl())
                    .placeholder(R.drawable.placeholder)
                    .error(R.drawable.error)
                    .override(600, 400) // Force dimensions
                    .centerCrop()
                    .into(imageView);
        } else {
            imageView.setImageResource(R.drawable.placeholder);
        }

        // Create the dialog
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle(product.getName())
                .setMessage("Price: " + product.getPrice() + " €")
                .setView(imageView)
                .setPositiveButton("Add to Basket", (dialog, which) -> {
                    addProductToCart(product);
                })
                .setNegativeButton("Close", null)
                .show();
    }

    private void showAddToCartAnimation() {
        // Option 1: Simple Snackbar
        Snackbar.make(requireView(), "✓ Added to basket", Snackbar.LENGTH_SHORT)
                .setAnimationMode(Snackbar.ANIMATION_MODE_SLIDE)
                .show();

        // Option 2: Snackbar with action
        Snackbar.make(requireView(), "Product added to basket", Snackbar.LENGTH_LONG)
                .setAction("VIEW", v -> {
                    // Navigate to basket
                    // navigateToBasket();
                })
                .setActionTextColor(ContextCompat.getColor(requireContext(), R.color.persian_orange))
                .show();

    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}