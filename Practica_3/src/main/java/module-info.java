module org.example.practica_3 {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.swing;
    requires java.desktop;

    requires org.controlsfx.controls;
    requires org.kordamp.bootstrapfx.core;
    requires javafx.graphics;
    requires jdk.compiler;

    opens org.example.practica_3 to javafx.fxml;
    exports org.example.practica_3;
}