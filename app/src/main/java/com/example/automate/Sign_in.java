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
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import androidx.annotation.Nullable;
import java.util.Arrays;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.Task;
import com.facebook.AccessToken;
import com.facebook.CallbackManager;
import com.facebook.FacebookCallback;
import com.facebook.FacebookException;
import com.facebook.login.LoginManager;
import com.facebook.login.LoginResult;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.FacebookAuthProvider;
import com.google.firebase.auth.GoogleAuthProvider;
import com.google.firebase.auth.FirebaseUser;

public class Sign_in extends AppCompatActivity {

    EditText passwordField, emailField;
    FirebaseAuth mAuth;
    View ContentLayout;
    FirebaseFirestore db;

    private GoogleSignInClient mGoogleSignInClient;
    private CallbackManager mCallbackManager;
    private static final int RC_SIGN_IN = 9001;
    ImageView googleBtn, facebookBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_sign_in);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);

            ContentLayout = findViewById(R.id.scrollContent);

            boolean isKeyboardVisible = insets.isVisible(WindowInsetsCompat.Type.ime());

            int paddingInDp = 300;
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

        TextView signUpLink = findViewById(R.id.signUpLink);

        findViewById(R.id.forgetPassword).setOnClickListener(v -> showForgetPasswordDialog());

        SpannableString content = new SpannableString("Don't have an account? Sign Up");
        int blueColor = Color.parseColor("#018EDE");

        content.setSpan(new UnderlineSpan(),23, 30, 0);
        content.setSpan(new ForegroundColorSpan(blueColor), 23, 30, Spannable.SPAN_EXCLUSIVE_INCLUSIVE);

        signUpLink.setText(content);

        signUpLink.setOnClickListener(v -> {
            Intent goToSignUp = new Intent(Sign_in.this, Sign_Up.class);
            startActivity(goToSignUp);
            finish();
        });

        findViewById(R.id.signInBtn).setOnClickListener(v -> attemptLogin());

        googleBtn = findViewById(R.id.btnGoogle);
        facebookBtn = findViewById(R.id.btnFacebook);

         GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                 .requestIdToken(getString(R.string.default_web_client_id))
                 .requestEmail()
                 .build();

         mGoogleSignInClient = GoogleSignIn.getClient(this, gso);
         googleBtn.setOnClickListener(v -> SignInWithGoogle());

         mCallbackManager = CallbackManager.Factory.create();

         facebookBtn.setOnClickListener(v -> {
             LoginManager.getInstance().logInWithReadPermissions(Sign_in.this, Arrays.asList("email", "public_profile"));
         });

         LoginManager.getInstance().registerCallback(mCallbackManager,
                 new FacebookCallback<LoginResult>() {
                     @Override
                     public void onSuccess(LoginResult loginResult) {
                         handleFacebookAccessToken(loginResult.getAccessToken());
                     }

                     @Override
                     public void onCancel() {

                     }

                     @Override
                     public void onError(@NonNull FacebookException e) {
                         Toast.makeText(Sign_in.this, "Facebook Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                     }
                 });
    }

    private void handleFacebookAccessToken(AccessToken accessToken) {
        AuthCredential credential = FacebookAuthProvider.getCredential(accessToken.getToken());
        firebaseAuthWithCredential(credential);
    }

    private void firebaseAuthWithCredential(AuthCredential credential) {
        mAuth.signInWithCredential(credential)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = mAuth.getCurrentUser();
                        checkUserTypeAndRedirect(user.getUid());
                    } else {
                        Toast.makeText(Sign_in.this, "Auth Failed: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    @Override
    protected  void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        mCallbackManager.onActivityResult(requestCode, resultCode, data);

        if (requestCode == RC_SIGN_IN) {
            Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(data);
            try {
                GoogleSignInAccount account = task.getResult(ApiException.class);
                AuthCredential credential = GoogleAuthProvider.getCredential(account.getIdToken(), null);
                firebaseAuthWithCredential(credential);
            } catch (ApiException e) {
                Toast.makeText(this, "Google Sign In Failed", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void SignInWithGoogle() {
        Intent signInIntent = mGoogleSignInClient.getSignInIntent();
        startActivityForResult(signInIntent, RC_SIGN_IN);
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
                    if (documentSnapshot.exists()) {
                        String Type = documentSnapshot.getString("userType");
                        Toast.makeText(Sign_in.this, "Welcome back!", Toast.LENGTH_SHORT).show();
                        goToNextScreen(Type);
                    } else {
                        FirebaseUser user = mAuth.getCurrentUser();
                        Intent goToUserType = new Intent(Sign_in.this, user_type.class);

                        if (user != null) {
                            String name = user.getDisplayName();
                            String email = user.getEmail();
                            String photoUrl = "";

                            for (com.google.firebase.auth.UserInfo profile : user.getProviderData()) {
                                if (profile.getProviderId().equals("facebook.com")) {
                                    String fbId = profile.getUid();
                                    photoUrl = "https://graph.facebook.com/" + fbId + "/picture?type=normal";
                                    break;
                                } else if (profile.getProviderId().equals("google.com") && photoUrl.isEmpty()) {
                                    photoUrl = profile.getPhotoUrl().toString();
                                }
                            }

                            if (photoUrl.isEmpty() && user.getPhotoUrl() != null) {
                                photoUrl = user.getPhotoUrl().toString();
                            }

                            goToUserType.putExtra("SOCIAL_NAME", name);
                            goToUserType.putExtra("SOCIAL_EMAIL", email);
                            goToUserType.putExtra("SOCIAL_PHOTO", photoUrl);
                            goToUserType.putExtra("IS_SOCIAL_LOGIN", true);
                        }

                        goToUserType.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(goToUserType);
                        finish();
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