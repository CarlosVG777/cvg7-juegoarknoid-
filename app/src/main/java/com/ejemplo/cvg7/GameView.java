package com.ejemplo.cvg7;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.DisplayMetrics;
import android.view.MotionEvent;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import android.graphics.Rect;
import android.util.Log;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.view.View;
import android.view.WindowManager;
import android.widget.Toast;


public class GameView extends SurfaceView implements Runnable {
    private Thread gameThread; // Hilo del juego
    private boolean isPlaying; // Estado del juego
    private Paint paint; // Herramienta para dibujar
    private Canvas canvas; // Superficie para dibujar
    private SurfaceHolder surfaceHolder; // Controlador de la superficie
    private Ball ball; // Instancia de la bola
    private Paddle paddle; // Instancia de la paleta
    private ArrayList<Block> blocks; // Lista de bloques
    private boolean isGameOver = false;
    public static int WIDTH; // Ancho de la pantalla
    public static int HEIGHT; // Alto de la pantalla
    private float screenWidth, screenHeight;
    private int level = 1; // Nivel del juego
    private int totalBlocks; // Total de bloques
    private int score = 0;
    private final int MAX_LIVES = 3;
    private int lives = MAX_LIVES; // Número de vidas
    private boolean showCompletionMessage = false; // Indicador para mostrar el mensaje de nivel completado
    private String completionMessage = "¡Felicidades! Toca para continuar."; // Mensaje de nivel completado
    private Map<Block, Integer> blockHitsMap = new HashMap<>(); // Mapa para rastrear los golpes restantes
    private Bitmap background; // Imagen del fondo
    private boolean isPaused = false; // Estado de pausa
    private Rect pauseButton; // Rectángulo para el botón de pausa
    private Rect continueButton; // Rectángulo para el botón de continuar
    private Rect saveExitButton; // Rectángulo para el botón de guardar y salir
    private Map<Integer, Integer> backgroundResources; // Mapeo nivel -> recurso
    private Context context;



    public GameView(Context context, boolean continueGame) {
        super(context);
        this.context = context; // Almacena el contexto
        surfaceHolder = getHolder(); // Obtiene el SurfaceHolder
        paint = new Paint(); // Inicializa el Paint
        isPlaying = true; // Establece el estado del juego
        blocks = new ArrayList<>();

        if (continueGame) {
            SharedPreferences sharedPreferences = context.getSharedPreferences("GamePrefs", Context.MODE_PRIVATE);
            level = sharedPreferences.getInt("savedLevel", 1);
            lives = sharedPreferences.getInt("savedLives", MAX_LIVES);
            score = sharedPreferences.getInt("savedScore", 0);
        } else {
            level = 1;
            lives = MAX_LIVES;
            score = 0;
        }

        backgroundResources = new HashMap<>();
        backgroundResources.put(1, R.drawable.background1); // Asegúrate de que estas imágenes existan en res/drawable

        createBlocks(); // Crea los bloques
    }


