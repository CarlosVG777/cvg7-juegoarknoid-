package com.ejemplo.cvg7;

import android.graphics.Color;

public class ResilientBlock extends Block {
    private int hitsRemaining; // Golpes restantes
    private int[] colors = {Color.LTGRAY, Color.DKGRAY, Color.RED}; // Colores progresivos
    private boolean isDestroyed; // Bandera para marcar si el bloque está destruido

    public ResilientBlock(float x, float y, float width, float height) {
        super(x, y, width, height);
        this.hitsRemaining = 3; // El bloque necesita 3 golpes
        this.isDestroyed = false; // Al inicio no está destruido
        this.setColor(colors[0]); // Establece el color inicial
    }

    public void hit() {
        if (isDestroyed) return;
        hitsRemaining--;
        if (hitsRemaining > 0) {
            int colorIndex = 3 - hitsRemaining;
            if (colorIndex >= 0 && colorIndex < colors.length) {
                this.setColor(colors[colorIndex]); // Cambia el color según los golpes restantes
            }
        } else {
            isDestroyed = true; // Marca el bloque como destruido
        }
    }

    public boolean isDestroyed() {
        return isDestroyed; // Devuelve el estado del bloque
    }
}
