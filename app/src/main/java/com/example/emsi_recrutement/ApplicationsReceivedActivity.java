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

public class ApplicationsReceivedActivity extends AppCompatActivity implements ApplicationAdapter.OnApplicationClickListener {

    private RecyclerView recyclerView;
    private ApplicationAdapter adapter;
    private TextView emptyView;
    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_applications_received);

        recyclerView = findViewById(R.id.applicationsRecyclerView);
        emptyView = findViewById(R.id.emptyView);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ApplicationAdapter(new ArrayList<>(), this);
        recyclerView.setAdapter(adapter);

        db = AppDatabase.getDatabase(getApplicationContext());

        loadApplications();
    }

    private void loadApplications() {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            String userName = getIntent().getStringExtra("userName");

            // 1. Find Recruiter ID
            User recruiter = null;
            if (userName != null) {
                for (User u : db.userDao().getAllUsers()) { // Optimized: UserDao should have getByName
                    if (u.name.equals(userName)) {
                        recruiter = u;
                        break;
                    }
                }
            } else {
                // Fallback demo
                recruiter = db.userDao().getUsersByRole("RECRUITER").stream().findFirst().orElse(null);
            }

            if (recruiter == null) {
                runOnUiThread(() -> Toast.makeText(this, "Erreur: Recruteur non trouvé", Toast.LENGTH_SHORT).show());
                return;
            }

            // 2. Find all offers by this Recruiter
            List<Offer> myOffers = db.offerDao().getOffersByRecruiter(recruiter.id);

            // 3. Find all applications for these offers
            List<ApplicationAdapter.ApplicationDetail> detailsList = new ArrayList<>();
            List<User> allCandidates = db.userDao().getAllUsers(); // Cache users to avoid N queries if possible or just N query

            for (Offer offer : myOffers) {
                List<Application> apps = db.applicationDao().getApplicationsByOffer(offer.id);
                for (Application app : apps) {
                    // Find Candidate Name
                    String candidateName = "Inconnu";
                    // Inefficient but functional for small db: iterate or query
                    // Better: db.userDao().getUserById(app.candidateId) but we don't have it exposed yet.
                    // Let's iterate allCandidates cache
                    for (User c : allCandidates) {
                        if (c.id == app.candidateId) {
                            candidateName = c.name;
                            break;
                        }
                    }

                    detailsList.add(new ApplicationAdapter.ApplicationDetail(app, candidateName, offer.title));
                }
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
