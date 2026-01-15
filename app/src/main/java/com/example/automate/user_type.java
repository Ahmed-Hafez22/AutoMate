package com.example.automate;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class user_type extends AppCompatActivity {

    FirebaseAuth mAuth;
    FirebaseFirestore db;
    ImageButton backBtn;
    Button engButton, userBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_user_type);

        // Connect XML with Java
        backBtn = findViewById(R.id.backBtn);
        engButton = findViewById(R.id.engBtn);
        userBtn = findViewById(R.id.userBtn);

        //Initialize Firebase Tools
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        //setUpBtns
        backBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent goBack = new Intent(user_type.this, welcome2.class);
                startActivity(goBack);
                finish();
            }
        });
        engButton.setOnClickListener(v -> saveUserType("Automotive Engineer"));
        userBtn.setOnClickListener(v -> saveUserType("User"));
    }

    private void saveUserType(String userType) {
        String userId = mAuth.getCurrentUser().getUid();

        db.collection("users").document(userId)
                .update("userType", userType)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Profile Updated!", Toast.LENGTH_SHORT).show();
                    if (userType.matches("User"))
                    {
                        goToCarReg();
                    }
                    else
                    {
                        goToEngineerPage();
                    }

                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });

    }

    private void goToEngineerPage() {
    }

    private void goToCarReg() {
        Intent goToCarReg = new Intent(user_type.this, user_car_reg.class);
        startActivity(goToCarReg);
        finish();
    }
}