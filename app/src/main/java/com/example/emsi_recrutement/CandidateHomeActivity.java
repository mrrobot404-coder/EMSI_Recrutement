package com.example.emsi_recrutement;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class CandidateHomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_candidate_home);

        String userName = getIntent().getStringExtra("userName");
        if (userName != null) {
            TextView welcomeTextView = findViewById(R.id.welcomeTextView);
            welcomeTextView.setText("Bonjour, " + userName);
        }

        findViewById(R.id.searchOffersCard).setOnClickListener(v -> {
            Intent intent = new Intent(CandidateHomeActivity.this, OfferListActivity.class);
            intent.putExtra("userName", userName);
            startActivity(intent);
        });

        findViewById(R.id.myApplicationsCard).setOnClickListener(v -> {
            Intent intent = new Intent(CandidateHomeActivity.this, CandidateApplicationsActivity.class);
            intent.putExtra("userName", userName);
            startActivity(intent);
        });

        findViewById(R.id.profileCard).setOnClickListener(v -> {
             Intent intent = new Intent(CandidateHomeActivity.this, CandidateProfileActivity.class);
             intent.putExtra("userName", userName);
             startActivity(intent);
        });
    }
}
