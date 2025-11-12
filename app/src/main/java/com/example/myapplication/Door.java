package com.example.myapplication;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;

public class Door {
    private int x, y, width, height;
    private int fromRoom, toRoom;
    private boolean locked = true;
    private Paint paint;

    public Door(int x, int y, int width, int height, int fromRoom, int toRoom) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.fromRoom = fromRoom;
        this.toRoom = toRoom;

        paint = new Paint();
    }

    public boolean contains(int playerX, int playerY) {
        return playerX >= x && playerX <= x + width &&
                playerY >= y && playerY <= y + height;
    }

    public void draw(Canvas canvas) {
        if (locked) {
            paint.setColor(Color.RED);
        } else {
            paint.setColor(Color.GREEN);
        }
        canvas.drawRect(x, y, x + width, y + height, paint);
    }

    public boolean isLocked() {
        return locked;
    }

    public void unlock() {
        locked = false;
    }

    public int getFromRoom() {
        return fromRoom;
    }

    public int getToRoom() {
        return toRoom;
    }
}