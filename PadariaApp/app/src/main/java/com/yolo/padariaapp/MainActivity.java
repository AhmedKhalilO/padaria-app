package com.yolo.padariaapp;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import com.google.firebase.FirebaseApp;
import com.google.firebase.database.FirebaseDatabase;
import com.yolo.padariaapp.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {
    private ActivityMainBinding binding;
    private static final int SPLASH_DELAY = 2000; // Reduced to 2 seconds

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        EdgeToEdge.enable(this);

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize Firebase with more logs
        System.out.println("🚀 Starting Firebase initialization...");
        try {
            FirebaseApp.initializeApp(this);
            System.out.println("✅ FirebaseApp initialized");

            // Test the database
            FirebaseDatabase database = FirebaseDatabase.getInstance("https://padaria-9e5a2-default-rtdb.europe-west1.firebasedatabase.app");
            System.out.println("✅ FirebaseDatabase initialized");
            System.out.println("🌍 URL: " + database.getReference().toString());

            // Test the connection
            database.getReference("test_connection").setValue("Hello from MainActivity")
                    .addOnSuccessListener(aVoid -> {
                        System.out.println("📡 Firebase connection established successfully");
                    })
                    .addOnFailureListener(e -> {
                        System.out.println("❌ Firebase connection failed: " + e.getMessage());
                    });

        } catch (Exception e) {
            System.out.println("💥 Firebase ERROR: " + e.getMessage());
            e.printStackTrace();
        }

        animateLogo();

        // SplashScreen delay
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                navigateToMain();
            }
        }, SPLASH_DELAY);
    }

    private void animateLogo() {
        binding.logo.setAlpha(0f);
        binding.logo.animate()
                .alpha(1f)
                .setDuration(1000)
                .start();
    }

    private void navigateToMain() {
        System.out.println("➡️ Navigating to WelcomeActivity");
        Intent intent = new Intent(this, WelcomeActivity.class);
        startActivity(intent);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}