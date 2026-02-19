package com.example.emsi_recrutement;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.emsi_recrutement.data.entities.Application;
import com.example.emsi_recrutement.data.entities.Offer;
import com.example.emsi_recrutement.data.entities.User;

import java.util.List;

public class ApplicationAdapter extends RecyclerView.Adapter<ApplicationAdapter.AppViewHolder> {

    // Helper class to hold all info needed for the view
    public static class ApplicationDetail {
        public Application application;
        public String candidateName;
        public String offerTitle;

        public ApplicationDetail(Application application, String candidateName, String offerTitle) {
            this.application = application;
            this.candidateName = candidateName;
            this.offerTitle = offerTitle;
        }
    }

    private List<ApplicationDetail> applications;
    private OnApplicationClickListener listener;

    public interface OnApplicationClickListener {
        void onApplicationClick(ApplicationDetail appDetail);
    }

    public ApplicationAdapter(List<ApplicationDetail> applications, OnApplicationClickListener listener) {
        this.applications = applications;
        this.listener = listener;
    }

    @NonNull
    @Override
    public AppViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_application, parent, false);
        return new AppViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AppViewHolder holder, int position) {
        ApplicationDetail item = applications.get(position);
        holder.candidateName.setText(item.candidateName != null ? item.candidateName : "Inconnu");
        holder.offerTitle.setText("Pour : " + (item.offerTitle != null ? item.offerTitle : "Offre supprimée"));
        holder.status.setText("Statut : " + item.application.status);
        holder.date.setText(item.application.applicationDate);
        
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onApplicationClick(item);
            }
        });
    }

    @Override
    public int getItemCount() {
        return applications.size();
    }

    public void updateData(List<ApplicationDetail> newData) {
        this.applications = newData;
        notifyDataSetChanged();
    }

    static class AppViewHolder extends RecyclerView.ViewHolder {
        TextView candidateName, offerTitle, status, date;

        public AppViewHolder(@NonNull View itemView) {
            super(itemView);
            candidateName = itemView.findViewById(R.id.candidateNameTextView);
            offerTitle = itemView.findViewById(R.id.offerTitleTextView);
            status = itemView.findViewById(R.id.statusTextView);
            date = itemView.findViewById(R.id.dateTextView);
        }
    }
}
