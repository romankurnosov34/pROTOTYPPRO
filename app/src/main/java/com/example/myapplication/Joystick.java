package com.example.myapplication;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;

public class Joystick {
    private int outerCircleX, outerCircleY;
    private int innerCircleX, innerCircleY;
    private int outerCircleRadius;
    private int innerCircleRadius;

    private int pointerId = -1;
    private boolean isPressed = false;

    private Paint outerCirclePaint;
    private Paint innerCirclePaint;

    public Joystick(int centerX, int centerY, int outerRadius, int innerRadius) {
        this.outerCircleX = centerX;
        this.outerCircleY = centerY;
        this.outerCircleRadius = outerRadius;
        this.innerCircleRadius = innerRadius;

        this.innerCircleX = centerX;
        this.innerCircleY = centerY;

        outerCirclePaint = new Paint();
        outerCirclePaint.setColor(Color.argb(80, 255, 255, 255));
        outerCirclePaint.setStyle(Paint.Style.FILL_AND_STROKE);

        innerCirclePaint = new Paint();
        innerCirclePaint.setColor(Color.argb(150, 255, 255, 255));
        innerCirclePaint.setStyle(Paint.Style.FILL_AND_STROKE);
    }

    public void setPressed(boolean pressed, float touchX, float touchY, int pointerId) {
        if (pressed) {
            if (!isPressed) {
                // Джойстик появляется в месте касания (как в Brawl Stars)
                outerCircleX = (int) touchX;
                outerCircleY = (int) touchY;
                innerCircleX = (int) touchX;
                innerCircleY = (int) touchY;
                this.pointerId = pointerId;
                isPressed = true;
            } else if (this.pointerId == pointerId) {
                // Обновляем позицию внутреннего круга
                double distance = Math.sqrt(
                        Math.pow(touchX - outerCircleX, 2) +
                                Math.pow(touchY - outerCircleY, 2)
                );

                if (distance < outerCircleRadius) {
                    innerCircleX = (int) touchX;
                    innerCircleY = (int) touchY;
                } else {
                    // Ограничиваем внутренний круг по радиусу
                    double angle = Math.atan2(touchY - outerCircleY, touchX - outerCircleX);
                    innerCircleX = (int) (outerCircleX + outerCircleRadius * Math.cos(angle));
                    innerCircleY = (int) (outerCircleY + outerCircleRadius * Math.sin(angle));
                }
            }
        } else {
            if (this.pointerId == pointerId) {
                isPressed = false;
                this.pointerId = -1;
                // Сбрасываем позицию внутреннего круга
                innerCircleX = outerCircleX;
                innerCircleY = outerCircleY;
            }
        }
    }

    public void draw(Canvas canvas) {
        if (isPressed) {
            // Рисуем внешний круг
            canvas.drawCircle(outerCircleX, outerCircleY, outerCircleRadius, outerCirclePaint);
            // Рисуем внутренний круг
            canvas.drawCircle(innerCircleX, innerCircleY, innerCircleRadius, innerCirclePaint);
        }
    }

    public boolean isPressed() {
        return isPressed;
    }

    public double getActuatorX() {
        if (!isPressed) return 0;
        return (innerCircleX - outerCircleX) / (double) outerCircleRadius;
    }

    public double getActuatorY() {
        if (!isPressed) return 0;
        return (innerCircleY - outerCircleY) / (double) outerCircleRadius;
    }

    public int getPointerId() {
        return pointerId;
    }
}