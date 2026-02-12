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
    String socialName, socialEmail, socialPhoto;
    boolean isSocialLogin;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_user_type);

        socialName = getIntent().getStringExtra("SOCIAL_NAME");
        socialEmail = getIntent().getStringExtra("SOCIAL_EMAIL");
        socialPhoto = getIntent().getStringExtra("SOCIAL_PHOTO");
        isSocialLogin = getIntent().getBooleanExtra("IS_SOCIAL_LOGIN", false);

        backBtn = findViewById(R.id.backBtn);
        engButton = findViewById(R.id.engBtn);
        userBtn = findViewById(R.id.userBtn);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        backBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent goBack = new Intent(user_type.this, welcome2.class);
                startActivity(goBack);
                finish();
            }
        });
        

        engButton.setOnClickListener(v -> {
            engButton.setText("Coming Soon");
            Toast.makeText(this, "Coming Soon", Toast.LENGTH_SHORT).show();
        });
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

                    Intent intent;
                    if (finalType.equals("User")) {
                        intent = new Intent(user_type.this, user_car_reg.class);
                    } else {
                        intent = new Intent(user_type.this, Engineer.class);
                    }

                    intent.putExtra("SOCIAL_NAME", socialName);
                    intent.putExtra("SOCIAL_EMAIL", socialEmail);
                    intent.putExtra("SOCIAL_PHOTO", socialPhoto);
                    intent.putExtra("IS_SOCIAL_LOGIN", isSocialLogin);

                    startActivity(intent);
                    finish();

                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}