package com.example.automate;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import android.content.Intent;
import android.graphics.Color;
import android.view.View;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Base64;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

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
        backBtn.setOnClickListener(v -> finish());

        if (mAuth.getCurrentUser() != null) {
            fetchUserAndLoadStock();
        } else {
            Toast.makeText(this, "Please log in to see your car parts", Toast.LENGTH_SHORT).show();
        }

        findViewById(R.id.chatBtn).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(shopping.this, ChatBotActivity.class));
            }
        });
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
            updateNavigationState(btnHome);
            finish();
        });

        btnProfile.setOnClickListener(v -> {
            startActivity(new Intent(shopping.this, userProfile.class));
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

    private void addCarParts(String brand, String model) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        List<Product> products = new ArrayList<>();
        String modifiedBrand = brand.toLowerCase();
        String modifiedModel = model.toLowerCase();
        products.add(new Product(modifiedBrand + "_" + modifiedModel + "_grille", "Front Grille", "2000 EPG", brand, model, 10, null));
        products.add(new Product(modifiedBrand + "_" + modifiedModel + "_screen", "Multimedia Screen", "450 EPG", brand, model, 15, null));
        products.add(new Product(modifiedBrand + "_" + modifiedModel + "_tail", "Tail Lights", "2000 EPG", brand, model, 8, null));
        products.add(new Product(modifiedBrand + "_" + modifiedModel + "_head", "Head Lights", "2400 EPG", brand, model, 5, null));
        products.add(new Product(modifiedBrand + "_" + modifiedModel + "_side_mirror", "Side Mirror", "110 EPG", brand, model, 20, null));
        products.add(new Product(modifiedBrand + "_" + modifiedModel + "_rear_mirror", "Rear View Mirror", "110 EPG", brand, model, 12, null));
        products.add(new Product(modifiedBrand + "_" + modifiedModel + "_wipers", "Windshield Wipers", "350 EPG", brand, model, 30, null));
        products.add(new Product(modifiedBrand + "_" + modifiedModel + "_power", "Power Switch Master", "850 EPG", brand, model, 0, null));

        for (Product p : products) {
            db.collection("products")
                    .document(p.getItemId())
                    .set(p)
                    .addOnSuccessListener(aVoid -> System.out.println("Uploaded: " + p.getName() + " for " + brand))
                    .addOnFailureListener(e -> System.out.println("Error: " + p.getName()));
        }
    }

    private void fetchUserAndLoadStock() {
        String uid = mAuth.getCurrentUser().getUid();

        db.collection("cars").whereEqualTo("userId", uid).get().addOnSuccessListener(queryDocumentSnapshots -> {
            if (!queryDocumentSnapshots.isEmpty()) {
                DocumentSnapshot carDoc = queryDocumentSnapshots.getDocuments().get(0);
                String brand = carDoc.getString("brand");
                String model = carDoc.getString("model");
                String color = carDoc.getString("color");

                updateCarBanner(brand, model, color);
                loadProducts(brand, model);
            } else {
                Toast.makeText(this, "No car found for this user. Showing default.", Toast.LENGTH_SHORT).show();
                loadProducts("Nissan", "Sunny");
            }
        }).addOnFailureListener(e -> {
            Toast.makeText(this, "Failed to load car info", Toast.LENGTH_SHORT).show();
        });
    }

    private void updateCarBanner(String brand, String model, String color) {
        ImageView topCarImage = findViewById(R.id.topCarImage);

        if (brand != null && model != null && color != null) {
            String resourceName = "car_" + brand.toLowerCase() + "_" + model.toLowerCase() + "_" + color.toLowerCase();

            System.out.println("DEBUG: Looking for drawable named: " + resourceName);

            int resId = getResources().getIdentifier(resourceName, "drawable", getPackageName());

            if (resId != 0) {
                topCarImage.setImageTintList(null);
                topCarImage.setImageResource(resId);
            } else {
                System.out.println("DEBUG: Drawable not found! Displaying default.");
                topCarImage.setImageResource(R.drawable.ic_launcher_background);
            }
        }
    }

    private void loadProducts(String brand, String model) {
        db.collection("products").whereEqualTo("carBrand", brand).whereEqualTo("carModel", model).get()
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

        switch (product.getName()) {
            case "Front Grille":
                nameView = findViewById(R.id.txtGrille);
                imageView = findViewById(R.id.imgGrille);
                cardView = (View) nameView.getParent().getParent();
                break;
            case "Multimedia Screen":
                nameView = findViewById(R.id.txtScreen);
                imageView = findViewById(R.id.imgScreen);
                cardView = (View) nameView.getParent().getParent();
                break;
            case "Tail Lights":
                nameView = findViewById(R.id.txtTail);
                imageView = findViewById(R.id.imgTail);
                cardView = (View) nameView.getParent().getParent();
                break;
            case "Head Lights":
                nameView = findViewById(R.id.txtHead);
                imageView = findViewById(R.id.imgHead);
                cardView = (View) nameView.getParent().getParent();
                break;
            case "Side Mirror":
                nameView = findViewById(R.id.txtSideMirror);
                imageView = findViewById(R.id.imgSideMirror);
                cardView = (View) nameView.getParent().getParent();
                break;
            case "Rear View Mirror":
                nameView = findViewById(R.id.txtRearMirror);
                imageView = findViewById(R.id.imgRearMirror);
                cardView = (View) nameView.getParent().getParent();
                break;
            case "Windshield Wipers":
                nameView = findViewById(R.id.txtWipers);
                imageView = findViewById(R.id.imgWipers);
                cardView = (View) nameView.getParent().getParent();
                break;
            case "Power Switch Master":
                nameView = findViewById(R.id.txtPowerSwitch);
                imageView = findViewById(R.id.imgPowerSwitch);
                cardView = (View) nameView.getParent().getParent();
                break;
        }

        if (nameView != null) {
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