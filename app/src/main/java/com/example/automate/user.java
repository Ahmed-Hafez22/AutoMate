package com.example.automate;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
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
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class user extends AppCompatActivity {

    FirebaseAuth mAuth;
    FirebaseFirestore db;
    ImageButton homeBtn, shoppingBtn, searchBtn, chatBtn, profileBtn, chatBotBtn, moreBtn;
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

        carNameText = findViewById(R.id.car_name);
        carImageDisplay = findViewById(R.id.car_image);
        homeBtn = findViewById(R.id.btn_Home);
        shoppingBtn = findViewById(R.id.btn_Shopping);
        searchBtn = findViewById(R.id.btn_Search);
        chatBtn = findViewById(R.id.btn_chat);
        profileBtn = findViewById(R.id.btn_profile);
        chatBotBtn = findViewById(R.id.btn_ChatAi);
        moreBtn = findViewById(R.id.btn_More);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        updateNavigationState(homeBtn);

        shoppingBtn.setOnClickListener(v -> {
            updateNavigationState(shoppingBtn);
            Intent goToShopping = new Intent(user.this, shopping.class);
            startActivity(goToShopping);
            finish();
        });
        moreBtn.setOnClickListener(v -> {
            Intent goToSettings = new Intent(user.this, Setting.class);
            startActivity(goToSettings);
        });
        chatBotBtn.setOnClickListener(v -> {
            Intent goToAIBot = new Intent(user.this, ChatBotActivity.class);
            startActivity(goToAIBot);
        });
        profileBtn.setOnClickListener(v -> {
            Intent goToProfile = new Intent(user.this, userProfile.class);
            startActivity(goToProfile);
        });
        chatBtn.setOnClickListener(view -> {
            Toast.makeText(this, "Coming Soon", Toast.LENGTH_SHORT).show();
        });

        checkForMissingData();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadSelectedCar();
        updateSettingsBadge();
    }

    private void loadSelectedCar() {
        SharedPreferences sharedPref = getSharedPreferences("UserCarData", Context.MODE_PRIVATE);
        String savedBrand = sharedPref.getString("saved_car_brand", null);
        String savedModel = sharedPref.getString("saved_car_model", null);
        String savedYear = sharedPref.getString("saved_car_year", null);
        String savedColor = sharedPref.getString("saved_car_color", null);

        if (savedBrand != null && savedModel != null) {
            updateCarUI(savedBrand, savedModel, savedYear, savedColor);
        } else {
            if (mAuth.getCurrentUser() != null) {
                loadUserCarFromDB(mAuth.getCurrentUser().getUid());
            }
        }
    }

    private void updateNavigationState(ImageButton btnName) {
        homeBtn.setSelected(false);
        shoppingBtn.setSelected(false);
        chatBtn.setSelected(false);
        searchBtn.setSelected(false);
        btnName.setSelected(true);
    }

    private void checkForMissingData() {
        if (mAuth.getCurrentUser() == null) return;
        String uid = mAuth.getCurrentUser().getUid();

        db.collection("users").document(uid).get()
                .addOnSuccessListener(document -> {
                    if (document.exists()) {
                        String address = document.getString("address");
                        String phoneNumber = document.getString("phoneNumber");
                        String email = document.getString("email");
                        String birthDate = document.getString("birthDate");
                        String gender = document.getString("gender");

                        if (address == null || address.isEmpty()) {
                            addNotification(uid, "address_missing", "Action Required: Missing Address", "Please go to your profile and add your address");
                        }
                        if (phoneNumber == null || phoneNumber.isEmpty()) {
                            addNotification(uid, "phone_number_missing", "Action Required: Missing Phone Number", "Please go to your profile and add your phone number");
                        }
                        if (email == null || email.isEmpty()) {
                            addNotification(uid, "email_missing", "Action Required: Missing Email", "Facebook Couldn't catch your email address, Please go to your profile and add your email");
                        }
                        if (birthDate == null || birthDate.isEmpty()) {
                            addNotification(uid, "birthDate_missing", "Action Required: Missing BirthDate", "Please go to your profile and add your birthDate");
                        }
                        if (gender == null || gender.isEmpty() || gender.equals("Select Gender")) {
                            addNotification(uid, "gender_missing", "Action Required: Missing Gender", "Please go to your profile and choose your Gender");
                        }
                    }
                });
    }

    private void addNotification(String uid, String notifId, String notifTitle, String notifMsg) {
        DocumentReference ref = db.collection("users").document(uid)
                .collection("notifications").document(notifId);

        ref.get().addOnCompleteListener(task -> {
            if (task.isSuccessful() && !task.getResult().exists()) {
                Map<String, Object> notifData = new HashMap<>();
                notifData.put("id", notifId);
                notifData.put("title", notifTitle);
                notifData.put("message", notifMsg);
                notifData.put("timestamp", System.currentTimeMillis());
                notifData.put("isRead", false);

                ref.set(notifData).addOnSuccessListener(aVoid -> updateSettingsBadge());
            }
        });
    }

    private void updateSettingsBadge() {
        TextView homeBadge = findViewById(R.id.homeBadge);
        if (homeBadge == null || mAuth.getCurrentUser() == null) return;

        String uid = mAuth.getCurrentUser().getUid();
        db.collection("users").document(uid).collection("notifications")
                .whereEqualTo("isRead", false)
                .addSnapshotListener((snapshots, e) -> {
                    if (e != null || snapshots == null) return;
                    int count = snapshots.size();
                    if (count > 0) {
                        homeBadge.setVisibility(View.VISIBLE);
                        homeBadge.setText(String.valueOf(count));
                    } else {
                        homeBadge.setVisibility(View.GONE);
                    }
                });
    }

    private void loadUserCarFromDB(String userId) {
        db.collection("cars")
                .whereEqualTo("userId", userId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (!queryDocumentSnapshots.isEmpty()) {
                        DocumentSnapshot document = queryDocumentSnapshots.getDocuments().get(0);

                        String brand = document.getString("brand");
                        String model = document.getString("model");
                        String year = document.getString("year");
                        String color = document.getString("color");

                        SharedPreferences sharedPref = getSharedPreferences("UserCarData", Context.MODE_PRIVATE);
                        SharedPreferences.Editor editor = sharedPref.edit();
                        editor.putString("saved_car_brand", brand);
                        editor.putString("saved_car_model", model);
                        editor.putString("saved_car_year", year);
                        editor.putString("saved_car_color", color);
                        editor.apply();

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

        String fullName = brand + " " + model;
        carNameText.setText(fullName);

        String cleanBrand = brand.toLowerCase().trim();
        String cleanModel = model.toLowerCase().trim();
        String cleanColor = (color != null) ? color.toLowerCase().trim() : "white";

        String specificYearKey = "car_" + cleanBrand + "_" + cleanModel + "_" + year;
        int imageResId = getResources().getIdentifier(specificYearKey, "drawable", getPackageName());

        if (imageResId != 0) {
            carImageDisplay.setImageResource(imageResId);
        } else {
            String genericKey = "car_" + cleanBrand + "_" + cleanModel + "_" + cleanColor;
            int genericResId = getResources().getIdentifier(genericKey, "drawable", getPackageName());

            if (genericResId != 0) {
                carImageDisplay.setImageResource(genericResId);
            } else {
                carImageDisplay.setImageResource(R.drawable.ic_launcher_background);
            }
        }
    }
}