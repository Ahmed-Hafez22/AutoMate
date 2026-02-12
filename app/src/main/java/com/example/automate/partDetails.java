package com.example.automate;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.util.Base64;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.button.MaterialButton;

import java.util.HashMap;
import java.util.Map;

public class partDetails extends AppCompatActivity {

    private ImageView productImage, backBtn;
    private TextView partNameTv, partPriceTv, partDescriptionTv, cartBadgeTv;
    private MaterialButton addToCartButton;
    private LinearLayout bottomSheet;
    private BottomSheetBehavior<LinearLayout> bottomSheetBehavior;
    private ImageButton cartButton;

    private String name, price, imageBase64;
    private int stock;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_part_details);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initViews();
        getIncomingIntent();
        setupBottomSheet();
        setupListener();
        getCartCount();
    }

    private void initViews() {
        productImage = findViewById(R.id.productImage);
        backBtn = findViewById(R.id.backButton);
        partNameTv = findViewById(R.id.partName);
        partPriceTv = findViewById(R.id.partPrice);
        partDescriptionTv = findViewById(R.id.partDescription);
        addToCartButton = findViewById(R.id.addToCartButton);
        bottomSheet = findViewById(R.id.bottomSheet);
        cartButton = findViewById(R.id.cartButton);
        cartBadgeTv = findViewById(R.id.cartBadge);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }
    }

    private void getIncomingIntent() {
        if (getIntent().hasExtra("name") && getIntent().hasExtra("price")) {
            name = getIntent().getStringExtra("name");
            price = getIntent().getStringExtra("price");
            imageBase64 = getIntent().getStringExtra("image");
            stock = getIntent().getIntExtra("stock", 0);

            partNameTv.setText(name);
            partPriceTv.setText(price);

            String generalDesc = getGeneralDescription(name);
            partDescriptionTv.setText(generalDesc);

            if (imageBase64 != null && !imageBase64.isEmpty()) {
                decodeAndSetImage(imageBase64);
            }
        }
    }

    private void setupBottomSheet() {
        bottomSheetBehavior = BottomSheetBehavior.from(bottomSheet);

        bottomSheetBehavior.setState(BottomSheetBehavior.STATE_EXPANDED);

        bottomSheetBehavior.setSkipCollapsed(true);

        bottomSheetBehavior.setHideable(false);

        bottomSheetBehavior.addBottomSheetCallback(new BottomSheetBehavior.BottomSheetCallback() {
            @Override
            public void onStateChanged(@NonNull View bottomSheet, int newSheet) {
                if (newSheet == BottomSheetBehavior.STATE_COLLAPSED) {
                    bottomSheetBehavior.setState(BottomSheetBehavior.STATE_EXPANDED);
                }
            }

            @Override
            public void onSlide(@NonNull View bottomSheet, float slideOffset) {}
        });
    }

    private void setupListener() {
        backBtn.setOnClickListener(v -> finish());

        addToCartButton.setOnClickListener(v -> {
            if (stock > 0) {
                if (mAuth.getCurrentUser() != null) {
                    String userId = mAuth.getCurrentUser().getUid();

                    double priceValue = 0.0;
                    try {
                        String cleanPrice = price.replaceAll("[^0-9.]", "");
                        priceValue = Double.parseDouble(cleanPrice);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }

                    Map<String, Object> cartItem = new HashMap<>();
                    cartItem.put("name", name);
                    cartItem.put("price", priceValue);
                    cartItem.put("imageBase64", imageBase64);
                    cartItem.put("quantity", 1);

                    db.collection("users").document(userId).collection("cart")
                            .document(name)
                            .set(cartItem)
                            .addOnSuccessListener(aVoid -> {
                                Toast.makeText(this, name + " added successfully", Toast.LENGTH_SHORT).show();
                                updateCartBadgeRealTime();
                            }).addOnFailureListener(e -> {
                                Toast.makeText(this, "Failed to add to cart", Toast.LENGTH_SHORT).show();
                            });
                } else {
                    Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "Sorry, this item is out of stock.", Toast.LENGTH_SHORT).show();
            }
        });

        bottomSheetBehavior.setDraggable(true);

        cartButton.setOnClickListener(view -> {
            Intent goToShoppingCart = new Intent(partDetails.this, ShoppingCart.class);
            startActivity(goToShoppingCart);
        });
    }

    private void updateCartBadgeRealTime() {
        if (mAuth.getCurrentUser() == null) return;

        String userId = mAuth.getCurrentUser().getUid();

        db.collection("users").document(userId).collection("cart")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    int count = queryDocumentSnapshots.size();
                    updateCartBadge(count);
                });
    }

    private void updateCartBadge(int count) {
        if (count > 0) {
            cartBadgeTv.setText(String.valueOf(count));
            cartBadgeTv.setVisibility(View.VISIBLE);
        } else {
            cartBadgeTv.setVisibility(View.GONE);
        }
    }

    private void getCartCount() {
        updateCartBadgeRealTime();
    }

    private void decodeAndSetImage(String base64String) {
        try {
            if (base64String.contains(",")) {
                base64String = base64String.substring(base64String.indexOf(",") + 1);
            }
            byte[] decodedString = Base64.decode(base64String, Base64.DEFAULT);
            Bitmap decodedByte = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
            productImage.setImageBitmap(decodedByte);
        } catch (Exception e) {
            e.printStackTrace();
            productImage.setImageResource(R.drawable.ic_launcher_background);
        }
    }

    private String getGeneralDescription(String partName) {
        if (partName == null) return "No description available.";
        String lowerName = partName.toLowerCase();

        if (lowerName.contains("tail") || lowerName.contains("light")) {
            return "• Tail lights are safety lighting devices mounted at the back of the vehicle.\n\n" +
                    "• They illuminate when the headlights are on and signal braking, reversing, and turning.\n\n" +
                    "• Their design enhances safety and compliance with road regulations.";
        } else if (lowerName.contains("screen") || lowerName.contains("multimedia")) {
            return "• This OEM dashboard fascia is designed to securely house the vehicle's multimedia screen.\n\n" +
                    "• It ensures precise alignment and maintains the factory-integrated appearance.\n\n" +
                    "• Provides durable structural support matching the car's original design.";
        } else if (lowerName.contains("head") && lowerName.contains("light")) {
            return "• Headlights light up the road ahead and make sure your car is visible to others.\n\n" +
                    "• They play a key role in safe driving, especially at night or in foggy weather.\n\n" +
                    "• Today's headlights combine strong lighting performance with stylish looks.";
        } else if (lowerName.contains("mirror") && lowerName.contains("side")) {
            return "• The side mirror glass provides a clear rear and side view to enhance driving safety.\n\n" +
                    "• Designed to fit securely within the mirror housing and offer reliable visibility.";
        } else if (lowerName.contains("wiper")) {
            return "• The windshield wiper is a vital component that ensures clear visibility while driving.\n\n" +
                    "• Removes rain, dust, and debris using a rubber blade that moves back and forth.";
        } else if (lowerName.contains("grille")) {
            return "• The front grille allows airflow to the engine compartment, cooling the radiator.\n\n" +
                    "• Protects the engine from road debris while defining the vehicle's aesthetic.";
        } else {
            return "• This is a genuine high-quality replacement part designed to fit your specific vehicle model.\n\n" +
                    "• Ensure compatibility before purchase.\n\n" +
                    "• Includes standard warranty and support.";
        }
    }
}