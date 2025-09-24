package com.ejemplo.cvg7;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.Log;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.view.MotionEvent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.MediaPlayer;

public class MultiplayerGameView extends SurfaceView implements Runnable {
    private Thread gameThread;
    private boolean isPlaying;
    private Paint paint;
    private SurfaceHolder surfaceHolder;
    private MediaPlayer mediaPlayer; // Agregar el MediaPlayer para la música
    private TopPaddle topPaddle;
    private BottomPaddle bottomPaddle;
    private MultiplayerBall multiplayerBall; // Cambiado a MultiplayerBall
    public static int WIDTH; // Ancho de la pantalla
    public static int HEIGHT; // Alto de la pantalla
    private int[] topPaddleFails = {0}; // Contador de fallos para la paleta superior (usando un array para pasar por referencia)
    private int[] bottomPaddleFails = {0}; // Contador de fallos para la paleta inferior (usando un array para pasar por referencia)
    private boolean isGameOver = false; // Estado del juego
    private Bitmap backgroundImage; // Imagen de fondo

    public MultiplayerGameView(Context context) {
        super(context);
        surfaceHolder = getHolder();
        paint = new Paint();
        isPlaying = true;

        // Inicializar el MediaPlayer para música
        mediaPlayer = MediaPlayer.create(context, R.raw.multimusic); // Reemplaza con el nombre de tu archivo de audio
        mediaPlayer.setLooping(true); // Hace que la música se repita en bucle
        mediaPlayer.start(); // Comienza la reproducción de la música
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        WIDTH = w;
        HEIGHT = h;

        // Cargar la imagen de fondo una sola vez
        if (backgroundImage == null) {
            backgroundImage = BitmapFactory.decodeResource(getContext().getResources(), R.drawable.canchitaaa);
        }

        // Inicializa la bola
        if (multiplayerBall == null) {
            multiplayerBall = new MultiplayerBall(WIDTH / 2, HEIGHT / 2, 20);
            Log.d("GameView", "MultiplayerBall creado: " + multiplayerBall);
        } else {
            multiplayerBall = new MultiplayerBall(WIDTH / 2, HEIGHT / 2, 20.0f);
        }

        // Inicializa la paleta superior
        if (topPaddle == null) {
            topPaddle = new TopPaddle(WIDTH / 2 - 110, 300, 180, 40);
        }

        // Inicializa la paleta inferior
        if (bottomPaddle == null) {
            bottomPaddle = new BottomPaddle(WIDTH / 2 - 110, 2000, 180, 40); // Alejada del borde inferior
        }
    }

