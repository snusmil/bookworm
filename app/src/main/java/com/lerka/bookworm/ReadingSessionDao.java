package com.lerka.bookworm;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import java.util.List;

@Dao
public interface ReadingSessionDao {

    @Insert
    void insert(ReadingSession session);

    // ДОБАВЬТЕ ЭТОТ МЕТОД
    @Query("SELECT * FROM reading_sessions WHERE userId = :userId ORDER BY sessionDate DESC")
    List<ReadingSession> getSessionsByUser(int userId);

    @Query("SELECT SUM(durationMinutes) FROM reading_sessions WHERE userId = :userId AND date(sessionDate/1000, 'unixepoch') = date('now', 'localtime')")
    long getTodayReadingMinutes(int userId);

    @Query("SELECT * FROM reading_sessions WHERE userId = :userId AND date(sessionDate/1000, 'unixepoch') = date('now', 'localtime')")
    List<ReadingSession> getTodaySessions(int userId);

    @Query("SELECT SUM(durationMinutes) FROM reading_sessions WHERE userId = :userId AND date(sessionDate/1000, 'unixepoch') = :date")
    long getReadingMinutesByDate(int userId, String date);

    @Query("SELECT date(sessionDate/1000, 'unixepoch') as reading_date, SUM(durationMinutes) as total_minutes " +
            "FROM reading_sessions " +
            "WHERE userId = :userId AND sessionDate BETWEEN :startDate AND :endDate " +
            "GROUP BY reading_date " +
            "ORDER BY reading_date ASC")
    List<DateStat> getMonthlyStats(int userId, long startDate, long endDate);

    @Query("SELECT COUNT(*) FROM reading_sessions WHERE userId = :userId")
    int getSessionCount(int userId);
}