package org.example.practica_3.model;

import org.example.practica_3.model.ElementoGrafico;
import java.util.ArrayList;
import java.util.List;

public class Entidad extends ElementoGrafico {
    private List<Atributo> atributos;

    public Entidad(String nombre, double x, double y) {
        super(nombre, x, y);
        this.atributos = new ArrayList<>();
    }

    public void agregarAtributo(Atributo atributo) {
        this.atributos.add(atributo);
    }

    public List<Atributo> getAtributos() {
        return atributos;
    }
}
