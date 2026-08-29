package com.example.juegoroles;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Equipo implements Serializable {
    private String nombre;
    private List<Personaje> personajes;
    private int ultimoDanoRealTotal;
    private int indiceDefensorActual;

    public Equipo(String nombre) {
        this.nombre = nombre;
        this.personajes = new ArrayList<>();
        this.ultimoDanoRealTotal = 0;
        this.indiceDefensorActual = 0;
    }

    public void agregarPersonaje(Personaje p) {
        this.personajes.add(p);
    }

    public boolean estaDerrotado() {
        for (Personaje p : personajes) {
            if (p.estaVivo()) return false;
        }
        return true;
    }

    public int vidaTotal() {
        int suma = 0;
        for (Personaje p : personajes) {
            suma += p.getVidaActual();
        }
        return suma;
    }

    public Personaje obtenerSiguienteVivo(int indiceInicio) {
        int total = personajes.size();
        for (int i = 0; i < total; i++) {
            Personaje p = personajes.get((indiceInicio + i) % total);
            if (p.estaVivo()) return p;
        }
        return null;
    }

    public Personaje siguienteDefensor() {
        int total = personajes.size();
        for (int i = 0; i < total; i++) {
            int idx = (indiceDefensorActual + i) % total;
            if (personajes.get(idx).estaVivo()) {
                indiceDefensorActual = (idx + 1) % total;
                return personajes.get(idx);
            }
        }
        return null;
    }

    public String getNombre() { return nombre; }
    public List<Personaje> getPersonajes() { return personajes; }
    public int getUltimoDanoRealTotal() { return ultimoDanoRealTotal; }
    public void acumularDano(int dano) { this.ultimoDanoRealTotal += dano; }
    public void resetearDanoAcumulado() { this.ultimoDanoRealTotal = 0; }
}