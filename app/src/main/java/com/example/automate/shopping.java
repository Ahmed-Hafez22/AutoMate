package com.example.automate;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class shopping extends AppCompatActivity {

    FirebaseAuth mAuth;
    FirebaseFirestore db;
    ImageView backBtn;
    private ImageButton btnHome, btnCart, btnSearch, btnChat, btnProfile;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_shopping);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        setUpNavigation();
        backBtn = findViewById(R.id.backBtn);
        backBtn.setOnClickListener(v -> {
            Intent goToHomePage = new Intent(shopping.this, user.class);
            startActivity(goToHomePage);
            finish();
        });

        if (mAuth.getCurrentUser() == null) {
            Toast.makeText(this, "Please log in to see your car parts", Toast.LENGTH_SHORT).show();
        }

        findViewById(R.id.chatBtn).setOnClickListener(v -> startActivity(new Intent(shopping.this, ChatBotActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (mAuth.getCurrentUser() != null) {
            fetchUserAndLoadStock();
        }
    }

    private void setUpNavigation() {
        btnHome = findViewById(R.id.btn_Home);
        btnCart = findViewById(R.id.btn_Cart);
        btnSearch = findViewById(R.id.btn_Search);
        btnChat = findViewById(R.id.btn_Chat);
        btnProfile = findViewById(R.id.btn_Profile);

        updateNavigationState(btnCart);

        btnHome.setOnClickListener(v -> {
            startActivity(new Intent(shopping.this, user.class));
            finish();
        });

        btnProfile.setOnClickListener(v -> {
            startActivity(new Intent(shopping.this, userProfile.class));
        });
        btnChat.setOnClickListener(view -> {
            Toast.makeText(this, "Coming Soon", Toast.LENGTH_SHORT).show();
        });
    }

    private void updateNavigationState(ImageButton selectedBtn) {
        btnHome.setSelected(false);
        btnCart.setSelected(false);
        btnSearch.setSelected(false);
        btnChat.setSelected(false);
        btnProfile.setSelected(false);
        selectedBtn.setSelected(true);
    }

    private void fetchUserAndLoadStock() {
        SharedPreferences sharedPref = getSharedPreferences("UserCarData", Context.MODE_PRIVATE);
        String savedBrand = sharedPref.getString("saved_car_brand", null);
        String savedModel = sharedPref.getString("saved_car_model", null);
        String savedColor = sharedPref.getString("saved_car_color", null);

        if (savedBrand != null && savedModel != null) {
            updateCarBanner(savedBrand, savedModel, savedColor);
            loadProducts(savedBrand, savedModel);
        } else {
            String uid = mAuth.getCurrentUser().getUid();
            db.collection("cars").whereEqualTo("userId", uid).get()
                    .addOnSuccessListener(queryDocumentSnapshots -> {
                        if (!queryDocumentSnapshots.isEmpty()) {
                            DocumentSnapshot carDoc = queryDocumentSnapshots.getDocuments().get(0);
                            String brand = carDoc.getString("brand");
                            String model = carDoc.getString("model");
                            String color = carDoc.getString("color");

                            // Save as default
                            SharedPreferences.Editor editor = sharedPref.edit();
                            editor.putString("saved_car_brand", brand);
                            editor.putString("saved_car_model", model);
                            editor.putString("saved_car_color", color);
                            editor.apply();

                            updateCarBanner(brand, model, color);
                            loadProducts(brand, model);
                        } else {
                            Toast.makeText(this, "No car found for this user.", Toast.LENGTH_SHORT).show();
                            loadProducts("Nissan", "Sunny"); // Default fallback
                        }
                    }).addOnFailureListener(e -> {
                        Toast.makeText(this, "Failed to load car info", Toast.LENGTH_SHORT).show();
                    });
        }
    }

    private void updateCarBanner(String brand, String model, String color) {
        ImageView topCarImage = findViewById(R.id.topCarImage);

        if (brand != null && model != null) {
            String safeColor = (color != null) ? color.toLowerCase() : "white";
            String resourceName = "car_" + brand.toLowerCase() + "_" + model.toLowerCase() + "_" + safeColor;

            int resId = getResources().getIdentifier(resourceName, "drawable", getPackageName());

            if (resId != 0) {
                topCarImage.setImageTintList(null);
                topCarImage.setImageResource(resId);
            } else {
                topCarImage.setImageResource(R.drawable.ic_launcher_background);
            }
        }
    }

    private void loadProducts(String brand, String model) {
        db.collection("products")
                .whereEqualTo("carBrand", brand)
                .whereEqualTo("carModel", model)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (!queryDocumentSnapshots.isEmpty()) {
                        for (DocumentSnapshot doc : queryDocumentSnapshots.getDocuments()) {
                            Product product = doc.toObject(Product.class);
                            if (product != null) {
                                updateProductCard(product);
                            }
                        }
                    }
                }).addOnFailureListener(e -> {
                    Toast.makeText(this, "Error loading stock", Toast.LENGTH_SHORT).show();
                });
    }

    private void updateProductCard(Product product) {
        TextView nameView = null;
        ImageView imageView = null;
        View cardView = null;

        // Map product names to XML IDs
        switch (product.getName()) {
            case "Front Grille":
                nameView = findViewById(R.id.txtGrille);
                imageView = findViewById(R.id.imgGrille);
                break;
            case "Multimedia Screen":
                nameView = findViewById(R.id.txtScreen);
                imageView = findViewById(R.id.imgScreen);
                break;
            case "Tail Lights":
                nameView = findViewById(R.id.txtTail);
                imageView = findViewById(R.id.imgTail);
                break;
            case "Head Lights":
                nameView = findViewById(R.id.txtHead);
                imageView = findViewById(R.id.imgHead);
                break;
            case "Side Mirror":
                nameView = findViewById(R.id.txtSideMirror);
                imageView = findViewById(R.id.imgSideMirror);
                break;
            case "Rear View Mirror":
                nameView = findViewById(R.id.txtRearMirror);
                imageView = findViewById(R.id.imgRearMirror);
                break;
            case "Windshield Wipers":
                nameView = findViewById(R.id.txtWipers);
                imageView = findViewById(R.id.imgWipers);
                break;
            case "Power Switch Master":
                nameView = findViewById(R.id.txtPowerSwitch);
                imageView = findViewById(R.id.imgPowerSwitch);
                break;
        }

        if (nameView != null) {
            // Get the card parent for click listener
            if (nameView.getParent() != null && nameView.getParent().getParent() instanceof View) {
                cardView = (View) nameView.getParent().getParent();
            }

            if (product.getStock() <= 0) {
                nameView.setText(product.getName() + " (Out of Stock)");
                nameView.setTextColor(Color.RED);
            } else {
                nameView.setText(product.getName());
                nameView.setTextColor(Color.WHITE);
            }

            String base64String = product.getImageBase64();
            if (imageView != null && base64String != null && !base64String.isEmpty()) {
                try {
                    if (base64String.contains(",")) {
                        base64String = base64String.substring(base64String.indexOf(",") + 1);
                    }
                    byte[] decodedString = android.util.Base64.decode(base64String, android.util.Base64.DEFAULT);
                    android.graphics.Bitmap decodedByte = android.graphics.BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
                    imageView.setImageBitmap(decodedByte);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            if (cardView != null) {
                cardView.setOnClickListener(v -> {
                    Intent intent = new Intent(shopping.this, partDetails.class);
                    intent.putExtra("name", product.getName());
                    intent.putExtra("price", product.getPrice());
                    intent.putExtra("stock", product.getStock());
                    intent.putExtra("image", product.getImageBase64());
                    startActivity(intent);
                });
            }
        }
    }
}