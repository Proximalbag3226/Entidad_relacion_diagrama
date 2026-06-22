package org.example.practica_3.model;
import org.example.practica_3.model.ElementoGrafico;

public class Atributo extends ElementoGrafico {
    private boolean esLlavePrimaria;

    public Atributo(String nombre, double x, double y, boolean esLlavePrimaria) {
        super(nombre, x, y);
        this.esLlavePrimaria = esLlavePrimaria;
    }

    public boolean isEsLlavePrimaria() {
        return esLlavePrimaria;
    }

    public void setEsLlavePrimaria(boolean esLlavePrimaria) {
        this.esLlavePrimaria = esLlavePrimaria;
    }
}