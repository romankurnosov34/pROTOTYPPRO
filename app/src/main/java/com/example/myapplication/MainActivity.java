package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    private Button playButton;
    private Button exitButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Настройка обработки системных элементов после setContentView
        setupWindowInsets();

        initializeUI();
        setupClickListeners();
    }

    private void setupWindowInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (view, windowInsets) -> {
            Insets systemBars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return WindowInsetsCompat.CONSUMED;
        });
    }

    private void initializeUI() {
        playButton = findViewById(R.id.play_button);
        exitButton = findViewById(R.id.exit_button);
    }

    private void setupClickListeners() {
        // Кнопка "Играть" - переход к игровой активности
        playButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startGame();
            }
        });

        // Кнопка "Выход" - закрытие приложения
        exitButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                exitGame();
            }
        });
    }

    private void startGame() {
        // Запуск кат-сцены с историей перед началом игры
        Intent intent = new Intent(MainActivity.this, StoryActivity.class);
        startActivity(intent);
        // Анимация перехода (опционально)
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }

    private void exitGame() {
        finish(); // Закрытие активности
    }

    @Override
    public void onBackPressed() {
        // При нажатии кнопки "Назад" показываем диалог подтверждения выхода
        super.onBackPressed();
        showExitConfirmationDialog();
    }

    private void showExitConfirmationDialog() {
        new android.app.AlertDialog.Builder(this)
                .setTitle("Выход из игры")
                .setMessage("Вы уверены, что хотите выйти?")
                .setPositiveButton("Да", (dialog, which) -> exitGame())
                .setNegativeButton("Нет", null)
                .show();
    }
}