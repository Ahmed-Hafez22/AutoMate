package com.example.automate;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.text.style.ForegroundColorSpan;
import android.text.style.UnderlineSpan;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.FutureTarget;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.EmailAuthProvider;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import java.io.ByteArrayOutputStream;
import java.util.HashMap;
import java.util.Map;

public class user_car_reg extends AppCompatActivity {

    FirebaseAuth mAuth;
    FirebaseFirestore db;

    EditText carField, modelField, manuYearField, confirmPasswordField, addressField;
    CheckBox termsBox;
    Button nextBtn;
    ImageButton backBtn;

    ImageView carDisplayImage;
    View boxRed, boxBlack, boxWhite;
    View carPreviewContainer;
    ImageButton togglePreviewBtn;

    private String finalBase64Image = "";
    private boolean isSocialLogin = false;
    private String selectedColor = "white";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_user_car_reg);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        carField = findViewById(R.id.carField);
        modelField = findViewById(R.id.carModel);
        manuYearField = findViewById(R.id.manuYearField);
        confirmPasswordField = findViewById(R.id.confirmPasswordField);
        addressField = findViewById(R.id.addressField);
        backBtn = findViewById(R.id.backBtn);
        nextBtn = findViewById(R.id.nextBtn);
        termsBox = findViewById(R.id.termsBox);

        // Preview Views
        carDisplayImage = findViewById(R.id.carDisplayImage);
        boxRed = findViewById(R.id.boxRed);
        boxBlack = findViewById(R.id.boxBlack);
        boxWhite = findViewById(R.id.boxWhite);
        carPreviewContainer = findViewById(R.id.carPreviewContainer);
        togglePreviewBtn = findViewById(R.id.togglePreviewBtn);

        isSocialLogin = getIntent().getBooleanExtra("IS_SOCIAL_LOGIN", false);
        String socialPhoto = getIntent().getStringExtra("SOCIAL_PHOTO");

        if (isSocialLogin) {
            confirmPasswordField.setVisibility(View.GONE);
            addressField.setVisibility(View.GONE);

            if (findViewById(R.id.labelConfirm) != null) findViewById(R.id.labelConfirm).setVisibility(View.INVISIBLE);
            if (findViewById(R.id.labelAddress) != null) findViewById(R.id.labelAddress).setVisibility(View.INVISIBLE);
            if (findViewById(R.id.passwordToggle) != null) findViewById(R.id.passwordToggle).setVisibility(View.INVISIBLE);

            if (socialPhoto != null && !socialPhoto.isEmpty()) {
                downloadSocialPhoto(socialPhoto);
            }
        }

        setUpPasswordToggle(findViewById(R.id.passwordToggle), confirmPasswordField);
        setUpColorLogic();
        setUpDynamicImageLoading();
        setUpPreviewToggle();

        backBtn.setOnClickListener(v -> {
            Intent goBack = new Intent(user_car_reg.this, user_type.class);
            startActivity(goBack);
            finish();
        });

        nextBtn.setOnClickListener(v -> attemptCarRegistration());

        SpannableString privacyAndPolicy = new SpannableString("I Agree with Privacy and Policy");
        int blueColor = Color.parseColor("#018EDE");
        privacyAndPolicy.setSpan(new UnderlineSpan(), 13, 20, 0);
        privacyAndPolicy.setSpan(new ForegroundColorSpan(blueColor), 13, 20, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        privacyAndPolicy.setSpan(new UnderlineSpan(), 25, 31, 0);
        privacyAndPolicy.setSpan(new ForegroundColorSpan(blueColor), 25, 31, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        termsBox.setText(privacyAndPolicy);
    }

    private void downloadSocialPhoto(String url) {
        nextBtn.setEnabled(false);
        nextBtn.setText("Downloading Photo...");
        nextBtn.setBackgroundColor(Color.GRAY);

        new Thread(() -> {
            try {
                FutureTarget<Bitmap> futureTarget = Glide.with(this)
                        .asBitmap()
                        .load(url)
                        .submit();

                Bitmap bitmap = futureTarget.get();

                ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
                bitmap.compress(Bitmap.CompressFormat.JPEG, 80, outputStream);
                byte[] byteArr = outputStream.toByteArray();

                finalBase64Image = android.util.Base64.encodeToString(byteArr, android.util.Base64.DEFAULT);

                runOnUiThread(() -> {
                    Toast.makeText(this, "Photo Ready!", Toast.LENGTH_SHORT).show();
                    nextBtn.setEnabled(true);
                    nextBtn.setText("Next");
                    nextBtn.setBackgroundColor(Color.parseColor("#018EDE")); // Restore Blue
                });

            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> {
                    Toast.makeText(this, "Photo Download Failed (Continuing without)", Toast.LENGTH_SHORT).show();
                    nextBtn.setEnabled(true);
                    nextBtn.setText("Next");
                    nextBtn.setBackgroundColor(Color.parseColor("#018EDE"));
                });
            }
        }).start();
    }

    private void attemptCarRegistration() {
        String car = carField.getText().toString().trim();
        String carModel = modelField.getText().toString().trim();
        String manuYear = manuYearField.getText().toString().trim();

        if (TextUtils.isEmpty(car)) { carField.setError("Car Brand is required"); return; }
        if (TextUtils.isEmpty(carModel)) { modelField.setError("Car Model is required"); return; }
        if (TextUtils.isEmpty(manuYear)) { manuYearField.setError("Year is required"); return; }
        if (!termsBox.isChecked()) {
            Toast.makeText(this, "Please accept the terms", Toast.LENGTH_SHORT).show();
            return;
        }

        if (isSocialLogin) {
            saveSocialUserAndCar(car, carModel, manuYear);
        } else {
            // Normal User Logic
            String address = addressField.getText().toString().trim();
            String confirmPass = confirmPasswordField.getText().toString().trim();

            if (TextUtils.isEmpty(address)) { addressField.setError("Address is required"); return; }
            if (TextUtils.isEmpty(confirmPass)) { confirmPasswordField.setError("Confirm password"); return; }

            FirebaseUser user = mAuth.getCurrentUser();
            if (user != null) {
                AuthCredential credential = EmailAuthProvider.getCredential(user.getEmail(), confirmPass);
                user.reauthenticate(credential).addOnSuccessListener(aVoid -> {
                    checkAddressAndSaveCar(user.getUid(), address, car, carModel, manuYear);
                }).addOnFailureListener(e -> {
                    confirmPasswordField.setError("Incorrect Password");
                });
            }
        }
    }

    private void saveSocialUserAndCar(String car, String model, String year) {
        String uid = mAuth.getCurrentUser().getUid();

        Map<String, Object> userData = new HashMap<>();
        userData.put("name", getIntent().getStringExtra("SOCIAL_NAME"));
        userData.put("email", getIntent().getStringExtra("SOCIAL_EMAIL"));

        if (!finalBase64Image.isEmpty()) {
            userData.put("profilePictureBase64", finalBase64Image);
        } else {
            android.util.Log.e("SAVE_ERROR", "Base64 Image is Empty!");
        }

        db.collection("users").document(uid)
                .set(userData, SetOptions.merge())
                .addOnSuccessListener(aVoid -> {
                    saveCarToCollection(uid, car, model, year);
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Error saving profile: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }


    private void checkAddressAndSaveCar(String uid, String address, String car, String carModel, String manuYear) {
        db.collection("users").document(uid).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        String storedAddress = documentSnapshot.getString("address");
                        if (storedAddress != null && storedAddress.equalsIgnoreCase(address)) {
                            saveCarToCollection(uid, car, carModel, manuYear);
                        } else {
                            addressField.setError("Address does not match your account record");
                            addressField.requestFocus();
                        }
                    }
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Error checking user data", Toast.LENGTH_SHORT).show());
    }

    private void saveCarToCollection(String uid, String car, String carModel, String manuYear) {
        Map<String, Object> carData = new HashMap<>();
        carData.put("userId", uid);
        carData.put("brand", car);
        carData.put("model", carModel);
        carData.put("year", manuYear);
        carData.put("color", selectedColor);

        db.collection("cars").add(carData)
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(this, "Car Registered Successfully!", Toast.LENGTH_SHORT).show();
                    goToMainPage(car, carModel, manuYear);
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Failed to register car", Toast.LENGTH_SHORT).show());
    }

    private void goToMainPage(String brand, String model, String year) {
        SharedPreferences sharedPref = getSharedPreferences("UserCarData", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPref.edit();
        editor.putString("saved_car_brand", brand);
        editor.putString("saved_car_model", model);
        editor.putString("saved_car_year", year);
        editor.putString("saved_car_color", selectedColor);
        editor.apply();

        Intent goToUserPage = new Intent(user_car_reg.this, user.class);
        startActivity(goToUserPage);
        finish();
    }

    private void setUpDynamicImageLoading() {
        TextWatcher imageUpdater = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override
            public void afterTextChanged(Editable s) {
                updateCarImage();
            }
        };
        carField.addTextChangedListener(imageUpdater);
        modelField.addTextChangedListener(imageUpdater);
    }

    private void setUpColorLogic() {
        boxRed.setOnClickListener(v -> { selectedColor = "red"; updateCarImage(); });
        boxBlack.setOnClickListener(v -> { selectedColor = "black"; updateCarImage(); });
        boxWhite.setOnClickListener(v -> { selectedColor = "white"; updateCarImage(); });
    }

    private void updateCarImage() {
        String brand = carField.getText().toString().trim().toLowerCase().replace(" ", "_");
        String model = modelField.getText().toString().trim().toLowerCase().replace(" ", "_");
        if (brand.isEmpty() || model.isEmpty()) {
            carDisplayImage.setImageResource(R.drawable.automate_logo);
            return;
        }
        String imageName = "car_" + brand + "_" + model + "_" + selectedColor;
        int resourceId = getResources().getIdentifier(imageName, "drawable", getPackageName());
        carDisplayImage.setImageResource(resourceId != 0 ? resourceId : R.drawable.automate_logo);
    }

    private void setUpPreviewToggle() {
        togglePreviewBtn.setOnClickListener(v -> {
            if (carPreviewContainer.getVisibility() == View.VISIBLE) {
                carPreviewContainer.setVisibility(View.GONE);
                togglePreviewBtn.setRotation(0);
            } else {
                carPreviewContainer.setVisibility(View.VISIBLE);
                togglePreviewBtn.setRotation(90);
            }
        });
    }

    private void setUpPasswordToggle(ImageButton toggleBtn, EditText field) {
        toggleBtn.setOnClickListener(v -> {
            if (field.getTransformationMethod().equals(PasswordTransformationMethod.getInstance())) {
                field.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
                toggleBtn.setImageResource(R.drawable.baseline_visibility_24);
            } else {
                field.setTransformationMethod(PasswordTransformationMethod.getInstance());
                toggleBtn.setImageResource(R.drawable.baseline_visibility_off_24);
            }
            field.setSelection(field.getText().length());
        });
    }
}