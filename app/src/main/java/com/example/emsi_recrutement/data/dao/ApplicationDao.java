package com.example.emsi_recrutement.data.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.emsi_recrutement.data.entities.Application;

import java.util.List;

@Dao
public interface ApplicationDao {
    @Insert
    void insert(Application application);

    @Update
    void update(Application application);

    @androidx.room.Delete
    void delete(Application application);

    @Query("SELECT * FROM applications WHERE candidateId = :candidateId")
    List<Application> getApplicationsByCandidate(int candidateId);

    @Query("SELECT * FROM applications WHERE offerId = :offerId AND isAdminValidated = 1")
    List<Application> getApplicationsByOffer(int offerId); // For Recruiter: Only Validated
    
    @Query("SELECT * FROM applications WHERE isAdminValidated = 0")
    List<Application> getPendingApplications(); // For Admin
}
