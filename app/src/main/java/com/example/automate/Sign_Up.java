package com.example.automate;

import android.content.Intent;
import android.app.DatePickerDialog;
import android.graphics.Color;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.TextUtils;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.text.style.ForegroundColorSpan;
import android.text.style.UnderlineSpan;
import android.util.Patterns;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageButton;
import android.text.Spannable;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.DatePicker;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Arrays;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

public class Sign_Up extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    EditText emailField, passwordField, confirmPasswordField, addressField, nameField, phoneField, birthDateField;
    Spinner genderSpinner;
    CheckBox termsBox;

    TextView signIn;

    private Calendar selectedBirthDate;

    // Defined Regex for Complex Password
    // ^                 # start-of-string
    // (?=.*[0-9])       # a digit must occur at least once
    // (?=.*[a-z])       # a lower case letter must occur at least once
    // (?=.*[A-Z])       # an upper case letter must occur at least once
    // (?=.*[@#$%^&+=!_]) # a special character must occur at least once
    // (?=\\S+$)         # no whitespace allowed in the entire string
    // .{8,}             # anything, at least eight places though
    // $                 # end-of-string
    private static final Pattern PASSWORD_PATTERN =
            Pattern.compile("^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#*$%^&+=!_])(?=\\S+$).{8,}$");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 1. Enable edge-to-edge (Standard)
        EdgeToEdge.enable(this);

        // 2. Set the layout to your new white form
        setContentView(R.layout.activity_sign_up);


        View ContentLayout = findViewById(R.id.scrollContent);

        // 3. Fix the status bar padding (keeps your title visible)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);

            boolean isKeyboardVisible = insets.isVisible(WindowInsetsCompat.Type.ime());

            int paddingInDp = 270;
            float scale = getResources().getDisplayMetrics().density;
            int paddingInPx = (int) (paddingInDp * scale + 0.5f);
            int defaultPadding = (int) (50 * scale + 0.5f);

            if (isKeyboardVisible)
            {
                ContentLayout.setPadding(0,0,0,paddingInPx);
            }
            else
            {
                ContentLayout.setPadding(0,0,0,defaultPadding);
            }

            return insets;
        });


        //Initialize Firebase Tools
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        //Connect XML and Java

        emailField = findViewById(R.id.emailField);
        passwordField = findViewById(R.id.passwordField);
        confirmPasswordField = findViewById(R.id.confirmPasswordField);
        addressField = findViewById(R.id.addressField);
        nameField = findViewById(R.id.nameField);
        termsBox = findViewById(R.id.termsBox);
        signIn = findViewById(R.id.SignInOption);
        phoneField = findViewById(R.id.phoneNumberField);
        birthDateField = findViewById(R.id.birthDateField);
        genderSpinner = findViewById(R.id.genderSpinner);

        String [] genderOptions = {"Select Gender", "Male", "Female"};

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                genderOptions
        );

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        genderSpinner.setAdapter(adapter);

        //Setup Eye Icon

        setUpPasswordToggle(findViewById(R.id.passwordToggle), passwordField);
        setUpPasswordToggle(findViewById(R.id.confirmpasswordToggle), confirmPasswordField);

        //Set up clicks
        findViewById(R.id.signUpBtn).setOnClickListener(v -> attemptRegistration());
        findViewById(R.id.backBtn).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent goBack = new Intent(Sign_Up.this, welcome2.class);
                startActivity(goBack);
                finish();
            }
        });
        signIn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent goToSignIn = new Intent(Sign_Up.this, Sign_in.class);
                startActivity(goToSignIn);
                finish();
            }
        });
        birthDateField.setOnClickListener(v -> showDatePicker());

        //Coloring words
        SpannableString privacyAndPolicy = new SpannableString("I Agree with Privacy and Policy");
        SpannableString signInText = new SpannableString("Already Have an account? Sign In");

        int blueColor = Color.parseColor("#018EDE");

        privacyAndPolicy.setSpan(new UnderlineSpan(), 13, 20, 0);
        privacyAndPolicy.setSpan(new ForegroundColorSpan(blueColor), 13, 20, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);

        privacyAndPolicy.setSpan(new UnderlineSpan(), 25, 31, 0);
        privacyAndPolicy.setSpan(new ForegroundColorSpan(blueColor), 25, 31, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);

        signInText.setSpan(new UnderlineSpan(), 25, 32, 0);
        signInText.setSpan(new ForegroundColorSpan(blueColor), 25, 32, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);

        termsBox.setText(privacyAndPolicy);
        signIn.setText(signInText);
    }

    private void showDatePicker() {
        final Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                Sign_Up.this, (view, year1, month1, dayOfTheMonth) -> {

            selectedBirthDate = Calendar.getInstance();
            selectedBirthDate.set(year1, month1, dayOfTheMonth);

            String date = dayOfTheMonth + "/" + (month1 + 1) + "/" + year1;
            birthDateField.setText(date);
        }, year, month, day);

        datePickerDialog.getDatePicker().setMaxDate(System.currentTimeMillis());

        datePickerDialog.show();
    }


    private void attemptRegistration() {

        //Get fields values

        String name = nameField.getText().toString().trim();
        String email = emailField.getText().toString().trim();
        String birthDate = birthDateField.getText().toString().trim();
        String password = passwordField.getText().toString().trim();
        String confirmPassword = confirmPasswordField.getText().toString().trim();
        String address = addressField.getText().toString().trim();
        String number = phoneField.getText().toString().trim();
        String gender = genderSpinner.getSelectedItem().toString();

        //Split name
        String[] nameParts = name.split("\\s+");

        //Validation
        if(TextUtils.isEmpty(name))
        {
            nameField.setError("Name is required");
            return;
        }
        if(nameParts.length < 3)
        {
            nameField.setError("Please enter your full name (First, Middle and Last)");
            return;
        }
        if(TextUtils.isEmpty(email))
        {
            emailField.setError("Email is required");
        }
        if(!Patterns.EMAIL_ADDRESS.matcher(email).matches())
        {
            emailField.setError("Please enter a valid email");
            return;
        }
        if(TextUtils.isEmpty(address))
        {
            addressField.setError("Address is required");
            return;
        }
        if (TextUtils.isEmpty(password))
        {
            passwordField.setError("Password is required");
            return;
        }
        if (TextUtils.isEmpty(confirmPassword))
        {
            confirmPasswordField.setError("Re-enter your password please");
            return;
        }

        // --- UPDATED COMPLEX PASSWORD CHECK ---
        if (!PASSWORD_PATTERN.matcher(password).matches())
        {
            passwordField.setError("Password too weak. Must be 8+ chars, include Upper, Lower, Number & Special Char.");
            return;
        }

        // --- FIXED BUG: Changed .matches() (regex) to .equals() (string comparison) ---
        if (!password.equals(confirmPassword))
        {
            confirmPasswordField.setError("Passwords don't match");
            return;
        }

        if (!termsBox.isChecked())
        {
            Toast.makeText(this, "Please accept the terms", Toast.LENGTH_SHORT).show();
        }
        if (TextUtils.isEmpty(number))
        {
            phoneField.setError("Phone Number is required");
            return;
        }
        if (TextUtils.isEmpty(birthDate)) {
            birthDateField.setError("BirthDate is required");
            return;
        } else {
            birthDateField.setError(null);
        }

        Calendar eighteenYearsAgo = Calendar.getInstance();
        eighteenYearsAgo.add(Calendar.YEAR, -18);

        // Check if selectedBirthDate is null before using it
        if (selectedBirthDate == null) {
            birthDateField.setError("Please select a date");
            return;
        }

        if (selectedBirthDate.after(eighteenYearsAgo)) {
            birthDateField.setError("You should be older than 18 years to sign up");
            Toast.makeText(this, "You must be 18+ to sign up", Toast.LENGTH_SHORT).show();
            return;
        }

        if (gender.equals("Select Gender")) {
            Toast.makeText(this, "Please Select your gender", Toast.LENGTH_SHORT).show();
            return;
        }


        //If all are correct create account
        createFirebaseAccount (email, password, name, birthDate, address, number, gender);

    }

    private void createFirebaseAccount(String email, String password, String name, String birthDate, String address, String number, String gender) {
        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful())
                    {
                        String userId = mAuth.getCurrentUser().getUid();
                        saveUsertoFirebase(userId, name, email, birthDate, password, address, number, gender);
                    }
                    else {
                        Toast.makeText(Sign_Up.this, "Error " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void saveUsertoFirebase(String userId, String name, String email, String birthDate, String password, String address, String number, String gender) {
        Map<String, Object> user = new HashMap<>();
        user.put("name", name);
        user.put("userId", userId);
        user.put("birthDate", birthDate);
        user.put("email", email);
        user.put("password", password);
        user.put("address", address);
        user.put("phoneNumber", number);
        user.put("gender", gender);

        db.collection("users").document(userId).set(user)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(Sign_Up.this, "Account Created!", Toast.LENGTH_SHORT).show();

                    Intent goToUserType = new Intent(Sign_Up.this, user_type.class);
                    startActivity(goToUserType);
                    finish();

                })
                .addOnFailureListener(e -> {
                    Toast.makeText(Sign_Up.this, "Could not save user details.", Toast.LENGTH_SHORT).show();
                });
    }

    //Hide Password Function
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