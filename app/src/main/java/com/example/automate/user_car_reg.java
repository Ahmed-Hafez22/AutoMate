package com.example.automate;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.TextUtils;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.text.style.ForegroundColorSpan;
import android.text.style.UnderlineSpan;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.Firebase;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.EmailAuthCredential;
import com.google.firebase.auth.EmailAuthProvider;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class user_car_reg extends AppCompatActivity {

    FirebaseAuth mAuth;
    FirebaseFirestore db;

    EditText carField, modelField, manuYearField, passwordField, addressField;

    CheckBox termsBox;

    Button nextBtn;
    ImageButton backBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_user_car_reg);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        carField = findViewById(R.id.carField);
        modelField = findViewById(R.id.carModel);
        manuYearField = findViewById(R.id.manuYearField);
        passwordField = findViewById(R.id.passwordField);
        addressField = findViewById(R.id.addressField);
        backBtn = findViewById(R.id.backBtn);
        nextBtn = findViewById(R.id.nextBtn);
        termsBox = findViewById(R.id.termsBox);

        setUpPasswordToggle(findViewById(R.id.passwordToggle), passwordField);
        backBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent goBack = new Intent(user_car_reg.this, user_type.class);
                startActivity(goBack);
                finish();
            }
        });
        nextBtn.setOnClickListener(v -> attemptCarRegistration());

    }

    private void attemptCarRegistration() {
        String car = carField.getText().toString().trim();
        String carModel = modelField.getText().toString().trim();
        String manuYear = manuYearField.getText().toString().trim();
        String address = addressField.getText().toString().trim();
        String password = passwordField.getText().toString().trim();

        if (TextUtils.isEmpty(car))
        {
            carField.setError("Car Brand is required");
            return;
        }
        if (TextUtils.isEmpty(carModel))
        {
            modelField.setError("Car Model is required");
            return;
        }
        if (TextUtils.isEmpty(manuYear))
        {
            manuYearField.setError("Car Manufacturing Year is required");
            return;
        }
        if (TextUtils.isEmpty(password))
        {
            passwordField.setError("Password validation is required");
            return;
        }
        if (TextUtils.isEmpty(address))
        {
            addressField.setError("Address is required");
        }

        FirebaseUser user = mAuth.getCurrentUser();

        if (user != null)
        {
            AuthCredential credential = EmailAuthProvider.getCredential(user.getEmail(), password);

            user.reauthenticate(credential).addOnSuccessListener(aVoid ->{
                checkAddressAndSaveCar(user.getUid(), address, car, carModel, manuYear);
            })
                    .addOnFailureListener(e -> {
                        passwordField.setError("Incorrect Password");
                        passwordField.requestFocus();
                    });
        }
    }

    private void checkAddressAndSaveCar(String uid, String address, String car, String carModel, String manuYear) {
        db.collection("users").document(uid).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists())
                    {
                        String storedAddress = documentSnapshot.getString("address");
                        if (storedAddress != null && storedAddress.equalsIgnoreCase(address))
                        {
                            saveCarToCollection(uid, car, carModel, manuYear);
                        }
                        else
                        {
                            addressField.setError("Wrong address");
                            addressField.requestFocus();
                        }
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Error checking user data", Toast.LENGTH_SHORT).show();
                });
    }

    private void saveCarToCollection(String uid, String car, String carModel, String manuYear) {
        Map<String, Object> carData = new HashMap<>();
        carData.put("userId", uid);
        carData.put("brand", car);
        carData.put("model", carModel);
        carData.put("year", manuYear);

        db.collection("cars").add(carData)
                .addOnSuccessListener(documentReference ->{
                    Toast.makeText(this, "Car Registered Successfully!", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to register car", Toast.LENGTH_SHORT).show();
                });

        goToMainPage(car, carModel, manuYear);
    }

    private void goToMainPage(String brand, String model, String year) {

        SharedPreferences sharedPref = getSharedPreferences("UserCarData", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPref.edit();

        // SAVE THEM SEPARATELY
        editor.putString("saved_car_brand", brand);
        editor.putString("saved_car_model", model);
        editor.putString("saved_car_year", year);

        editor.apply();


        Intent goToUserPage = new Intent(user_car_reg.this, user.class);
        startActivity(goToUserPage);
        finish();
    }

    private void setUpPasswordToggle(ImageButton toggleBtn, EditText field) {
        toggleBtn.setOnClickListener(v -> {
            if (field.getTransformationMethod().equals(PasswordTransformationMethod.getInstance())) {
                // Reveal Password
                field.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
                toggleBtn.setImageResource(R.drawable.baseline_visibility_24);
            } else {
                // Hide Password
                field.setTransformationMethod(PasswordTransformationMethod.getInstance());
                toggleBtn.setImageResource(R.drawable.baseline_visibility_off_24);
            }
            // Keep cursor at the end of the text
            field.setSelection(field.getText().length());
        });
    }
}