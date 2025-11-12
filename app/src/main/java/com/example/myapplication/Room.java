package com.example.myapplication;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;

public class Room {
    private int roomId;
    private Paint paint;
    private int backgroundColor;

    public Room(int roomId) {
        this.roomId = roomId;
        paint = new Paint();

        // Устанавливаем разные цвета для каждой комнаты
        switch (roomId) {
            case 0:
                backgroundColor = Color.rgb(20, 30, 50);
                break;
            case 1:
                backgroundColor = Color.rgb(30, 20, 50);
                break;
            case 2:
                backgroundColor = Color.rgb(50, 30, 20);
                break;
            case 3:
                backgroundColor = Color.rgb(20, 50, 30);
                break;
            case 4:
                backgroundColor = Color.rgb(50, 20, 30);
                break;
            case 5:
                backgroundColor = Color.rgb(30, 50, 20);
                break;
            default:
                backgroundColor = Color.BLACK;
        }
    }

    public void draw(Canvas canvas, int screenWidth, int screenHeight) {
        canvas.drawColor(backgroundColor);

        // Рисуем номер комнаты
        paint.setColor(Color.WHITE);
        paint.setTextSize(50);
        canvas.drawText("Комната " + (roomId + 1), screenWidth / 2 - 100, 80, paint);
    }

    public int getRoomId() {
        return roomId;
    }
}