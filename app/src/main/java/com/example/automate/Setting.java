package com.example.automate;

import android.provider.Settings;
import android.util.Base64;
import android.graphics.BitmapFactory;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.facebook.login.LoginManager;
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
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class Setting extends AppCompatActivity{


    ImageView profilePicture;
    GoogleSignInClient mGoogleSignInClient;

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
        setContentView(R.layout.activity_setting);

        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(getString(R.string.default_web_client_id))
                .requestEmail()
                .build();
        mGoogleSignInClient = GoogleSignIn.getClient(this, gso);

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
        TextView myCars = findViewById(R.id.myCarsRow);
        ImageView myCarsBtn = findViewById(R.id.myCarsIcon);
        TextView notification = findViewById(R.id.notificationRow);
        ImageView bellBtn = findViewById(R.id.bellBtn);
        ImageView logoutBtn = findViewById(R.id.logoutBtn);
        TextView logout = findViewById(R.id.logOutRow);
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

                    String base64String = documentSnapshot.getString("profilePictureBase64");

                    if (base64String != null && !base64String.isEmpty()) {
                        byte[] decodeString = Base64.decode(base64String, Base64.DEFAULT);

                        Bitmap decodedByte = BitmapFactory.decodeByteArray(decodeString, 0, decodeString.length);

                        profilePicture.setImageTintList(null);
                        Glide.with(Setting.this).load(decodedByte).circleCrop().into(profilePicture);
                    }
                }
            }
        });

        profilePicture.setOnClickListener(v -> {
            showImagePictureOptions();
        });

        userNameField.setOnClickListener(v -> {
            Intent goToProfile = new Intent(Setting.this, userProfile.class);
            startActivity(goToProfile);
        });

        phoneNumberField.setOnClickListener(v -> {
            Intent goToProfile = new Intent(Setting.this, userProfile.class);
            startActivity(goToProfile);
        });

        myCars.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent goToMyCars = new Intent(Setting.this, userCars.class);
                startActivity(goToMyCars);
            }
        });

        myCarsBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent goToMyCars = new Intent(Setting.this, userCars.class);
                startActivity(goToMyCars);
            }
        });

        notification.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent goToNotification = new Intent(Setting.this, Notification.class);
                startActivity(goToNotification);
            }
        });

        bellBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent goToNotification = new Intent(Setting.this, Notification.class);
                startActivity(goToNotification);
            }
        });

        findViewById(R.id.profileArrow).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent goToUserProfile = new Intent(Setting.this, userProfile.class);
                startActivity(goToUserProfile);
            }
        });

        logout.setOnClickListener(v -> performLogout());
        logoutBtn.setOnClickListener(v -> performLogout());

        findViewById(R.id.changePassRow).setOnClickListener(view -> {
            Intent goToChangePassword = new Intent(Setting.this, ChangePassword.class);
            startActivity(goToChangePassword);
        });

        findViewById(R.id.changePassIcon).setOnClickListener(view -> {
            Intent goToChangePassword = new Intent(Setting.this, ChangePassword.class);
            startActivity(goToChangePassword);
        });

        findViewById(R.id.myCarsRow).setOnClickListener(view -> {
            Intent goToMyCars = new Intent(Setting.this, userCars.class);
            startActivity(goToMyCars);
        });
        findViewById(R.id.myCarsIcon).setOnClickListener(view -> {
            Intent goToMyCars = new Intent(Setting.this, userCars.class);
            startActivity(goToMyCars);
        });
    }


    @Override
    protected void onResume() {
        super.onResume();
        checkUnreadNotifications();
    }

    private void checkUnreadNotifications() {
        TextView badge = findViewById(R.id.notificationBadge);
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();

        FirebaseFirestore.getInstance().collection("users").document(uid).collection("notifications")
                .whereEqualTo("isRead", false)
                .addSnapshotListener((snapshots, e) -> {
                    if (e != null || snapshots == null) return;

                    int count = snapshots.size();

                    if (count > 0) {
                        badge.setVisibility(View.VISIBLE);
                        badge.setText(String.valueOf(count));
                    } else {
                        badge.setVisibility(View.GONE);
                    }
                });
    }

    private void performLogout() {
        LoginManager.getInstance().logOut();

        FirebaseAuth.getInstance().signOut();

        if (mGoogleSignInClient != null) {
            mGoogleSignInClient.signOut().addOnCompleteListener(this, task -> {
                Intent goToLogIn = new Intent(Setting.this, welcome2.class);
                goToLogIn.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(goToLogIn);
                finish();
            });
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