package com.example.juegoroles;


public class Guerrero extends Personaje {
    public Guerrero(String nombre) {
        super(nombre, 120, 25, 10);
    }

    @Override
    public String usarEstrategia(Equipo miEquipo) {
        this.ataqueTemporal = this.ataque * 2;
        return nombre + " activó su estrategia: Ataque duplicado a " + this.ataqueTemporal + " PTS.";
    }
}