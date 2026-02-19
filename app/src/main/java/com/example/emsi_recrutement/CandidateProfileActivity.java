package com.example.emsi_recrutement;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.emsi_recrutement.data.AppDatabase;
import com.example.emsi_recrutement.data.entities.User;

public class CandidateProfileActivity extends AppCompatActivity {

    private EditText descriptionEditText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_candidate_profile);

        nameEditText = findViewById(R.id.nameEditText);
        emailEditText = findViewById(R.id.emailEditText);
        jobTitleEditText = findViewById(R.id.jobTitleEditText);
        descriptionEditText = findViewById(R.id.descriptionEditText);
        cvPathTextView = findViewById(R.id.cvPathTextView);
        Button uploadCvButton = findViewById(R.id.uploadCvButton);
        Button saveButton = findViewById(R.id.saveButton);

        db = AppDatabase.getDatabase(getApplicationContext());
        
        loaduserData();

        uploadCvButton.setOnClickListener(v -> {
            // Simulate file picking
            cvPathTextView.setText("cv_candidat.pdf"); // Mock file path
            Toast.makeText(this, "Fichier CV sélectionné (Simulation)", Toast.LENGTH_SHORT).show();
        });

        saveButton.setOnClickListener(v -> {
            saveUserData();
        });
    }

    private void loaduserData() {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            // ... (keep existing finding user logic) ...
            String namePassed = getIntent().getStringExtra("userName");
            User user = null;
            
            if (namePassed != null) {
                for (User u : db.userDao().getAllUsers()) {
                     if (u.name.equals(namePassed)) {
                         user = u;
                         break;
                     }
                }
            }
            
            // Fallback for demo
            if (user == null) {
                 // user = db.userDao().getUsersByRole("CANDIDATE").stream().findFirst().orElse(null);
            }

            if (user != null) {
                User finalUser = user;
                userEmail = user.email; // Keep reference for update
                runOnUiThread(() -> {
                    nameEditText.setText(finalUser.name);
                    emailEditText.setText(finalUser.email);
                    jobTitleEditText.setText(finalUser.jobTitle);
                    descriptionEditText.setText(finalUser.description);
                    if (finalUser.cvPath != null) {
                        cvPathTextView.setText(finalUser.cvPath);
                    }
                });
            }
        });
    }

    private void saveUserData() {
        String newName = nameEditText.getText().toString();
        String newJob = jobTitleEditText.getText().toString();
        String newDesc = descriptionEditText.getText().toString();
        String cv = cvPathTextView.getText().toString();
        
        if (newName.isEmpty()) {
            Toast.makeText(this, "Le nom est obligatoire", Toast.LENGTH_SHORT).show();
            return;
        }

        AppDatabase.databaseWriteExecutor.execute(() -> {
            User user = db.userDao().getUserByEmail(emailEditText.getText().toString());
            if (user != null) {
                user.name = newName;
                user.jobTitle = newJob;
                user.description = newDesc;
                user.cvPath = cv;
                db.userDao().update(user);
                
                runOnUiThread(() -> Toast.makeText(this, "Profil mis à jour !", Toast.LENGTH_SHORT).show());
            }
        });
    }
}
