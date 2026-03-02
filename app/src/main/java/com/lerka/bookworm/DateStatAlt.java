package com.lerka.bookworm;

import androidx.room.ColumnInfo;
import java.util.Locale;
public class DateStatAlt {
    @ColumnInfo(name = "year")
    private int year;

    @ColumnInfo(name = "month")
    private int month;

    @ColumnInfo(name = "day")
    private int day;

    @ColumnInfo(name = "totalMinutes")
    private long totalMinutes;

    public DateStatAlt() {}

    // Геттеры и сеттеры
    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }

    public int getMonth() { return month; }
    public void setMonth(int month) { this.month = month; }

    public int getDay() { return day; }
    public void setDay(int day) { this.day = day; }

    public long getTotalMinutes() { return totalMinutes; }
    public void setTotalMinutes(long totalMinutes) { this.totalMinutes = totalMinutes; }

    public String getFormattedDate() {
        return String.format(Locale.getDefault(), "%04d-%02d-%02d", year, month, day);
    }
}