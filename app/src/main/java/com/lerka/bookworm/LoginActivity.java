package com.lerka.bookworm;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import android.content.SharedPreferences;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmailPhone, etPassword;
    private Button btnLogin;
    private TextView tvRegister, tvForgotPassword;
    private AppDatabase database;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        database = AppDatabase.getInstance(this);

        // Проверяем, есть ли сохраненный пользователь
        SharedPreferences prefs = getSharedPreferences("BookwormPrefs", MODE_PRIVATE);
        int userId = prefs.getInt("userId", -1);
        if (userId != -1) {
            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
            return;
        }

        initViews();
        createTestUser();
    }

    private void initViews() {
        etEmailPhone = findViewById(R.id.etEmailPhone);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvRegister = findViewById(R.id.tvRegister);
        tvForgotPassword = findViewById(R.id.tvForgotPassword);

        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                loginUser();
            }
        });

        tvRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(LoginActivity.this, RegistrationActivity.class);
                startActivity(intent);
            }
        });

        tvForgotPassword.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(LoginActivity.this,
                        "Функция восстановления пароля в разработке",
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void createTestUser() {
        new Thread(() -> {
            User existingUser = database.userDao().getUserByEmailOrPhone("test@example.com", "1234567890");
            if (existingUser == null) {
                User testUser = new User();
                testUser.setName("Тестовый пользователь");
                testUser.setEmail("test@example.com");
                testUser.setPhone("1234567890");
                testUser.setPassword("password123");
                database.userDao().insert(testUser);

                runOnUiThread(() -> {
                    Toast.makeText(this,
                            "Тестовый пользователь создан:\nEmail: test@example.com\nПароль: password123",
                            Toast.LENGTH_LONG).show();
                });
            }
        }).start();
    }

    private void loginUser() {
        String emailPhone = etEmailPhone.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (emailPhone.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Пожалуйста, заполните все поля", Toast.LENGTH_SHORT).show();
            return;
        }

        new Thread(() -> {
            User user = database.userDao().login(emailPhone, password);

            runOnUiThread(() -> {
                if (user != null) {
                    SharedPreferences.Editor editor = getSharedPreferences("BookwormPrefs", MODE_PRIVATE).edit();
                    editor.putInt("userId", user.getId());
                    editor.putString("userName", user.getName());
                    editor.apply();

                    Toast.makeText(LoginActivity.this, "Вход успешен!", Toast.LENGTH_SHORT).show();

                    Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                    startActivity(intent);
                    finish();
                } else {
                    Toast.makeText(LoginActivity.this, "Неверный email/телефон или пароль", Toast.LENGTH_SHORT).show();
                }
            });
        }).start();
    }
}