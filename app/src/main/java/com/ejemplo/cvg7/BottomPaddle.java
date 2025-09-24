package com.ejemplo.cvg7;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;

public class BottomPaddle {
    private float x, y;
    private float width, height;
    private Paint paint;

    public BottomPaddle(float x, float y, float width, float height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        paint = new Paint();
        paint.setColor(Color.WHITE); // Color de la paleta
    }

    public void draw(Canvas canvas) {
        canvas.drawRect(x, y, x + width, y + height, paint); // Dibuja la paleta
    }

    public void update(float newX) {
        this.x = newX; // Actualiza la posición de la paleta
    }

    public float getX() {
        return x;
    }

    public float getY() {
        return y;
    }

    public float getWidth() {
        return width;
    }

    public float getHeight() {
        return height;
    }
}