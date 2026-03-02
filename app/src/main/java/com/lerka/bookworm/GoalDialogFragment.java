package com.lerka.bookworm;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.fragment.app.DialogFragment;

public class GoalDialogFragment extends DialogFragment {

    private EditText etGoalHours, etGoalMinutes;
    private Button btnSaveGoal, btnCancel;
    private SharedPreferences sharedPreferences;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.dialog_goal, container, false);

        sharedPreferences = requireActivity().getSharedPreferences("BookwormPrefs", 0);

        initViews(view);
        loadCurrentGoal();

        return view;
    }

    private void initViews(View view) {
        etGoalHours = view.findViewById(R.id.etGoalHours);
        etGoalMinutes = view.findViewById(R.id.etGoalMinutes);
        btnSaveGoal = view.findViewById(R.id.btnSaveGoal);
        btnCancel = view.findViewById(R.id.btnCancel);

        btnSaveGoal.setOnClickListener(v -> saveGoal());
        btnCancel.setOnClickListener(v -> dismiss());
    }

    private void loadCurrentGoal() {
        int totalMinutes = sharedPreferences.getInt("dailyGoal", 60); // 60 мин = 1 час по умолчанию

        int hours = totalMinutes / 60;
        int minutes = totalMinutes % 60;

        etGoalHours.setText(String.valueOf(hours));
        etGoalMinutes.setText(String.valueOf(minutes));
    }

    private void saveGoal() {
        try {
            int hours = Integer.parseInt(etGoalHours.getText().toString());
            int minutes = Integer.parseInt(etGoalMinutes.getText().toString());

            if (hours < 0 || minutes < 0 || minutes >= 60) {
                Toast.makeText(getContext(),
                        "Введите корректное время (часы ≥ 0, минуты 0-59)",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            int totalMinutes = hours * 60 + minutes;

            if (totalMinutes == 0) {
                Toast.makeText(getContext(),
                        "Цель не может быть 0 минут",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            if (totalMinutes > 1440) {
                Toast.makeText(getContext(),
                        "Цель не может быть больше 24 часов",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            sharedPreferences.edit()
                    .putInt("dailyGoal", totalMinutes)
                    .apply();

            Toast.makeText(getContext(),
                    "Цель установлена: " + hours + " ч " + minutes + " мин",
                    Toast.LENGTH_SHORT).show();

            dismiss();

        } catch (NumberFormatException e) {
            Toast.makeText(getContext(),
                    "Введите числа в оба поля",
                    Toast.LENGTH_SHORT).show();
        }
    }
}