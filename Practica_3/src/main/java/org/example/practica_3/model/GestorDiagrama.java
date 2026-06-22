package org.example.practica_3.model;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import org.example.practica_3.model.Entidad;

public class GestorDiagrama {

    private List<ElementoGrafico> elementos;

    public GestorDiagrama() {
        this.elementos = new ArrayList<>();
    }

    public void agregarElemento(ElementoGrafico elemento) {
        elementos.add(elemento);
    }

    public List<ElementoGrafico> getElementos() {
        return elementos;
    }

    public List<Entidad> obtenerSoloEntidades() {
        List<Entidad> soloEntidades = new ArrayList<>();
        for (ElementoGrafico elemento : elementos) {
            if (elemento instanceof Entidad) {
                Entidad entidad = (Entidad) elemento;
                soloEntidades.add(entidad);
            }
        }
        return soloEntidades;
    }

    public void guardarProyecto(String rutaArchivo) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(rutaArchivo))) {
            oos.writeObject(elementos);
            System.out.println("Proyecto guardado exitosamente en: " + rutaArchivo);
        } catch (IOException e) {
            System.err.println("Error al guardar el archivo. Verifica los permisos de disco.");
            e.printStackTrace();
        }
    }

    @SuppressWarnings("unchecked")
    public void cargarProyecto(String rutaArchivo) {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(rutaArchivo))) {
            this.elementos = (List<ElementoGrafico>) ois.readObject();
            System.out.println("Proyecto cargado exitosamente.");
        } catch (FileNotFoundException e) {
            System.err.println("Error: No se encontró el archivo en la ruta especificada.");
        } catch (IOException e) {
            System.err.println("Error de lectura. El archivo podría estar corrupto.");
        } catch (ClassNotFoundException e) {
            System.err.println("Error: El archivo no corresponde a un diagrama válido.");
        }
    }
}