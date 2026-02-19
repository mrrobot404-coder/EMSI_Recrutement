package com.example.emsi_recrutement;

import com.example.emsi_recrutement.data.AppDatabase;
import com.example.emsi_recrutement.data.entities.User;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class RegisterActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        String userType = getIntent().getStringExtra("userType");

        EditText nameEditText = findViewById(R.id.nameEditText);
        EditText emailEditText = findViewById(R.id.emailEditText);
        EditText passwordEditText = findViewById(R.id.passwordEditText);
        EditText studentIdEditText = findViewById(R.id.studentIdEditText);
        EditText partnerIdEditText = findViewById(R.id.partnerIdEditText);
        Button registerButton = findViewById(R.id.registerButton);
        TextView loginLinkTextView = findViewById(R.id.loginLinkTextView);

        // Show appropriate field
        if ("CANDIDATE".equals(userType)) {
            studentIdEditText.setVisibility(android.view.View.VISIBLE);
        } else if ("RECRUITER".equals(userType)) {
            partnerIdEditText.setVisibility(android.view.View.VISIBLE);
        }

        AppDatabase db = AppDatabase.getDatabase(getApplicationContext());

        registerButton.setOnClickListener(v -> {
            String name = nameEditText.getText().toString();
            String email = emailEditText.getText().toString();
            String password = passwordEditText.getText().toString();
            String studentId = studentIdEditText.getText().toString();
            String partnerId = partnerIdEditText.getText().toString();

            if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
                Toast.makeText(RegisterActivity.this, "Veuillez remplir les champs obligatoires", Toast.LENGTH_SHORT).show();
                return;
            }

            if ("CANDIDATE".equals(userType)) {
                if (studentId.isEmpty()) {
                    Toast.makeText(RegisterActivity.this, "Matricule requise", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (!studentId.matches("\\d+")) {
                     Toast.makeText(RegisterActivity.this, "La matricule doit contenir uniquement des chiffres", Toast.LENGTH_SHORT).show();
                     return;
                }
                // Strict Email Format Validation
                // Pattern: Any chars (Non-empty) . Any chars (Non-empty) @emsi-edu.ma
                String emailPattern = "^[a-zA-Z0-9]+\\.[a-zA-Z0-9]+@emsi-edu\\.ma$";
                if (!email.matches(emailPattern)) {
                    Toast.makeText(RegisterActivity.this, "Format email invalide. Attendu: Nom.Prenom@emsi-edu.ma", Toast.LENGTH_LONG).show();
                    return;
                }
            }
            
            if ("RECRUITER".equals(userType) && partnerId.isEmpty()) {
                Toast.makeText(RegisterActivity.this, "ID Partenaire requis", Toast.LENGTH_SHORT).show();
                return;
            }

            AppDatabase.databaseWriteExecutor.execute(() -> {
                User existingUser = db.userDao().getUserByEmail(email);
                if (existingUser != null) {
                    runOnUiThread(() -> Toast.makeText(RegisterActivity.this, "Cet email est déjà utilisé", Toast.LENGTH_SHORT).show());
                } else {
                    User newUser = new User(name, email, password, userType);
                    newUser.studentId = studentId;
                    newUser.partnerId = partnerId;
                    // isValidated is false by default in constructor

                    db.userDao().insert(newUser);
                    runOnUiThread(() -> {
                        Toast.makeText(RegisterActivity.this, "Inscription réussie ! Attente de validation Admin.", Toast.LENGTH_LONG).show();
                        Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
                        intent.putExtra("userType", userType);
                        startActivity(intent);
                        finish();
                    });
                }
            });
        });

        loginLinkTextView.setOnClickListener(v -> {
            Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
            intent.putExtra("userType", userType);
            startActivity(intent);
            finish(); // Close RegisterActivity so back button goes to AuthOption
        });
    }
}
