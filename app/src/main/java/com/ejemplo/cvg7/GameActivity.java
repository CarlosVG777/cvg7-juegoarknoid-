package com.ejemplo.cvg7;

import android.media.MediaPlayer;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

public class GameActivity extends AppCompatActivity {

    private GameView gameView;  // Usamos una única instancia de GameView
    private MediaPlayer mediaPlayer;  // Control del reproductor de música

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Obtener el modo de juego desde el Intent
        String mode = getIntent().getStringExtra("mode");

        // Crear y configurar el reproductor de música
        mediaPlayer = MediaPlayer.create(this, R.raw.onemusic);  // Cargar música
        mediaPlayer.setLooping(true);  // Configurar para que se repita
        mediaPlayer.start();  // Iniciar la música

        // Cambiar la vista según el modo de juego
        if ("singleplayer".equals(mode)) {
            boolean continueGame = getIntent().getBooleanExtra("continueGame", false);
            gameView = new GameView(this, continueGame);  // Crea el GameView para el modo de un jugador
            setContentView(gameView); // Establece GameView como la vista principal
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        gameView.resume();  // Inicia el juego
    }

    @Override
    protected void onPause() {
        super.onPause();
        gameView.pause();  // Detiene el hilo del juego
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Liberar recursos al destruir la actividad
        if (mediaPlayer != null) {
            mediaPlayer.stop();  // Detener la música
            mediaPlayer.release();  // Liberar recursos del reproductor
            mediaPlayer = null;  // Establecer la referencia a null
        }
    }
}



