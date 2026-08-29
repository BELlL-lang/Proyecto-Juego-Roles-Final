package com.example.juegoroles;

import java.io.Serializable;
import java.util.Random;

public abstract class Personaje implements Serializable {
    protected String nombre;
    protected int vidaMax;
    protected int vidaActual;
    protected int ataque;
    protected int defensa;
    protected int ataqueTemporal;
    protected static Random random = new Random();

    public Personaje(String nombre, int vida, int ataque, int defensa) {
        this.nombre = nombre;
        this.vidaMax = vida;
        this.vidaActual = vida;
        this.ataque = ataque;
        this.defensa = defensa;
        this.ataqueTemporal = ataque;
    }

    public abstract String usarEstrategia(Equipo miEquipo);

    public int realizarAtaque(Personaje oponente) {
        int danoReal = oponente.recibirAtaque(this.ataqueTemporal);
        this.ataqueTemporal = this.ataque; // Restablece el ataque tras el turno
        return danoReal;
    }

    public int recibirAtaque(int danoEntrante) {
        int danoNeto = Math.max(1, danoEntrante - this.defensa);
        this.vidaActual = Math.max(0, this.vidaActual - danoNeto);
        return danoNeto;
    }

    public boolean estaVivo() {
        return this.vidaActual > 0;
    }

    public void curar(int cantidad) {
        this.vidaActual = Math.min(this.vidaMax, this.vidaActual + cantidad);
    }

    public String getNombre() { return nombre; }
    public int getVidaActual() { return vidaActual; }
    public int getVidaMax() { return vidaMax; }
    public int getAtaqueTemporal() { return ataqueTemporal; }
    public int getDefensa() { return defensa; }
    public void setAtaqueTemporal(int ataque) { this.ataqueTemporal = ataque; }
}