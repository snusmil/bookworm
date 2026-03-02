package com.lerka.bookworm;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.TypeConverters;
import java.util.Date;

@Entity(tableName = "books")
@TypeConverters(DateConverter.class)  // ДОБАВЬТЕ эту аннотацию
public class Book {
    @PrimaryKey(autoGenerate = true)
    private int id;

    private String title;
    private String author;
    private String genre;
    private String description;
    private String comment;
    private int rating; // 1-5
    private boolean isFavorite;

    @TypeConverters(DateConverter.class)
    private Date addedDate;

    @TypeConverters(DateConverter.class)
    private Date readDate;

    private int userId; // Foreign key to User

    // ТОЛЬКО ОДИН конструктор
    public Book() {
        this.addedDate = new Date();
        this.readDate = new Date();
        this.isFavorite = false;
    }

    // Метод для удобного создания книги
    public void setBookData(String title, String author, String genre, String description,
                            String comment, int rating, int userId) {
        this.title = title;
        this.author = author;
        this.genre = genre;
        this.description = description;
        this.comment = comment;
        this.rating = rating;
        this.userId = userId;
        this.addedDate = new Date();
        this.readDate = new Date();
        this.isFavorite = false;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }

    public int getRating() { return rating; }
    public void setRating(int rating) { this.rating = rating; }

    public boolean isFavorite() { return isFavorite; }
    public void setFavorite(boolean favorite) { isFavorite = favorite; }

    public Date getAddedDate() { return addedDate; }
    public void setAddedDate(Date addedDate) { this.addedDate = addedDate; }

    public Date getReadDate() { return readDate; }
    public void setReadDate(Date readDate) { this.readDate = readDate; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
}