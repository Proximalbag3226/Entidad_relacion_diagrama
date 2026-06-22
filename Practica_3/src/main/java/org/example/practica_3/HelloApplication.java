package org.example.practica_3;

import javafx.application.Application;
import javafx.embed.swing.SwingFXUtils;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.SnapshotParameters;
import javafx.scene.control.*;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import org.example.practica_3.model.ElementoGrafico;
import org.example.practica_3.model.GestorDiagrama;
import org.example.practica_3.model.Entidad;
import org.example.practica_3.model.Relacion;
import org.example.practica_3.view.VistaAtributo;
import org.example.practica_3.view.VistaEntidad;
import org.example.practica_3.view.VistaRelacion;

import javax.imageio.ImageIO;
import java.io.File;
import java.io.IOException;
import java.util.List;

public class HelloApplication extends Application {

    static final String COLOR_FONDO_APP   = "#F5F4F2";
    static final String COLOR_BARRA       = "#FFFFFF";
    static final String COLOR_FONDO_LIENZO= "#FAFAF9";
    static final String COLOR_ACENTO_SOFT = "#6B7280";
    static final String COLOR_BORDE       = "#E5E3DF";
    static final String COLOR_BTN_PRIMARY = "#1C1C1E";
    static final String COLOR_ACENTO      = "#2D2D2D";
    static final String COLOR_BTN_HOVER   = "#3A3A3C";
    static final String COLOR_BTN_DANGER  = "#C0392B";

    private GestorDiagrama gestor;
    private Pane lienzo;
    private VistaEntidad entidadOrigenConexion = null;
    private Label lblEstado;

    @Override
    public void start(Stage ventanaPrincipal) {
        gestor = new GestorDiagrama();
        lienzo = new Pane();
        lienzo.setStyle(
                "-fx-background-color: " + COLOR_FONDO_LIENZO + ";"
        );

        Button btnNuevaEntidad = crearBotonPrimario("＋  Nueva entidad");
        btnNuevaEntidad.setOnAction(e -> crearNuevaEntidad());

        Button btnGuardar  = crearBotonSecundario("Guardar");
        btnGuardar.setOnAction(e -> guardarArchivo(ventanaPrincipal));

        Button btnCargar   = crearBotonSecundario("Abrir");
        btnCargar.setOnAction(e -> cargarArchivo(ventanaPrincipal));

        Button btnExportar = crearBotonSecundario("Exportar PNG");
        btnExportar.setOnAction(e -> exportarComoImagen(ventanaPrincipal));

        Button btnSQL      = crearBotonSecundario("Exportar SQL");
        btnSQL.setOnAction(e -> exportarSQL(ventanaPrincipal));

        Region separador = new Region();
        separador.setStyle(
                "-fx-background-color: " + COLOR_BORDE + ";"
                        + "-fx-min-width: 1px; -fx-max-width: 1px; -fx-min-height: 22px;"
        );

        HBox barra = new HBox(10,
                btnNuevaEntidad,
                separador,
                btnGuardar, btnCargar,
                new Region() {{ setStyle("-fx-min-width:8px;"); }},
                btnExportar, btnSQL
        );
        barra.setStyle(
                "-fx-background-color: " + COLOR_BARRA + ";"
                        + "-fx-border-color: transparent transparent " + COLOR_BORDE + " transparent;"
                        + "-fx-border-width: 0 0 1 0;"
                        + "-fx-padding: 12 20 12 20;"
        );
        barra.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

        lblEstado = new Label("Listo  ·  haz clic derecho sobre el lienzo para empezar");
        lblEstado.setStyle(
                "-fx-text-fill: " + COLOR_ACENTO_SOFT + ";"
                        + "-fx-font-size: 11.5px;"
                        + "-fx-padding: 6 20 6 20;"
        );
        HBox barraEstado = new HBox(lblEstado);
        barraEstado.setStyle(
                "-fx-background-color: " + COLOR_BARRA + ";"
                        + "-fx-border-color: " + COLOR_BORDE + " transparent transparent transparent;"
                        + "-fx-border-width: 1 0 0 0;"
        );

        Label titulo = new Label("Diagrama ER");
        titulo.setStyle(
                "-fx-font-size: 13px; -fx-font-weight: bold;"
                        + "-fx-text-fill: " + COLOR_ACENTO + ";"
        );
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox barraTop = new HBox(titulo, spacer);
        barraTop.setStyle(
                "-fx-background-color: " + COLOR_BARRA + ";"
                        + "-fx-border-color: transparent transparent " + COLOR_BORDE + " transparent;"
                        + "-fx-border-width: 0 0 1 0;"
                        + "-fx-padding: 9 20 9 20;"
        );
        barraTop.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

        VBox cabecera = new VBox(barraTop, barra);
        BorderPane layoutPrincipal = new BorderPane();
        layoutPrincipal.setTop(cabecera);
        layoutPrincipal.setCenter(lienzo);
        layoutPrincipal.setBottom(barraEstado);
        layoutPrincipal.setStyle("-fx-background-color: " + COLOR_FONDO_APP + ";");

        Scene escena = new Scene(layoutPrincipal, 1200, 780);
        ventanaPrincipal.setTitle("Editor ER");
        ventanaPrincipal.setScene(escena);
        ventanaPrincipal.show();
    }

