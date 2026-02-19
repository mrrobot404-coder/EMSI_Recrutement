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

public class LoginActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        String userType = getIntent().getStringExtra("userType");

        EditText emailEditText = findViewById(R.id.emailEditText);
        emailEditText.setHint("Email ou ID (Partenaire/Étudiant)"); // Dynamic hint update
        EditText passwordEditText = findViewById(R.id.passwordEditText);
        Button loginButton = findViewById(R.id.loginButton);
        TextView registerLinkTextView = findViewById(R.id.registerLinkTextView);

        AppDatabase db = AppDatabase.getDatabase(getApplicationContext());

        loginButton.setOnClickListener(v -> {
            String email = emailEditText.getText().toString();
            String password = passwordEditText.getText().toString();

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(LoginActivity.this, "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show();
                return;
            }

            AppDatabase.databaseWriteExecutor.execute(() -> {
                // ADMIN SEEDING (Auto-create admin if not exists)
                if (email.equals("admin@emsi.ma") && password.equals("admin")) {
                     User adminUser = db.userDao().getUserByEmail("admin@emsi.ma");
                     if (adminUser == null) {
                         adminUser = new User("Administrateur", "admin@emsi.ma", "admin", "ADMIN");
                         adminUser.isValidated = true;
                         db.userDao().insert(adminUser);
                     }
                     // Force login as Admin
                     User finalAdmin = adminUser; // effective final
                     runOnUiThread(() -> {
                         Toast.makeText(LoginActivity.this, "Connexion Admin...", Toast.LENGTH_SHORT).show();
                         Intent intent = new Intent(LoginActivity.this, AdminHomeActivity.class);
                         intent.putExtra("userName", finalAdmin.name);
                         startActivity(intent);
                         finish();
                     });
                     return;
                }

                // PARTNER SEEDING (Auto-create 3 companies if not exist)
                String[][] partners = {
                    {"OCP Group", "recrute@ocp.ma", "ocp123", "PARTNER_001", "OCP Group", "Leader mondial des phosphates."},
                    {"Capgemini", "jobs@capgemini.com", "cap123", "PARTNER_002", "Capgemini", "Leader en conseil et services numériques."},
                    {"Atos", "careers@atos.net", "atos123", "PARTNER_003", "Atos", "Transformation digitale sécurisée."}
                };

                for (String[] p : partners) {
                    if (db.userDao().getUserByEmail(p[1]) == null) {
                        User newPartner = new User(p[0], p[1], p[2], "RECRUITER");
                        newPartner.partnerId = p[3];
                        newPartner.companyName = p[4];
                        newPartner.companyDescription = p[5];
                        newPartner.isValidated = true; // Auto-validate seeded partners
                        db.userDao().insert(newPartner);
                    }
                }

                User user = db.userDao().loginMulti(email, password); // Supports Email or ID
                runOnUiThread(() -> {
                    if (user != null) {
                        // CHECK VALIDATION
                        if (!user.isValidated && !"ADMIN".equals(user.role)) { // Admin is always validated
                             Toast.makeText(LoginActivity.this, "Compte en attente de validation par l'administrateur.", Toast.LENGTH_LONG).show();
                             return;
                        }

                        if (userType == null || userType.equals(user.role)) { // Allow null type if generic login
                            Toast.makeText(LoginActivity.this, "Connexion réussie", Toast.LENGTH_SHORT).show();
                            Intent intent;
                            if ("CANDIDATE".equals(user.role)) {
                                intent = new Intent(LoginActivity.this, CandidateHomeActivity.class);
                            } else if ("RECRUITER".equals(user.role)) {
                                intent = new Intent(LoginActivity.this, RecruiterHomeActivity.class);
                            } else {
                                intent = new Intent(LoginActivity.this, AdminHomeActivity.class); 
                            }
                            intent.putExtra("userName", user.name);
                            startActivity(intent);
                            finish();
                        } else {
                            Toast.makeText(LoginActivity.this, "Rôle incorrect pour cet utilisateur", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(LoginActivity.this, "Email ou mot de passe incorrect", Toast.LENGTH_SHORT).show();
                    }
                });
            });
        });

        registerLinkTextView.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            intent.putExtra("userType", userType);
            startActivity(intent);
            finish(); // Close LoginActivity so back button goes to AuthOption
        });
    }
}
