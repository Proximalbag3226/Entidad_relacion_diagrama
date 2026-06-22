package org.example.practica_3.view;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import org.example.practica_3.HelloApplication;
import org.example.practica_3.model.Atributo;
import org.example.practica_3.model.Entidad;

import java.util.Optional;

public class VistaEntidad extends StackPane {

    public static final double ANCHO    = 140;
    public static final double ALTO     =  52;
    public static final double CENTRO_X = ANCHO / 2;
    public static final double CENTRO_Y = ALTO  / 2;

    private static final String COLOR_FONDO     = "#FFFFFF";
    private static final String COLOR_FONDO_HOV = "#F8F7F5";
    private static final String COLOR_BORDE     = "#D1CFC9";
    private static final String COLOR_BORDE_SEL = "#1C1C1E";
    private static final String COLOR_BORDE_OK  = "#27AE60";
    private static final String COLOR_TEXTO     = "#1C1C1E";
    private static final String COLOR_SOMBRA    = "rgba(0,0,0,0.06)";

    private final Entidad entidadLogica;
    private final Pane lienzoPrincipal;
    private final HelloApplication appPrincipal;
    private final Text textoNombre;
    private final Rectangle rectangulo;

    private double anclaRatonX, anclaRatonY;

    public VistaEntidad(Entidad entidadLogica, Pane lienzoPrincipal, HelloApplication appPrincipal) {
        this.entidadLogica   = entidadLogica;
        this.lienzoPrincipal = lienzoPrincipal;
        this.appPrincipal    = appPrincipal;

        rectangulo = new Rectangle(ANCHO, ALTO);
        rectangulo.setFill(Color.web(COLOR_FONDO));
        rectangulo.setStroke(Color.web(COLOR_BORDE));
        rectangulo.setStrokeWidth(1.5);
        rectangulo.setArcWidth(8);
        rectangulo.setArcHeight(8);

        Rectangle cabecera = new Rectangle(ANCHO, 6);
        cabecera.setFill(Color.web("#1C1C1E"));
        cabecera.setArcWidth(8);
        cabecera.setArcHeight(8);
        cabecera.setTranslateY(-(ALTO / 2 - 3));

        textoNombre = new Text(entidadLogica.getNombre());
        textoNombre.setFont(Font.font("System", javafx.scene.text.FontWeight.SEMI_BOLD, 12.5));
        textoNombre.setFill(Color.web(COLOR_TEXTO));
        textoNombre.setTranslateY(3);

        this.getChildren().addAll(rectangulo, cabecera, textoNombre);
        this.setLayoutX(entidadLogica.getX());
        this.setLayoutY(entidadLogica.getY());
        this.setCursor(javafx.scene.Cursor.HAND);

        javafx.scene.effect.DropShadow sombra = new javafx.scene.effect.DropShadow();
        sombra.setColor(Color.rgb(0, 0, 0, 0.10));
        sombra.setRadius(8);
        sombra.setOffsetY(2);
        this.setEffect(sombra);

        configurarArrastre();
        configurarMenuContextual();
        configurarConexion();
    }


    private void configurarArrastre() {
        this.setOnMousePressed(e -> {
            anclaRatonX = e.getSceneX() - this.getLayoutX();
            anclaRatonY = e.getSceneY() - this.getLayoutY();
            if (appPrincipal.getEntidadOrigenConexion() != this) {
                rectangulo.setStroke(Color.web(COLOR_BORDE_SEL));
                rectangulo.setStrokeWidth(2);
            }
        });
        this.setOnMouseDragged(e -> {
            double nx = e.getSceneX() - anclaRatonX;
            double ny = e.getSceneY() - anclaRatonY;
            this.setLayoutX(nx);
            this.setLayoutY(ny);
            entidadLogica.mover(nx, ny);
        });
        this.setOnMouseReleased(e -> {
            if (appPrincipal.getEntidadOrigenConexion() != this) {
                rectangulo.setStroke(Color.web(COLOR_BORDE));
                rectangulo.setStrokeWidth(1.5);
            }
        });
    }


    private void configurarConexion() {
        this.setOnMouseClicked(e -> {
            if (appPrincipal.getEntidadOrigenConexion() != null &&
                    appPrincipal.getEntidadOrigenConexion() != this) {
                appPrincipal.crearRelacionInteractivamente(this);
            }
        });
    }

    public void marcarComoOrigen() {
        rectangulo.setStroke(Color.web(COLOR_BORDE_OK));
        rectangulo.setStrokeWidth(2.5);
    }

