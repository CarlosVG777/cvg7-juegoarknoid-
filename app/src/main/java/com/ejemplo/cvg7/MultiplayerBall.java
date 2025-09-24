package com.ejemplo.cvg7;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;

public class MultiplayerBall {
    private float x; // Posición X de la pelota
    private float y; // Posición Y de la pelota
    private float radius; // Radio de la pelota
    private float xSpeed; // Velocidad en X
    private float ySpeed; // Velocidad en Y
    private Paint paint;

    public MultiplayerBall(float x, float y, float radius) {
        this.x = x;
        this.y = y;
        this.radius = radius;
        this.xSpeed = 10; // Velocidad inicial en X
        this.ySpeed = -10; // Velocidad inicial en Y
        paint = new Paint();
        paint.setColor(Color.WHITE); // Color de la bola

    }



    public void draw(Canvas canvas) {
        canvas.drawCircle(x, y, radius, paint); // Dibuja la bola
    }

    public void update(TopPaddle topPaddle, BottomPaddle bottomPaddle, int screenWidth, int screenHeight,
                       int[] topPaddleFails, int[] bottomPaddleFails, boolean[] isGameOver) {
        if (isGameOver[0]) {
            return; // Detener toda la lógica si el juego ha terminado
        }

        // Actualiza la posición de la pelota
        x += xSpeed;
        y += ySpeed;

        // Colisión con la pared izquierda y derecha
        if (x <= radius || x >= screenWidth - radius) {
            xSpeed = -xSpeed; // Rebote horizontal
        }

        // Si la pelota pasa completamente la parte superior
        if (y < 0) {
            bottomPaddleFails[0]++; // Jugador inferior gana un punto
            if (bottomPaddleFails[0] >= 3) {
                isGameOver[0] = true; // Fin del juego
            }
            resetBall(screenWidth, screenHeight);
            return; // Salir del método
        }

        // Si la pelota pasa completamente la parte inferior
        if (y > screenHeight) {
            topPaddleFails[0]++; // Jugador superior gana un punto
            if (topPaddleFails[0] >= 3) {
                isGameOver[0] = true; // Fin del juego
            }
            resetBall(screenWidth, screenHeight);
            return; // Salir del método
        }

        // Colisión con la paleta inferior
        if (y + radius >= bottomPaddle.getY() &&
                y - radius < bottomPaddle.getY() + bottomPaddle.getHeight() && // Asegurarse de que la pelota no pasó completamente
                x + radius > bottomPaddle.getX() && x - radius < bottomPaddle.getX() + bottomPaddle.getWidth()) {
            if (ySpeed > 0) { // Solo rebota si la pelota se mueve hacia arriba
                float paddleCenter = bottomPaddle.getX() + bottomPaddle.getWidth() / 2;
                float hitPosition = x - paddleCenter;

                float angleFactor = hitPosition / (bottomPaddle.getWidth() / 2); // Normaliza entre -1 y 1
                ySpeed = -Math.abs(ySpeed); // Rebote hacia arriba
                xSpeed = 10 * angleFactor; // Ajusta la velocidad en X
                increaseSpeed(); // Incrementa la velocidad de la bola
            }
        }

        // Colisión con la paleta superior
        if (y - radius <= topPaddle.getY() + topPaddle.getHeight() &&
                y + radius > topPaddle.getY() && // Asegurarse de que la pelota no pasó completamente
                x + radius > topPaddle.getX() && x - radius < topPaddle.getX() + topPaddle.getWidth()) {
            if (ySpeed < 0) { // Solo rebota si la pelota se mueve hacia abajo
                float paddleCenter = topPaddle.getX() + topPaddle.getWidth() / 2;
                float hitPosition = x - paddleCenter;

                float angleFactor = hitPosition / (topPaddle.getWidth() / 2); // Normaliza entre -1 y 1
                ySpeed = Math.abs(ySpeed); // Rebote hacia abajo
                xSpeed = 10 * angleFactor; // Ajusta la velocidad en X
                increaseSpeed(); // Incrementa la velocidad de la bola
            }
        }
    }



    private void increaseSpeed() {
        // Aumentar la velocidad de la pelota
        float speedIncrease = 1.5f; // Incremento de velocidad
        xSpeed += (xSpeed > 0 ? speedIncrease : -speedIncrease); // Aumentar la velocidad en X
        ySpeed += (ySpeed > 0 ? speedIncrease : -speedIncrease); // Aumentar la velocidad en Y

        // Limitar la velocidad máxima
        float maxSpeed = 80; // Velocidad máxima
        if (Math.abs(xSpeed) > maxSpeed) {
            xSpeed = (xSpeed > 0 ? maxSpeed : -maxSpeed);
        }
        if (Math.abs(ySpeed) > maxSpeed) {
            ySpeed = (ySpeed > 0 ? maxSpeed : -maxSpeed);
        }
    }
    public void resetBall(int width, int height) {
        // Reinicia la posición de la pelota al centro de la pantalla
        this.x = width / 2;
        this.y = height / 2;
        // Reinicia la velocidad de la pelota
        this.xSpeed = 10; // Velocidad inicial en X
        this.ySpeed = -10; // Velocidad inicial en Y
    }
}