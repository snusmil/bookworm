package com.lerka.bookworm;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;

public class SettingsFragment extends Fragment {

    private TextView tvUserName, tvUserEmail;
    private ImageView ivAvatar;
    private EditText etDailyGoal;
    private RadioGroup rgTheme;
    private RadioButton rbLight, rbDark, rbSystem;
    private Button btnSaveSettings;
    private TextView tvSupportEmail, tvSupportPhone;

    private AppDatabase database;
    private int userId;
    private SharedPreferences sharedPreferences;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_settings, container, false);

        database = AppDatabase.getInstance(requireContext());
        sharedPreferences = requireActivity().getSharedPreferences("BookwormPrefs", 0);
        userId = sharedPreferences.getInt("userId", -1);

        initViews(view);
        loadUserData();
        loadSettings();

        return view;
    }

    private void initViews(View view) {
        tvUserName = view.findViewById(R.id.tvUserName);
        tvUserEmail = view.findViewById(R.id.tvUserEmail);
        ivAvatar = view.findViewById(R.id.ivAvatar);
        etDailyGoal = view.findViewById(R.id.etDailyGoal);
        rgTheme = view.findViewById(R.id.rgTheme);
        rbLight = view.findViewById(R.id.rbLight);
        rbDark = view.findViewById(R.id.rbDark);
        rbSystem = view.findViewById(R.id.rbSystem);
        btnSaveSettings = view.findViewById(R.id.btnSaveSettings);
        tvSupportEmail = view.findViewById(R.id.tvSupportEmail);
        tvSupportPhone = view.findViewById(R.id.tvSupportPhone);

        btnSaveSettings.setOnClickListener(v -> saveSettings());

        // Контакты поддержки
        tvSupportEmail.setText("support@bookworm.com");
        tvSupportPhone.setText("+7 (999) 123-45-67");

        // Клик на email
        tvSupportEmail.setOnClickListener(v -> {
            // Здесь можно открыть почтовый клиент
            Toast.makeText(getContext(), "Открыть почтовый клиент", Toast.LENGTH_SHORT).show();
        });

        // Клик на телефон
        tvSupportPhone.setOnClickListener(v -> {
            // Здесь можно открыть звонок
            Toast.makeText(getContext(), "Открыть набор номера", Toast.LENGTH_SHORT).show();
        });
    }

    private void loadUserData() {
        if (userId != -1) {
            User user = database.userDao().getUserById(userId);
            if (user != null) {
                tvUserName.setText(user.getName());
                tvUserEmail.setText(user.getEmail());
            }
        }
    }

    private void loadSettings() {
        // Загружаем дневную цель
        int dailyGoal = sharedPreferences.getInt("dailyGoal", 60); // 60 минут по умолчанию
        etDailyGoal.setText(String.valueOf(dailyGoal));

        // Загружаем тему
        int theme = sharedPreferences.getInt("theme", 2); // 2 = системная по умолчанию

        switch (theme) {
            case 0: rbLight.setChecked(true); break;
            case 1: rbDark.setChecked(true); break;
            case 2: rbSystem.setChecked(true); break;
        }
    }

    private void saveSettings() {
        try {
            // Сохраняем дневную цель
            int dailyGoal = Integer.parseInt(etDailyGoal.getText().toString());
            if (dailyGoal <= 0 || dailyGoal > 1440) {
                Toast.makeText(getContext(),
                        "Цель должна быть от 1 до 1440 минут",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            sharedPreferences.edit()
                    .putInt("dailyGoal", dailyGoal)
                    .apply();

            // Сохраняем тему
            int selectedThemeId = rgTheme.getCheckedRadioButtonId();
            int theme;

            if (selectedThemeId == R.id.rbLight) {
                theme = 0;
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            } else if (selectedThemeId == R.id.rbDark) {
                theme = 1;
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            } else {
                theme = 2;
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
            }

            sharedPreferences.edit()
                    .putInt("theme", theme)
                    .apply();

            Toast.makeText(getContext(), "Настройки сохранены", Toast.LENGTH_SHORT).show();

        } catch (NumberFormatException e) {
            Toast.makeText(getContext(),
                    "Введите корректное число минут",
                    Toast.LENGTH_SHORT).show();
        }
    }
}