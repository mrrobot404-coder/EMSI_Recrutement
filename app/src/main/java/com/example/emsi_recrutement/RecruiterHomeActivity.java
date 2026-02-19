package com.example.emsi_recrutement;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class RecruiterHomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recruiter_home);

        String userName = getIntent().getStringExtra("userName");

        if (userName != null) {
             TextView welcomeTextView = findViewById(R.id.welcomeTextView);
             welcomeTextView.setText("Bienvenue, " + userName);
        }

        findViewById(R.id.createOfferCard).setOnClickListener(v -> {
             Intent intent = new Intent(RecruiterHomeActivity.this, CreateOfferActivity.class);
             intent.putExtra("userName", userName);
             startActivity(intent);
        });

        findViewById(R.id.myOffersCard).setOnClickListener(v -> {
            Intent intent = new Intent(RecruiterHomeActivity.this, ManageOffersActivity.class);
            intent.putExtra("userName", userName);
            startActivity(intent);
        });

        findViewById(R.id.applicationsReceivedCard).setOnClickListener(v -> {
            Intent intent = new Intent(RecruiterHomeActivity.this, ApplicationsReceivedActivity.class);
            intent.putExtra("userName", userName);
            startActivity(intent);
        });

        findViewById(R.id.companyProfileCard).setOnClickListener(v -> {
            Intent intent = new Intent(RecruiterHomeActivity.this, CompanyProfileActivity.class);
            intent.putExtra("userName", userName);
            startActivity(intent);
        });
    }
}
