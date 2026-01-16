package com.example.automate;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class user extends AppCompatActivity {

    // 1. Setup Firebase variables
    FirebaseAuth mAuth;
    FirebaseFirestore db;

    TextView carNameText;
    ImageView carImageDisplay;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_user);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize UI Elements
        carNameText = findViewById(R.id.car_name);
        carImageDisplay = findViewById(R.id.car_image);

        // Initialize Firebase
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // 2. GET CURRENT USER ID AND FETCH CAR
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            loadUserCarFromDB(currentUser.getUid());
        }

        findViewById(R.id.btn_ChatAi).setOnClickListener(v -> {
            Intent goToChatAi = new Intent(user.this, ChatBotActivity.class);
            startActivity(goToChatAi);
            finish();
        });

        findViewById(R.id.btn_Shopping).setOnClickListener(v ->  {
                Intent goToShopping = new Intent(user.this, shopping.class);
                startActivity(goToShopping);
        });


        findViewById(R.id.btn_Search).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent goToSearch = new Intent(user.this, search.class);
                startActivity(goToSearch);
                finish();
            }
        });

        findViewById(R.id.btn_More).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent goToSetting = new Intent(user.this, Setting.class);
                startActivity(goToSetting);
                finish();
            }
        });

        findViewById(R.id.btn_profile).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent goToProfile = new Intent();
            }
        });
    }

    private void loadUserCarFromDB(String userId) {
        // Query the "cars" collection where "userId" matches the logged-in user
        db.collection("cars")
                .whereEqualTo("userId", userId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (!queryDocumentSnapshots.isEmpty()) {
                        // We found a car! Get the first document found.
                        DocumentSnapshot document = queryDocumentSnapshots.getDocuments().get(0);

                        // 3. RETRIEVE DATA FROM FIRESTORE
                        // These keys ("brand", "model", "year") must match what you saved in user_car_reg
                        String brand = document.getString("brand");
                        String model = document.getString("model");
                        String year = document.getString("year");
                        String color = document.getString("color");

                        // Update the UI
                        updateCarUI(brand, model, year, color);
                    } else {
                        carNameText.setText("No Car Registered");
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(user.this, "Failed to load car data", Toast.LENGTH_SHORT).show();
                });
    }

    private void updateCarUI(String brand, String model, String year, String color) {
        if (brand == null || model == null) return;

        // A. Set the Text (e.g. "Toyota Corolla")
        String fullName = brand + " " + model;
        carNameText.setText(fullName);

        // B. Smart Image Logic
        String cleanBrand = brand.toLowerCase().trim();
        String cleanModel = model.toLowerCase().trim();
        String cleanColor = model.toLowerCase().trim();

        // Try Specific Year: "car_toyota_corolla_2015"
        String specificYearKey = "car_" + cleanBrand + "_" + cleanModel + "_" + year;
        int imageResId = getResources().getIdentifier(specificYearKey, "drawable", getPackageName());

        if (imageResId != 0) {
            // Found exact year match
            carImageDisplay.setImageResource(imageResId);
        } else {
            // Fallback: Try generic "car_toyota_corolla"
            String genericKey = "car_" + cleanBrand + "_" + cleanModel + "_" + color;
            int genericResId = getResources().getIdentifier(genericKey, "drawable", getPackageName());

            if (genericResId != 0) {
                carImageDisplay.setImageResource(genericResId);
            } else {
                // If no image found at all, use default
                carImageDisplay.setImageResource(R.drawable.ic_launcher_background);
            }
        }
    }
}