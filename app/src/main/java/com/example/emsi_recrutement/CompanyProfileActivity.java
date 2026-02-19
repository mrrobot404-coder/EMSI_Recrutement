package com.example.emsi_recrutement;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.emsi_recrutement.data.AppDatabase;
import com.example.emsi_recrutement.data.entities.User;

public class CompanyProfileActivity extends AppCompatActivity {

    private EditText companyNameEditText;
    private EditText websiteEditText;
    private EditText descriptionEditText;
    private AppDatabase db;
    private int userId; // We need to know which recruiter we are editing

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_company_profile);

        companyNameEditText = findViewById(R.id.companyNameEditText);
        websiteEditText = findViewById(R.id.websiteEditText);
        descriptionEditText = findViewById(R.id.descriptionEditText);
        Button saveButton = findViewById(R.id.saveButton);

        db = AppDatabase.getDatabase(getApplicationContext());

        loadRecruiterData();

        saveButton.setOnClickListener(v -> {
            saveRecruiterData();
        });
    }

    private void loadRecruiterData() {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            String userName = getIntent().getStringExtra("userName");
            User user = null;
            
            // Similar logic to CandidateProfile: find user by name passed in intent
            if (userName != null) {
                for (User u : db.userDao().getAllUsers()) {
                     if (u.name.equals(userName)) {
                         user = u;
                         break;
                     }
                }
            } else {
                 // Fallback for demo if no proper session/intent logic: get first recruiter
                 user = db.userDao().getUsersByRole("RECRUITER").stream().findFirst().orElse(null);
            }

            if (user != null) {
                User finalUser = user;
                userId = user.id; // Store ID for update
                runOnUiThread(() -> {
                    if (finalUser.companyName != null) companyNameEditText.setText(finalUser.companyName);
                    if (finalUser.website != null) websiteEditText.setText(finalUser.website);
                    if (finalUser.companyDescription != null) descriptionEditText.setText(finalUser.companyDescription);
                });
            }
        });
    }

    private void saveRecruiterData() {
        String company = companyNameEditText.getText().toString();
        String website = websiteEditText.getText().toString();
        String description = descriptionEditText.getText().toString();

        if (company.isEmpty()) {
            Toast.makeText(this, "Le nom de l'entreprise est obligatoire", Toast.LENGTH_SHORT).show();
            return;
        }

        AppDatabase.databaseWriteExecutor.execute(() -> {
            // Re-fetch to ensure we have the latest object state (though simple update with ID would work if supported)
            // But since User object changes, let's fetch by ID if possible, but our DAO has getUserByEmail.
            // Let's use the ID we stored. We didn't make a getUserById... let's iterate or assume email is constant.
            
            // To be safe and since we don't have getUserById in the interface I showed you earlier (it had email/role),
            // let's rely on the object we just loaded. Wait, we need to fetch it again to attach to context or just use update.
            // Actually, we can just fetch all and find by ID.
            
            User userToUpdate = null;
             for (User u : db.userDao().getAllUsers()) {
                 if (u.id == userId) {
                     userToUpdate = u;
                     break;
                 }
            }
            
            if (userToUpdate != null) {
                userToUpdate.companyName = company;
                userToUpdate.website = website;
                userToUpdate.companyDescription = description;
                
                db.userDao().update(userToUpdate);
                runOnUiThread(() -> Toast.makeText(this, "Profil entreprise mis à jour !", Toast.LENGTH_SHORT).show());
            }
        });
    }
}
