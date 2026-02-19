package com.example.emsi_recrutement;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

public class AdminHomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_home);

        findViewById(R.id.validateUsersCard).setOnClickListener(v -> {
            Intent intent = new Intent(AdminHomeActivity.this, PendingUsersActivity.class);
            startActivity(intent);
        });

        findViewById(R.id.validateOffersCard).setOnClickListener(v -> {
            startActivity(new Intent(AdminHomeActivity.this, AdminPendingOffersActivity.class));
        });

        findViewById(R.id.validateAppsCard).setOnClickListener(v -> {
            startActivity(new Intent(AdminHomeActivity.this, AdminPendingApplicationsActivity.class));
        });

        findViewById(R.id.logoutButton).setOnClickListener(v -> {
             Intent intent = new Intent(AdminHomeActivity.this, MainActivity.class);
             intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
             startActivity(intent);
             finish();
        });
    }
}
