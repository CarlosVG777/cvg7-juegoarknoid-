package com.ejemplo.cvg7;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

public class MultiplayerActivity extends AppCompatActivity {

    private MultiplayerGameView gameView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Si MultiplayerGameView es un SurfaceView, puedes establecerlo directamente
        gameView = new MultiplayerGameView(this);
        setContentView(gameView); // Establece el gameView como contenido de la actividad
    }

    @Override
    protected void onPause() {
        super.onPause();
        gameView.pause(); // Pausa el juego
    }

    @Override
    protected void onResume() {
        super.onResume();
        gameView.resume(); // Reanuda el juego
    }
}