    private void saveGameState(int level, int lives, int score) {
        SharedPreferences sharedPreferences = getContext().getSharedPreferences("GamePrefs", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putInt("savedLevel", level);
        editor.putInt("savedLives", lives);
        editor.putInt("savedScore", score);
        editor.apply(); // Guarda los cambios
        Log.d("GameView", "Estado guardado: Nivel " + level + ", Vidas " + lives + ", Score " + score);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        Log.d("GameView", "Tamaño del canvas: " + w + "x" + h);
        WIDTH = w;
        HEIGHT = h;

        // Inicializa la bola y la paleta
        if (ball == null) {
            ball = new Ball(WIDTH / 2, HEIGHT / 2, 20);
            Log.d("GameView", "Ball creado: " + ball);
        } else {
            ball.resetBall(WIDTH, HEIGHT); // Reiniciar la posición de la bola si ya existe
        }

        if (paddle == null) {
            paddle = new Paddle(WIDTH / 2 - 150, HEIGHT - 500, 220, 90);
            Log.d("GameView", "Paddle creado: " + paddle);
        } else {
            paddle.update(WIDTH / 2 - 150); // Asegúrate de que la paleta esté en una posición válida
        }

        // Inicializa el botón de pausa en la parte inferior derecha
        int pauseButtonSize = 100; // Tamaño del botón de pausa
        pauseButton = new Rect(WIDTH - pauseButtonSize - 20, HEIGHT - pauseButtonSize - 20, WIDTH - 20, HEIGHT - 20); // Ajusta las dimensiones según sea necesario

        // Inicializa los botones del menú de pausa
        int buttonWidth = 400; // Ancho del botón
        int buttonHeight = 120; // Alto del botón
        continueButton = new Rect(WIDTH / 2 - buttonWidth / 2, HEIGHT / 2 - buttonHeight / 2 - 20, WIDTH / 2 + buttonWidth / 2, HEIGHT / 2 + buttonHeight / 2 - 20);
        saveExitButton = new Rect(WIDTH / 2 - buttonWidth / 2, HEIGHT / 2 + buttonHeight / 2 + 20, WIDTH / 2 + buttonWidth / 2, HEIGHT / 2 + buttonHeight / 2 + 20 + buttonHeight);

        createBlocks(); // Crear bloques para el nivel actual
        changeLevel(level); // Cambiar el nivel
    }

    @Override
    public void run() {
        long targetTime = 17; // Aproximadamente 60 FPS

        while (isPlaying) {
            long startTime = System.currentTimeMillis();

            Log.d("GameView", "Antes de update - Ball: " + ball + ", Paddle: " + paddle);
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
            canvas = surfaceHolder.lockCanvas();
            canvas.drawColor(Color.BLACK); // Fondo negro

            // Dibuja el fondo
            if (background != null) {
                canvas.drawBitmap(background, 0, 0, null);
            }

            // Dibuja la bola y la paleta
            if (ball != null) {
                ball.draw(canvas);
            }
            if (paddle != null) {
                paddle.draw(canvas);
            }

            // Dibuja los bloques
            for (Block block : blocks) {
                block.draw(canvas);
            }
            Log.d("GameView", "Ball: " + ball + ", Paddle: " + paddle);

            // Dibuja el marcador de vidas
            drawLives(canvas);

            // Dibuja el puntaje y nivel
            paint.setColor(Color.WHITE);
            paint.setTextSize(40);
            paint.setTextAlign(Paint.Align.LEFT);
            canvas.drawText("Score: " + score, 50, 80, paint);
            paint.setTextAlign(Paint.Align.RIGHT);
            canvas.drawText("Level: " + level, WIDTH - 50, 80, paint);

            paint.setColor(Color.RED);
            canvas.drawRect(pauseButton, paint);

            // Dibuja el menú de pausa si está activo
            if (isPaused) {
                paint.setColor(Color.BLUE); // Color de fondo azul
                float cornerRadius = 30; // Radio de las esquinas redondeadas

                // Dibuja los botones con esquinas redondeadas
                canvas.drawRoundRect(new RectF(continueButton), cornerRadius, cornerRadius, paint);
                canvas.drawRoundRect(new RectF(saveExitButton), cornerRadius, cornerRadius, paint);

                paint.setTextSize(50);
                paint.setColor(Color.WHITE); // Color del texto
                paint.setTextAlign(Paint.Align.CENTER); // Centrar el texto

                // Dibuja el texto centrado en el botón de continuar
                canvas.drawText("Continuar", continueButton.centerX(), continueButton.centerY() + (paint.getTextSize() / 4), paint);
                // Dibuja el texto centrado en el botón de guardar y salir
                canvas.drawText("Guardar y Salir", saveExitButton.centerX(), saveExitButton.centerY() + (paint.getTextSize() / 4), paint);
            }

            // Dibuja el mensaje de nivel completado si es necesario
            if (showCompletionMessage) {
                drawCompletionMessage(canvas);
            }
            if (isGameOver) {
                drawGameOverMessage(canvas);
            }

            surfaceHolder.unlockCanvasAndPost(canvas); // Libera el canvas
        }
    }
    private void drawGameOverMessage(Canvas canvas) {
        Paint overlayPaint = new Paint();
        overlayPaint.setColor(Color.argb(150, 0, 0, 0));
        canvas.drawRect(0, 0, WIDTH, HEIGHT, overlayPaint);

        Paint textPaint = new Paint();
        textPaint.setColor(Color.RED);
        textPaint.setTextSize(120);
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setFakeBoldText(true);

        canvas.drawText("GAME OVER", WIDTH / 2, HEIGHT / 2 - 100, textPaint);

        textPaint.setColor(Color.WHITE);
        textPaint.setTextSize(60);
        canvas.drawText("Final Score: " + score, WIDTH / 2, HEIGHT / 2, textPaint);

        textPaint.setTextSize(40);
        canvas.drawText("Toca para reiniciar", WIDTH / 2, HEIGHT / 2 + 100, textPaint);
    }

    private void drawCompletionMessage(Canvas canvas) {
        Paint overlayPaint = new Paint();
        overlayPaint.setColor(Color.argb(150, 0, 0, 0));
        canvas.drawRect(0, 0, WIDTH, HEIGHT, overlayPaint);

        Paint textPaint = new Paint();
        textPaint.setColor(Color.GREEN);
        textPaint.setTextSize(100);
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setFakeBoldText(true);

        canvas.drawText("LEVEL COMPLETE!", WIDTH / 2, HEIGHT / 2 - 100, textPaint);

        textPaint.setColor(Color.WHITE);
        textPaint.setTextSize(60);
        canvas.drawText("Score: " + score, WIDTH / 2, HEIGHT / 2, textPaint);

        textPaint.setTextSize(40);
        canvas.drawText("Toca para el Nivel " + level, WIDTH / 2, HEIGHT / 2 + 100, textPaint);
    }

    private void drawLives(Canvas canvas) {
        paint.setColor(Color.RED);
        int startX = 50; // Posición X inicial
        int startY = HEIGHT - 50; // Posición Y inicial

        // Dibuja un círculo por cada vida
        for (int i = 0; i < lives; i++) {
            canvas.drawCircle(startX + (i * 40), startY, 20, paint);
        }

        // Si hay vidas perdidas, dibuja círculos oscuros
        paint.setColor(Color.GRAY);
        for (int i = lives; i < MAX_LIVES; i++) {
            canvas.drawCircle(startX + (i * 40), startY, 20, paint); // Dibuja un círculo oscuro
        }
    }
    private void checkCollisions() {
        // Comprobar colisiones con la paleta
        if (ball.getY() + ball.getRadius() >= paddle.getY() &&
                ball.getX() + ball.getRadius() > paddle.getX() &&
                ball.getX() - ball.getRadius() < paddle.getX() + paddle.getWidth() &&
                ball.getY() - ball.getRadius() <= paddle.getY()) {

            // Obtener el punto de impacto en la paleta
            float paddleCenter = paddle.getX() + paddle.getWidth() / 2;
            float ballCenter = ball.getX();
            float impactDistance = ballCenter - paddleCenter; // Distancia desde el centro de la paleta

            // Normalizamos la distancia de impacto en un rango de -1 a 1
            float normalizedImpact = impactDistance / (paddle.getWidth() / 2);

            // Ajustar la dirección de la pelota dependiendo de la zona de impacto
            float maxAngle = 45f; // Ángulo máximo de desviación (puedes ajustarlo)
            float angle = normalizedImpact * maxAngle; // Ángulo de salida de la pelota

            // Calculamos la nueva velocidad en el eje X basada en el ángulo
            ball.setXSpeed((float) (Math.sin(Math.toRadians(angle)) * ball.getSpeed()));  // Velocidad en X basada en el ángulo
            ball.setYSpeed((float) (-Math.abs(Math.cos(Math.toRadians(angle))) * ball.getSpeed())); // Velocidad en Y (siempre positiva para mantener la pelota subiendo)

            ball.increaseSpeed(); // Aumentamos la velocidad para hacer el juego más difícil
        }

        // Comprobar colisiones con los bloques
        Iterator<Block> iterator = blocks.iterator();
        while (iterator.hasNext()) {
            Block block = iterator.next();
            if (block.isVisible()) { // Solo revisa los bloques visibles
                if (ball.getX() + ball.getRadius() > block.getX() &&
                        ball.getX() - ball.getRadius() < block.getX() + block.getWidth() &&
                        ball.getY() + ball.getRadius() > block.getY() &&
                        ball.getY() - ball.getRadius() < block.getY() + block.getHeight()) {

                    // Comprobar el rebote vertical
                    if (ball.getY() - ball.getRadius() < block.getY() + block.getHeight() &&
                            ball.getY() - ball.getRadius() > block.getY()) {
                        ball.setYSpeed(-ball.getYSpeed()); // Rebote vertical
                    }

                    // Comprobar el rebote horizontal
                    if (ball.getX() - ball.getRadius() < block.getX() + block.getWidth() &&
                            ball.getX() - ball.getRadius() > block.getX()) {
                        ball.setXSpeed(-ball.getXSpeed()); // Rebote horizontal
                    } else if (ball.getX() + ball.getRadius() > block.getX() &&
                            ball.getX() + ball.getRadius() < block.getX() + block.getWidth()) {
                        ball.setXSpeed(-ball.getXSpeed()); // Rebote horizontal
                    }
                    // Destruir el bloque
                    if (block instanceof ResilientBlock) {
                        ((ResilientBlock) block).hit();
                        score += 5; // Puntos por cada golpe
                        if (((ResilientBlock) block).isDestroyed()) {
                            iterator.remove();
                            score += 20; // Bonus por destruir bloque resistente
                            checkLevelProgress();
                        }
                    } else {
                        iterator.remove();
                        score += 10; // Puntos por destruir bloque normal
                        checkLevelProgress();
                    }
                    ball.increaseSpeed(); // Aumentar la velocidad después de destruir un bloque
                }
            }
        }
    }


    @Override
    public boolean onTouchEvent(MotionEvent event) {
        // Manejar Game Over primero
        if (isGameOver && event.getAction() == MotionEvent.ACTION_DOWN) {
            restartGame();
            return true;
        }
        // Obtener las coordenadas del toque
        float touchX = event.getX();
        float touchY = event.getY();

        if (event.getAction() == MotionEvent.ACTION_MOVE) {
            // Limitar el movimiento de la paleta a los bordes de la pantalla
            float newX = touchX - paddle.getWidth() / 2;
            if (newX < 0) newX = 0; // Limitar a la izquierda
            if (newX > WIDTH - paddle.getWidth())
                newX = WIDTH - paddle.getWidth(); // Limitar a la derecha
            paddle.update(newX);
        }

        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            // Verificar si se toca el botón de pausa
            if (!isPaused && pauseButton.contains((int) touchX, (int) touchY)) {
                isPaused = true; // Activar el menú de pausa
                ball.setMoving(false); // Detener la pelota
            } else if (isPaused) {
                // Verificar si se toca el botón de continuar
                if (continueButton.contains((int) touchX, (int) touchY)) {
                    isPaused = false; // Volver al juego
                    ball.setMoving(true); // Reiniciar el movimiento de la pelota
                }
                // Verificar si se toca el botón de guardar y salir
                else if (saveExitButton.contains((int) touchX, (int) touchY)) {
                    // Guardar el estado del juego
                    saveGameState(level, lives, score); // Llama al método para guardar el estado
                    ((Activity) getContext()).finish(); // Cierra la actividad actual
                }
            } else {
                // Manejo de otros eventos de toque
                if (showCompletionMessage) {
                    showCompletionMessage = false; // Ocultar el mensaje de nivel completado
                    ball.setMoving(true); // Iniciar la bola
                }

                if (isGameOver) {
                    restartGame(); // Reiniciar el juego si está en Game Over
                }
            }
        }

        return true;
    }

