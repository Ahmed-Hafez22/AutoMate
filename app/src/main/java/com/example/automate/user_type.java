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
import java.util.HashMap;
import java.util.Map;
import com.google.firebase.firestore.SetOptions;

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
        final String finalType = (userType.contains("Engineer")) ? "Engineer" : "User";

        String userId = mAuth.getCurrentUser().getUid();
        String email = mAuth.getCurrentUser().getEmail();

        Map<String, Object> userMap = new HashMap<>();
        userMap.put("userId", userId);
        userMap.put("email", email);
        userMap.put("userType", finalType);

        db.collection("users").document(userId)
                .set(userMap, SetOptions.merge())
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Profile Created!", Toast.LENGTH_SHORT).show();

                    if (finalType.equals("User")) {
                        goToCarReg();
                    } else {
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