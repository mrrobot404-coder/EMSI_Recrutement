package com.example.emsi_recrutement;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class AuthOptionActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_auth_option);

        String userType = getIntent().getStringExtra("userType");

        Button signInButton = findViewById(R.id.signInButton);
        Button signUpButton = findViewById(R.id.signUpButton);

        if ("RECRUITER".equals(userType)) {
            signUpButton.setVisibility(android.view.View.GONE);
        }

        signInButton.setOnClickListener(v -> {
            Intent intent = new Intent(AuthOptionActivity.this, LoginActivity.class);
            intent.putExtra("userType", userType);
            startActivity(intent);
        });

        signUpButton.setOnClickListener(v -> {
            Intent intent = new Intent(AuthOptionActivity.this, RegisterActivity.class);
            intent.putExtra("userType", userType);
            startActivity(intent);
        });
    }
}
