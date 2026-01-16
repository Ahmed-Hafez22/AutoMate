package com.example.automate;

import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.Layout;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.bumptech.glide.Glide;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class Setting extends AppCompatActivity{


    ImageView profilePicture;

    ActivityResultLauncher<Intent> cameraLuncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result ->{
        if (result.getResultCode() == RESULT_OK && result.getData() != null) {
            Bundle extras = result.getData().getExtras();
            Bitmap imageBitmap = (Bitmap) extras.get("data");

            profilePicture.setImageTintList(null);

            Glide.with(this).load(imageBitmap).circleCrop().into(profilePicture);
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
    });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_setting);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        findViewById(R.id.backBtn).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent goToUser = new Intent(Setting.this, user.class);
                startActivity(goToUser);
                finish();
            }
        });

        TextView userNameField = findViewById(R.id.userName);
        TextView phoneNumberField = findViewById(R.id.userPhoneNum);
        profilePicture = findViewById(R.id.profilePicture);

        String currentUserID = FirebaseAuth.getInstance().getCurrentUser().getUid();
        FirebaseFirestore dbInstance = FirebaseFirestore.getInstance();
        DocumentReference docRef = dbInstance.collection("users").document(currentUserID);

        docRef.get().addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
            @Override
            public void onSuccess(DocumentSnapshot documentSnapshot) {
                if(documentSnapshot.exists())
                {
                    String userNameFromDb = documentSnapshot.getString("name");
                    String phoneNumberFromDb = documentSnapshot.getString("phoneNumber");

                    userNameField.setText(userNameFromDb);
                    phoneNumberField.setText(phoneNumberFromDb);
                }
            }
        });

        profilePicture.setOnClickListener(v -> {
            showImagePictureOptions();
        });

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

}