    private void checkLevelProgress() {
        totalBlocks = 0; // Resetear el contador de bloques

        // Contar los bloques visibles
        for (Block block : blocks) {
            if (block.isVisible()) {
                totalBlocks++;
            }
        }

        // Verificar si todos los bloques han sido destruidos
        if (totalBlocks == 0) {
            nextLevel(); // Llamar al método para pasar al siguiente nivel
        }
    }

    private void nextLevel() {
        Log.d("GameView", "Cambiando al nivel: " + level);
        level++; // Incrementar el nivel
        ball.resetBall(WIDTH, HEIGHT); // Reiniciar posición de la bola
        ball.setMoving(false); // Pausar la bola
        createBlocks(); // Crear bloques para el nuevo nivel
        changeLevel(level); // Cargar el fondo del nuevo nivel
        showCompletionMessage = true; // Mostrar el mensaje de nivel completado
    }

    public void resume() {
        isPlaying = true;
        gameThread = new Thread(this);
        gameThread.start();
    }

    public void pause() {
        isPlaying = false;
        try {
            gameThread.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    public void update() {
        Log.d("DEBUG", "Vidas actuales: " + lives);
        if (!isGameOver) {
            if (ball != null && paddle != null) {
                ball.update(paddle, WIDTH, HEIGHT); // Actualizar lógica de la pelota
                Log.d("DEBUG", "Ball Position - X: " + ball.getX() + ", Y: " + ball.getY());
                checkCollisions(); // Verificar colisiones después de actualizar la posición

                if (ball.getY() > HEIGHT) {
                    lives--;
                    ball.resetBall(WIDTH, HEIGHT);

                    if (lives <= 0) { // Cambiado a <= 0
                        isGameOver = true;
                        Log.d("DEBUG", "GAME OVER ACTIVADO");
                    }
                }

            } else {
                Log.e("GameView", "Ball o Paddle son nulos, no se puede actualizar.");
            }
        }
    }
    private void restartGame() {
        level = 1;
        lives = MAX_LIVES;
        score = 0;
        isGameOver = false;
        showCompletionMessage = false;

        // Reiniciar posición de elementos
        paddle = new Paddle(WIDTH / 2 - 150, HEIGHT - 500, 220, 90);
        ball = new Ball(WIDTH / 2, HEIGHT / 2, 20);
        ball.resetBall(WIDTH, HEIGHT);

        // Recargar bloques
        blocks.clear();
        createBlocks();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (background != null) {
            canvas.drawBitmap(background, 0, 0, null);
        }
        // Dibuja los bloques
        for (Block block : blocks) {
            Log.d("DEBUG", "Drawing block at X: " + block.getX() + ", Y: " + block.getY());
            block.draw(canvas); // Método de dibujo del bloque
        }
    }

    private void createBlocksFromMatrix(int[][] matrix, float blockWidth, float blockHeight, int gap, float offsetY) {
        int numberOfRows = matrix.length;
        int numberOfColumns = matrix[0].length;
        float totalWidth = numberOfColumns * blockWidth + (numberOfColumns - 1) * gap;
        float offsetX = (WIDTH - totalWidth) / 2;

        int[] levelColors = {Color.RED, Color.GREEN, Color.BLUE, Color.YELLOW, Color.MAGENTA, Color.CYAN};
        int blockColor = levelColors[level % levelColors.length];

        for (int row = 0; row < numberOfRows; row++) {
            for (int col = 0; col < numberOfColumns; col++) {
                float x = offsetX + col * (blockWidth + gap);
                float y = offsetY + row * (blockHeight + gap);
                if (matrix[row][col] == 1) {
                    Block block = new Block(x, y, blockWidth, blockHeight);
                    block.setColor(blockColor);
                    blocks.add(block);
                    totalBlocks++;
                } else if (matrix[row][col] == 2) {
                    blocks.add(new ResilientBlock(x, y, blockWidth, blockHeight));
                    totalBlocks++;
                }
            }
        }
    }

    private void createBlocks() {
        Log.d("DEBUG", "createBlocks() called");
        if (WIDTH == 0) return; // Wait for size changed
        blocks.clear(); // Limpiar bloques existentes
        totalBlocks = 0; // Reiniciar contador de bloques
        float blockWidth = 80; // Ancho del bloque
        float blockHeight = 30; // Alto del bloque
        int gap = 10; // Espaciado entre bloques

        if (level == 1) {
            // Configuración para el nivel 1
            int rows = 5; // 5 filas de bloques
            int cols = 13; // 8 columnas de bloques
            float startY = 100; // Posición Y inicial para los bloques

            for (int i = 0; i < rows; i++) {
                for (int j = 0; j < cols; j++) {
                    Block block = new Block(j * (blockWidth + 5), startY + i * (blockHeight + 5), blockWidth, blockHeight);
                    blocks.add(block);
                    totalBlocks++;
                }
            }
        } else if (level == 2) {
            // Nivel 4: "La Flecha"
            int totalRows = 12; // Aumentar filas totales para extender la flecha
            float startY = 50; // Posición inicial

            for (int i = 0; i < totalRows; i++) {
                if (i < 5) {
                    // Punta de la flecha (triángulo)
                    int numBlocksInRow = i + 1;
                    float startX = (WIDTH - numBlocksInRow * (blockWidth + 5)) / 2; // Centrar filas

                    for (int j = 0; j < numBlocksInRow; j++) {
                        ResilientBlock block = new ResilientBlock(startX + j * (blockWidth + 5), startY + i * (blockHeight + 10), blockWidth, blockHeight);
                        blocks.add(block);
                        totalBlocks++;
                    }
                } else {
                    // Cuerpo de la flecha (línea recta)
                    float startX = WIDTH / 2 - blockWidth / 2;
                    Block block = new Block(startX, startY + i * (blockHeight + 10), blockWidth, blockHeight);
                    blocks.add(block);
                    totalBlocks++;
                }
            }
        } else if (level == 3) {
            // Nivel 1: "El Escudo"
            int totalRows = 10;
            float startY = 50; // Posición Y inicial

            for (int i = 0; i < totalRows; i++) {
                int numBlocksInRow = (i < 5) ? 10 - 2 * i : 2 * (i - 5) + 2; // Parte superior y punta del escudo
                float startX = (WIDTH - numBlocksInRow * (blockWidth + 5)) / 2; // Centrar filas

                for (int j = 0; j < numBlocksInRow; j++) {
                    boolean isResilient = (i == 0 || i == 9 || j == 0 || j == numBlocksInRow - 1); // Bordes resistentes
                    if (isResilient) {
                        ResilientBlock block = new ResilientBlock(startX + j * (blockWidth + 5), startY + i * (blockHeight + 10), blockWidth, blockHeight);
                        blocks.add(block);
                    } else {
                        Block block = new Block(startX + j * (blockWidth + 5), startY + i * (blockHeight + 10), blockWidth, blockHeight);
                        blocks.add(block);
                    }
                    totalBlocks++;
                }
            }

        } else if (level == 4) {
            // Nivel 2: "El Árbol"

            // Tronco del árbol
            int trunkRows = 4;
            float trunkStartX = WIDTH / 2 - blockWidth / 2;
            float trunkStartY = 300; // Posición inicial del tronco

            for (int i = 0; i < trunkRows; i++) {
                ResilientBlock block = new ResilientBlock(trunkStartX, trunkStartY + i * (blockHeight + 5), blockWidth, blockHeight);
                blocks.add(block);
                totalBlocks++;
            }

            // Copa del árbol
            int totalRows = 6;
            float startY = 100; // Posición inicial de la copa

            for (int i = 0; i < totalRows; i++) {
                int numBlocksInRow = totalRows - i + 2; // Semicírculo de la copa
                float startX = (WIDTH - numBlocksInRow * (blockWidth + 5)) / 2; // Centrar filas

                for (int j = 0; j < numBlocksInRow; j++) {
                    boolean isResilient = (i < 2); // Las filas superiores son resistentes
                    if (isResilient) {
                        ResilientBlock block = new ResilientBlock(startX + j * (blockWidth + 5), startY + i * (blockHeight + 10), blockWidth, blockHeight);
                        blocks.add(block);
                    } else {
                        Block block = new Block(startX + j * (blockWidth + 5), startY + i * (blockHeight + 10), blockWidth, blockHeight);
                        blocks.add(block);
                    }
                    totalBlocks++;
                }
            }

        } else if (level == 5) {
            // Configuración para el nivel 4 (rombo más grande)
            int totalRows = 16; // Número total de filas
            int midRow = totalRows / 2; // Fila central del rombo

            float startY = 80; // Posición Y inicial

            for (int i = 0; i < totalRows; i++) {
                int numBlocksInRow = (i <= midRow) ? i + 1 : totalRows - i; // Bloques en forma de rombo
                float startX = (WIDTH - numBlocksInRow * (blockWidth + 5)) / 2; // Centrar el rombo

                for (int j = 0; j < numBlocksInRow; j++) {
                    Block block = new Block(startX + j * (blockWidth + 5), startY + i * (blockHeight + 10), blockWidth, blockHeight);
                    blocks.add(block);
                    totalBlocks++;
                }
            }
        } else if (level == 6) {
            // Configuración para el nivel 3 (triángulo/pirámide)
            int baseBlocks = 10; // Número de bloques en la base
            float startY = 50; // Posición Y inicial

            for (int i = 0; i < baseBlocks; i++) {
                int numBlocksInRow = baseBlocks - i; // Reducir bloques en cada fila
                float startX = (WIDTH - numBlocksInRow * (blockWidth + 5)) / 2; // Centrar la fila

                for (int j = 0; j < numBlocksInRow; j++) {
                    Block block = new Block(startX + j * (blockWidth + 5), startY + i * (blockHeight + 10), blockWidth, blockHeight);
                    blocks.add(block);
                    totalBlocks++;
                }
            }
        }

        else if (level == 7) { // Nivel 3: Diseño del castillo
            // Diseño del castillo
            int[][] castleDesign = {
                    {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0},
                    {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0},
                    {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0},
                    {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0},
                    {1, 1, 1, 0, 0, 0, 0, 0, 1, 1, 1},
                    {1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1},
                    {1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1},
                    {1, 0, 0, 0, 0, 0, 0, 0, 0, 1, 0},
                    {1, 1, 1, 0, 0, 0, 0, 0, 0, 1, 0},
                    {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0},
                    {0, 0, 1, 0, 1, 0, 1, 1, 1, 0, 0},
                    {0, 0, 1, 0, 1, 0, 1, 0, 0, 0, 0},
                    {0, 0, 1, 0, 1, 0, 1, 0, 1, 0, 0},
                    {0, 0, 0, 1, 0, 0, 1, 0, 1, 0, 0},
                    {0, 0, 0, 1, 0, 0, 1, 1, 1, 0, 0},
                    {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0},
                    {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0},
                    {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0},
                    {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0},
                    {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0},
                    {0, 0, 1, 0, 0, 0, 0, 1, 0, 0, 0},
                    {0, 1, 1, 1, 0, 0, 1, 1, 1, 0, 0},
                    {1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0},
                    {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0},
                    {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0},
                    {1, 0, 1, 1, 1, 1, 1, 1, 1, 0, 1},
                    {1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1},
                    {1, 1, 1, 0, 1, 1, 1, 0, 1, 1, 1},
            };

            int numberOfRows = castleDesign.length;
            int numberOfColumns = castleDesign[0].length;

            float totalWidth = numberOfColumns * blockWidth + (numberOfColumns - 1) * gap;
            float totalHeight = numberOfRows * blockHeight + (numberOfRows - 1) * gap;

            Log.d("DEBUG", "Screen Width: " + screenWidth + ", Screen Height: " + screenHeight);
            Log.d("DEBUG", "Total Width: " + totalWidth + ", Total Height: " + totalHeight);

            float offsetX = (screenWidth - totalWidth) / 2;  // Centrar horizontalmente
            float offsetY = 0;

            Log.d("DEBUG", "OffsetX: " + offsetX + ", OffsetY: " + offsetY);

            for (int row = 0; row < numberOfRows; row++) {
                for (int col = 0; col < numberOfColumns; col++) {
                    if (castleDesign[row][col] == 1) { // Solo dibujar bloques donde hay un '1'
                        float x = offsetX + col * (blockWidth + gap);
                        float y = offsetY + row * (blockHeight + gap);
                        Log.d("DEBUG", "Block at X: " + x + ", Y: " + y);
                        Block block = new Block(x, y, blockWidth, blockHeight);
                        blocks.add(block);
                    }
                }
            }
        } else if (level == 8) { // Nivel 3: Diseño del castillo
            // Diseño del castillo
            int[][] castleDesign = {
                    {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0},
                    {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0},
                    {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0},
                    {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0},
                    {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0},
                    {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0},
                    {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0},
                    {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0},
                    {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0},
                    {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0},
                    {0, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0},
                    {0, 1, 0, 0, 0, 0, 0, 0, 0, 1, 0},
                    {0, 1, 0, 1, 1, 1, 1, 1, 0, 1, 0},
                    {0, 1, 0, 1, 0, 0, 0, 1, 0, 1, 0},
                    {0, 1, 0, 1, 0, 1, 0, 1, 0, 1, 0},
                    {0, 1, 0, 1, 0, 1, 0, 1, 0, 1, 0},
                    {0, 1, 0, 1, 0, 1, 0, 1, 0, 1, 0},
                    {0, 1, 0, 1, 1, 1, 0, 1, 0, 1, 0},
                    {0, 1, 0, 0, 0, 0, 0, 1, 0, 1, 0},
                    {0, 1, 1, 1, 1, 1, 1, 1, 0, 1, 0},
                    {0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 0},
                    {0, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0},
            };

            int numberOfRows = castleDesign.length;
            int numberOfColumns = castleDesign[0].length;

            float totalWidth = numberOfColumns * blockWidth + (numberOfColumns - 1) * gap;
            float totalHeight = numberOfRows * blockHeight + (numberOfRows - 1) * gap;

            Log.d("DEBUG", "Screen Width: " + screenWidth + ", Screen Height: " + screenHeight);
            Log.d("DEBUG", "Total Width: " + totalWidth + ", Total Height: " + totalHeight);

            float offsetX = (screenWidth - totalWidth) / 2;  // Centrar horizontalmente
            float offsetY = 0;

            Log.d("DEBUG", "OffsetX: " + offsetX + ", OffsetY: " + offsetY);

            for (int row = 0; row < numberOfRows; row++) {
                for (int col = 0; col < numberOfColumns; col++) {
                    if (castleDesign[row][col] == 1) { // Solo dibujar bloques donde hay un '1'
                        float x = offsetX + col * (blockWidth + gap);
                        float y = offsetY + row * (blockHeight + gap);
                        Log.d("DEBUG", "Block at X: " + x + ", Y: " + y);
                        Block block = new Block(x, y, blockWidth, blockHeight);
                        blocks.add(block);
                    }
                }
            }
        } else if (level == 9) { // Nivel 3: Diseño del castillo
            // Diseño del castillo
            int[][] castleDesign = {
                    {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0},
                    {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0},
                    {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0},
                    {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0},
                    {1, 0, 1, 0, 1, 0, 1, 0, 1, 0, 1},
                    {0, 1, 0, 1, 0, 1, 0, 1, 0, 1, 0},
                    {1, 0, 1, 0, 1, 0, 1, 0, 1, 0, 1},
                    {0, 1, 0, 1, 0, 1, 0, 1, 0, 1, 0},
                    {1, 0, 1, 0, 1, 0, 1, 0, 1, 0, 1},
                    {0, 1, 0, 1, 0, 1, 0, 1, 0, 1, 0},
                    {1, 0, 1, 0, 1, 0, 1, 0, 1, 0, 1},
                    {0, 1, 0, 1, 0, 1, 0, 1, 0, 1, 0},
                    {1, 0, 1, 0, 1, 0, 1, 0, 1, 0, 1},
                    {0, 1, 0, 1, 0, 1, 0, 1, 0, 1, 0},
                    {1, 0, 1, 0, 1, 0, 1, 0, 1, 0, 1},
                    {0, 1, 0, 1, 0, 1, 0, 1, 0, 1, 0},
                    {1, 0, 1, 0, 1, 0, 1, 0, 1, 0, 1},
                    {0, 1, 0, 1, 0, 1, 0, 1, 0, 1, 0},
                    {1, 0, 1, 0, 1, 0, 1, 0, 1, 0, 1},
                    {0, 1, 0, 1, 0, 1, 0, 1, 0, 1, 0},
                    {0, 1, 0, 1, 0, 1, 0, 1, 0, 1, 0},
                    {1, 0, 1, 0, 1, 0, 1, 0, 1, 0, 1},
                    {0, 1, 0, 1, 0, 1, 0, 1, 0, 1, 0},
                    {1, 0, 1, 0, 1, 0, 1, 0, 1, 0, 1},
                    {0, 1, 0, 1, 0, 1, 0, 1, 0, 1, 0},
                    {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0},
                    {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0},


            };

            int numberOfRows = castleDesign.length;
            int numberOfColumns = castleDesign[0].length;

            float totalWidth = numberOfColumns * blockWidth + (numberOfColumns - 1) * gap;
            float totalHeight = numberOfRows * blockHeight + (numberOfRows - 1) * gap;

            Log.d("DEBUG", "Screen Width: " + screenWidth + ", Screen Height: " + screenHeight);
            Log.d("DEBUG", "Total Width: " + totalWidth + ", Total Height: " + totalHeight);

            float offsetX = (screenWidth - totalWidth) / 2;  // Centrar horizontalmente
            float offsetY = 0;

            Log.d("DEBUG", "OffsetX: " + offsetX + ", OffsetY: " + offsetY);

            for (int row = 0; row < numberOfRows; row++) {
                for (int col = 0; col < numberOfColumns; col++) {
                    if (castleDesign[row][col] == 1) { // Solo dibujar bloques donde hay un '1'
                        float x = offsetX + col * (blockWidth + gap);
                        float y = offsetY + row * (blockHeight + gap);
                        Log.d("DEBUG", "Block at X: " + x + ", Y: " + y);
                        Block block = new Block(x, y, blockWidth, blockHeight);
                        blocks.add(block);
                    }
                }
            }
        } else if (level == 10) { // Nivel 3: Diseño del castillo
            // Diseño del castillo
            int[][] castleDesign = new int[][]{
                    {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0},
                    {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0},
                    {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0},
                    {0, 0, 0, 0, 1, 0, 1, 0, 0, 0, 0},
                    {0, 0, 0, 0, 1, 1, 1, 0, 0, 0, 0},
                    {1, 0, 1, 0, 1, 0, 1, 0, 1, 0, 1},
                    {1, 1, 1, 0, 1, 0, 1, 0, 1, 1, 1},
                    {1, 1, 1, 0, 1, 1, 1, 0, 1, 1, 1},
                    {1, 0, 1, 1, 1, 1, 1, 1, 1, 0, 1},
                    {1, 0, 1, 1, 1, 1, 1, 1, 1, 0, 1},
                    {1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1},
                    {1, 1, 1, 1, 0, 0, 0, 1, 1, 1, 1},
                    {1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1},
                    {1, 0, 1, 1, 1, 1, 1, 1, 1, 0, 1},
                    {1, 0, 1, 1, 0, 0, 0, 1, 1, 0, 1},
                    {1, 1, 1, 1, 0, 0, 0, 1, 1, 1, 1},
                    {1, 1, 1, 1, 0, 0, 0, 1, 1, 1, 1},
                    {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0},
                    {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0},
                    {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0},
                    {1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1},
            };

            int numberOfRows = castleDesign.length;
            int numberOfColumns = castleDesign[0].length;

            float totalWidth = numberOfColumns * blockWidth + (numberOfColumns - 1) * gap;
            float totalHeight = numberOfRows * blockHeight + (numberOfRows - 1) * gap;

            Log.d("DEBUG", "Screen Width: " + screenWidth + ", Screen Height: " + screenHeight);
            Log.d("DEBUG", "Total Width: " + totalWidth + ", Total Height: " + totalHeight);

            float offsetX = (screenWidth - totalWidth) / 2;  // Centrar horizontalmente
            float offsetY = 0;

            Log.d("DEBUG", "OffsetX: " + offsetX + ", OffsetY: " + offsetY);

            for (int row = 0; row < numberOfRows; row++) {
                for (int col = 0; col < numberOfColumns; col++) {
                    if (castleDesign[row][col] == 1) { // Solo dibujar bloques donde hay un '1'
                        float x = offsetX + col * (blockWidth + gap);
                        float y = offsetY + row * (blockHeight + gap);
                        Log.d("DEBUG", "Block at X: " + x + ", Y: " + y);
                        Block block = new Block(x, y, blockWidth, blockHeight);
                        blocks.add(block);
                    }
                }
            }

        } else if (level == 11) {
            int[][] design = {
                    {1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1},
                    {1, 2, 0, 0, 0, 2, 0, 0, 0, 2, 1},
                    {1, 0, 1, 1, 1, 0, 1, 1, 1, 0, 1},
                    {1, 0, 1, 2, 1, 0, 1, 2, 1, 0, 1},
                    {1, 0, 1, 1, 1, 0, 1, 1, 1, 0, 1},
                    {1, 2, 0, 0, 0, 2, 0, 0, 0, 2, 1},
                    {1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1}
            };
            createBlocksFromMatrix(design, blockWidth, blockHeight, gap, 100);
        } else if (level == 12) {
            int[][] design = {
                    {0, 0, 0, 1, 1, 1, 1, 1, 0, 0, 0},
                    {0, 0, 1, 2, 2, 2, 2, 2, 1, 0, 0},
                    {0, 1, 2, 1, 1, 1, 1, 1, 2, 1, 0},
                    {1, 2, 1, 0, 0, 0, 0, 0, 1, 2, 1},
                    {0, 1, 2, 1, 1, 1, 1, 1, 2, 1, 0},
                    {0, 0, 1, 2, 2, 2, 2, 2, 1, 0, 0},
                    {0, 0, 0, 1, 1, 1, 1, 1, 0, 0, 0}
            };
            createBlocksFromMatrix(design, blockWidth, blockHeight, gap, 100);
        } else if (level == 13) {
            int[][] design = {
                    {1, 0, 1, 0, 1, 0, 1, 0, 1, 0, 1},
                    {0, 2, 0, 2, 0, 2, 0, 2, 0, 2, 0},
                    {1, 0, 1, 0, 1, 0, 1, 0, 1, 0, 1},
                    {0, 2, 0, 2, 0, 2, 0, 2, 0, 2, 0},
                    {1, 0, 1, 0, 1, 0, 1, 0, 1, 0, 1}
            };
            createBlocksFromMatrix(design, blockWidth, blockHeight, gap, 100);
        } else if (level == 14) {
            int[][] design = {
                    {1, 1, 1, 2, 1, 1, 1, 2, 1, 1, 1},
                    {1, 0, 0, 2, 0, 0, 0, 2, 0, 0, 1},
                    {1, 1, 1, 2, 1, 1, 1, 2, 1, 1, 1},
                    {1, 0, 0, 2, 0, 0, 0, 2, 0, 0, 1},
                    {1, 1, 1, 2, 1, 1, 1, 2, 1, 1, 1}
            };
            createBlocksFromMatrix(design, blockWidth, blockHeight, gap, 100);
        } else if (level == 15) {
            int[][] design = {
                    {2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2},
                    {2, 1, 1, 1, 1, 1, 1, 1, 1, 1, 2},
                    {2, 1, 0, 0, 0, 0, 0, 0, 0, 1, 2},
                    {2, 1, 0, 2, 2, 2, 2, 2, 0, 1, 2},
                    {2, 1, 0, 0, 0, 0, 0, 0, 0, 1, 2},
                    {2, 1, 1, 1, 1, 1, 1, 1, 1, 1, 2},
                    {2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2}
            };
            createBlocksFromMatrix(design, blockWidth, blockHeight, gap, 100);
        } else if (level == 16) {
            int[][] design = {
                    {1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1},
                    {1, 1, 0, 0, 0, 0, 0, 0, 0, 1, 1},
                    {1, 1, 1, 0, 0, 2, 0, 0, 1, 1, 1},
                    {1, 1, 1, 1, 0, 2, 0, 1, 1, 1, 1},
                    {1, 1, 1, 1, 1, 2, 1, 1, 1, 1, 1}
            };
            createBlocksFromMatrix(design, blockWidth, blockHeight, gap, 100);
        } else if (level == 17) {
            int[][] design = {
                    {2, 1, 2, 1, 2, 1, 2, 1, 2, 1, 2},
                    {1, 2, 1, 2, 1, 2, 1, 2, 1, 2, 1},
                    {2, 1, 2, 1, 2, 1, 2, 1, 2, 1, 2},
                    {1, 2, 1, 2, 1, 2, 1, 2, 1, 2, 1}
            };
            createBlocksFromMatrix(design, blockWidth, blockHeight, gap, 100);
        } else if (level == 18) {
            int[][] design = {
                    {0, 0, 2, 2, 2, 2, 2, 2, 2, 0, 0},
                    {0, 2, 1, 1, 1, 1, 1, 1, 1, 2, 0},
                    {2, 1, 0, 0, 0, 0, 0, 0, 0, 1, 2},
                    {2, 1, 0, 2, 2, 2, 2, 2, 0, 1, 2},
                    {0, 2, 1, 1, 1, 1, 1, 1, 1, 2, 0}
            };
            createBlocksFromMatrix(design, blockWidth, blockHeight, gap, 100);
        } else if (level == 19) {
            int[][] design = {
                    {1, 2, 1, 2, 1, 2, 1, 2, 1, 2, 1},
                    {0, 1, 2, 1, 2, 1, 2, 1, 2, 1, 0},
                    {0, 0, 1, 2, 1, 2, 1, 2, 1, 0, 0},
                    {0, 0, 0, 1, 2, 1, 2, 1, 0, 0, 0},
                    {0, 0, 0, 0, 1, 2, 1, 0, 0, 0, 0}
            };
            createBlocksFromMatrix(design, blockWidth, blockHeight, gap, 100);
        } else if (level == 20) {
            int[][] design = {
                    {2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2},
                    {2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2},
                    {1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1},
                    {1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1},
                    {2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2}
            };
            createBlocksFromMatrix(design, blockWidth, blockHeight, gap, 100);
        }

    }

    private void loadBackground(int resourceId) {
        Log.d("GameView", "Cargando fondo con resourceId: " + resourceId);
        background = BitmapFactory.decodeResource(getResources(), resourceId);
        if (background == null) {
            Log.e("GameView", "Error al cargar el fondo con resourceId: " + resourceId);
        } else {
            Log.d("GameView", "Fondo cargado correctamente: " + resourceId);
        }

        // Ajustar el fondo si ya conocemos el tamaño del lienzo
        if (getWidth() > 0 && getHeight() > 0 && background != null) {
            background = Bitmap.createScaledBitmap(background, getWidth(), getHeight(), true);
        }
    }
    private void changeLevel(int level) {
        // All levels currently use the same background as defined in requirements
        // but we could easily add more here if resources existed.
        loadBackground(R.drawable.background1);
        if (level > 20) {
            // End of game or loop
            Log.d("GameView", "Reached level " + level + ". Max levels 20.");
        }
    }

}