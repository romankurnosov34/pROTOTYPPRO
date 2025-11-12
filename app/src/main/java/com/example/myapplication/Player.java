package com.example.myapplication;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;

public class Player {
    private int x, y;
    private int speed;
    private int width = 60, height = 80;
    private Paint paint;
    private int screenWidth = 1920;
    private int screenHeight = 1080;

    public Player(int startX, int startY, int speed) {
        this.x = startX;
        this.y = startY;
        this.speed = speed;

        paint = new Paint();
        paint.setColor(Color.rgb(139, 69, 19)); // Коричневый цвет енота
    }

    public void update(Joystick joystick) {
        if (joystick != null && joystick.isPressed()) {
            x += joystick.getActuatorX() * speed;
            y += joystick.getActuatorY() * speed;

            // Ограничения движения по экрану
            x = Math.max(width/2, Math.min(screenWidth - width/2, x));
            y = Math.max(height/2, Math.min(screenHeight - height/2, y));
        }
    }

    public void draw(Canvas canvas) {
        // Рисуем тело енота (простой круг)
        canvas.drawCircle(x, y, width/2, paint);

        // Рисуем уши
        canvas.drawCircle(x - 15, y - 20, 10, paint);
        canvas.drawCircle(x + 15, y - 20, 10, paint);

        // Рисуем хвост
        paint.setStrokeWidth(8);
        canvas.drawLine(x + 20, y + 10, x + 40, y + 30, paint);
    }

    // Геттеры и сеттеры
    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public void setX(int x) {
        this.x = x;
    }

    public void setY(int y) {
        this.y = y;
    }

    public void setScreenBounds(int width, int height) {
        this.screenWidth = width;
        this.screenHeight = height;
    }
}