package org.example.practica_3.view;

import javafx.scene.control.ContextMenu;
import javafx.scene.control.MenuItem;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.Line;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import org.example.practica_3.model.Atributo;

public class VistaAtributo extends StackPane {

    public static final double RADIO_X = 50;
    public static final double RADIO_Y = 22;

    private static final String COLOR_FONDO     = "#FFFFFF";
    private static final String COLOR_BORDE     = "#C8C6C0";
    private static final String COLOR_TEXTO     = "#2C2C2C";
    private static final String COLOR_PK_FONDO  = "#FFF8E1";
    private static final String COLOR_PK_BORDE  = "#E0A800";

    private final Atributo atributoLogico;
    private double anclaRatonX, anclaRatonY;
    private Text textoNombre;
    private Ellipse elipse;

    public VistaAtributo(Atributo atributoLogico, Pane lienzoPrincipal, Line lineaConexion) {
        this.atributoLogico = atributoLogico;

        elipse = new Ellipse(RADIO_X, RADIO_Y);
        actualizarEstiloVisual();

        textoNombre = new Text(atributoLogico.getNombre());
        textoNombre.setFont(Font.font("System", 11.5));
        textoNombre.setFill(Color.web(COLOR_TEXTO));

        this.getChildren().addAll(elipse, textoNombre);
        this.setLayoutX(atributoLogico.getX());
        this.setLayoutY(atributoLogico.getY());
        this.setCursor(javafx.scene.Cursor.HAND);

        javafx.scene.effect.DropShadow sombra = new javafx.scene.effect.DropShadow();
        sombra.setColor(Color.rgb(0, 0, 0, 0.07));
        sombra.setRadius(5);
        sombra.setOffsetY(1);
        this.setEffect(sombra);

        this.setOnMousePressed(e -> {
            anclaRatonX = e.getSceneX() - this.getLayoutX();
            anclaRatonY = e.getSceneY() - this.getLayoutY();
        });
        this.setOnMouseDragged(e -> {
            double nx = e.getSceneX() - anclaRatonX;
            double ny = e.getSceneY() - anclaRatonY;
            this.setLayoutX(nx);
            this.setLayoutY(ny);
            atributoLogico.mover(nx, ny);
        });

        ContextMenu menu = crearMenuContextual(lienzoPrincipal, lineaConexion);
        this.setOnContextMenuRequested(e ->
                menu.show(this, e.getScreenX(), e.getScreenY())
        );
    }

    public VistaAtributo(Atributo atributoLogico) {
        this(atributoLogico, null, null);
    }

    private ContextMenu crearMenuContextual(Pane lienzo, Line lineaConexion) {
        ContextMenu menu = new ContextMenu();

        MenuItem itemRenombrar = new MenuItem("✏  Cambiar nombre");
        itemRenombrar.setOnAction(e -> {
            TextInputDialog dlg = new TextInputDialog(atributoLogico.getNombre());
            dlg.setTitle("Renombrar atributo");
            dlg.setHeaderText("Nuevo nombre:");
            dlg.showAndWait().ifPresent(nombre -> {
                if (!nombre.isBlank()) {
                    atributoLogico.setNombre(nombre);
                    textoNombre.setText(nombre);
                }
            });
        });

        MenuItem itemPK = new MenuItem(
                atributoLogico.isEsLlavePrimaria() ? "○  Quitar llave primaria" : "🔑  Marcar como PK"
        );
        itemPK.setOnAction(e -> {
            boolean nuevoPK = !atributoLogico.isEsLlavePrimaria();
            atributoLogico.setEsLlavePrimaria(nuevoPK);
            itemPK.setText(nuevoPK ? "○  Quitar llave primaria" : "🔑  Marcar como PK");
            textoNombre.setUnderline(nuevoPK);
            actualizarEstiloVisual();
        });

        SeparatorMenuItem sep = new SeparatorMenuItem();

        MenuItem itemEliminar = new MenuItem("🗑  Eliminar atributo");
        itemEliminar.setStyle("-fx-text-fill: #C0392B;");
        itemEliminar.setOnAction(e -> {
            if (lienzo != null) {
                if (lineaConexion != null) lienzo.getChildren().remove(lineaConexion);
                lienzo.getChildren().remove(this);
            }
        });

        menu.getItems().addAll(itemRenombrar, itemPK, sep, itemEliminar);
        return menu;
    }

    private void actualizarEstiloVisual() {
        if (atributoLogico.isEsLlavePrimaria()) {
            elipse.setFill(Color.web(COLOR_PK_FONDO));
            elipse.setStroke(Color.web(COLOR_PK_BORDE));
            elipse.setStrokeWidth(2);
            if (textoNombre != null) textoNombre.setUnderline(true);
        } else {
            elipse.setFill(Color.web(COLOR_FONDO));
            elipse.setStroke(Color.web(COLOR_BORDE));
            elipse.setStrokeWidth(1.5);
            if (textoNombre != null) textoNombre.setUnderline(false);
        }
    }

    public Atributo getAtributoLogico() { return atributoLogico; }
}
