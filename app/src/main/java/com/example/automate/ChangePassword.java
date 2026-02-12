package com.example.automate;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.EmailAuthProvider;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.regex.Pattern;

public class ChangePassword extends AppCompatActivity {


    private EditText oldPassField, newPassField, confirmNewPassField;
    private ImageButton oldPassToggle, newPassToggle, confirmNewPassToggle;
    private TextView forgotPass;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    private static final Pattern PASSWORD_PATTERN =
            Pattern.compile("^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%*^&+=!_])(?=\\S+$).{8,}$");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_change_password);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
                    Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                    v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                    return insets;
                });

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        initViews();
        setupListeners();
    }



    private void initViews() {

        oldPassField = findViewById(R.id.oldPasswordField);
        newPassField = findViewById(R.id.newPasswordField);
        confirmNewPassField = findViewById(R.id.confirmNewPasswordField);

        oldPassToggle = findViewById(R.id.oldPasswordToggle);
        newPassToggle = findViewById(R.id.newPasswordToggle);
        confirmNewPassToggle = findViewById(R.id.confirmNewPasswordToggle);

        forgotPass = findViewById(R.id.forgotPasswordText);

        setUpPasswordToggle(oldPassToggle, oldPassField);
        setUpPasswordToggle(newPassToggle, newPassField);
        setUpPasswordToggle(confirmNewPassToggle, confirmNewPassField);
    }

    private void setupListeners() {

    findViewById(R.id.backBtn).setOnClickListener(view -> finish());

    findViewById(R.id.updatePasswordBtn).setOnClickListener(view -> attemptPasswordChange());

    forgotPass.setOnClickListener(view -> {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user != null && user.getEmail() != null) {
            mAuth.sendPasswordResetEmail(user.getEmail())
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(this, "Password reset email has been sent to you", Toast.LENGTH_SHORT).show();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "Error sending password reset email, Try again please", Toast.LENGTH_SHORT).show();
                    });
        }
    });

    }

    private void attemptPasswordChange() {
        String oldPassword = oldPassField.getText().toString().trim();
        String newPassword = newPassField.getText().toString().trim();
        String confirmPassword = confirmNewPassField.getText().toString().trim();

        if (TextUtils.isEmpty(oldPassword)) {
            oldPassField.setError("Please enter your old password");
            oldPassField.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(newPassword)) {
            newPassField.setError("Please enter the new password");
            newPassField.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(confirmPassword)) {
            confirmNewPassField.setError("Please re-enter your new password");
            confirmNewPassField.requestFocus();
            return;
        }

        if (!confirmPassword.equals(newPassword)) {
            confirmNewPassField.setError("Passwords don't match");
            confirmNewPassField.requestFocus();
            return;
        }

        if (!PASSWORD_PATTERN.matcher(newPassword).matches()) {
            newPassField.setError("Password too weak. Must be 8+ chars, include Upper, Lower, Number & Special Char.");
            return;
        }

        FirebaseUser user = mAuth.getCurrentUser();
        if (user != null && user.getEmail() != null) {
            AuthCredential credential = EmailAuthProvider.getCredential(user.getEmail(), oldPassword);

            user.reauthenticate(credential).addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    updateFirebasePassword(user, newPassword);
                } else {
                    oldPassField.setError("Password is incorrect");
                    Toast.makeText(this, "Authentication Failed", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private void updateFirebasePassword(FirebaseUser user, String newPassword) {
        user.updatePassword(newPassword).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                updateFirestore(user.getUid(), newPassword);
            } else {
                Toast.makeText(this, "Update Failed", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateFirestore(String uid, String newPassword) {
        db.collection("users").document(uid)
                .update("password", newPassword)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Password got updated successfully", Toast.LENGTH_SHORT).show();

                    mAuth.signOut();

                    Intent goBackToSignIn = new Intent(ChangePassword.this, welcome2.class);
                    startActivity(goBackToSignIn);

                    finish();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Update Failed", Toast.LENGTH_SHORT).show();
                });
    }

    private void setUpPasswordToggle(ImageButton fieldButton, EditText field) {
        fieldButton.setOnClickListener(v -> {
            if (field.getTransformationMethod().equals(PasswordTransformationMethod.getInstance())) {
                field.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
                fieldButton.setImageResource(R.drawable.baseline_visibility_24);
            } else {
                field.setTransformationMethod(PasswordTransformationMethod.getInstance());
                fieldButton.setImageResource(R.drawable.baseline_visibility_off_24);
            }
            field.setSelection(field.getText().length());
        });
    }
}