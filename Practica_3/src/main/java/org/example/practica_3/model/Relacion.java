package org.example.practica_3.model;

import org.example.practica_3.model.ElementoGrafico;
import java.util.ArrayList;
import java.util.List;

public class Relacion extends ElementoGrafico{
    private List<Entidad> entidadesConectadas;
    private String tipoCardinalidad;

    public Relacion(String nombre, double x, double y, String tipoCardinalidad) {
        super(nombre, x, y);
        this.tipoCardinalidad = tipoCardinalidad;
        this.entidadesConectadas = new ArrayList<>();
    }

    public void conectarEntidad(Entidad entidad) {
        this.entidadesConectadas.add(entidad);
    }

    public List<Entidad> getEntidadesConectadas() { return entidadesConectadas; }
    public String getTipoCardinalidad() { return tipoCardinalidad; }
    public void setTipoCardinalidad(String tipoCardinalidad) { this.tipoCardinalidad = tipoCardinalidad; }
}