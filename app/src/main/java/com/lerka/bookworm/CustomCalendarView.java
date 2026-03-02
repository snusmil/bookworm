package com.lerka.bookworm;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.util.AttributeSet;
import android.widget.CalendarView;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class CustomCalendarView extends CalendarView {

    private Paint paint;
    private Map<String, Integer> dayColors = new HashMap<>();
    private int todayYear, todayMonth, todayDay;
    private OnDayClickListener onDayClickListener;

    public CustomCalendarView(Context context) {
        super(context);
        init();
    }

    public CustomCalendarView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public CustomCalendarView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setStyle(Paint.Style.FILL);

        // Получаем сегодняшнюю дату
        Calendar today = Calendar.getInstance();
        todayYear = today.get(Calendar.YEAR);
        todayMonth = today.get(Calendar.MONTH);
        todayDay = today.get(Calendar.DAY_OF_MONTH);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        // Здесь можно добавить кастомную отрисовку кружков
        // Но проще использовать стандартный CalendarView с установкой дат
    }

    public void setDayColor(int year, int month, int day, int color) {
        String dateKey = String.format(Locale.getDefault(), "%04d-%02d-%02d", year, month + 1, day);
        dayColors.put(dateKey, color);
        invalidate();
    }

    public void setDayColor(String date, int color) {
        dayColors.put(date, color);
        invalidate();
    }

    public void clearDayColors() {
        dayColors.clear();
        invalidate();
    }

    public interface OnDayClickListener {
        void onDayClick(int year, int month, int day);
    }

    public void setOnDayClickListener(OnDayClickListener listener) {
        this.onDayClickListener = listener;
    }
}