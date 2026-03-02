package com.lerka.bookworm;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import java.util.List;

@Dao
public interface ReadingSessionDao {

    @Insert
    void insert(ReadingSession session);

    // Получить все сессии пользователя
    @Query("SELECT * FROM reading_sessions WHERE userId = :userId ORDER BY sessionDate DESC")
    List<ReadingSession> getSessionsByUser(int userId);

    // Получить минуты за сегодня
    @Query("SELECT SUM(durationMinutes) FROM reading_sessions WHERE userId = :userId AND date(sessionDate/1000, 'unixepoch') = date('now')")
    long getTodayReadingMinutes(int userId);

    // Получить все сессии за сегодня
    @Query("SELECT * FROM reading_sessions WHERE userId = :userId AND date(sessionDate/1000, 'unixepoch') = date('now')")
    List<ReadingSession> getTodaySessions(int userId);

    // Получить минуты за конкретную дату
    @Query("SELECT SUM(durationMinutes) FROM reading_sessions WHERE userId = :userId AND date(sessionDate/1000, 'unixepoch') = date(:date)")
    long getReadingMinutesByDate(int userId, String date);

    // Получить статистику за период
    @Query("SELECT date(sessionDate/1000, 'unixepoch') as date, SUM(durationMinutes) as totalMinutes " +
            "FROM reading_sessions " +
            "WHERE userId = :userId AND sessionDate BETWEEN :startDate AND :endDate " +
            "GROUP BY date " +
            "ORDER BY date ASC")
    List<DateStat> getMonthlyStats(int userId, long startDate, long endDate);
}