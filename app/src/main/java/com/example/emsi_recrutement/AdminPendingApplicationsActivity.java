package com.example.emsi_recrutement;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.emsi_recrutement.data.AppDatabase;
import com.example.emsi_recrutement.data.entities.Application;
import com.example.emsi_recrutement.data.entities.Offer;
import com.example.emsi_recrutement.data.entities.User;
import java.util.ArrayList;
import java.util.List;

public class AdminPendingApplicationsActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private ApplicationAdapter adapter;
    private TextView emptyView;
    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_pending_applications);

        recyclerView = findViewById(R.id.recyclerView);
        emptyView = findViewById(R.id.emptyView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new ApplicationAdapter(new ArrayList<>(), appDetail -> {
            showValidationDialog(appDetail);
        });
        recyclerView.setAdapter(adapter);

        db = AppDatabase.getDatabase(getApplicationContext());
        loadPendingApplications();
    }

    private void showValidationDialog(ApplicationAdapter.ApplicationDetail item) {
        new AlertDialog.Builder(this)
                .setTitle("Valider la candidature ?")
                .setMessage("Candidat: " + item.candidateName +
                            "\n\nCV:\n" + item.application.cv +
                            "\n\nLettre:\n" + item.application.motivationLetter)
                .setPositiveButton("Valider", (dialog, which) -> validateApplication(item.application))
                .setNeutralButton("Rejeter", (dialog, which) -> deleteApplication(item.application))
                .setNegativeButton("Annuler", null)
                .show();
    }

    private void validateApplication(Application app) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            app.isAdminValidated = true;
            // Also update status to show something positive if needed, but keeping it simple
            db.applicationDao().update(app);
            runOnUiThread(() -> {
                Toast.makeText(this, "Candidature validée !", Toast.LENGTH_SHORT).show();
                loadPendingApplications();
            });
        });
    }

    private void deleteApplication(Application app) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            db.applicationDao().delete(app); 
            runOnUiThread(() -> {
                Toast.makeText(this, "Candidature rejetée (supprimée)", Toast.LENGTH_SHORT).show();
                loadPendingApplications();
            });
        });
    }

    private void loadPendingApplications() {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            List<Application> pendingApps = db.applicationDao().getPendingApplications();
            List<ApplicationAdapter.ApplicationDetail> details = new ArrayList<>();
            List<User> users = db.userDao().getAllUsers();
            List<Offer> offers = db.offerDao().getAllOffers(); // Note: getAllOffers only returns validated ones!
            // Wait, getAllOffers filters by VALIDATED. Is it possible an application is for a non-validated offer? 
            // In theory no, because candidate can't see it.
            // But for safety, I should maybe use a raw query or just iterate.
            
            for (Application app : pendingApps) {
                String candidateName = "Inconnu";
                String offerTitle = "Offre ID " + app.offerId;

                for (User u : users) {
                    if (u.id == app.candidateId) {
                        candidateName = u.name;
                        break;
                    }
                }
                
                // Offers might be filtered out if I reuse getAllOffers.
                // I need getOfferById from Dao which I added.
                Offer offer = db.offerDao().getOfferById(app.offerId);
                if (offer != null) offerTitle = offer.title;

                details.add(new ApplicationAdapter.ApplicationDetail(app, candidateName, offerTitle));
            }

            runOnUiThread(() -> {
                if (details.isEmpty()) {
                    emptyView.setVisibility(View.VISIBLE);
                    recyclerView.setVisibility(View.GONE);
                } else {
                    emptyView.setVisibility(View.GONE);
                    recyclerView.setVisibility(View.VISIBLE);
                    adapter.updateData(details);
                }
            });
        });
    }
}
