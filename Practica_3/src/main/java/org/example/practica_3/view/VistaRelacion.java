package org.example.practica_3.view;

import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Polygon;
import javafx.scene.text.Text;
import org.example.practica_3.model.Relacion;

public class VistaRelacion extends StackPane {

    private Relacion relacionLogica;
    private double anclaRatonX, anclaRatonY;

    public VistaRelacion(Relacion relacionLogica) {
        this.relacionLogica = relacionLogica;

        Polygon rombo = new Polygon();
        rombo.getPoints().addAll(
                60.0, 0.0,
                120.0, 30.0,
                60.0, 60.0,
                0.0, 30.0
        );
        rombo.setFill(Color.LIGHTGREEN);
        rombo.setStroke(Color.BLACK);
        rombo.setStrokeWidth(2);

        Text textoNombre = new Text(relacionLogica.getNombre());
        this.getChildren().addAll(rombo, textoNombre);

        this.setLayoutX(relacionLogica.getX());
        this.setLayoutY(relacionLogica.getY());

        this.setOnMousePressed(evento -> {
            anclaRatonX = evento.getSceneX() - this.getLayoutX();
            anclaRatonY = evento.getSceneY() - this.getLayoutY();
        });

        this.setOnMouseDragged(evento -> {
            double nuevaX = evento.getSceneX() - anclaRatonX;
            double nuevaY = evento.getSceneY() - anclaRatonY;
            this.setLayoutX(nuevaX);
            this.setLayoutY(nuevaY);
            this.relacionLogica.mover(nuevaX, nuevaY);
        });
    }
}