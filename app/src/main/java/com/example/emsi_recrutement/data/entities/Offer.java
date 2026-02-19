package com.example.emsi_recrutement.data.entities;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.PrimaryKey;

@Entity(tableName = "offers",
        foreignKeys = @ForeignKey(entity = User.class,
                                  parentColumns = "id",
                                  childColumns = "recruiterId",
                                  onDelete = ForeignKey.CASCADE))
public class Offer {
    @PrimaryKey(autoGenerate = true)
    public int id;

    public String title;
    public String description;
    public String city;
    public String salary;
    public int recruiterId;
    public String creationDate;
    public boolean isValidated; // [NEW] Admin validation

    public Offer(String title, String description, String city, String salary, int recruiterId, String creationDate) {
        this.title = title;
        this.description = description;
        this.city = city;
        this.salary = salary;
        this.recruiterId = recruiterId;
        this.creationDate = creationDate;
        this.isValidated = false; // Default: Not validated
    }
}
