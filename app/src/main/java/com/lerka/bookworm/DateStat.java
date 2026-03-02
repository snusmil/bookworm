package com.lerka.bookworm;

import androidx.room.ColumnInfo;

public class DateStat {

    @ColumnInfo(name = "date")
    private String date;

    @ColumnInfo(name = "totalMinutes")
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