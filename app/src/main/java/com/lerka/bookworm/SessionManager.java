package com.lerka.bookworm;

import android.content.Context;
import java.util.Date;
import java.util.List;

public class SessionManager {

    private AppDatabase database;
    private int userId;

    public SessionManager(Context context, int userId) {
        this.database = AppDatabase.getInstance(context);
        this.userId = userId;
    }

    // Добавление сессии чтения
    public void addSession(Date startTime, Date endTime) {
        // Проверяем, что userId корректен
        if (userId == -1) {
            return;
        }

        ReadingSession session = new ReadingSession();
        session.setSessionData(startTime, endTime, userId);

        new Thread(() -> {
            try {
                database.readingSessionDao().insert(session);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    // Получение времени чтения за сегодня
    public long getTodayReadingMinutes() {
        if (userId == -1) {
            return 0;
        }
        try {
            return database.readingSessionDao().getTodayReadingMinutes(userId);
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    // Получение всех сессий за сегодня
    public List<ReadingSession> getTodaySessions() {
        if (userId == -1) {
            return null;
        }
        try {
            return database.readingSessionDao().getTodaySessions(userId);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    // Получение времени чтения за конкретную дату
    public long getReadingMinutesByDate(String date) {
        if (userId == -1) {
            return 0;
        }
        try {
            return database.readingSessionDao().getReadingMinutesByDate(userId, date);
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    // Проверка выполнения дневной цели
    public boolean isDailyGoalAchieved(int dailyGoalMinutes) {
        long todayMinutes = getTodayReadingMinutes();
        return todayMinutes >= dailyGoalMinutes;
    }
}