package com.example.emsi_recrutement.data.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import androidx.room.Delete;

import com.example.emsi_recrutement.data.entities.Offer;

import java.util.List;

@Dao
public interface OfferDao {
    @Insert
    void insert(Offer offer);

    @Update
    void update(Offer offer);

    @Delete
    void delete(Offer offer);

    @Query("SELECT * FROM offers WHERE isValidated = 1")
    List<Offer> getAllOffers(); // For candidates: Only Validated

    @Query("SELECT * FROM offers WHERE recruiterId = :recruiterId")
    List<Offer> getOffersByRecruiter(int recruiterId); // For recruiters: See all (even pending)
    
    @Query("SELECT * FROM offers WHERE (title LIKE :searchQuery OR description LIKE :searchQuery) AND isValidated = 1")
    List<Offer> searchOffers(String searchQuery);

    @Query("SELECT * FROM offers WHERE id = :id")
    Offer getOfferById(int id);
    
    @Query("SELECT * FROM offers WHERE isValidated = 0")
    List<Offer> getPendingOffers(); // For Admin
}
