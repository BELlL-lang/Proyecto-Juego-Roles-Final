package com.example.juegoroles;

public class Mistico extends Personaje {
    public Mistico(String nombre) {
        super(nombre, 90, 20, 8);
    }

    @Override
    public String usarEstrategia(Equipo miEquipo) {
        return nombre + " activó su poder místico.";
    }
}
