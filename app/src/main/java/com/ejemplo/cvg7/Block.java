package com.ejemplo.cvg7;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;

public class Block {
    private float x, y;
    private float width, height;
    private boolean isVisible;
    private int color;


    public Block(float x, float y, float width, float height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.isVisible = true; // El bloque está visible por defecto
        this.color = Color.RED; // Color predeterminado
    }

    public void setColor(int color) {
        this.color = color;
    }

    public void draw(Canvas canvas) {
        if (isVisible) {
            Paint paint = new Paint();
            paint.setColor(color); // Usar el color asignado
            canvas.drawRect(x, y, x + width, y + height, paint);
        }
    }

    public void setVisible(boolean visible) {
        isVisible = visible;
    }

    public boolean isVisible() {
        return isVisible;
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
