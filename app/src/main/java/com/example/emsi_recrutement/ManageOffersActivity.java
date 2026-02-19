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
import com.example.emsi_recrutement.data.entities.User;

import java.util.ArrayList;
import java.util.List;

public class ManageOffersActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private OfferAdapter adapter;
    private TextView emptyView;
    private AppDatabase db;
    private User recruiter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_offers);

        recyclerView = findViewById(R.id.myOffersRecyclerView);
        emptyView = findViewById(R.id.emptyView);
        
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        
        // Pass generic listener for simple click (maybe view details)
        // We need to implement LONG click for delete in Adapter or here?
        // Let's modify adapter to allow long click listener or just set it on the viewholder here?
        // Adapter modification is cleaner but I can also just re-set listener in the adapter if I update it.
        // For now, let's reuse OfferAdapter. It only supports click.
        // I'll update OfferAdapter to support OnLongClick as well.
        
        adapter = new OfferAdapter(new ArrayList<>(), offer -> {
            // On click: view details (could reuse OfferDetailActivity but strictly for viewing)
            Toast.makeText(this, "Titre: " + offer.title, Toast.LENGTH_SHORT).show();
        });
        
        adapter.setOnOfferLongClickListener(offer -> {
            new AlertDialog.Builder(this)
                .setTitle("Supprimer l'offre ?")
                .setMessage("Voulez-vous vraiment supprimer l'offre \"" + offer.title + "\" ?")
                .setPositiveButton("Oui", (dialog, which) -> deleteOffer(offer))
                .setNegativeButton("Non", null)
                .show();
        });
        
        // Setting the adapter first
        recyclerView.setAdapter(adapter);

        db = AppDatabase.getDatabase(getApplicationContext());
        loadMyOffers();
    }
    
    private void deleteOffer(Offer offer) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            db.offerDao().delete(offer); // Assuming delete method exists in OfferDao
            runOnUiThread(() -> {
                Toast.makeText(this, "Offre supprimée", Toast.LENGTH_SHORT).show();
                loadMyOffers();
            });
        });
    }

    private void loadMyOffers() {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            String userName = getIntent().getStringExtra("userName");
             if (userName != null) {
                for (User u : db.userDao().getAllUsers()) {
                     if (u.name.equals(userName)) {
                         recruiter = u;
                         break;
                     }
                }
            } else {
                 recruiter = db.userDao().getUsersByRole("RECRUITER").stream().findFirst().orElse(null);
            }

            if (recruiter == null) return;

            List<Offer> myOffers = db.offerDao().getOffersByRecruiter(recruiter.id);
            
            runOnUiThread(() -> {
                if (myOffers.isEmpty()) {
                    emptyView.setVisibility(View.VISIBLE);
                    recyclerView.setVisibility(View.GONE);
                } else {
                    emptyView.setVisibility(View.GONE);
                    recyclerView.setVisibility(View.VISIBLE);
                    
                    // We need a custom adapter or update the existing one to handle delete.
                    // Or I can just instantiate OfferAdapter in a way that I can attach a LongClickListener to the ViewHolder items...
                    // But ViewHolder is private static.
                    // Cleanest way: Update OfferAdapter to accept a LongClickListener.
                    adapter.updateData(myOffers);
                }
            });
        });
    }
}
