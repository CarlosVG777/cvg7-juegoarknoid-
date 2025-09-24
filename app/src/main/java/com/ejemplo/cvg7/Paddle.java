package com.ejemplo.cvg7;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;

public class Paddle {
    private float x, y; // Posición de la paleta
    private float width, height; // Dimensiones de la paleta
    private Paint paint; // Herramienta para dibujar

    public Paddle(float x, float y, float width, float height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        paint = new Paint();
        paint.setColor(Color.WHITE); // Color de la paleta
    }

    public void update(float newX) {
        x = newX; // Actualiza la posición de la paleta
    }

    public void draw(Canvas canvas) {
        canvas.drawRect(x, y, x + width, y + height, paint); // Dibuja la paleta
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
        return height; // Método agregado para obtener la altura de la paleta
    }
}
