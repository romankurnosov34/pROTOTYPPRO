package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class StoryActivity extends AppCompatActivity {

    private ImageView storyImage;
    private TextView storyText;
    private Button continueButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_story);

        initializeUI();
        setupStory();
    }

    private void initializeUI() {
        storyImage = findViewById(R.id.story_image);
        storyText = findViewById(R.id.story_text);
        continueButton = findViewById(R.id.continue_button);

        continueButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Переход к основной игровой активности
                Intent intent = new Intent(StoryActivity.this, GameActivity.class);
                startActivity(intent);
                finish();
            }
        });
    }

    private void setupStory() {
        // Установка изображения и текста истории
        storyImage.setImageResource(R.drawable.story_team_image);

        String story = "Ваша космическая команда пропала!\n\n" +
                "Чтобы вернуть их, вам нужно поддерживать станцию в рабочем состоянии, " +
                "выполняя различные задания. Будьте внимательны - каждая ошибка " +
                "приближает станцию к катастрофе!\n\n" +
                "Удачи, енот-спасатель!";

        storyText.setText(story);
    }
}