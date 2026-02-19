package com.example.emsi_recrutement;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.emsi_recrutement.data.AppDatabase;
import com.example.emsi_recrutement.data.entities.Application;
import com.example.emsi_recrutement.data.entities.Offer;
import com.example.emsi_recrutement.data.entities.User;

import java.util.ArrayList;
import java.util.List;

public class CandidateApplicationsActivity extends AppCompatActivity implements ApplicationAdapter.OnApplicationClickListener {

    private RecyclerView recyclerView;
    private ApplicationAdapter adapter;
    private TextView emptyView;
    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_candidate_applications);

        recyclerView = findViewById(R.id.applicationsRecyclerView);
        emptyView = findViewById(R.id.emptyView);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ApplicationAdapter(new ArrayList<>(), this);
        recyclerView.setAdapter(adapter);

        db = AppDatabase.getDatabase(getApplicationContext());

        loadMyApplications();
    }

    private void loadMyApplications() {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            String userName = getIntent().getStringExtra("userName");

            // 1. Find Candidate ID
            User candidate = null;
            if (userName != null) {
                // Ideally use DAO findByName
                for (User u : db.userDao().getAllUsers()) {
                    if (u.name.equals(userName)) {
                        candidate = u;
                        break;
                    }
                }
            } else {
                // Fallback
                candidate = db.userDao().getUsersByRole("CANDIDATE").stream().findFirst().orElse(null);
            }

            if (candidate == null) {
                runOnUiThread(() -> Toast.makeText(this, "Erreur: Candidat non trouvé", Toast.LENGTH_SHORT).show());
                return;
            }

            // 2. Find applications by this candidate
            List<Application> myApps = db.applicationDao().getApplicationsByCandidate(candidate.id);

            // 3. Prepare display data
            List<ApplicationAdapter.ApplicationDetail> detailsList = new ArrayList<>();
            List<Offer> allOffers = db.offerDao().getAllOffers(); // Cache offers
            List<User> allUsers = db.userDao().getAllUsers(); // Cache users to find company name

            for (Application app : myApps) {
                // Find Offer Title and Company Name
                String offerTitle = "Offre inconnue";
                String companyName = "Entreprise inconnue";

                Offer relatedOffer = null;
                for (Offer o : allOffers) {
                    if (o.id == app.offerId) {
                        relatedOffer = o;
                        offerTitle = o.title;
                        break;
                    }
                }

                if (relatedOffer != null) {
                    for (User u : allUsers) {
                        if (u.id == relatedOffer.recruiterId) {
                            companyName = u.companyName != null ? u.companyName : u.name;
                            break;
                        }
                    }
                }

                // For candidate view, we probably want to see Company Name instead of "Candidate Name" (which is self)
                // in the top text view of the item. Reuse adapter but pass company name as 'candidateName' slot?
                // A bit hacky but efficient reusing the same adapter/viewholder.
                // Let's pass: candidateName -> Company Name, offerTitle -> Offer Title.
                detailsList.add(new ApplicationAdapter.ApplicationDetail(app, companyName, offerTitle));
            }

            runOnUiThread(() -> {
                if (detailsList.isEmpty()) {
                    emptyView.setVisibility(View.VISIBLE);
                    recyclerView.setVisibility(View.GONE);
                } else {
                    emptyView.setVisibility(View.GONE);
                    recyclerView.setVisibility(View.VISIBLE);
                    adapter.updateData(detailsList);
                }
            });
        });
    }

    @Override
    public void onApplicationClick(ApplicationAdapter.ApplicationDetail appDetail) {
        // TODO: Implement application click logic
    }
}