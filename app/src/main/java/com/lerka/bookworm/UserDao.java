package com.lerka.bookworm;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

@Dao
public interface UserDao {
    @Insert
    void insert(User user);

    @Update
    void update(User user);

    @Query("SELECT * FROM users WHERE email = :email OR phone = :phone")
    User getUserByEmailOrPhone(String email, String phone);

    @Query("SELECT * FROM users WHERE email = :email AND password = :password")
    User login(String email, String password);

    @Query("SELECT * FROM users WHERE id = :id")
    User getUserById(int id);

    @Query("SELECT COUNT(*) FROM users WHERE email = :email OR phone = :phone")
    int checkUserExists(String email, String phone);
}