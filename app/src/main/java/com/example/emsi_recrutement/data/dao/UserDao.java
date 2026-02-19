package com.example.emsi_recrutement.data.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import androidx.room.Delete;

import com.example.emsi_recrutement.data.entities.User;

import java.util.List;

@Dao
public interface UserDao {
    @Insert
    void insert(User user);

    @Update
    void update(User user);

    @Delete
    void delete(User user);

    @Query("SELECT * FROM users WHERE (email = :identifier OR partnerId = :identifier OR studentId = :identifier) AND password = :password")
    User loginMulti(String identifier, String password);

    @Query("SELECT * FROM users WHERE id = :id")
    User getUserById(int id);
    
    // ... rest of queries
    @Query("SELECT * FROM users WHERE email = :email")
    User getUserByEmail(String email);

    @Query("SELECT * FROM users WHERE role = :role")
    List<User> getUsersByRole(String role);
    
    @Query("SELECT * FROM users WHERE isValidated = 0 AND role != 'ADMIN'")
    List<User> getPendingUsers();

    @Query("SELECT * FROM users")
    List<User> getAllUsers();

    @Query("SELECT id FROM users WHERE name = :name")
    int getUserIdByName(String name);
}
