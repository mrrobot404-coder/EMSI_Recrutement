package com.example.emsi_recrutement.data.entities;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.PrimaryKey;

@Entity(tableName = "applications",
        foreignKeys = {
            @ForeignKey(entity = User.class,
                        parentColumns = "id",
                        childColumns = "candidateId",
                        onDelete = ForeignKey.CASCADE),
            @ForeignKey(entity = Offer.class,
                        parentColumns = "id",
                        childColumns = "offerId",
                        onDelete = ForeignKey.CASCADE)
        })
public class Application {
    @PrimaryKey(autoGenerate = true)
    public int id;

    public int candidateId;
    public int offerId;
    public String applicationDate;
    public String status; // "PENDING", "ACCEPTED", "REJECTED"
    public String cv; // [NEW]
    public String motivationLetter; // [NEW]
    public boolean isAdminValidated; // [NEW]

    public Application(int candidateId, int offerId, String applicationDate, String status, String cv, String motivationLetter) {
        this.candidateId = candidateId;
        this.offerId = offerId;
        this.applicationDate = applicationDate;
        this.status = status;
        this.cv = cv;
        this.motivationLetter = motivationLetter;
        this.isAdminValidated = false; // Default: Not validated
    }
}
