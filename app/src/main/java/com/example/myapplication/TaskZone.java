package com.example.myapplication;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;

public class TaskZone {
    private int x, y, radius;
    private int roomId;
    private boolean completed;
    private int attempts = 2;
    private Paint paint;
    private Paint textPaint;

    public TaskZone(int x, int y, int radius, int roomId) {
        this.x = x;
        this.y = y;
        this.radius = radius;
        this.roomId = roomId;

        paint = new Paint();
        paint.setColor(Color.argb(150, 0, 255, 255));

        textPaint = new Paint();
        textPaint.setColor(Color.WHITE);
        textPaint.setTextSize(40);
        textPaint.setTextAlign(Paint.Align.CENTER);
    }

    public boolean contains(int playerX, int playerY) {
        double distance = Math.sqrt(Math.pow(playerX - x, 2) + Math.pow(playerY - y, 2));
        return distance < radius;
    }

    public void draw(Canvas canvas) {
        if (!completed) {
            // Меняем цвет в зависимости от количества попыток
            if (attempts == 2) {
                paint.setColor(Color.argb(150, 0, 255, 255)); // Голубой - 2 попытки
            } else if (attempts == 1) {
                paint.setColor(Color.argb(150, 255, 165, 0)); // Оранжевый - 1 попытка
            } else {
                paint.setColor(Color.argb(150, 255, 0, 0)); // Красный - 0 попыток
            }

            canvas.drawCircle(x, y, radius, paint);

            // Рисуем количество попыток в центре
            canvas.drawText(String.valueOf(attempts), x, y + 15, textPaint);
        }
    }

    // Геттеры и сеттеры
    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }
    public int getRoomId() { return roomId; }
    public int getAttempts() { return attempts; }
    public void decrementAttempts() { attempts--; }
}