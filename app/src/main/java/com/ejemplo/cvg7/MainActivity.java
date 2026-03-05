package com.ejemplo.cvg7;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import android.util.Log;


public class MainActivity extends AppCompatActivity {


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Botón para el modo de juego de un jugador
        Button startSinglePlayerButton = findViewById(R.id.startButton);
        startSinglePlayerButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Inicia el juego en modo de un jugador directamente
                Intent intent = new Intent(MainActivity.this, GameActivity.class);
                intent.putExtra("mode", "singleplayer");
                intent.putExtra("continueGame", false);
                Log.d("MainActivity", "Botón 'New Game' presionado.");
                startActivity(intent);
            }
        });

        Button continueButton = findViewById(R.id.continueButton);
        continueButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, GameActivity.class);
                intent.putExtra("mode", "singleplayer");
                intent.putExtra("continueGame", true);
                Log.d("MainActivity", "Botón 'Continue' presionado.");
                startActivity(intent);
            }
        });

        Button multiplayerButton = findViewById(R.id.multiplayerButton);
        multiplayerButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Inicia el juego en modo de multijugador
                Intent intent = new Intent(MainActivity.this, MultiplayerActivity.class);
                startActivity(intent);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        Button continueButton = findViewById(R.id.continueButton);
        SharedPreferences sharedPreferences = getSharedPreferences("GamePrefs", MODE_PRIVATE);
        if (sharedPreferences.contains("savedLevel")) {
            continueButton.setVisibility(View.VISIBLE);
        } else {
            continueButton.setVisibility(View.GONE);
        }
    }
}
