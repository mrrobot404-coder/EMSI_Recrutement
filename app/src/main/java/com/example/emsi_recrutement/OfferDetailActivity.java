package com.example.emsi_recrutement;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.emsi_recrutement.data.AppDatabase;
import com.example.emsi_recrutement.data.entities.Application;
import com.example.emsi_recrutement.data.entities.Offer;
import com.example.emsi_recrutement.data.entities.User;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class OfferDetailActivity extends AppCompatActivity {

    private TextView titleTv, companyTv, cityTv, descTv, salaryTv;
    private Button applyButton;
    private AppDatabase db;
    private int offerId;
    private String userName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_offer_detail);

        titleTv = findViewById(R.id.detailTitleTextView);
        companyTv = findViewById(R.id.detailCompanyTextView);
        cityTv = findViewById(R.id.detailCityTextView);
        descTv = findViewById(R.id.detailDescriptionTextView);
        salaryTv = findViewById(R.id.detailSalaryTextView);
        applyButton = findViewById(R.id.applyButton);

        db = AppDatabase.getDatabase(getApplicationContext());

        offerId = getIntent().getIntExtra("offerId", -1);
        userName = getIntent().getStringExtra("userName");

        if (offerId == -1) {
            finish();
            return;
        }

        loadOfferDetails();

        applyButton.setOnClickListener(v -> showApplicationDialog());
    }

    private void showApplicationDialog() {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle("Postuler à cette offre");

        View view = getLayoutInflater().inflate(R.layout.dialog_application, null);
        android.widget.EditText cvInput = view.findViewById(R.id.dialogCvInput);
        android.widget.EditText letterInput = view.findViewById(R.id.dialogLetterInput);

        builder.setView(view);

        builder.setPositiveButton("Envoyer", (dialog, which) -> {
            String cv = cvInput.getText().toString();
            String letter = letterInput.getText().toString();

            if (cv.isEmpty() || letter.isEmpty()) {
                Toast.makeText(this, "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show();
                return;
            }
            applyToOffer(cv, letter);
        });

        builder.setNegativeButton("Annuler", null);
        builder.show();
    }

    private void loadOfferDetails() {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            Offer offer = db.offerDao().getOfferById(offerId);

            if (offer == null) {
                for(Offer o : db.offerDao().getAllOffers()) {
                    if (o.id == offerId) {
                        offer = o;
                        break;
                    }
                }
            }

            if (offer != null) {
                // Fetch company name
                String companyName = "Entreprise Inconnue";
                // Iterate users to find recruiter
                for(com.example.emsi_recrutement.data.entities.User u : db.userDao().getAllUsers()) {
                    if (u.id == offer.recruiterId) {
                        companyName = u.companyName != null ? u.companyName : u.name;
                        break;
                    }
                }

                Offer finalOffer = offer;
                String finalCompanyName = companyName;
                runOnUiThread(() -> {
                    titleTv.setText(finalOffer.title);
                    companyTv.setText(finalCompanyName);
                    cityTv.setText(finalOffer.city);
                    descTv.setText(finalOffer.description);
                    salaryTv.setText(finalOffer.salary + " DH");
                });
            }
        });
    }

    private void applyToOffer(String cv, String letter) {
        if (userName == null) {
            Toast.makeText(this, "Erreur: Utilisateur non identifié", Toast.LENGTH_SHORT).show();
            return;
        }

        AppDatabase.databaseWriteExecutor.execute(() -> {
            // Find Candidate ID
            User candidate = null;
            for (User u : db.userDao().getAllUsers()) {
                if (u.name.equals(userName)) {
                    candidate = u;
                    break;
                }
            }

            if (candidate == null) {
                runOnUiThread(() -> Toast.makeText(this, "Erreur candidat introuvable", Toast.LENGTH_SHORT).show());
                return;
            }

            // Check if already applied
            boolean alreadyApplied = false;
            for (Application app : db.applicationDao().getApplicationsByCandidate(candidate.id)) {
                if (app.offerId == offerId) {
                    alreadyApplied = true;
                    break;
                }
            }

            if (alreadyApplied) {
                runOnUiThread(() -> Toast.makeText(this, "Vous avez déjà postulé à cette offre !", Toast.LENGTH_LONG).show());
            } else {
                String currentDate = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());
                Application newApp = new Application(candidate.id, offerId, currentDate, "En attente", cv, letter);
                db.applicationDao().insert(newApp);

                runOnUiThread(() -> {
                    Toast.makeText(this, "Candidature envoyée pour validation admin !", Toast.LENGTH_LONG).show();
                    applyButton.setText("EN ATTENTE DE VALIDATION");
                    applyButton.setEnabled(false);
                });
            }
        });
    }
}
