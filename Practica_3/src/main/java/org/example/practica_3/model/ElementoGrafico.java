package org.example.practica_3.model;
import java.io.Serializable;
import org.example.practica_3.model.Arrastrable;

public abstract class ElementoGrafico implements Arrastrable, Serializable {
    protected String nombre;
    protected double x;
    protected double y;

    public ElementoGrafico(String nombre, double x, double y) {
        this.nombre = nombre;
        this.x = x;
        this.y = y;
    }

    public String getNombre() { return nombre; }
    public double getX() { return x; }
    public double getY() { return y; }

    public void setNombre(String nombre) { this.nombre = nombre; }

    @Override
    public void mover(double nuevaX, double nuevaY) {
        this.x = nuevaX;
        this.y = nuevaY;
    }
}