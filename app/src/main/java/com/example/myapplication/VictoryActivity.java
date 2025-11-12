package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class VictoryActivity extends AppCompatActivity {

    private TextView victoryTitle;
    private TextView victoryMessage;
    private TextView statsText;
    private Button menuButton;
    private Button continueButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_victory);

        initializeUI();
        setupVictoryMessage();
    }

    private void initializeUI() {
        victoryTitle = findViewById(R.id.victory_title);
        victoryMessage = findViewById(R.id.victory_message);
        statsText = findViewById(R.id.stats_text);
        menuButton = findViewById(R.id.menu_button);
        continueButton = findViewById(R.id.continue_button);

        // Получаем статистику из интента
        Intent intent = getIntent();
        int health = intent.getIntExtra("stationHealth", 100);
        int coins = intent.getIntExtra("coins", 0);

        statsText.setText("Итоговая прочность: " + health + "%\nНабрано монет: " + coins);

        menuButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                returnToMenu();
            }
        });

        continueButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showNextPartMessage();
            }
        });
    }

    private void setupVictoryMessage() {
        victoryTitle.setText("МИССИЯ ВЫПОЛНЕНА!");
        victoryMessage.setText("Поздравляем! Вы успешно восстановили работу космической станции и спасли команду!\n\n" +
                "Благодаря вашим усилиям все системы станции теперь функционируют нормально. " +
                "Пропавшая команда найдена и будет эвакуирована на следующем корабле снабжения.\n\n" +
                "Но это только начало вашего приключения...");
    }

    private void returnToMenu() {
        Intent intent = new Intent(this, MainActivity.class);
        startActivity(intent);
        finish();
    }

    private void showNextPartMessage() {
        victoryMessage.setText("В разработке: Космический Енот 2\n\n" +
                "В следующей части вас ждут:\n\n" +
                "• Новые загадочные планеты\n" +
                "• Более сложные задания и головоломки\n" +
                "• Встреча с космическими пиратами\n" +
                "• И главная тайна исчезновения команды\n\n" +
                "Следите за обновлениями!\n\n" +
                "До встречи в космосе, енот-герой!");

        continueButton.setVisibility(View.GONE);
    }
}
