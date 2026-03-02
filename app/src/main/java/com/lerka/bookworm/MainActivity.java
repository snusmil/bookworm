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
                if (currentFragment == null) {
                    return true;
                }
                findViewById(R.id.fragment_container).setVisibility(View.GONE);
                currentFragment = null;
                updateDailyProgress();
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
                findViewById(R.id.fragment_container).setVisibility(View.VISIBLE);
                loadFragment(selectedFragment);
                currentFragment = selectedFragment;
            }

            return true;
        });

        findViewById(R.id.fragment_container).setVisibility(View.GONE);
    }

    private void loadFragment(Fragment fragment) {
        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
        transaction.replace(R.id.fragment_container, fragment);
        transaction.commit();
    }

    public void updateDailyProgress() {
        new Thread(() -> {
            long minutesToday = database.readingSessionDao().getTodayReadingMinutes(userId);
            int dailyGoal = sharedPreferences.getInt("dailyGoal", 60);

            runOnUiThread(() -> {
                tvReadingProgress.setText("Сегодня прочитано: " + minutesToday + " мин.");

                // Обновляем круговой прогресс
                if (circleProgress != null) {
                    circleProgress.setProgress((int) minutesToday, dailyGoal);
                }

                // Обновляем текст в кружке
                if (tvProgressText != null) {
                    int percent = dailyGoal > 0 ? (int) ((minutesToday * 100) / dailyGoal) : 0;
                    String progressText;

                    if (minutesToday < 60) {
                        progressText = minutesToday + " мин\n" + percent + "%";
                    } else {
                        int hours = (int) minutesToday / 60;
                        int minutes = (int) minutesToday % 60;
                        if (minutes == 0) {
                            progressText = hours + " ч\n" + percent + "%";
                        } else {
                            progressText = hours + " ч " + minutes + " мин\n" + percent + "%";
                        }
                    }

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
        }).start();
    }

    @Override
    public void onBackPressed() {
        if (currentFragment != null) {
            bottomNavigationView.setSelectedItemId(R.id.nav_home);
            currentFragment = null;
            findViewById(R.id.fragment_container).setVisibility(View.GONE);
            updateDailyProgress();
        } else {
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
}