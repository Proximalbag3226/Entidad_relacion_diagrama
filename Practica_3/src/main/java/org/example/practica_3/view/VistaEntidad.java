package org.example.practica_3.view;

import javafx.scene.control.ContextMenu;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import org.example.practica_3.HelloApplication;
import org.example.practica_3.model.Atributo;
import org.example.practica_3.model.Entidad;

import java.util.Optional;

public class VistaEntidad extends StackPane {

    private Entidad entidadLogica;
    private Pane lienzoPrincipal;
    private HelloApplication appPrincipal;
    private Text textoNombre;
    private double anclaRatonX, anclaRatonY;

    public VistaEntidad(Entidad entidadLogica, Pane lienzoPrincipal, HelloApplication appPrincipal) {
        this.entidadLogica = entidadLogica;
        this.lienzoPrincipal = lienzoPrincipal;
        this.appPrincipal = appPrincipal;

        Rectangle rectangulo = new Rectangle(120, 50);
        rectangulo.setFill(Color.CORNFLOWERBLUE);
        rectangulo.setStroke(Color.BLACK);
        rectangulo.setStrokeWidth(2);
        rectangulo.setArcWidth(10);
        rectangulo.setArcHeight(10);

        textoNombre = new Text(entidadLogica.getNombre());
        this.getChildren().addAll(rectangulo, textoNombre);

        this.setLayoutX(entidadLogica.getX());
        this.setLayoutY(entidadLogica.getY());

        this.setOnMousePressed(evento -> {
            anclaRatonX = evento.getSceneX() - this.getLayoutX();
            anclaRatonY = evento.getSceneY() - this.getLayoutY();
            if (appPrincipal.entidadOrigenConexion != this) {
                rectangulo.setStroke(Color.RED);
            }
        });

        this.setOnMouseDragged(evento -> {
            double nuevaX = evento.getSceneX() - anclaRatonX;
            double nuevaY = evento.getSceneY() - anclaRatonY;
            this.setLayoutX(nuevaX);
            this.setLayoutY(nuevaY);
            this.entidadLogica.mover(nuevaX, nuevaY);
        });

        this.setOnMouseReleased(evento -> {
            if (appPrincipal.entidadOrigenConexion != this) {
                rectangulo.setStroke(Color.BLACK);
            }
        });

        ContextMenu menuContextual = crearMenuContextual();
        this.setOnContextMenuRequested(evento -> {
            menuContextual.show(this, evento.getScreenX(), evento.getScreenY());
        });

        this.setOnMouseClicked(evento -> {
            if (appPrincipal.entidadOrigenConexion != null && appPrincipal.entidadOrigenConexion != this) {
                appPrincipal.crearRelacionInteractivamente(this);
            }
        });
    }

    private ContextMenu crearMenuContextual() {
        ContextMenu menu = new ContextMenu();

        MenuItem itemRenombrar = new MenuItem("Cambiar Nombre");
        itemRenombrar.setOnAction(evento -> {
            TextInputDialog dialog = new TextInputDialog(entidadLogica.getNombre());
            dialog.setTitle("Editar Entidad");
            dialog.setHeaderText("Modificar el nombre de la entidad:");
            Optional<String> resultado = dialog.showAndWait();

            resultado.ifPresent(nuevoNombre -> {
                entidadLogica.setNombre(nuevoNombre);
                textoNombre.setText(nuevoNombre);
            });
        });

        MenuItem itemAtributo = new MenuItem("Añadir Atributo");
        itemAtributo.setOnAction(evento -> crearAtributoVisual());

        MenuItem itemConectar = new MenuItem("Conectar con...");
        itemConectar.setOnAction(evento -> {
            appPrincipal.entidadOrigenConexion = this;
            ((Rectangle) this.getChildren().get(0)).setStroke(Color.GREEN);
        });

        menu.getItems().addAll(itemRenombrar, itemAtributo, itemConectar);
        return menu;
    }

    private void crearAtributoVisual() {
        Atributo nuevoAtributo = new Atributo("nuevo_attr", this.getLayoutX() + 150, this.getLayoutY() - 50, false);
        entidadLogica.agregarAtributo(nuevoAtributo);

        VistaAtributo vistaAttr = new VistaAtributo(nuevoAtributo);

        Line lineaConexion = new Line();

        lineaConexion.startXProperty().bind(this.layoutXProperty().add(60));
        lineaConexion.startYProperty().bind(this.layoutYProperty().add(25));
        lineaConexion.endXProperty().bind(vistaAttr.layoutXProperty().add(50));
        lineaConexion.endYProperty().bind(vistaAttr.layoutYProperty().add(25));

        lineaConexion.toBack();

        lienzoPrincipal.getChildren().addAll(lineaConexion, vistaAttr);
    }

    public Entidad getEntidadLogica() {
        return entidadLogica;
    }
}