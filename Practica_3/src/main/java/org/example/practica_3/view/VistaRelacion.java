package org.example.practica_3.view;

import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.MenuItem;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Polygon;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import org.example.practica_3.HelloApplication;
import org.example.practica_3.model.Relacion;

import java.util.List;

public class VistaRelacion extends StackPane {

    private static final double ANCHO    = 110;
    private static final double ALTO     =  58;
    private static final double CENTRO_X = ANCHO / 2;
    private static final double CENTRO_Y = ALTO  / 2;

    private static final String COLOR_FONDO   = "#F0EFED";
    private static final String COLOR_BORDE   = "#9E9E9E";
    private static final String COLOR_TEXTO   = "#212121";
    private static final String COLOR_CARD    = "#757575";

    private final Relacion relacionLogica;
    private double anclaRatonX, anclaRatonY;
    private Text textoNombre;
    private Text textoCardinalidad;
    private List<javafx.scene.shape.Line> lineasConexion;

    public VistaRelacion(Relacion relacionLogica) {
        this.relacionLogica = relacionLogica;

        Polygon rombo = new Polygon(
                CENTRO_X, 2.0,
                ANCHO - 2, CENTRO_Y,
                CENTRO_X, ALTO - 2,
                2.0, CENTRO_Y
        );
        rombo.setFill(Color.web(COLOR_FONDO));
        rombo.setStroke(Color.web(COLOR_BORDE));
        rombo.setStrokeWidth(1.5);

        textoNombre = new Text(relacionLogica.getNombre());
        textoNombre.setFont(Font.font("System", javafx.scene.text.FontWeight.SEMI_BOLD, 11.5));
        textoNombre.setFill(Color.web(COLOR_TEXTO));
        textoNombre.setTextAlignment(TextAlignment.CENTER);
        textoNombre.setTranslateY(-7);

        textoCardinalidad = new Text(relacionLogica.getTipoCardinalidad());
        textoCardinalidad.setFont(Font.font("System", 10));
        textoCardinalidad.setFill(Color.web(COLOR_CARD));
        textoCardinalidad.setTextAlignment(TextAlignment.CENTER);
        textoCardinalidad.setTranslateY(10);

        this.getChildren().addAll(rombo, textoNombre, textoCardinalidad);
        this.setLayoutX(relacionLogica.getX());
        this.setLayoutY(relacionLogica.getY());
        this.setCursor(javafx.scene.Cursor.HAND);

        javafx.scene.effect.DropShadow sombra = new javafx.scene.effect.DropShadow();
        sombra.setColor(Color.rgb(0, 0, 0, 0.08));
        sombra.setRadius(6);
        sombra.setOffsetY(2);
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
            relacionLogica.mover(nx, ny);
        });

        ContextMenu menu = crearMenuContextual();
        this.setOnContextMenuRequested(e ->
                menu.show(this, e.getScreenX(), e.getScreenY())
        );
    }

    private ContextMenu crearMenuContextual() {
        ContextMenu menu = new ContextMenu();

        MenuItem itemRenombrar = new MenuItem("✏  Cambiar nombre");
        itemRenombrar.setOnAction(e -> {
            TextInputDialog dlg = new TextInputDialog(relacionLogica.getNombre());
            dlg.setTitle("Renombrar relación");
            dlg.setHeaderText("Nuevo nombre:");
            dlg.showAndWait().ifPresent(nombre -> {
                if (!nombre.isBlank()) {
                    relacionLogica.setNombre(nombre);
                    textoNombre.setText(nombre);
                }
            });
        });

        MenuItem itemCardinalidad = new MenuItem("⇄  Cambiar cardinalidad");
        itemCardinalidad.setOnAction(e -> {
            ChoiceDialog<String> dlg = new ChoiceDialog<>(
                    relacionLogica.getTipoCardinalidad(),
                    Relacion.CARDINALIDADES
            );
            dlg.setTitle("Cardinalidad");
            dlg.setHeaderText("Tipo de cardinalidad:");
            dlg.showAndWait().ifPresent(card -> {
                relacionLogica.setTipoCardinalidad(card);
                textoCardinalidad.setText(card);
            });
        });

        SeparatorMenuItem sep = new SeparatorMenuItem();

        MenuItem itemEliminar = new MenuItem("🗑  Eliminar relación");
        itemEliminar.setStyle("-fx-text-fill: #C0392B;");
        itemEliminar.setOnAction(e -> {
            Pane lienzo = (Pane) this.getParent();
            if (lienzo != null) {
                if (lineasConexion != null) lienzo.getChildren().removeAll(lineasConexion);
                lienzo.getChildren().remove(this);
            }
        });

        menu.getItems().addAll(itemRenombrar, itemCardinalidad, sep, itemEliminar);
        return menu;
    }

    public void setLineasConexion(List<javafx.scene.shape.Line> lineas) {
        this.lineasConexion = lineas;
    }

    public double getCentroX()             { return CENTRO_X; }
    public double getCentroY()             { return CENTRO_Y; }
    public Relacion getRelacionLogica()    { return relacionLogica; }
}
