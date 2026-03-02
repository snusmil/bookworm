package com.lerka.bookworm;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CalendarView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CalendarFragment extends Fragment {

    private CalendarView calendarView;
    private TextView tvDayStats;
    private AppDatabase database;
    private int userId;
    private int dailyGoal;

    private Map<String, Long> readingStats = new HashMap<>();
    private ExecutorService executorService = Executors.newSingleThreadExecutor();

    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
    private SimpleDateFormat displayDateFormat = new SimpleDateFormat("d MMMM yyyy", new Locale("ru"));

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_calendar, container, false);

        // Инициализация базы данных
        if (getActivity() != null) {
            database = AppDatabase.getInstance(requireContext());
            userId = requireActivity().getSharedPreferences("BookwormPrefs", 0).getInt("userId", -1);
            dailyGoal = requireActivity().getSharedPreferences("BookwormPrefs", 0).getInt("dailyGoal", 60);
        }

        initViews(view);
        loadCurrentMonthStats();

        return view;
    }

    private void initViews(View view) {
        calendarView = view.findViewById(R.id.calendarView);
        tvDayStats = view.findViewById(R.id.tvDayStats);

        calendarView.setDate(System.currentTimeMillis(), false, true);

        calendarView.setOnDateChangeListener(new CalendarView.OnDateChangeListener() {
            @Override
            public void onSelectedDayChange(@NonNull CalendarView view, int year,
                                            int month, int dayOfMonth) {
                updateDayStats(year, month, dayOfMonth);
            }
        });

        // Показываем статистику для сегодняшнего дня
        Calendar calendar = Calendar.getInstance();
        updateDayStats(calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH));
    }

    private void loadCurrentMonthStats() {
        if (database == null || userId == -1) return;

        executorService.execute(() -> {
            try {
                Calendar calendar = Calendar.getInstance();
                int currentYear = calendar.get(Calendar.YEAR);
                int currentMonth = calendar.get(Calendar.MONTH);

                // Начало месяца
                calendar.set(currentYear, currentMonth, 1, 0, 0, 0);
                calendar.set(Calendar.MILLISECOND, 0);
                long startOfMonth = calendar.getTimeInMillis();

                // Конец месяца
                calendar.set(currentYear, currentMonth, calendar.getActualMaximum(Calendar.DAY_OF_MONTH),
                        23, 59, 59);
                calendar.set(Calendar.MILLISECOND, 999);
                long endOfMonth = calendar.getTimeInMillis();

                // Получаем статистику за месяц
                ReadingSessionDao dao = database.readingSessionDao();
                if (dao != null) {
                    List<DateStat> monthlyStats = dao.getMonthlyStats(userId, startOfMonth, endOfMonth);

                    readingStats.clear();

                    if (monthlyStats != null && !monthlyStats.isEmpty()) {
                        for (DateStat stat : monthlyStats) {
                            readingStats.put(stat.getDate(), stat.getTotalMinutes());
                        }
                    }
                }

            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    private void updateDayStats(int year, int month, int dayOfMonth) {
        if (database == null || userId == -1) return;

        Calendar selectedDate = Calendar.getInstance();
        selectedDate.set(year, month, dayOfMonth, 0, 0, 0);

        String dateStr = dateFormat.format(selectedDate.getTime());
        String displayDate = displayDateFormat.format(selectedDate.getTime());

        executorService.execute(() -> {
            try {
                ReadingSessionDao dao = database.readingSessionDao();
                if (dao == null) return;

                // Сначала проверяем в кэше
                Long cachedMinutes = readingStats.get(dateStr);
                long minutes;

                if (cachedMinutes != null) {
                    minutes = cachedMinutes;
                } else {
                    // Если нет в кэше, запрашиваем из БД
                    minutes = dao.getReadingMinutesByDate(userId, dateStr);
                }

                final long finalMinutes = minutes;

                if (isAdded() && getActivity() != null) {
                    requireActivity().runOnUiThread(() -> {
                        String stats = String.format(Locale.getDefault(),
                                "📅 %s\n\n" +
                                        "📖 Прочитано: %d мин.\n" +
                                        "🎯 Цель: %d мин.\n\n" +
                                        "📊 Выполнено: %.0f%%",
                                displayDate,
                                finalMinutes, dailyGoal,
                                dailyGoal > 0 ? (finalMinutes * 100.0 / dailyGoal) : 0);

                        tvDayStats.setText(stats);

                        int color;
                        int textColor;

                        if (finalMinutes >= dailyGoal) {
                            color = android.R.color.holo_green_light;
                            textColor = android.R.color.black;
                        } else if (finalMinutes > 0) {
                            color = android.R.color.holo_orange_light;
                            textColor = android.R.color.black;
                        } else {
                            color = android.R.color.darker_gray;
                            textColor = android.R.color.white;
                        }

                        tvDayStats.setBackgroundColor(requireContext().getColor(color));
                        tvDayStats.setTextColor(requireContext().getColor(textColor));
                    });
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (executorService != null) {
            executorService.shutdown();
        }
    }
}