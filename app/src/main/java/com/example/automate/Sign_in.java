package com.example.automate;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.TextUtils;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.text.style.ForegroundColorSpan;
import android.text.style.UnderlineSpan;
import android.util.Patterns;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class Sign_in extends AppCompatActivity {

    EditText passwordField, emailField;

    FirebaseAuth mAuth;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_sign_in);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        passwordField = findViewById(R.id.passwordField);
        emailField = findViewById(R.id.emailField);

        findViewById(R.id.backBtn).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent back = new Intent(Sign_in.this, welcome2.class);
                startActivity(back);
                finish();
            }
        });

        setUpPasswordToggle(findViewById(R.id.passwordToggle), passwordField);

        TextView textView15 = findViewById(R.id.textView15);

        findViewById(R.id.forgetPassword).setOnClickListener(v -> showForgetPasswordDialog());

        SpannableString content = new SpannableString("Don't have an account? Sign Up");
        int blueColor = Color.parseColor("#018EDE");

        content.setSpan(new UnderlineSpan(),23, 30, 0);
        content.setSpan(new ForegroundColorSpan(blueColor), 23, 30, Spannable.SPAN_EXCLUSIVE_INCLUSIVE);

        textView15.setText(content);

        textView15.setOnClickListener(v -> {
            Intent goToSignUp = new Intent(Sign_in.this, Sign_Up.class);
            startActivity(goToSignUp);
            finish();
        });

        findViewById(R.id.signInBtn).setOnClickListener(v -> attemptLogin());
    }

    private void showForgetPasswordDialog() {
        EditText resetMail = new EditText(this);
        resetMail.setHint("Enter your email");

        AlertDialog.Builder passwordResetDialog = new AlertDialog.Builder(this);
        passwordResetDialog.setTitle("Reset Password?");
        passwordResetDialog.setMessage("Enter your email to receive the reset link.");
        passwordResetDialog.setView(resetMail);

        passwordResetDialog.setPositiveButton("Reset", (dialog, which) -> {
            String mail = resetMail.getText().toString().trim();
            sendResetLink(mail);
        });

        passwordResetDialog.setNegativeButton("Cancel", (dialog, which) -> {

        });

        passwordResetDialog.create().show();
    }

    private void sendResetLink(String mail) {
        if (TextUtils.isEmpty(mail))
        {
            Toast.makeText(this, "Please enter an email.", Toast.LENGTH_SHORT).show();
            return;
        }

        mAuth.sendPasswordResetEmail(mail)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(Sign_in.this, "Reset Link Sent! Check your Email.", Toast.LENGTH_LONG).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(Sign_in.this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void attemptLogin() {
        String email = emailField.getText().toString().trim();
        String password = passwordField.getText().toString().trim();


        if (TextUtils.isEmpty(email))
        {
            emailField.setError("Email is required");
            return;
        }

        if (TextUtils.isEmpty(password))
        {
            passwordField.setError("Password is required");
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches())
        {
            emailField.setError("Please enter a valid email");
            return;
        }

        mAuth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {
                    String userId = authResult.getUser().getUid();
                    checkUserTypeAndRedirect(userId);
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(Sign_in.this, "Login Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void checkUserTypeAndRedirect(String userId) {
        db.collection("users").document(userId).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists())
                    {
                        String Type = documentSnapshot.getString("userType");
                        Toast.makeText(Sign_in.this, "Welcome back!", Toast.LENGTH_SHORT).show();
                        goToNextScreen(Type);
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(Sign_in.this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void goToNextScreen(String type) {
        if (type != null && type.equals("Engineer"))
        {
            Intent goToEnigneerActivity = new Intent(Sign_in.this, Engineer.class);
            startActivity(goToEnigneerActivity);
            finish();
        }
        else
        {
            Intent goToUserActivity = new Intent(Sign_in.this, user.class);
            startActivity(goToUserActivity);
            finish();
        }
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