package com.example.juegoroles;

import java.util.ArrayList;
import java.util.List;

public class Mago extends Personaje {
    public Mago(String nombre) {
        super(nombre, 80, 18, 5);
    }

    @Override
    public String usarEstrategia(Equipo miEquipo) {
        List<Personaje> vivos = new ArrayList<>();
        for (Personaje p : miEquipo.getPersonajes()) {
            if (p != this && p.estaVivo()) vivos.add(p);
        }

        if (!vivos.isEmpty()) {
            Personaje aliado = vivos.get(random.nextInt(vivos.size()));
            int curacion = (int) (this.vidaActual * 0.25);
            aliado.curar(curacion);
            return nombre + " curó a " + aliado.getNombre() + " por " + curacion + " PTS (25% de su vida actual).";
        }
        return nombre + " no encontró aliados vivos para curar.";
    }
}