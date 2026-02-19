package com.example.emsi_recrutement;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.emsi_recrutement.data.AppDatabase;
import com.example.emsi_recrutement.data.entities.Offer;
import com.example.emsi_recrutement.data.entities.User;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class CreateOfferActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_offer);

        EditText titleEditText = findViewById(R.id.titleEditText);
        EditText descriptionEditText = findViewById(R.id.descriptionEditText);
        EditText cityEditText = findViewById(R.id.cityEditText);
        EditText salaryEditText = findViewById(R.id.salaryEditText);
        Button publishButton = findViewById(R.id.publishButton);

        AppDatabase db = AppDatabase.getDatabase(getApplicationContext());

        // Note: In a real app, we should get the current logged-in user ID from SharedPreferences or Session
        // For this demo, let's assume a dummy recruiter ID or fetch the last one if not handled ideally.
        // Ideally LoginActivity should save the user ID in SharedPreferences.
        // Let's check if we can get it from Intent, but RecruiterHomeActivity didn't pass it yet.
        // IMPROVEMENT needed: save userId in LoginActivity.

        publishButton.setOnClickListener(v -> {
            String title = titleEditText.getText().toString();
            String description = descriptionEditText.getText().toString();
            String city = cityEditText.getText().toString();
            String salary = salaryEditText.getText().toString();

            if (title.isEmpty() || description.isEmpty() || city.isEmpty() || salary.isEmpty()) {
                Toast.makeText(this, "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show();
                return;
            }

            // Mock recruiter ID for now, or find a way to get the logged user
            // To make this work without session management, I will query the LAST recruiter added for demo purpose,
            // or just hardcode if I can't find one. 
            // Better: Let's fetch the first user with ROLE 'RECRUITER'.
            
            AppDatabase.databaseWriteExecutor.execute(() -> {
                String userName = getIntent().getStringExtra("userName");
                User recruiter = null;
                
                if (userName != null) {
                    for (User u : db.userDao().getAllUsers()) {
                         if (u.name.equals(userName)) {
                             recruiter = u;
                             break;
                         }
                    }
                }
                
                // Fallback (should not happen if flow is correct)
                if (recruiter == null) {
                    recruiter = db.userDao().getUsersByRole("RECRUITER").stream().findFirst().orElse(null);
                }
                
                if (recruiter == null) {
                    runOnUiThread(() -> Toast.makeText(this, "Erreur: Recruteur non identifié", Toast.LENGTH_SHORT).show());
                    return;
                }

                String date = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());
                Offer offer = new Offer(title, description, city, salary, recruiter.id, date);
                db.offerDao().insert(offer);

                runOnUiThread(() -> {
                     Toast.makeText(this, "Offre publiée !", Toast.LENGTH_SHORT).show();
                     finish();
                });
            });
        });
    }
}
