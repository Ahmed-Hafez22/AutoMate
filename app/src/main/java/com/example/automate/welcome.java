package com.example.automate;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class welcome extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_welcome);

        findViewById(R.id.getStartedBtn).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
                if (currentUser != null)
                {
                    Intent goToMainPage = new Intent(welcome.this, user.class);
                    startActivity(goToMainPage);
                    finish();
                }
                else
                {
                    Intent goToSignUpPage = new Intent(welcome.this, welcome2.class);
                    startActivity(goToSignUpPage);
                }
            }
        });
    }
}