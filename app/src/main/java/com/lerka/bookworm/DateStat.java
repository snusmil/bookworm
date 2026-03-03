package com.lerka.bookworm;

import androidx.room.ColumnInfo;

public class DateStat {

    @ColumnInfo(name = "reading_date")  // Изменено с "date"
    private String date;

    @ColumnInfo(name = "total_minutes")  // Изменено с "totalMinutes"
    private long totalMinutes;

    public DateStat() {}

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public long getTotalMinutes() {
        return totalMinutes;
    }

    public void setTotalMinutes(long totalMinutes) {
        this.totalMinutes = totalMinutes;
    }
}