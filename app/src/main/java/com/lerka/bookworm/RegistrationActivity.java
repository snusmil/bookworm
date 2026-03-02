package com.lerka.bookworm;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import android.content.Intent;

public class RegistrationActivity extends AppCompatActivity {

    private EditText etName, etPhone, etEmail, etPassword, etConfirmPassword;
    private Button btnRegister;
    private AppDatabase database;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registration);

        database = AppDatabase.getInstance(this);
        initViews();
    }

    private void initViews() {
        etName = findViewById(R.id.etName);
        etPhone = findViewById(R.id.etPhone);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        btnRegister = findViewById(R.id.btnRegister);

        btnRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                registerUser();
            }
        });
    }

    private void registerUser() {
        String name = etName.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String confirmPassword = etConfirmPassword.getText().toString().trim();

        if (name.isEmpty() || phone.isEmpty() || email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Пожалуйста, заполните все поля", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!password.equals(confirmPassword)) {
            Toast.makeText(this, "Пароли не совпадают", Toast.LENGTH_SHORT).show();
            return;
        }

        // Проверяем, существует ли уже пользователь
        new Thread(() -> {
            int exists = database.userDao().checkUserExists(email, phone);

            runOnUiThread(() -> {
                if (exists > 0) {
                    Toast.makeText(RegistrationActivity.this,
                            "Пользователь с таким email или телефоном уже существует",
                            Toast.LENGTH_SHORT).show();
                } else {
                    // Создаем нового пользователя
                    User user = new User();
                    user.setName(name);
                    user.setPhone(phone);
                    user.setEmail(email);
                    user.setPassword(password);

                    new Thread(() -> {
                        database.userDao().insert(user);

                        runOnUiThread(() -> {
                            Toast.makeText(RegistrationActivity.this,
                                    "Регистрация успешна!",
                                    Toast.LENGTH_SHORT).show();

                            Intent intent = new Intent(RegistrationActivity.this, LoginActivity.class);
                            startActivity(intent);
                            finish();
                        });
                    }).start();
                }
            });
        }).start();
    }
}