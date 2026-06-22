package org.example.practica_3.model;

public class Atributo extends ElementoGrafico {

    private static final long serialVersionUID = 1L;

    private boolean esLlavePrimaria;

    public Atributo(String nombre, double x, double y, boolean esLlavePrimaria) {
        super(nombre, x, y);
        this.esLlavePrimaria = esLlavePrimaria;
    }

    public boolean isEsLlavePrimaria()              { return esLlavePrimaria; }
    public void setEsLlavePrimaria(boolean valor)   { this.esLlavePrimaria = valor; }
}