    private Button crearBotonPrimario(String texto) {
        Button b = new Button(texto);
        b.setStyle(
                "-fx-background-color: " + COLOR_BTN_PRIMARY + ";"
                        + "-fx-text-fill: white;"
                        + "-fx-font-size: 12.5px;"
                        + "-fx-font-weight: bold;"
                        + "-fx-padding: 7 18 7 18;"
                        + "-fx-background-radius: 6;"
                        + "-fx-cursor: hand;"
        );
        b.setOnMouseEntered(e -> b.setStyle(b.getStyle().replace(COLOR_BTN_PRIMARY, COLOR_BTN_HOVER)));
        b.setOnMouseExited(e  -> b.setStyle(b.getStyle().replace(COLOR_BTN_HOVER,   COLOR_BTN_PRIMARY)));
        return b;
    }

    private Button crearBotonSecundario(String texto) {
        Button b = new Button(texto);
        String base =
                "-fx-background-color: transparent;"
                        + "-fx-text-fill: " + COLOR_ACENTO + ";"
                        + "-fx-font-size: 12px;"
                        + "-fx-padding: 6 14 6 14;"
                        + "-fx-background-radius: 6;"
                        + "-fx-border-color: " + COLOR_BORDE + ";"
                        + "-fx-border-radius: 6;"
                        + "-fx-cursor: hand;";
        b.setStyle(base);
        String hover =
                "-fx-background-color: " + COLOR_FONDO_APP + ";"
                        + "-fx-text-fill: " + COLOR_ACENTO + ";"
                        + "-fx-font-size: 12px;"
                        + "-fx-padding: 6 14 6 14;"
                        + "-fx-background-radius: 6;"
                        + "-fx-border-color: #BEBEBE;"
                        + "-fx-border-radius: 6;"
                        + "-fx-cursor: hand;";
        b.setOnMouseEntered(e -> b.setStyle(hover));
        b.setOnMouseExited(e  -> b.setStyle(base));
        return b;
    }

    private void crearNuevaEntidad() {
        int n = gestor.obtenerSoloEntidades().size();
        double x = 80 + (n % 4) * 200;
        double y = 80 + (n / 4) * 140;

        Entidad nuevaEntidad = new Entidad("Entidad_" + (n + 1), x, y);
        gestor.agregarElemento(nuevaEntidad);
        VistaEntidad vista = new VistaEntidad(nuevaEntidad, lienzo, this);
        lienzo.getChildren().add(vista);
        setEstado("Entidad creada · haz clic derecho para añadir atributos");
    }

    public void crearRelacionInteractivamente(VistaEntidad destino) {
        VistaEntidad origen = this.entidadOrigenConexion;
        this.entidadOrigenConexion = null;
        origen.desmarcarComoOrigen();

        Dialog<ButtonType> dlg = new Dialog<>();
        dlg.setTitle("Nueva relación");
        dlg.setHeaderText("Configurar la relación entre entidades");
        dlg.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dlg.getDialogPane().setStyle(
                "-fx-font-size: 13px; -fx-background-color: white;"
        );

        javafx.scene.layout.GridPane grid = new javafx.scene.layout.GridPane();
        grid.setHgap(12); grid.setVgap(10);
        grid.setPadding(new Insets(16));

        TextField campoNombre = new TextField("Relacion");
        campoNombre.setStyle(estiloTextField());
        ChoiceBox<String> choiceCardinalidad = new ChoiceBox<>();
        choiceCardinalidad.getItems().addAll(Relacion.CARDINALIDADES);
        choiceCardinalidad.setValue("1:N");
        choiceCardinalidad.setStyle("-fx-font-size: 12px;");

        grid.add(crearLabel("Nombre:"),       0, 0);
        grid.add(campoNombre,                 1, 0);
        grid.add(crearLabel("Cardinalidad:"), 0, 1);
        grid.add(choiceCardinalidad,          1, 1);
        dlg.getDialogPane().setContent(grid);

        dlg.showAndWait().ifPresent(btn -> {
            if (btn != ButtonType.OK) return;
            String nombre = campoNombre.getText().trim();
            if (nombre.isBlank()) nombre = "Relacion";
            String cardinalidad = choiceCardinalidad.getValue();

            double midX = (origen.getLayoutX() + destino.getLayoutX()) / 2;
            double midY = (origen.getLayoutY() + destino.getLayoutY()) / 2;

            Relacion nuevaRelacion = new Relacion(nombre, midX, midY, cardinalidad);
            nuevaRelacion.conectarEntidad(origen.getEntidadLogica());
            nuevaRelacion.conectarEntidad(destino.getEntidadLogica());
            gestor.agregarElemento(nuevaRelacion);
            agregarVistaRelacion(nuevaRelacion, origen, destino);
            setEstado("Relación '" + nombre + "' (" + cardinalidad + ") creada");
        });
    }

