package org.example.practica_3.model;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class GestorDiagrama {

    private List<ElementoGrafico> elementos;

    public GestorDiagrama() {
        this.elementos = new ArrayList<>();
    }

    public void agregarElemento(ElementoGrafico elemento) {
        elementos.add(elemento);
    }

    public void eliminarElemento(ElementoGrafico elemento) {
        elementos.remove(elemento);
        if (elemento instanceof Entidad entidadEliminada) {
            elementos.removeIf(el ->
                    el instanceof Relacion r &&
                            r.getEntidadesConectadas().contains(entidadEliminada)
            );
        }
    }

    public List<ElementoGrafico> getElementos() {
        return elementos;
    }

    public List<Entidad> obtenerSoloEntidades() {
        return elementos.stream()
                .filter(e -> e instanceof Entidad)
                .map(e -> (Entidad) e)
                .collect(Collectors.toList());
    }

    public List<Relacion> obtenerSoloRelaciones() {
        return elementos.stream()
                .filter(e -> e instanceof Relacion)
                .map(e -> (Relacion) e)
                .collect(Collectors.toList());
    }
    public void guardarProyecto(String rutaArchivo) throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(rutaArchivo))) {
            oos.writeObject(elementos);
        }
    }

    @SuppressWarnings("unchecked")
    public void cargarProyecto(String rutaArchivo) throws IOException, ClassNotFoundException {
        try (ObjectInputStream ois = new ObjectInputStream(
                new FileInputStream(rutaArchivo))) {
            this.elementos = (List<ElementoGrafico>) ois.readObject();
        }
    }

    public String exportarSQL() {
        StringBuilder sb = new StringBuilder();
        sb.append("-- Generado automáticamente por Editor ER\n\n");

        for (Entidad entidad : obtenerSoloEntidades()) {
            sb.append("CREATE TABLE ").append(entidad.getNombre()).append(" (\n");

            List<Atributo> atributos = entidad.getAtributos();
            if (atributos.isEmpty()) {
                sb.append("    id INT PRIMARY KEY\n");
            } else {
                for (int i = 0; i < atributos.size(); i++) {
                    Atributo attr = atributos.get(i);
                    sb.append("    ").append(attr.getNombre()).append(" VARCHAR(255)");
                    if (attr.isEsLlavePrimaria()) {
                        sb.append(" PRIMARY KEY");
                    }
                    if (i < atributos.size() - 1) sb.append(",");
                    sb.append("\n");
                }
            }
            sb.append(");\n\n");
        }

        for (Relacion rel : obtenerSoloRelaciones()) {
            if ("N:M".equals(rel.getTipoCardinalidad()) &&
                    rel.getEntidadesConectadas().size() == 2) {
                Entidad e1 = rel.getEntidadesConectadas().get(0);
                Entidad e2 = rel.getEntidadesConectadas().get(1);
                sb.append("-- Tabla intermedia para relación N:M\n");
                sb.append("CREATE TABLE ").append(rel.getNombre()).append(" (\n");
                sb.append("    id_").append(e1.getNombre().toLowerCase())
                        .append(" INT,\n");
                sb.append("    id_").append(e2.getNombre().toLowerCase())
                        .append(" INT,\n");
                sb.append("    PRIMARY KEY (id_")
                        .append(e1.getNombre().toLowerCase())
                        .append(", id_")
                        .append(e2.getNombre().toLowerCase())
                        .append(")\n");
                sb.append(");\n\n");
            }
        }
        return sb.toString();
    }
}
