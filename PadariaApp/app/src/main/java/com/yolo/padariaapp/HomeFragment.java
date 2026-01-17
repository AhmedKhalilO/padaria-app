package com.yolo.padariaapp;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;

import com.yolo.padariaapp.adapter.ProductAdapter;
import com.yolo.padariaapp.databinding.FragmentHomeBinding;
import com.yolo.padariaapp.entities.Product;
import com.yolo.padariaapp.interfaces.OnProductClickListener;
import com.yolo.padariaapp.viewmodel.HomeViewModel;

import java.util.List;

public class HomeFragment extends Fragment {

    private FragmentHomeBinding binding;
    private HomeViewModel viewModel;
    private ProductAdapter latestProductsAdapter;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        Log.d("HomeFragment", "🟢 Fragment created");

        viewModel = new ViewModelProvider(this).get(HomeViewModel.class);

        setupLatestProductsRecycler();
        setupQuickAccessButtons();
        setupObservers();
    }

    private void setupLatestProductsRecycler() {
        Log.d("HomeFragment", "🔄 Configuring RecyclerView");
        latestProductsAdapter = new ProductAdapter();

        // Required click configuration for the adapter
        latestProductsAdapter.setOnProductClickListener(new OnProductClickListener() {
            @Override
            public void onProductClick(Product product) {
                // Optional logic (e.g., open details)
            }

            @Override
            public void onAddToCartClick(Product product) {
                Toast.makeText(requireContext(), product.getName() + " clicked", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onFavoriteClick(Product product) {}

            @Override
            public void onShareClick(Product product) {}
        });

        // Grid layout with 2 columns
        GridLayoutManager gridLayout = new GridLayoutManager(requireContext(), 2);

        binding.latestProductsRecycler.setLayoutManager(gridLayout);
        binding.latestProductsRecycler.setAdapter(latestProductsAdapter);
    }

    private void setupQuickAccessButtons() {
        binding.btnMaps.setOnClickListener(v -> openGoogleMaps());
        binding.btnEmergency.setOnClickListener(v -> callEmergency());
    }

    private void openGoogleMaps() {
        try {
            Uri gmmIntentUri = Uri.parse("geo:0,0?q=bakery+padaria");
            Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
            mapIntent.setPackage("com.google.android.apps.maps");

            if (mapIntent.resolveActivity(requireActivity().getPackageManager()) != null) {
                startActivity(mapIntent);
            } else {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/maps")));
            }
        } catch (Exception e) {
            Toast.makeText(requireContext(), "Unable to open Google Maps", Toast.LENGTH_SHORT).show();
        }
    }

    private void callEmergency() {
        new android.app.AlertDialog.Builder(requireContext())
                .setTitle("Emergency Call")
                .setMessage("Do you want to call emergency services?")
                .setPositiveButton("Call", (dialog, which) -> {
                    Intent callIntent = new Intent(Intent.ACTION_DIAL);
                    callIntent.setData(Uri.parse("tel:112"));
                    startActivity(callIntent);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void setupObservers() {
        // Observe Firebase product count
        viewModel.getFirebaseProductCount().observe(getViewLifecycleOwner(), count -> {
            Log.d("HomeFragment", "📊 Product count: " + count);
            binding.firebaseCount.setText(String.valueOf(count != null ? count : 0));
        });

        // Observe number of items in the basket
        viewModel.getBasketItemCount().observe(getViewLifecycleOwner(), count -> {
            if (count != null) {
                binding.basketCount.setText(count + " item" + (count > 1 ? "s" : ""));
            }
        });

        // Observe basket total
        viewModel.getBasketTotal().observe(getViewLifecycleOwner(), total -> {
            if (total != null) {
                binding.basketTotal.setText(String.format("%.2f €", total));
            }
        });

        // Observe latest products list
        viewModel.getLatestProducts().observe(getViewLifecycleOwner(), products -> {
            if (products == null || products.isEmpty()) {
                binding.latestProductsRecycler.setVisibility(View.GONE);
                binding.noProductsText.setVisibility(View.VISIBLE);
            } else {
                binding.latestProductsRecycler.setVisibility(View.VISIBLE);
                binding.noProductsText.setVisibility(View.GONE);
                latestProductsAdapter.submitList(products);
            }
        });

        // Observe loading state
        viewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading -> {
            if (isLoading != null) {
                binding.progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}