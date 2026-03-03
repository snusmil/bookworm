package com.lerka.bookworm;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private TextView tvDate, tvReadingProgress, tvProgressText;
    private Button btnSetGoal, btnAddSession;
    private BottomNavigationView bottomNavigationView;
    private CircleProgressView circleProgress;

    private AppDatabase database;
    private int userId;
    private SharedPreferences sharedPreferences;

    private Fragment currentFragment;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        database = AppDatabase.getInstance(this);
        sharedPreferences = getSharedPreferences("BookwormPrefs", MODE_PRIVATE);
        userId = sharedPreferences.getInt("userId", -1);

        if (userId == -1) {
            finish();
            return;
        }

        initViews();
        setupBottomNavigation();
        updateDailyProgress();
    }

    private void initViews() {
        tvDate = findViewById(R.id.tvDate);
        tvReadingProgress = findViewById(R.id.tvReadingProgress);
        tvProgressText = findViewById(R.id.tvProgressText);
        btnSetGoal = findViewById(R.id.btnSetGoal);
        btnAddSession = findViewById(R.id.btnAddSession);
        bottomNavigationView = findViewById(R.id.bottomNavigationView);
        circleProgress = findViewById(R.id.circleProgress);

        // Устанавливаем текущую дату
        String currentDate = new SimpleDateFormat("EEEE, d MMMM", new Locale("ru")).format(new Date());
        // Делаем первую букву заглавной
        if (currentDate.length() > 0) {
            currentDate = currentDate.substring(0, 1).toUpperCase() + currentDate.substring(1);
        }
        tvDate.setText(currentDate);

        btnSetGoal.setOnClickListener(v -> {
            GoalDialogFragment dialog = new GoalDialogFragment();
            dialog.show(getSupportFragmentManager(), "goal_dialog");
        });

        btnAddSession.setOnClickListener(v -> {
            ReadingSessionDialogFragment dialog = new ReadingSessionDialogFragment();
            dialog.show(getSupportFragmentManager(), "session_dialog");
        });
    }

    private void setupBottomNavigation() {
        bottomNavigationView.setOnItemSelectedListener(item -> {
            Fragment selectedFragment = null;
            int itemId = item.getItemId();

            if (itemId == R.id.nav_home) {
                // Если уже на главной - просто скрываем фрагмент
                if (currentFragment == null) {
                    return true;
                }
                hideFragment();
                return true;
            } else if (itemId == R.id.nav_books) {
                selectedFragment = new BooksFragment();
            } else if (itemId == R.id.nav_calendar) {
                selectedFragment = new CalendarFragment();
            } else if (itemId == R.id.nav_wishlist) {
                selectedFragment = new WishlistFragment();
            } else if (itemId == R.id.nav_settings) {
                selectedFragment = new SettingsFragment();
            }

            if (selectedFragment != null) {
                showFragment(selectedFragment);
            }

            return true;
        });

        // По умолчанию главная
        bottomNavigationView.setSelectedItemId(R.id.nav_home);
    }

    private void showFragment(Fragment fragment) {
        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();

        // Добавляем анимацию
        transaction.setCustomAnimations(
                R.anim.slide_in_right,
                R.anim.slide_out_left,
                R.anim.slide_in_left,
                R.anim.slide_out_right
        );

        // Если уже есть фрагмент, заменяем его
        if (currentFragment != null) {
            transaction.replace(R.id.fragment_container, fragment);
        } else {
            // Если фрагмента нет, просто добавляем
            transaction.add(R.id.fragment_container, fragment);
        }

        transaction.commit();

        findViewById(R.id.fragment_container).setVisibility(View.VISIBLE);
        currentFragment = fragment;
    }

    private void hideFragment() {
        if (currentFragment != null) {
            FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
            transaction.setCustomAnimations(R.anim.slide_in_left, R.anim.slide_out_right);
            transaction.remove(currentFragment);
            transaction.commit();

            currentFragment = null;
            findViewById(R.id.fragment_container).setVisibility(View.GONE);
        }
        updateDailyProgress();
    }

    public void updateDailyProgress() {
        if (database == null || userId == -1) return;

        new Thread(() -> {
            try {
                ReadingSessionDao dao = database.readingSessionDao();
                long minutesToday = dao.getTodayReadingMinutes(userId);
                int dailyGoal = sharedPreferences.getInt("dailyGoal", 60);

                runOnUiThread(() -> {
                    if (tvReadingProgress != null) {
                        tvReadingProgress.setText("Сегодня прочитано: " + formatMinutes(minutesToday));
                    }

                    // Обновляем круговой прогресс
                    if (circleProgress != null) {
                        circleProgress.setProgress((int) minutesToday, dailyGoal);
                    }

                    // Обновляем текст в кружке
                    if (tvProgressText != null) {
                        int percent = dailyGoal > 0 ? (int) ((minutesToday * 100) / dailyGoal) : 0;
                        String progressText = formatProgressText(minutesToday, percent);
                        tvProgressText.setText(progressText);

                        // Меняем цвет текста в зависимости от выполнения
                        if (minutesToday >= dailyGoal) {
                            tvProgressText.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
                        } else if (minutesToday > 0) {
                            tvProgressText.setTextColor(getResources().getColor(android.R.color.holo_orange_dark));
                        } else {
                            tvProgressText.setTextColor(getResources().getColor(android.R.color.darker_gray));
                        }
                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    private String formatMinutes(long minutes) {
        if (minutes < 60) {
            return minutes + " мин.";
        } else {
            long hours = minutes / 60;
            long mins = minutes % 60;
            if (mins == 0) {
                return hours + " ч.";
            } else {
                return hours + " ч. " + mins + " мин.";
            }
        }
    }

    private String formatProgressText(long minutes, int percent) {
        if (minutes < 60) {
            return minutes + " мин\n" + percent + "%";
        } else {
            long hours = minutes / 60;
            long mins = minutes % 60;
            if (mins == 0) {
                return hours + " ч\n" + percent + "%";
            } else {
                return hours + " ч\n" + mins + " мин\n" + percent + "%";
            }
        }
    }

    // Метод для получения текущего фрагмента
    public Fragment getCurrentFragment() {
        return currentFragment;
    }

    @Override
    public void onBackPressed() {
        if (currentFragment != null) {
            // Если открыт фрагмент - возвращаемся на главную
            bottomNavigationView.setSelectedItemId(R.id.nav_home);
            hideFragment();
        } else {
            // Если на главной - стандартное поведение
            super.onBackPressed();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (currentFragment == null) {
            updateDailyProgress();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Закрываем базу данных при уничтожении активности
        if (database != null && database.isOpen()) {
            database.close();
        }
    }
}