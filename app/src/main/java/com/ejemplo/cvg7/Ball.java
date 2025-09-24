package com.ejemplo.cvg7;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.Log;

public class Ball {
    private float x, y;
    private float radius;
    private float xSpeed, ySpeed;
    private boolean isMoving; // Variable para controlar el movimiento de la bola

    public Ball(float x, float y, float radius) {
        this.x = x;
        this.y = y;
        this.radius = radius;
        this.xSpeed = 10;  // Valor inicial de velocidad más alto
        this.ySpeed = -10; // Valor inicial de velocidad más alto
        this.isMoving = true; // Por defecto, la bola está en movimiento
    }

    public void update(Paddle paddle, float screenWidth, float screenHeight) {
        // Si la bola está en movimiento, actualiza su posición
        if (isMoving) {
            x += xSpeed;
            y += ySpeed;
            Log.d("BallPosition", "Posición X: " + x + " Posición Y: " + y);

            // Colisión con la pared izquierda y derecha
            if (x <= 0 || x >= screenWidth - radius) {
                xSpeed = -xSpeed;  // Rebote horizontal
            }

            if (y <= 0) {
                ySpeed = -ySpeed;  // Rebote en el techo
            }

            // Colisión con la paleta
            if (y + radius >= paddle.getY() && y - radius <= paddle.getY() + paddle.getHeight() &&
                    x + radius > paddle.getX() && x - radius < paddle.getX() + paddle.getWidth()) {
                ySpeed = -ySpeed;  // Rebote hacia arriba
                increaseSpeed();    // Aumentar la velocidad después del rebote
            }

            // Colisión con el fondo (lo que indica que la pelota ha "caído")
            if (y >= screenHeight) {
                resetSpeed(); // Reiniciar la velocidad de la bola
                setX(screenWidth / 2); // Reposicionar la pelota al centro
                setY(screenHeight / 2); // Reposicionar la pelota al centro
            }
        }
    }

    public void resetBall(int screenWidth, int screenHeight) {
        x = screenWidth / 2;  // Centro en X
        y = screenHeight / 2; // Centro en Y
        xSpeed = 12;  // Velocidad inicial
        ySpeed = -12; // Velocidad inicial
        isMoving = false; // Pausa la bola, la cual comenzará a moverse al iniciar el juego
    }

    // Aumenta la velocidad de la bola después de un rebote
    public void increaseSpeed() {
        xSpeed *= 1.05;
        ySpeed *= 1.05;
        xSpeed = Math.min(25, Math.max(-25, xSpeed));  // Limitar la velocidad horizontal
        ySpeed = Math.min(25, Math.max(-25, ySpeed));  // Limitar la velocidad vertical
    }

    // Cambiar la dirección de la pelota cuando el jugador inicie el juego
    public void startGame() {
        if (!isMoving) {
            isMoving = true; // La bola empieza a moverse
        }
    }

    // Reinicia la velocidad de la bola
    public void resetSpeed() {
        this.xSpeed = 10;
        this.ySpeed = -10;
    }

    // Dibuja la pelota en el canvas
    public void draw(Canvas canvas) {
        Paint paint = new Paint();
        paint.setColor(Color.WHITE);
        canvas.drawCircle(x, y, radius, paint);
    }

    public float getX() {
        return x;
    }

    public float getY() {
        return y;
    }

    public void setPosition(float x, float y) {
        this.x = x;
        this.y = y;
    }

    public float getRadius() {
        return radius;
    }

    public float getXSpeed() {
        return xSpeed;
    }

    public float getYSpeed() {
        return ySpeed;
    }

    public void setX(float x) {
        this.x = x;
    }

    public void setY(float y) {
        this.y = y;
    }

    public void setXSpeed(float xSpeed) {
        this.xSpeed = xSpeed;
    }

    public void setYSpeed(float ySpeed) {
        this.ySpeed = ySpeed;
    }

    public float getSpeed() {
        return (float) Math.sqrt(xSpeed * xSpeed + ySpeed * ySpeed);
    }

    // Métodos para controlar el movimiento de la bola
    public void setMoving(boolean isMoving) {
        this.isMoving = isMoving;
    }

    public boolean isMoving() {
        return isMoving;
    }
}