    public void desmarcarComoOrigen() {
        rectangulo.setStroke(Color.web(COLOR_BORDE));
        rectangulo.setStrokeWidth(1.5);
    }


    private void configurarMenuContextual() {
        ContextMenu menu = crearMenuContextual();
        this.setOnContextMenuRequested(e ->
                menu.show(this, e.getScreenX(), e.getScreenY())
        );
    }

    private ContextMenu crearMenuContextual() {
        ContextMenu menu = new ContextMenu();

        MenuItem itemRenombrar = new MenuItem("✏  Cambiar nombre");
        itemRenombrar.setOnAction(e -> {
            TextInputDialog dlg = new TextInputDialog(entidadLogica.getNombre());
            estilizarDialogo(dlg, "Renombrar entidad", "Nuevo nombre:");
            dlg.showAndWait().ifPresent(nombre -> {
                if (!nombre.isBlank()) {
                    entidadLogica.setNombre(nombre);
                    textoNombre.setText(nombre);
                }
            });
        });

        MenuItem itemAtributo = new MenuItem("＋  Añadir atributo");
        itemAtributo.setOnAction(e -> mostrarDialogoNuevoAtributo());

        MenuItem itemConectar = new MenuItem("⤳  Conectar con...");
        itemConectar.setOnAction(e -> {
            appPrincipal.setEntidadOrigenConexion(this);
            marcarComoOrigen();
            appPrincipal.setEstado("Selecciona la entidad destino para crear la relación");
        });

        SeparatorMenuItem sep = new SeparatorMenuItem();

        MenuItem itemEliminar = new MenuItem("🗑  Eliminar entidad");
        itemEliminar.setStyle("-fx-text-fill: #C0392B;");
        itemEliminar.setOnAction(e -> appPrincipal.eliminarEntidad(this));

        menu.getItems().addAll(itemRenombrar, itemAtributo, itemConectar, sep, itemEliminar);
        return menu;
    }


    private void mostrarDialogoNuevoAtributo() {
        Dialog<ButtonType> dlg = new Dialog<>();
        dlg.setTitle("Añadir atributo");
        dlg.setHeaderText("Nuevo atributo para: " + entidadLogica.getNombre());
        dlg.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        TextField campoNombre = new TextField();
        campoNombre.setPromptText("nombre_atributo");
        campoNombre.setStyle(HelloApplication.estiloTextField());

        CheckBox checkPK = new CheckBox("Llave primaria (PK)");
        checkPK.setStyle("-fx-font-size: 12px;");

        GridPane grid = new GridPane();
        grid.setHgap(12); grid.setVgap(10);
        grid.setPadding(new Insets(16));
        grid.add(HelloApplication.crearLabel("Nombre:"), 0, 0);
        grid.add(campoNombre, 1, 0);
        grid.add(checkPK, 1, 1);
        dlg.getDialogPane().setContent(grid);

        dlg.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.OK) {
                String nombre = campoNombre.getText().trim();
                if (nombre.isBlank()) nombre = "atributo";
                boolean esPK = checkPK.isSelected();

                Atributo nuevoAtributo = new Atributo(
                        nombre,
                        this.getLayoutX() + ANCHO + 30,
                        this.getLayoutY() - 20,
                        esPK
                );
                entidadLogica.agregarAtributo(nuevoAtributo);
                crearAtributoVisual(nuevoAtributo);
            }
        });
    }

    private void crearAtributoVisual(Atributo atributo) {
        Line lineaConexion = HelloApplication.crearLineaAtributo();
        lineaConexion.startXProperty().bind(this.layoutXProperty().add(CENTRO_X));
        lineaConexion.startYProperty().bind(this.layoutYProperty().add(CENTRO_Y));

        VistaAtributo vistaAttr = new VistaAtributo(atributo, lienzoPrincipal, lineaConexion);
        lineaConexion.endXProperty().bind(vistaAttr.layoutXProperty().add(VistaAtributo.RADIO_X));
        lineaConexion.endYProperty().bind(vistaAttr.layoutYProperty().add(VistaAtributo.RADIO_Y));
        lineaConexion.toBack();

        lienzoPrincipal.getChildren().addAll(lineaConexion, vistaAttr);
    }

    private void estilizarDialogo(Dialog<?> dlg, String titulo, String header) {
        dlg.setTitle(titulo);
        dlg.setHeaderText(header);
        dlg.getDialogPane().setStyle("-fx-font-size: 13px;");
    }

    public Entidad getEntidadLogica() { return entidadLogica; }
}
