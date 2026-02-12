package com.example.automate;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class userCars extends AppCompatActivity {

    private RecyclerView recyclerView;
    private CarAdapter adapter;
    private List<DocumentSnapshot> carList;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_user_cars);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.rootLayout), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        recyclerView = findViewById(R.id.carsRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        carList = new ArrayList<>();

        findViewById(R.id.addCarBtn).setOnClickListener(view -> {
            Intent goToCarReg = new Intent(userCars.this, user_car_reg.class);
            startActivity(goToCarReg);
        });

        findViewById(R.id.backBtn).setOnClickListener(view -> finish());

        loadUserCars();
    }

    private void loadUserCars() {
        if (mAuth.getCurrentUser() == null) return;
        String uid = mAuth.getCurrentUser().getUid();

        db.collection("cars")
                .whereEqualTo("userId", uid)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (!queryDocumentSnapshots.isEmpty()) {
                        carList.clear();
                        carList.addAll(queryDocumentSnapshots.getDocuments());

                        adapter = new CarAdapter(this, carList, this::selectCar);
                        recyclerView.setAdapter(adapter);
                    } else {
                        Toast.makeText(this, "No cars found.", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void selectCar(DocumentSnapshot doc) {
        String brand = doc.getString("brand");
        String model = doc.getString("model");
        String year = doc.getString("year");
        String color = doc.getString("color");

        if (brand == null || model == null) {
            Toast.makeText(this, "Error: Car data incomplete", Toast.LENGTH_SHORT).show();
            return;
        }

        SharedPreferences sharedPref = getSharedPreferences("UserCarData", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPref.edit();
        editor.putString("saved_car_brand", brand);
        editor.putString("saved_car_model", model);
        editor.putString("saved_car_year", year);
        editor.putString("saved_car_color", color);
        editor.apply();

        Toast.makeText(this, "Switched to " + brand + " " + model, Toast.LENGTH_SHORT).show();

        // Restart User Activity to force refresh
        Intent goToHomePage = new Intent(userCars.this, user.class);
        goToHomePage.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(goToHomePage);
        finish();
    }
}