    @Override
    public void run() {
        long targetTime = 17; // Aproximadamente 60 FPS

        while (isPlaying) {
            long startTime = System.currentTimeMillis();

            update(); // Actualiza la lógica del juego
            draw(); // Dibuja los elementos en la pantalla

            long timeTaken = System.currentTimeMillis() - startTime;
            long sleepTime = targetTime - timeTaken; // Calcula el tiempo que falta para alcanzar el objetivo

            if (sleepTime > 0) {
                try {
                    Thread.sleep(sleepTime); // Duerme el hilo para mantener la tasa de FPS
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    public void draw() {
        if (surfaceHolder.getSurface().isValid()) {
            Canvas canvas = surfaceHolder.lockCanvas();
            canvas.drawColor(Color.BLACK); // Fondo negro

            // Cargar la imagen de fondo solo si aún no ha sido cargada
            if (backgroundImage == null) {
                backgroundImage = BitmapFactory.decodeResource(getContext().getResources(), R.drawable.canchitaaa);
            }
            backgroundImage = Bitmap.createScaledBitmap(backgroundImage, WIDTH, HEIGHT, false);

            // Obtener el tamaño de la imagen
            int imgWidth = backgroundImage.getWidth();
            int imgHeight = backgroundImage.getHeight();

            // Calcular las coordenadas para centrar la imagen (se hace después de obtener el tamaño)
            float centerX = (WIDTH - imgWidth) / 2f;
            float centerY = (HEIGHT - imgHeight) / 2f;

            // Dibujar la imagen de fondo centrada
            canvas.drawBitmap(backgroundImage, centerX, centerY, null);

            // Dibuja la bola y las paletas
            if (multiplayerBall != null) {
                multiplayerBall.draw(canvas);
            }
            if (topPaddle != null) {
                topPaddle.draw(canvas);
            }
            if (bottomPaddle != null) {
                bottomPaddle.draw(canvas);
            }

            // Dibuja los contadores de fallos
            paint.setColor(Color.WHITE);
            paint.setTextSize(50);
            canvas.drawText("Player one: " + topPaddleFails[0], 50, 100, paint);
            canvas.drawText("Player two: " + bottomPaddleFails[0], 50, 2300, paint);

            // Si el juego ha terminado, muestra el mensaje del ganador con mejor estética
            if (isGameOver) {
                String winner = (topPaddleFails[0] >= 3) ? "Player one wins!" : "Player two wins!";

                // Establece el tamaño y estilo del texto
                paint.setTextSize(140);  // Tamanho de letra grande para el mensaje
                paint.setColor(Color.YELLOW);  // Color del texto

                // Calcula la posición para centrar el texto horizontalmente y verticalmente
                float textWidth = paint.measureText("Game Over");
                centerX = (WIDTH - textWidth) / 2;

                // Dibuja el mensaje "Game Over" en el centro de la pantalla
                canvas.drawText("The Winner", centerX, HEIGHT / 2 - 100, paint);

                // Dibuja el ganador centrado
                String winnerText = "" + winner;
                textWidth = paint.measureText(winnerText);
                centerX = (WIDTH - textWidth) / 2;

                canvas.drawText(winnerText, centerX, HEIGHT / 2 + 100, paint);
            }

            surfaceHolder.unlockCanvasAndPost(canvas); // Libera el canvas
        }
    }


    public void update() {
        if (isGameOver) {
            return; // Detener el juego si ya terminó
        }

        // Verifica si multiplayerBall está inicializado
        if (multiplayerBall != null) {
            // Llama a la actualización de la bola si está inicializada
            multiplayerBall.update(topPaddle, bottomPaddle, WIDTH, HEIGHT,
                    topPaddleFails, bottomPaddleFails, new boolean[]{isGameOver});

            // Verifica si un jugador ha ganado (si alguno tiene 3 puntos)
            if (topPaddleFails[0] >= 3 || bottomPaddleFails[0] >= 3) {
                isGameOver = true; // Termina el juego
            }
        } else {
            Log.e("GameView", "multiplayerBall is null!");
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        // Itera sobre todos los punteros (toques) en el evento
        for (int i = 0; i < event.getPointerCount(); i++) {
            float touchX = event.getX(i);
            float touchY = event.getY(i);

            // Verifica la acción del evento
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_MOVE:
                    // Mover la paleta inferior si el toque está en la parte inferior de la pantalla
                    if (touchY > HEIGHT / 2) {
                        float newBottomX = touchX - bottomPaddle.getWidth() / 2;
                        // Limitar el movimiento de la paleta inferior
                        if (newBottomX < 0) newBottomX = 0; // Limitar a la izquierda
                        if (newBottomX > WIDTH - bottomPaddle.getWidth())
                            newBottomX = WIDTH - bottomPaddle.getWidth(); // Limitar a la derecha
                        bottomPaddle.update(newBottomX); // Actualiza la posición de la paleta inferior
                    }
                    // Mover la paleta superior si el toque está en la parte superior de la pantalla
                    else {
                        float newTopX = touchX - topPaddle.getWidth() / 2;
                        // Limitar el movimiento de la paleta superior
                        if (newTopX < 0) newTopX = 0; // Limitar a la izquierda
                        if (newTopX > WIDTH - topPaddle.getWidth())
                            newTopX = WIDTH - topPaddle.getWidth(); // Limitar a la derecha
                        topPaddle.update(newTopX); // Actualiza la posición de la paleta superior
                    }
                    break;
            }
        }

        return true; // Indica que el evento fue manejado
    }

    public void pause() {
        isPlaying = false;
        if (mediaPlayer != null) {
            mediaPlayer.stop(); // Detener la música
            mediaPlayer.release(); // Liberar el MediaPlayer
            mediaPlayer = null; // Establecer a null para evitar fugas de memoria
        }
        try {
            gameThread.join(); // Espera a que el hilo termine
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
    public void resume() {
        isPlaying = true;
        gameThread = new Thread(this);
        gameThread.start(); // Inicia el hilo del juego
    }
}
