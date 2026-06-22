package org.example.practica_3.model;

import java.util.ArrayList;
import java.util.List;

public class Relacion extends ElementoGrafico {

    private static final long serialVersionUID = 1L;

    public static final List<String> CARDINALIDADES = List.of("1:1", "1:N", "N:M");

    private List<Entidad> entidadesConectadas;
    private String tipoCardinalidad;

    public Relacion(String nombre, double x, double y, String tipoCardinalidad) {
        super(nombre, x, y);
        this.tipoCardinalidad = CARDINALIDADES.contains(tipoCardinalidad)
                ? tipoCardinalidad
                : "1:N";
        this.entidadesConectadas = new ArrayList<>();
    }

    public void conectarEntidad(Entidad entidad) {
        this.entidadesConectadas.add(entidad);
    }

    public List<Entidad> getEntidadesConectadas() { return entidadesConectadas; }
    public String getTipoCardinalidad()            { return tipoCardinalidad; }

    public void setTipoCardinalidad(String tipoCardinalidad) {
        if (CARDINALIDADES.contains(tipoCardinalidad)) {
            this.tipoCardinalidad = tipoCardinalidad;
        }
    }
}
