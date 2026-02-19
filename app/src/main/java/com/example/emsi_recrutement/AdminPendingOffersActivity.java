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
import com.example.emsi_recrutement.data.entities.Offer;
import java.util.ArrayList;
import java.util.List;

public class AdminPendingOffersActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private OfferAdapter adapter;
    private TextView emptyView;
    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_pending_offers);

        recyclerView = findViewById(R.id.recyclerView);
        emptyView = findViewById(R.id.emptyView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new OfferAdapter(new ArrayList<>(), offer -> {
            showValidationDialog(offer);
        });
        recyclerView.setAdapter(adapter);

        db = AppDatabase.getDatabase(getApplicationContext());
        loadPendingOffers();
    }

    private void showValidationDialog(Offer offer) {
        new AlertDialog.Builder(this)
                .setTitle("Valider l'offre ?")
                .setMessage("Titre: " + offer.title + "\nDescription: " + offer.description)
                .setPositiveButton("Valider", (dialog, which) -> validateOffer(offer))
                .setNeutralButton("Rejeter (Supprimer)", (dialog, which) -> deleteOffer(offer))
                .setNegativeButton("Annuler", null)
                .show();
    }

    private void validateOffer(Offer offer) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            offer.isValidated = true;
            db.offerDao().update(offer);
            runOnUiThread(() -> {
                Toast.makeText(this, "Offre validée !", Toast.LENGTH_SHORT).show();
                loadPendingOffers();
            });
        });
    }

    private void deleteOffer(Offer offer) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            db.offerDao().delete(offer);
            runOnUiThread(() -> {
                Toast.makeText(this, "Offre supprimée", Toast.LENGTH_SHORT).show();
                loadPendingOffers();
            });
        });
    }

    private void loadPendingOffers() {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            List<Offer> offers = db.offerDao().getPendingOffers();
            runOnUiThread(() -> {
                if (offers.isEmpty()) {
                    emptyView.setVisibility(View.VISIBLE);
                    recyclerView.setVisibility(View.GONE);
                } else {
                    emptyView.setVisibility(View.GONE);
                    recyclerView.setVisibility(View.VISIBLE);
                    adapter.updateData(offers);
                }
            });
        });
    }
}
