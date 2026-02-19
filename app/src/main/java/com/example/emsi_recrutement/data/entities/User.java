package com.example.emsi_recrutement.data.entities;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "users")
public class User {
    @PrimaryKey(autoGenerate = true)
    public int id;

    public String name;
    public String email;
    public String password;
    public String role; // "CANDIDATE" or "RECRUITER"

    // Candidate specific
    public String cvPath;
    public String jobTitle;

    // Recruiter specific
    public String companyName;
    public String companyDescription;
    public String website;
    
    // Description for all (Candidate primarily)
    public String description;

    // Validation fields
    public String studentId;     // For Candidates
    public String partnerId;     // For Recruiters
    public boolean isValidated;  // Admin approval status

    // Constructor updated to initialize validation
    public User(String name, String email, String password, String role) {
        this.name = name;
        this.email = email;
        this.password = password;
        this.role = role;
        this.isValidated = false; // Default to blocked
    }
}
