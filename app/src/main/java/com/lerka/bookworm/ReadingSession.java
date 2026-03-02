package com.lerka.bookworm;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.TypeConverters;
import java.util.Date;

@Entity(tableName = "reading_sessions")
@TypeConverters(DateConverter.class)
public class ReadingSession {

    @PrimaryKey(autoGenerate = true)
    private int id;

    @TypeConverters(DateConverter.class)
    private Date startTime;

    @TypeConverters(DateConverter.class)
    private Date endTime;

    private long durationMinutes;

    @TypeConverters(DateConverter.class)
    private Date sessionDate;

    private int userId;

    // Пустой конструктор (обязателен для Room)
    public ReadingSession() {}

    // Конструктор с параметрами (для удобства)
    public ReadingSession(Date startTime, Date endTime, int userId) {
        this.startTime = startTime;
        this.endTime = endTime;
        this.userId = userId;
        this.sessionDate = new Date();
        this.durationMinutes = (endTime.getTime() - startTime.getTime()) / (1000 * 60);
    }

    // ВСЕ ГЕТТЕРЫ (обязательны для Room)
    public int getId() { return id; }

    public Date getStartTime() { return startTime; }

    public Date getEndTime() { return endTime; }

    public long getDurationMinutes() { return durationMinutes; }

    public Date getSessionDate() { return sessionDate; }

    public int getUserId() { return userId; }

    // ВСЕ СЕТТЕРЫ (обязательны для Room)
    public void setId(int id) { this.id = id; }

    public void setStartTime(Date startTime) { this.startTime = startTime; }

    public void setEndTime(Date endTime) { this.endTime = endTime; }

    public void setDurationMinutes(long durationMinutes) { this.durationMinutes = durationMinutes; }

    public void setSessionDate(Date sessionDate) { this.sessionDate = sessionDate; }

    public void setUserId(int userId) { this.userId = userId; }

    // Дополнительный метод для удобной установки данных
    public void setSessionData(Date startTime, Date endTime, int userId) {
        this.startTime = startTime;
        this.endTime = endTime;
        this.userId = userId;
        this.sessionDate = new Date();
        this.durationMinutes = (endTime.getTime() - startTime.getTime()) / (1000 * 60);
    }
}