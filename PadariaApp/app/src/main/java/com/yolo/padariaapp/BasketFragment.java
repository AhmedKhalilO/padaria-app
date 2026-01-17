package com.yolo.padariaapp;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.snackbar.Snackbar;
import com.yolo.padariaapp.adapter.BasketAdapter;
import com.yolo.padariaapp.databinding.FragmentBasketBinding;
import com.yolo.padariaapp.entities.BasketItem;
import com.yolo.padariaapp.interfaces.OnBasketItemClickListener;
import com.yolo.padariaapp.viewmodel.BasketViewModel;

import java.util.ArrayList;
import java.util.List;

public class BasketFragment extends Fragment {

    private FragmentBasketBinding binding;
    private BasketViewModel viewModel;
    private BasketAdapter adapter;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentBasketBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Initialize ViewModel
        viewModel = new ViewModelProvider(this).get(BasketViewModel.class);

        // Setup RecyclerView
        setupRecyclerView();

        // Setup Observers
        setupObservers();

        // Setup checkout button
        binding.checkoutButton.setOnClickListener(v -> {
            checkout();
        });
    }

    private void setupRecyclerView() {
        // Initialize with an empty list
        adapter = new BasketAdapter(new ArrayList<>());

        // Disable animations to avoid flickering issues
        binding.basketRecyclerView.setItemAnimator(null);

        binding.basketRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.basketRecyclerView.setAdapter(adapter);

        // Handle interactions
        adapter.setOnBasketItemClickListener(new OnBasketItemClickListener() {
            @Override
            public void onQuantityDecrease(BasketItem item) {
                viewModel.decreaseQuantity(item);
            }

            @Override
            public void onQuantityIncrease(BasketItem item) {
                viewModel.increaseQuantity(item);
            }

            @Override
            public void onDeleteItem(BasketItem item) {
                viewModel.deleteItem(item);
                showSnackbar(item.getName() + " removed from basket", "UNDO", () -> {
                    viewModel.addItem(item);
                });
            }
        });
    }

    private void setupObservers() {
        // Show loading at start
        binding.progressBar.setVisibility(View.VISIBLE);

        // Observe basket items
        viewModel.getAllBasketItems().observe(getViewLifecycleOwner(), new Observer<List<BasketItem>>() {
            @Override
            public void onChanged(List<BasketItem> items) {
                binding.progressBar.setVisibility(View.GONE);

                if (items == null || items.isEmpty()) {
                    // Empty basket
                    showEmptyState();
                } else {
                    // Basket with items
                    showBasketItems(items);
                }
            }
        });

        // Observe total price
        viewModel.getTotalPrice().observe(getViewLifecycleOwner(), new Observer<Double>() {
            @Override
            public void onChanged(Double total) {
                if (total != null) {
                    binding.totalPrice.setText(String.format("%.2f €", total));
                }
            }
        });

        // Observe loading state (optional)
        viewModel.getIsLoading().observe(getViewLifecycleOwner(), new Observer<Boolean>() {
            @Override
            public void onChanged(Boolean isLoading) {
                if (isLoading != null) {
                    binding.progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
                }
            }
        });
    }

    private void showEmptyState() {
        binding.emptyState.setVisibility(View.VISIBLE);
        binding.basketRecyclerView.setVisibility(View.GONE);
        binding.checkoutContainer.setVisibility(View.GONE);
        binding.totalPrice.setText("0.00 €");
    }

    private void showBasketItems(List<BasketItem> items) {
        binding.emptyState.setVisibility(View.GONE);
        binding.basketRecyclerView.setVisibility(View.VISIBLE);
        binding.checkoutContainer.setVisibility(View.VISIBLE);

        // Update adapter with new list
        adapter.setBasketItems(new ArrayList<>(items));

        // Calculate total
        viewModel.calculateTotal(items);
    }

    private void checkout() {
        List<BasketItem> items = adapter.getBasketItems();

        if (items == null || items.isEmpty()) {
            showSnackbar("The basket is empty", null, null);
            return;
        }

        // Get total from ViewModel
        Double total = viewModel.getTotalPrice().getValue();
        if (total == null) {
            // Manual calculation if necessary
            total = calculateManualTotal(items);
        }

        // Create order summary
        StringBuilder summary = new StringBuilder("Order Summary:\n\n");
        for (BasketItem item : items) {
            double itemTotal = parsePrice(item.getPrice()) * item.getQuantity();
            summary.append("• ")
                    .append(item.getName())
                    .append(" x").append(item.getQuantity())
                    .append(" = ").append(String.format("%.2f", itemTotal))
                    .append(" €\n");
        }
        summary.append("\n──────────────\n");
        summary.append("Total: ").append(String.format("%.2f", total)).append(" €");

        // Show confirmation dialog
        new android.app.AlertDialog.Builder(requireContext())
                .setTitle("Confirm Order")
                .setMessage(summary.toString())
                .setPositiveButton("Confirm", (dialog, which) -> {
                    // Clear basket after confirmation
                    viewModel.clearBasket();
                    showSnackbar("✅ Order confirmed!", null, null);

                    // Update UI
                    showEmptyState();
                })
                .setNegativeButton("Cancel", null)
                .setNeutralButton("Edit", null)
                .show();
    }

    private double calculateManualTotal(List<BasketItem> items) {
        double total = 0.0;
        for (BasketItem item : items) {
            total += parsePrice(item.getPrice()) * item.getQuantity();
        }
        return total;
    }

    private double parsePrice(String priceStr) {
        try {
            // Handle commas as decimal separators
            return Double.parseDouble(priceStr.replace(",", "."));
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    private void showSnackbar(String message, String actionText, Runnable action) {
        Snackbar snackbar = Snackbar.make(requireView(), message, Snackbar.LENGTH_LONG);

        if (actionText != null && action != null) {
            snackbar.setAction(actionText, v -> action.run());
        }

        snackbar.show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}