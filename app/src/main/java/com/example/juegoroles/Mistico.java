package com.example.juegoroles;

import java.util.Random;

public class Mistico extends Personaje implements EstrategiaInteractiva {

    public Mistico(String nombre) {
        super(nombre, 90, 20, 8);
    }

    @Override
    public String usarEstrategia(Equipo miEquipo) {

        return nombre + " se concentra y se prepara para lanzar su predicción mística...";
    }

    @Override
    public String procesarPrediccion(int numeroElegido, int danoAcumuladoEquipo) {
        int dado = new Random().nextInt(6) + 1;

        if (numeroElegido == dado) {
            this.ataqueTemporal = this.ataque + danoAcumuladoEquipo;
            return "🎯 " + nombre + " acertó el número " + dado + ". ¡Suma +" + danoAcumuladoEquipo + " de daño acumulado a su ataque!";
        } else {
            this.ataqueTemporal = this.ataque;
            return "❌ " + nombre + " falló su predicción. Salió " + dado + " (elegiste " + numeroElegido + "). Ataque normal.";
        }
    }
}