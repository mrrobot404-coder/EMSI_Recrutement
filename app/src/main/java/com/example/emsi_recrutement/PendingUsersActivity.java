package com.example.emsi_recrutement;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.emsi_recrutement.data.AppDatabase;
import com.example.emsi_recrutement.data.entities.User;

import java.util.ArrayList;
import java.util.List;

public class PendingUsersActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private PendingUserAdapter adapter;
    private TextView emptyView;
    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_applications_received); // Reusing layout (recycler + empty view + green bg)
        
        TextView title = findViewById(R.id.titlePage);
        title.setText("Validations En Attente");

        recyclerView = findViewById(R.id.applicationsRecyclerView);
        emptyView = findViewById(R.id.emptyView);
        emptyView.setText("Aucun utilisateur en attente.");

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new PendingUserAdapter();
        recyclerView.setAdapter(adapter);

        db = AppDatabase.getDatabase(getApplicationContext());

        loadPendingUsers();
    }

    private void loadPendingUsers() {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            List<User> pendingUsers = db.userDao().getPendingUsers();
            runOnUiThread(() -> {
                if (pendingUsers.isEmpty()) {
                    emptyView.setVisibility(View.VISIBLE);
                    recyclerView.setVisibility(View.GONE);
                } else {
                    emptyView.setVisibility(View.GONE);
                    recyclerView.setVisibility(View.VISIBLE);
                    adapter.setUsers(pendingUsers);
                }
            });
        });
    }

    class PendingUserAdapter extends RecyclerView.Adapter<PendingUserAdapter.PendingHolder> {
        private List<User> users = new ArrayList<>();

        public void setUsers(List<User> users) {
             this.users = users;
             notifyDataSetChanged();
        }

        @NonNull
        @Override
        public PendingHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_pending_user, parent, false);
            return new PendingHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull PendingHolder holder, int position) {
            User user = users.get(position);
            holder.name.setText(user.name);
            holder.role.setText(user.role);
            holder.email.setText(user.email);
            
            if ("CANDIDATE".equals(user.role)) {
                holder.proof.setText("ID Étudiant : " + (user.studentId != null ? user.studentId : "N/A"));
            } else {
                holder.proof.setText("ID Partenaire : " + (user.partnerId != null ? user.partnerId : "N/A"));
            }

            holder.validateBtn.setOnClickListener(v -> {
                validateUser(user);
            });
        }

        @Override
        public int getItemCount() {
            return users.size();
        }

        class PendingHolder extends RecyclerView.ViewHolder {
            TextView name, role, email, proof;
            Button validateBtn;

            public PendingHolder(@NonNull View itemView) {
                super(itemView);
                name = itemView.findViewById(R.id.userNameTextView);
                role = itemView.findViewById(R.id.userRoleTextView);
                email = itemView.findViewById(R.id.userEmailTextView);
                proof = itemView.findViewById(R.id.proofIdTextView);
                validateBtn = itemView.findViewById(R.id.validateButton);
            }
        }
    }

    private void validateUser(User user) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            user.isValidated = true;
            db.userDao().update(user);
            runOnUiThread(() -> {
                Toast.makeText(this, "Utilisateur validé !", Toast.LENGTH_SHORT).show();
                loadPendingUsers(); // Refresh list
            });
        });
    }
}
