package org.example.practica_3;

import javafx.application.Application;
import javafx.embed.swing.SwingFXUtils;
import javafx.scene.Scene;
import javafx.scene.SnapshotParameters;
import javafx.scene.control.Button;
import javafx.scene.control.ToolBar;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import org.example.practica_3.model.GestorDiagrama;
import org.example.practica_3.model.Entidad;
import org.example.practica_3.model.Relacion;
import org.example.practica_3.view.VistaEntidad;
import org.example.practica_3.view.VistaRelacion;

import javax.imageio.ImageIO;
import java.io.File;
import java.io.IOException;

public class HelloApplication extends Application {

    private GestorDiagrama gestor;

    private Pane lienzo;

    public VistaEntidad entidadOrigenConexion = null;

    @Override
    public void start(Stage ventanaPrincipal) {
        gestor = new GestorDiagrama();
        lienzo = new Pane();
        lienzo.setStyle("-fx-background-color: #FAFAFA;");

        Button btnNuevaEntidad = new Button("+ Nueva Entidad");
        btnNuevaEntidad.setOnAction(evento -> crearNuevaEntidad());

        Button btnGuardar = new Button("Guardar Proyecto (Serializar)");
        btnGuardar.setOnAction(evento -> guardarArchivo(ventanaPrincipal));

        Button btnCargar = new Button("Cargar Proyecto");
        btnCargar.setOnAction(evento -> cargarArchivo(ventanaPrincipal));

        Button btnExportar = new Button("Exportar a PNG");
        btnExportar.setOnAction(evento -> exportarComoImagen(ventanaPrincipal));

        ToolBar barraHerramientas = new ToolBar(btnNuevaEntidad, btnGuardar, btnCargar, btnExportar);

        BorderPane layoutPrincipal = new BorderPane();
        layoutPrincipal.setTop(barraHerramientas);
        layoutPrincipal.setCenter(lienzo);

        Scene escena = new Scene(layoutPrincipal, 1000, 700);
        ventanaPrincipal.setTitle("Editor de Diagramas ER - Escritorio JavaFX");
        ventanaPrincipal.setScene(escena);
        ventanaPrincipal.show();
    }

    private void crearNuevaEntidad() {
        int numeroEntidades = gestor.getElementos().size() + 1;

        Entidad nuevaEntidad = new Entidad("Tabla_" + numeroEntidades, 100, 100);
        gestor.agregarElemento(nuevaEntidad);

        VistaEntidad vista = new VistaEntidad(nuevaEntidad, lienzo, this);
        lienzo.getChildren().add(vista);
    }

    public void crearRelacionInteractivamente(VistaEntidad destino) {
        VistaEntidad origen = this.entidadOrigenConexion;
        this.entidadOrigenConexion = null;
        ((Rectangle) origen.getChildren().get(0)).setStroke(Color.BLACK);

        double midX = (origen.getLayoutX() + destino.getLayoutX()) / 2;
        double midY = (origen.getLayoutY() + destino.getLayoutY()) / 2;

        Relacion nuevaRelacion = new Relacion("Relacion", midX, midY, "1:N");
        nuevaRelacion.conectarEntidad(origen.getEntidadLogica());
        nuevaRelacion.conectarEntidad(destino.getEntidadLogica());
        gestor.agregarElemento(nuevaRelacion);

        VistaRelacion vistaRel = new VistaRelacion(nuevaRelacion);

        Line linea1 = new Line();
        linea1.startXProperty().bind(origen.layoutXProperty().add(60));
        linea1.startYProperty().bind(origen.layoutYProperty().add(25));
        linea1.endXProperty().bind(vistaRel.layoutXProperty().add(60));
        linea1.endYProperty().bind(vistaRel.layoutYProperty().add(30));

        Line linea2 = new Line();
        linea2.startXProperty().bind(destino.layoutXProperty().add(60));
        linea2.startYProperty().bind(destino.layoutYProperty().add(25));
        linea2.endXProperty().bind(vistaRel.layoutXProperty().add(60));
        linea2.endYProperty().bind(vistaRel.layoutYProperty().add(30));

        linea1.toBack();
        linea2.toBack();

        lienzo.getChildren().addAll(linea1, linea2, vistaRel);
    }

    private void guardarArchivo(Stage ventana) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Guardar Diagrama");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Archivos ER (*.der)", "*.der"));
        File archivo = fileChooser.showSaveDialog(ventana);

        if (archivo != null) {
            gestor.guardarProyecto(archivo.getAbsolutePath());
        }
    }

    private void cargarArchivo(Stage ventana) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Abrir Diagrama");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Archivos ER (*.der)", "*.der"));
        File archivo = fileChooser.showOpenDialog(ventana);

        if (archivo != null) {
            gestor.cargarProyecto(archivo.getAbsolutePath());
            redibujarLienzo();
        }
    }

    private void exportarComoImagen(Stage ventana) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Exportar Diagrama como Imagen");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Imagen PNG (*.png)", "*.png"));
        File archivo = fileChooser.showSaveDialog(ventana);

        if (archivo != null) {
            try {
                WritableImage imagen = lienzo.snapshot(new SnapshotParameters(), null);

                ImageIO.write(SwingFXUtils.fromFXImage(imagen, null), "png", archivo);

                System.out.println("¡Diagrama exportado exitosamente como imagen en: " + archivo.getAbsolutePath() + "!");
            } catch (IOException e) {
                System.err.println("Error al exportar la imagen. Verifica los permisos de la carpeta.");
                e.printStackTrace();
            }
        }
    }

    private void redibujarLienzo() {
        lienzo.getChildren().clear();

        gestor.obtenerSoloEntidades().forEach(entidad -> {
            VistaEntidad vista = new VistaEntidad(entidad, lienzo, this);
            lienzo.getChildren().add(vista);
        });
    }

    public static void main(String[] args) {
        launch(args);
    }
}