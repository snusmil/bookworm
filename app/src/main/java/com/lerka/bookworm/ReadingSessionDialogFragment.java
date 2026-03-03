package com.lerka.bookworm;

import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.Fragment;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class ReadingSessionDialogFragment extends DialogFragment {

    private TextView tvStartTime, tvEndTime, tvDuration;
    private Button btnSelectStart, btnSelectEnd, btnSaveSession, btnCancel;
    private Calendar startCalendar, endCalendar;
    private AppDatabase database;
    private int userId;

    private static final SimpleDateFormat TIME_FORMAT = new SimpleDateFormat("HH:mm", Locale.getDefault());

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        // Убираем заголовок диалога
        if (getDialog() != null) {
            getDialog().requestWindowFeature(Window.FEATURE_NO_TITLE);
        }

        View view = inflater.inflate(R.layout.dialog_reading_session, container, false);

        // Инициализация базы данных
        if (getActivity() != null) {
            database = AppDatabase.getInstance(requireContext());
            userId = requireActivity().getSharedPreferences("BookwormPrefs", 0)
                    .getInt("userId", -1);
        }

        initViews(view);
        initDefaultTimes();

        return view;
    }

    private void initViews(View view) {
        tvStartTime = view.findViewById(R.id.tvStartTime);
        tvEndTime = view.findViewById(R.id.tvEndTime);
        tvDuration = view.findViewById(R.id.tvDuration);
        btnSelectStart = view.findViewById(R.id.btnSelectStart);
        btnSelectEnd = view.findViewById(R.id.btnSelectEnd);
        btnSaveSession = view.findViewById(R.id.btnSaveSession);
        btnCancel = view.findViewById(R.id.btnCancel);

        btnSelectStart.setOnClickListener(v -> showTimePicker(true));
        btnSelectEnd.setOnClickListener(v -> showTimePicker(false));
        btnSaveSession.setOnClickListener(v -> saveReadingSession());
        btnCancel.setOnClickListener(v -> dismiss());
    }

    private void initDefaultTimes() {
        startCalendar = Calendar.getInstance();
        endCalendar = Calendar.getInstance();

        // Устанавливаем время окончания на 1 час позже
        endCalendar.add(Calendar.HOUR_OF_DAY, 1);

        updateTimeDisplays();
    }

    private void showTimePicker(final boolean isStartTime) {
        if (getContext() == null) return;

        Calendar calendar = isStartTime ? startCalendar : endCalendar;

        TimePickerDialog timePickerDialog = new TimePickerDialog(
                getContext(),
                new TimePickerDialog.OnTimeSetListener() {
                    @Override
                    public void onTimeSet(TimePicker view, int hourOfDay, int minute) {
                        calendar.set(Calendar.HOUR_OF_DAY, hourOfDay);
                        calendar.set(Calendar.MINUTE, minute);

                        validateAndAdjustTimes(isStartTime);
                        updateTimeDisplays();
                    }
                },
                calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.MINUTE),
                true
        );

        timePickerDialog.show();
    }

    private void validateAndAdjustTimes(boolean changedStart) {
        if (changedStart) {
            // Если изменили время начала, проверяем что конец после начала
            if (endCalendar.before(startCalendar)) {
                endCalendar.setTimeInMillis(startCalendar.getTimeInMillis());
                endCalendar.add(Calendar.HOUR_OF_DAY, 1);
            }
        } else {
            // Если изменили время окончания, проверяем что оно после начала
            if (endCalendar.before(startCalendar)) {
                if (getContext() != null) {
                    Toast.makeText(getContext(),
                            "Время окончания должно быть позже времени начала",
                            Toast.LENGTH_SHORT).show();
                }

                endCalendar.setTimeInMillis(startCalendar.getTimeInMillis());
                endCalendar.add(Calendar.HOUR_OF_DAY, 1);
            }
        }

        // Проверка на максимальную длительность (24 часа)
        long durationMillis = endCalendar.getTimeInMillis() - startCalendar.getTimeInMillis();
        long durationHours = durationMillis / (1000 * 60 * 60);

        if (durationHours >= 24) {
            if (getContext() != null) {
                Toast.makeText(getContext(),
                        "Максимальная длительность сессии - 24 часа",
                        Toast.LENGTH_SHORT).show();
            }

            endCalendar.setTimeInMillis(startCalendar.getTimeInMillis());
            endCalendar.add(Calendar.HOUR_OF_DAY, 23);
            endCalendar.set(Calendar.MINUTE, 59);
        }
    }

    private void updateTimeDisplays() {
        if (tvStartTime != null && tvEndTime != null && tvDuration != null) {
            tvStartTime.setText(TIME_FORMAT.format(startCalendar.getTime()));
            tvEndTime.setText(TIME_FORMAT.format(endCalendar.getTime()));

            long durationMillis = endCalendar.getTimeInMillis() - startCalendar.getTimeInMillis();
            long durationMinutes = durationMillis / (1000 * 60);
            long durationHours = durationMinutes / 60;
            long remainingMinutes = durationMinutes % 60;

            String durationText;
            if (durationHours > 0) {
                durationText = String.format(Locale.getDefault(),
                        "Продолжительность: %d ч %d мин", durationHours, remainingMinutes);
            } else {
                durationText = String.format(Locale.getDefault(),
                        "Продолжительность: %d мин", durationMinutes);
            }

            tvDuration.setText(durationText);
        }
    }

    private void saveReadingSession() {
        // Проверяем авторизацию
        if (userId == -1) {
            if (getContext() != null) {
                Toast.makeText(getContext(), "Ошибка авторизации", Toast.LENGTH_SHORT).show();
            }
            dismiss();
            return;
        }

        long durationMillis = endCalendar.getTimeInMillis() - startCalendar.getTimeInMillis();

        if (durationMillis <= 0) {
            if (getContext() != null) {
                Toast.makeText(getContext(),
                        "Время окончания должно быть позже времени начала",
                        Toast.LENGTH_SHORT).show();
            }
            return;
        }

        long durationMinutes = durationMillis / (1000 * 60);

        if (durationMinutes < 1) {
            if (getContext() != null) {
                Toast.makeText(getContext(),
                        "Минимальная длительность сессии - 1 минута",
                        Toast.LENGTH_SHORT).show();
            }
            return;
        }

        if (durationMinutes > 24 * 60) {
            if (getContext() != null) {
                Toast.makeText(getContext(),
                        "Максимальная длительность сессии - 24 часа",
                        Toast.LENGTH_SHORT).show();
            }
            return;
        }

        // Создаем и сохраняем сессию
        ReadingSession session = new ReadingSession();
        session.setStartTime(startCalendar.getTime());
        session.setEndTime(endCalendar.getTime());
        session.setUserId(userId);
        session.setSessionDate(new Date());
        session.setDurationMinutes(durationMinutes);

        // Сохраняем в отдельном потоке
        new Thread(() -> {
            try {
                if (database != null) {
                    database.readingSessionDao().insert(session);
                }

                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        String durationStr;
                        if (durationMinutes < 60) {
                            durationStr = durationMinutes + " мин";
                        } else {
                            long hours = durationMinutes / 60;
                            long mins = durationMinutes % 60;
                            durationStr = hours + " ч " + mins + " мин";
                        }

                        if (getContext() != null) {
                            Toast.makeText(getContext(),
                                    "Сессия чтения сохранена: " + durationStr,
                                    Toast.LENGTH_SHORT).show();
                        }

                        // Обновляем главный экран
                        if (getActivity() instanceof MainActivity) {
                            ((MainActivity) getActivity()).updateDailyProgress();
                        }

                        // Обновляем календарь, если он открыт
                        if (getActivity() instanceof MainActivity) {
                            Fragment currentFragment = ((MainActivity) getActivity()).getCurrentFragment();
                            if (currentFragment instanceof CalendarFragment) {
                                ((CalendarFragment) currentFragment).refreshData();
                            }
                        }

                        dismiss();
                    });
                }
            } catch (Exception e) {
                e.printStackTrace();
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        if (getContext() != null) {
                            Toast.makeText(getContext(),
                                    "Ошибка при сохранении сессии",
                                    Toast.LENGTH_SHORT).show();
                        }
                    });
                }
            }
        }).start();
    }

    @Override
    public void onStart() {
        super.onStart();
        // Устанавливаем размеры диалога
        if (getDialog() != null && getDialog().getWindow() != null) {
            int width = ViewGroup.LayoutParams.MATCH_PARENT;
            int height = ViewGroup.LayoutParams.WRAP_CONTENT;
            getDialog().getWindow().setLayout(width, height);
        }
    }
}