    private void agregarVistaRelacion(Relacion relacion, VistaEntidad origen, VistaEntidad destino) {
        VistaRelacion vistaRel = new VistaRelacion(relacion);

        Line linea1 = crearLineaConexion();
        linea1.startXProperty().bind(origen.layoutXProperty().add(VistaEntidad.CENTRO_X));
        linea1.startYProperty().bind(origen.layoutYProperty().add(VistaEntidad.CENTRO_Y));
        linea1.endXProperty().bind(vistaRel.layoutXProperty().add(vistaRel.getCentroX()));
        linea1.endYProperty().bind(vistaRel.layoutYProperty().add(vistaRel.getCentroY()));

        Line linea2 = crearLineaConexion();
        linea2.startXProperty().bind(destino.layoutXProperty().add(VistaEntidad.CENTRO_X));
        linea2.startYProperty().bind(destino.layoutYProperty().add(VistaEntidad.CENTRO_Y));
        linea2.endXProperty().bind(vistaRel.layoutXProperty().add(vistaRel.getCentroX()));
        linea2.endYProperty().bind(vistaRel.layoutYProperty().add(vistaRel.getCentroY()));

        linea1.toBack(); linea2.toBack();
        vistaRel.setLineasConexion(List.of(linea1, linea2));
        lienzo.getChildren().addAll(linea1, linea2, vistaRel);
    }

    private Line crearLineaConexion() {
        Line l = new Line();
        l.setStroke(Color.web("#BDBDBD"));
        l.setStrokeWidth(1.5);
        l.getStrokeDashArray().addAll(6.0, 4.0);
        return l;
    }

