package org.example.practica_3.view;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Ellipse;
import javafx.scene.text.Text;
import org.example.practica_3.model.Atributo;

public class VistaAtributo extends StackPane {

    private Atributo atributoLogico;
    private double anclaRatonX, anclaRatonY;

    public VistaAtributo(Atributo atributoLogico) {
        this.atributoLogico = atributoLogico;

        Ellipse elipse = new Ellipse(50, 25);
        elipse.setFill(Color.LIGHTYELLOW);
        elipse.setStroke(Color.BLACK);

        Text textoNombre = new Text(atributoLogico.getNombre());
        if (atributoLogico.isEsLlavePrimaria()) {
            textoNombre.setUnderline(true);
            elipse.setStrokeWidth(2);
        }

        this.getChildren().addAll(elipse, textoNombre);
        this.setLayoutX(atributoLogico.getX());
        this.setLayoutY(atributoLogico.getY());

        this.setOnMousePressed(evento -> {
            anclaRatonX = evento.getSceneX() - this.getLayoutX();
            anclaRatonY = evento.getSceneY() - this.getLayoutY();
        });

        this.setOnMouseDragged(evento -> {
            double nuevaX = evento.getSceneX() - anclaRatonX;
            double nuevaY = evento.getSceneY() - anclaRatonY;
            this.setLayoutX(nuevaX);
            this.setLayoutY(nuevaY);
            this.atributoLogico.mover(nuevaX, nuevaY);
        });
    }
}