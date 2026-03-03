package com.lerka.bookworm;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import androidx.room.Delete;
import java.util.List;

@Dao
public interface BookDao {
    @Insert
    void insert(Book book);

    @Update
    void update(Book book);

    @Delete
    void delete(Book book);

    @Query("SELECT * FROM books WHERE userId = :userId ORDER BY addedDate DESC")
    List<Book> getBooksByUser(int userId);

    @Query("SELECT * FROM books WHERE userId = :userId AND isFavorite = 1 ORDER BY addedDate DESC")
    List<Book> getFavoriteBooks(int userId);

    @Query("SELECT * FROM books WHERE userId = :userId AND title LIKE :searchQuery OR author LIKE :searchQuery ORDER BY addedDate DESC")
    List<Book> searchBooks(int userId, String searchQuery);

    @Query("SELECT COUNT(*) FROM books WHERE userId = :userId AND isFavorite = 1")
    int getFavoriteCount(int userId);

    @Query("SELECT * FROM books WHERE userId = :userId ORDER BY rating DESC")
    List<Book> getBooksByRatingDesc(int userId);

    @Query("SELECT * FROM books WHERE userId = :userId ORDER BY rating ASC")
    List<Book> getBooksByRatingAsc(int userId);

    @Query("SELECT * FROM books WHERE userId = :userId ORDER BY addedDate ASC")
    List<Book> getBooksByDateAsc(int userId);
}