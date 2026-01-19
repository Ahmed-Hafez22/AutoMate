package com.example.automate;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.Image;
import android.net.Uri;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import android.provider.MediaStore;
import android.util.Base64;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.android.material.imageview.ShapeableImageView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class userProfile extends AppCompatActivity {

    private TextInputEditText etName, etBirthDate, etEmail, etMobile;
    private AutoCompleteTextView actvGender;
    private TextView saveBtn;
    private ImageView backBtn;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private String CurrentUserId;
    private ImageView profilePicture;

    ActivityResultLauncher<Intent> cameraLuncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result ->{
        if (result.getResultCode() == RESULT_OK && result.getData() != null) {
            Bundle extras = result.getData().getExtras();
            Bitmap imageBitmap = (Bitmap) extras.get("data");

            profilePicture.setImageTintList(null);

            Glide.with(this).load(imageBitmap).circleCrop().into(profilePicture);

            saveImageToFirestore(null, imageBitmap);
        }
    });

    ActivityResultLauncher<PickVisualMediaRequest> pickMedia = registerForActivityResult(new ActivityResultContracts.PickVisualMedia(), uri -> {
        if (uri != null) {
            Log.d("Photo Picker" , "Selected Uri: " + uri);
            Glide.with(this).load(uri).circleCrop().into(profilePicture);

            int flag = Intent.FLAG_GRANT_READ_URI_PERMISSION;
            getContentResolver().takePersistableUriPermission(uri, flag);

            profilePicture.setImageTintList(null);

            try {
                getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
            } catch (SecurityException e) {
                e.printStackTrace();
            }
        } else {
            Log.d("Photo Picker", "No Media selected");
        }

        saveImageToFirestore(uri, null);
    });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_user_profile);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        FirebaseUser currentUser = mAuth.getCurrentUser();

        if (currentUser == null) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        CurrentUserId = currentUser.getUid();
        etEmail = findViewById(R.id.etEmail);
        etName = findViewById(R.id.etName);
        etMobile = findViewById(R.id.etMobile);
        etBirthDate = findViewById(R.id.etBirthDate);
        actvGender = findViewById(R.id.actvGender);
        saveBtn = findViewById(R.id.btnSave);
        backBtn = findViewById(R.id.backBtn);
        profilePicture = findViewById(R.id.profileImage);

        String [] genderOptions = {"Male", "Female"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, genderOptions);
        actvGender.setAdapter(adapter);

        loadUserProfile();

        profilePicture.setOnClickListener(v -> showImagePictureOptions());

        etBirthDate.setOnClickListener(v -> showDatePicker());

        saveBtn.setOnClickListener(v -> UpdateUserProfile());

        backBtn.setOnClickListener(v -> finish());

    }

    private void showDatePicker() {
        final Calendar calendar = Calendar.getInstance();

        try {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
            Date date = sdf.parse(etBirthDate.getText().toString());
            if (date != null) {
                calendar.setTime(date);
            }
        } catch (Exception e) {

        }

        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                userProfile.this,
                (view, year1, month1, dayOfTheMonth) -> {
                    String date = dayOfTheMonth + "/" + (month1 + 1) + "/" + year1;
                    etBirthDate.setText(date);
                }, year,month,day);

        datePickerDialog.getDatePicker().setMaxDate(System.currentTimeMillis());
        datePickerDialog.show();
    }

    private void UpdateUserProfile() {
        String newName = etName.getText().toString().trim();
        String newPhone = etMobile.getText().toString().trim();
        String newGender = actvGender.getText().toString();
        String newBirthDate = etBirthDate.getText().toString();

        if (newName.isEmpty() || newPhone.isEmpty()) {
            Toast.makeText(this, "Name and Phone cannot be empty", Toast.LENGTH_SHORT).show();
            return;
        }

        String [] nameParts = newName.split("\\s+");
        if (nameParts.length < 3) {
            etName.setError("Please enter your full name (First Name, Middle Name, Last Name)");
        }

        if(!isUserAdult(newBirthDate)) {
            etBirthDate.setError("User must be 18 or older");
        }

        Map<String, Object> updates = new HashMap<>();
        updates.put("name", newName);
        updates.put("phoneNumber", newPhone);
        updates.put("gender", newGender);
        updates.put("birthDate", newBirthDate);

        db.collection("users").document(CurrentUserId)
                .update(updates)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(userProfile.this, "Profile Updated!", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(userProfile.this, "Failed to update profile", Toast.LENGTH_SHORT).show();
                });
    }

    private boolean isUserAdult(String dateString) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
            Date birthDate = sdf.parse(dateString);

            Calendar calendar = Calendar.getInstance();
            calendar.setTime(birthDate);

            Calendar eighteenYearsAgo = Calendar.getInstance();
            eighteenYearsAgo.add(Calendar.YEAR,  -18);

            return !calendar.after(eighteenYearsAgo);

        } catch (ParseException e) {
            e.printStackTrace();
            return false;
        }
    }

    private void decodeBase64andSetString(String encodedImage, ImageView imageView) {
        try {
            byte [] decodedString = Base64.decode(encodedImage, Base64.DEFAULT);
            Bitmap decodedByte = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
            imageView.setImageTintList(null);
            imageView.setImageBitmap(decodedByte);
        } catch (Exception e) {
            e.printStackTrace();
            imageView.setImageTintList(null);
            imageView.setImageResource(R.drawable.outline_account_circle_24);
        }
    }

    private void showImagePictureOptions() {
        String [] options = {"Take Photo" , "Upload From Gallery"};

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Change Profile Picture");
        builder.setItems(options, (dialog, which) -> {
            if(which == 0) {
                Intent openCamera = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                cameraLuncher.launch(openCamera);
            }
            else {
                pickMedia.launch(new PickVisualMediaRequest.Builder().setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                        .build());
            }
        });
        builder.show();
    }


    private void loadUserProfile() {
        DocumentReference doc = db.collection("users").document(CurrentUserId);

        doc.get().addOnSuccessListener(documentSnapshot -> {
            if (documentSnapshot.exists()) {
                String name = documentSnapshot.getString("name");
                String email = documentSnapshot.getString("email");
                String phone = documentSnapshot.getString("phoneNumber");
                String birthDate = documentSnapshot.getString("birthDate");
                String gender = documentSnapshot.getString("gender");
                String pfp = documentSnapshot.getString("profilePictureBase64");

                etName.setText(name);
                etEmail.setText(email);
                etMobile.setText(phone);
                etBirthDate.setText(birthDate);

                if (gender != null) {
                    actvGender.setText(gender, false);
                }
                if (pfp != null && !pfp.isEmpty()) {
                    decodeBase64andSetString(pfp, profilePicture);
                }
            } else {
                Toast.makeText(userProfile.this, "Profile not found", Toast.LENGTH_SHORT).show();
            }
        }).addOnFailureListener(e -> {
            Toast.makeText(userProfile.this, "Error loading profile", Toast.LENGTH_SHORT).show();
        });
    }

    private String encodeImageToBase64(Bitmap profilePicture) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        profilePicture.compress(Bitmap.CompressFormat.JPEG, 50, baos);
        byte[] imageBytes = baos.toByteArray();
        return Base64.encodeToString(imageBytes, Base64.DEFAULT);
    }

    private void saveImageToFirestore(Uri imageUri, Bitmap imageBitmap) {
        Bitmap bitmaoToSave = imageBitmap;

        if(imageUri != null) {
            try{
                bitmaoToSave = MediaStore.Images.Media.getBitmap(getContentResolver(), imageUri);
            } catch (IOException e) {
                e.printStackTrace();
                return;
            }
        }

        if (bitmaoToSave == null) return;

        String imageString = encodeImageToBase64(bitmaoToSave);

        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        FirebaseFirestore.getInstance().collection("users").document(userId)
                .update("profilePictureBase64", imageString)
                .addOnSuccessListener(aVoid -> {
                    Log.d("Firestore", "Image got saved Successfully");
                }).addOnFailureListener(e -> {
                    Log.e("Firestore", "save failed: " + e.getMessage());
                });
    }
}