package com.example.emsi_recrutement;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.emsi_recrutement.data.AppDatabase;
import com.example.emsi_recrutement.data.entities.Offer;

import java.util.ArrayList;
import java.util.List;

public class OfferListActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_offer_list);

        String userName = getIntent().getStringExtra("userName");

        RecyclerView recyclerView = findViewById(R.id.offersRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        OfferAdapter adapter = new OfferAdapter(new ArrayList<>(), offer -> {
            Intent intent = new Intent(OfferListActivity.this, OfferDetailActivity.class);
            intent.putExtra("offerId", offer.id);
            intent.putExtra("userName", userName);
            startActivity(intent);
        });
        recyclerView.setAdapter(adapter);

        AppDatabase db = AppDatabase.getDatabase(getApplicationContext());

        // Create final reference for lambda
        OfferAdapter finalAdapter = adapter;
        AppDatabase.databaseWriteExecutor.execute(() -> {
            List<Offer> offers = db.offerDao().getAllOffers();
            runOnUiThread(() -> finalAdapter.updateData(offers));
        });
    }
}
