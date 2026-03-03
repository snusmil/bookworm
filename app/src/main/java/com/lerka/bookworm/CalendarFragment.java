package com.lerka.bookworm;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.GridView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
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

    private GridView gridViewCalendar;
    private TextView tvMonthYear;
    private TextView tvDayStats;
    private AppDatabase database;
    private int userId;
    private int dailyGoal;

    private Map<String, Long> readingStats = new HashMap<>();
    private ExecutorService executorService = Executors.newSingleThreadExecutor();

    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
    private SimpleDateFormat displayDateFormat = new SimpleDateFormat("d MMMM yyyy", new Locale("ru"));
    private SimpleDateFormat monthFormat = new SimpleDateFormat("MMMM yyyy", new Locale("ru"));

    private int currentYear, currentMonth;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_calendar, container, false);

        if (getActivity() != null) {
            database = AppDatabase.getInstance(requireContext());
            userId = requireActivity().getSharedPreferences("BookwormPrefs", 0).getInt("userId", -1);
            dailyGoal = requireActivity().getSharedPreferences("BookwormPrefs", 0).getInt("dailyGoal", 60);
        }

        initViews(view);

        Calendar calendar = Calendar.getInstance();
        currentYear = calendar.get(Calendar.YEAR);
        currentMonth = calendar.get(Calendar.MONTH);

        updateMonthTitle();
        loadMonthStats(currentYear, currentMonth);

        return view;
    }

    private void initViews(View view) {
        gridViewCalendar = view.findViewById(R.id.gridViewCalendar);
        tvMonthYear = view.findViewById(R.id.tvMonthYear);
        tvDayStats = view.findViewById(R.id.tvDayStats);

        gridViewCalendar.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                TextView tvDay = view.findViewById(R.id.tvDay);
                String dayStr = tvDay.getText().toString();

                if (!dayStr.isEmpty()) {
                    int day = Integer.parseInt(dayStr);
                    updateDayStats(currentYear, currentMonth, day);
                }
            }
        });

        Calendar calendar = Calendar.getInstance();
        updateDayStats(calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));
    }

    private void updateMonthTitle() {
        Calendar cal = Calendar.getInstance();
        cal.set(currentYear, currentMonth, 1);
        String monthText = monthFormat.format(cal.getTime());

        // Делаем первую букву заглавной
        if (monthText.length() > 0) {
            monthText = monthText.substring(0, 1).toUpperCase() + monthText.substring(1);
        }

        tvMonthYear.setText(monthText);
    }

    private void loadMonthStats(int year, int month) {
        if (database == null || userId == -1) return;

        executorService.execute(() -> {
            try {
                Calendar calendar = Calendar.getInstance();
                calendar.set(year, month, 1, 0, 0, 0);
                long startOfMonth = calendar.getTimeInMillis();

                calendar.set(year, month, calendar.getActualMaximum(Calendar.DAY_OF_MONTH),
                        23, 59, 59);
                long endOfMonth = calendar.getTimeInMillis();

                ReadingSessionDao dao = database.readingSessionDao();
                List<DateStat> monthlyStats = dao.getMonthlyStats(userId, startOfMonth, endOfMonth);

                readingStats.clear();

                if (monthlyStats != null && !monthlyStats.isEmpty()) {
                    for (DateStat stat : monthlyStats) {
                        readingStats.put(stat.getDate(), stat.getTotalMinutes());
                    }
                }

                if (isAdded()) {
                    requireActivity().runOnUiThread(() -> {
                        updateCalendarAdapter();
                    });
                }

            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    private void updateCalendarAdapter() {
        CustomCalendarAdapter adapter = new CustomCalendarAdapter(
                requireContext(), currentYear, currentMonth, readingStats, dailyGoal);
        gridViewCalendar.setAdapter(adapter);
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
                Long cachedMinutes = readingStats.get(dateStr);
                long minutes = cachedMinutes != null ? cachedMinutes : dao.getReadingMinutesByDate(userId, dateStr);

                final long finalMinutes = minutes;

                if (isAdded() && getActivity() != null) {
                    requireActivity().runOnUiThread(() -> {
                        String stats = String.format(Locale.getDefault(),
                                "📅 %s\n\n📖 Прочитано: %d мин.\n🎯 Цель: %d мин.\n\n📊 Выполнено: %.0f%%",
                                displayDate, finalMinutes, dailyGoal,
                                dailyGoal > 0 ? (finalMinutes * 100.0 / dailyGoal) : 0);

                        tvDayStats.setText(stats);

                        if (finalMinutes >= dailyGoal) {
                            tvDayStats.setBackgroundColor(requireContext().getColor(android.R.color.holo_green_light));
                            tvDayStats.setTextColor(requireContext().getColor(android.R.color.black));
                        } else if (finalMinutes > 0) {
                            tvDayStats.setBackgroundColor(requireContext().getColor(android.R.color.holo_orange_light));
                            tvDayStats.setTextColor(requireContext().getColor(android.R.color.black));
                        } else {
                            tvDayStats.setBackgroundColor(requireContext().getColor(android.R.color.darker_gray));
                            tvDayStats.setTextColor(requireContext().getColor(android.R.color.white));
                        }
                    });
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    public void refreshData() {
        loadMonthStats(currentYear, currentMonth);
        Calendar calendar = Calendar.getInstance();
        updateDayStats(calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshData();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (executorService != null) {
            executorService.shutdown();
        }
    }
}