    public void eliminarEntidad(VistaEntidad vistaEntidad) {
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Eliminar entidad");
        confirmacion.setHeaderText("¿Eliminar '" + vistaEntidad.getEntidadLogica().getNombre() + "'?");
        confirmacion.setContentText("Se eliminarán también todas las relaciones conectadas.");

        confirmacion.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.OK) {
                gestor.eliminarElemento(vistaEntidad.getEntidadLogica());
                lienzo.getChildren().remove(vistaEntidad);
                redibujarLienzo();
                setEstado("Entidad eliminada");
            }
        });
    }

    private void guardarArchivo(Stage ventana) {
        FileChooser fc = new FileChooser();
        fc.setTitle("Guardar diagrama");
        fc.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Archivos ER (*.der)", "*.der"));
        File archivo = fc.showSaveDialog(ventana);
        if (archivo != null) {
            try {
                gestor.guardarProyecto(archivo.getAbsolutePath());
                setEstado("Guardado · " + archivo.getName());
            } catch (IOException e) {
                mostrarError("Error al guardar", "No se pudo guardar el archivo.");
            }
        }
    }

    private void cargarArchivo(Stage ventana) {
        FileChooser fc = new FileChooser();
        fc.setTitle("Abrir diagrama");
        fc.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Archivos ER (*.der)", "*.der"));
        File archivo = fc.showOpenDialog(ventana);
        if (archivo != null) {
            try {
                gestor.cargarProyecto(archivo.getAbsolutePath());
                redibujarLienzo();
                setEstado("Abierto · " + archivo.getName());
            } catch (java.io.FileNotFoundException e) {
                mostrarError("Archivo no encontrado", "No se encontró el archivo.");
            } catch (IOException e) {
                mostrarError("Error de lectura", "El archivo podría estar corrupto.");
            } catch (ClassNotFoundException e) {
                mostrarError("Formato incompatible", "El archivo no es de esta versión.");
            }
        }
    }

    private void redibujarLienzo() {
        lienzo.getChildren().clear();
        for (ElementoGrafico el : gestor.getElementos()) {
            if (el instanceof Entidad entidad) {
                VistaEntidad vista = new VistaEntidad(entidad, lienzo, this);
                lienzo.getChildren().add(vista);
                for (var atributo : entidad.getAtributos()) {
                    Line linea = crearLineaAtributo();
                    linea.startXProperty().bind(vista.layoutXProperty().add(VistaEntidad.CENTRO_X));
                    linea.startYProperty().bind(vista.layoutYProperty().add(VistaEntidad.CENTRO_Y));
                    VistaAtributo vistaAttr = new VistaAtributo(atributo, lienzo, linea);
                    linea.endXProperty().bind(vistaAttr.layoutXProperty().add(VistaAtributo.RADIO_X));
                    linea.endYProperty().bind(vistaAttr.layoutYProperty().add(VistaAtributo.RADIO_Y));
                    linea.toBack();
                    lienzo.getChildren().addAll(linea, vistaAttr);
                }
            }
        }
        for (ElementoGrafico el : gestor.getElementos()) {
            if (el instanceof Relacion relacion) {
                if (relacion.getEntidadesConectadas().size() < 2) continue;
                Entidad e1 = relacion.getEntidadesConectadas().get(0);
                Entidad e2 = relacion.getEntidadesConectadas().get(1);
                VistaEntidad ve1 = buscarVistaEntidad(e1);
                VistaEntidad ve2 = buscarVistaEntidad(e2);
                if (ve1 == null || ve2 == null) continue;
                agregarVistaRelacion(relacion, ve1, ve2);
            }
        }
    }

    public static Line crearLineaAtributo() {
        Line l = new Line();
        l.setStroke(Color.web("#C8C8C8"));
        l.setStrokeWidth(1.2);
        return l;
    }

    private VistaEntidad buscarVistaEntidad(Entidad entidad) {
        return lienzo.getChildren().stream()
                .filter(n -> n instanceof VistaEntidad ve && ve.getEntidadLogica() == entidad)
                .map(n -> (VistaEntidad) n)
                .findFirst().orElse(null);
    }

    private void exportarComoImagen(Stage ventana) {
        FileChooser fc = new FileChooser();
        fc.setTitle("Exportar como PNG");
        fc.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Imagen PNG (*.png)", "*.png"));
        File archivo = fc.showSaveDialog(ventana);
        if (archivo != null) {
            try {
                SnapshotParameters sp = new SnapshotParameters();
                sp.setFill(Color.web(COLOR_FONDO_LIENZO));
                WritableImage imagen = lienzo.snapshot(sp, null);
                ImageIO.write(SwingFXUtils.fromFXImage(imagen, null), "png", archivo);
                setEstado("PNG exportado · " + archivo.getName());
            } catch (IOException e) {
                mostrarError("Error al exportar", "No se pudo guardar la imagen.");
            }
        }
    }

    private void exportarSQL(Stage ventana) {
        if (gestor.obtenerSoloEntidades().isEmpty()) {
            mostrarInfo("Sin entidades", "Agrega al menos una entidad antes de exportar SQL.");
            return;
        }
        FileChooser fc = new FileChooser();
        fc.setTitle("Exportar SQL");
        fc.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Archivos SQL (*.sql)", "*.sql"));
        File archivo = fc.showSaveDialog(ventana);
        if (archivo != null) {
            try {
                String sql = gestor.exportarSQL();
                java.nio.file.Files.writeString(archivo.toPath(), sql);
                setEstado("SQL exportado · " + archivo.getName());
            } catch (IOException e) {
                mostrarError("Error al exportar SQL", "No se pudo escribir el archivo.");
            }
        }
    }

    public void setEstado(String mensaje) {
        if (lblEstado != null) lblEstado.setText(mensaje);
    }

    private void mostrarInfo(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    private void mostrarError(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    public static Label crearLabel(String texto) {
        Label l = new Label(texto);
        l.setStyle("-fx-font-size: 12px; -fx-text-fill: #4B4B4B;");
        return l;
    }

    public static String estiloTextField() {
        return "-fx-font-size: 12px;"
                + "-fx-padding: 5 8 5 8;"
                + "-fx-background-radius: 5;"
                + "-fx-border-color: #D0CEC9;"
                + "-fx-border-radius: 5;"
                + "-fx-border-width: 1;"
                + "-fx-background-color: white;";
    }

    public VistaEntidad getEntidadOrigenConexion()        { return entidadOrigenConexion; }
    public void setEntidadOrigenConexion(VistaEntidad ve) { this.entidadOrigenConexion = ve; }

    public static void main(String[] args) { launch(args); }
}
