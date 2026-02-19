package com.example.emsi_recrutement;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.emsi_recrutement.data.entities.Offer;

import java.util.List;

public class OfferAdapter extends RecyclerView.Adapter<OfferAdapter.OfferViewHolder> {

    public interface OnOfferClickListener {
        void onOfferClick(Offer offer);
    }

    public interface OnOfferLongClickListener {
        void onOfferLongClick(Offer offer);
    }

    private List<Offer> offers;
    private OnOfferClickListener listener;
    private OnOfferLongClickListener longListener;

    public OfferAdapter(List<Offer> offers, OnOfferClickListener listener) {
        this.offers = offers;
        this.listener = listener;
    }

    public void setOnOfferLongClickListener(OnOfferLongClickListener longListener) {
        this.longListener = longListener;
    }

    @NonNull
    @Override
    public OfferViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_offer, parent, false);
        return new OfferViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OfferViewHolder holder, int position) {
        Offer offer = offers.get(position);
        holder.title.setText(offer.title);
        // holder.company.setText("Recruteur ID: " + offer.recruiterId); // Should fetch company name ideally
        holder.city.setText(offer.city);
        holder.salary.setText(offer.salary + " DH");

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onOfferClick(offer);
            }
        });

        holder.itemView.setOnLongClickListener(v -> {
            if (longListener != null) {
                longListener.onOfferLongClick(offer);
                return true;
            }
            return false;
        });
    }

    @Override
    public int getItemCount() {
        return offers.size();
    }

    public void updateData(List<Offer> newOffers) {
        this.offers = newOffers;
        notifyDataSetChanged();
    }

    static class OfferViewHolder extends RecyclerView.ViewHolder {
        TextView title, company, city, salary;

        public OfferViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.offerTitle);
            company = itemView.findViewById(R.id.offerCompany);
            city = itemView.findViewById(R.id.offerCity);
            salary = itemView.findViewById(R.id.offerSalary);
        }
    }
}
