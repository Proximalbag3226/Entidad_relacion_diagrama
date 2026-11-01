# Editor ER — Diagramador Entidad–Relación

Aplicación de escritorio en **JavaFX** para diseñar diagramas Entidad–Relación de forma visual (entidades, atributos, relaciones y cardinalidades), guardarlos, exportarlos como imagen y generar el script SQL base correspondiente.

![Java](https://img.shields.io/badge/Java-17-orange)
![JavaFX](https://img.shields.io/badge/JavaFX-17-blue)
![Maven](https://img.shields.io/badge/build-Maven-C71A36)

---

## Tabla de contenidos

1. [Características](#características)
2. [Arquitectura](#arquitectura)
3. [Requisitos](#requisitos)
4. [Instalación y ejecución](#instalación-y-ejecución)
5. [Guía de uso](#guía-de-uso)
6. [Formatos de entrada y salida](#formatos-de-entrada-y-salida)
7. [Estructura del repositorio](#estructura-del-repositorio)
8. [Limitaciones y trabajo futuro](#limitaciones-y-trabajo-futuro)
9. [Autor](#autor)

---

## Características

- **Lienzo interactivo** con elementos arrastrables (entidades, atributos y relaciones).
- **Entidades** representadas como rectángulos con cabecera; renombrado y eliminación mediante menú contextual.
- **Atributos** representados como elipses enlazadas a su entidad, con opción de marcarlos como **llave primaria** (se muestran subrayados).
- **Relaciones** representadas como rombos conectados a dos entidades, con cardinalidad `1:1`, `1:N` o `N:M`.
- **Persistencia** de proyectos en archivos `.der`.
- **Exportación a PNG** del lienzo completo.
- **Exportación a SQL** (`CREATE TABLE`) a partir del diagrama, incluyendo tablas intermedias para relaciones `N:M`.

## Arquitectura

La aplicación separa el **modelo lógico** del diagrama de su **representación gráfica**, siguiendo una organización tipo MVC:

| Capa | Paquete | Responsabilidad |
|------|---------|-----------------|
| Modelo | `org.example.practica_3.model` | Estructuras del diagrama, persistencia y generación de SQL |
| Vista | `org.example.practica_3.view` | Nodos JavaFX que dibujan y animan cada elemento (arrastre, menús contextuales) |
| Aplicación | `org.example.practica_3` | Ventana principal, barra de herramientas, diálogos y flujo de archivos |

```mermaid
classDiagram
    class Arrastrable {
        <<interface>>
        +mover(x, y)
    }
    class ElementoGrafico {
        <<abstract>>
        #String nombre
        #double x
        #double y
    }
    class Entidad {
        -List~Atributo~ atributos
        +agregarAtributo(Atributo)
        +eliminarAtributo(Atributo)
    }
    class Atributo {
        -boolean esLlavePrimaria
    }
    class Relacion {
        -List~Entidad~ entidadesConectadas
        -String tipoCardinalidad
        +conectarEntidad(Entidad)
    }
    class GestorDiagrama {
        -List~ElementoGrafico~ elementos
        +guardarProyecto(ruta)
        +cargarProyecto(ruta)
        +exportarSQL() String
    }

    Arrastrable <|.. ElementoGrafico
    ElementoGrafico <|-- Entidad
    ElementoGrafico <|-- Atributo
    ElementoGrafico <|-- Relacion
    Entidad "1" o-- "*" Atributo
    Relacion "*" --> "*" Entidad : conecta
    GestorDiagrama "1" o-- "*" ElementoGrafico
```

| Clase | Rol |
|-------|-----|
| `ElementoGrafico` | Clase base serializable con nombre y posición; implementa `Arrastrable` |
| `Entidad`, `Atributo`, `Relacion` | Elementos del modelo ER |
| `GestorDiagrama` | Agregado raíz: gestiona los elementos, la serialización y la exportación SQL; al eliminar una entidad elimina también las relaciones que la referencian |
| `VistaEntidad`, `VistaAtributo`, `VistaRelacion` | Representación gráfica de cada elemento, con enlaces entre nodos mediante *bindings* de JavaFX para que las conexiones sigan a los elementos al arrastrarlos |
| `HelloApplication` | Punto de entrada JavaFX (`Application`): construye la interfaz y orquesta las operaciones |
| `Launcher` | Clase de arranque auxiliar que invoca `Application.launch`, útil para ejecutar fuera del sistema de módulos |

## Requisitos

- **JDK 17** o superior.
- **Maven** (no es necesario instalarlo: el repositorio incluye *Maven Wrapper*).
- Conexión a Internet en la primera ejecución para descargar las dependencias.

Dependencias principales (gestionadas por Maven):

| Dependencia | Versión | Uso |
|-------------|---------|-----|
| `javafx-controls` | 17.0.14 | Controles de la interfaz |
| `javafx-fxml` | 17.0.14 | Soporte FXML |
| `javafx-swing` | 17.0.2 | Conversión de imágenes para la exportación PNG |
| `controlsfx` | 11.2.1 | Controles adicionales |
| `bootstrapfx-core` | 0.4.0 | Estilos |
| `junit-jupiter` | 5.12.1 | Pruebas (ámbito `test`) |

## Instalación y ejecución

El código del proyecto se encuentra en la carpeta `Practica_3/`.

```bash
git clone https://github.com/Proximalbag3226/Entidad_relacion_diagrama.git
cd Entidad_relacion_diagrama/Practica_3
```

**Linux / macOS**

```bash
./mvnw clean javafx:run
```

**Windows**

```powershell
.\mvnw.cmd clean javafx:run
```

También puede abrirse la carpeta `Practica_3` como proyecto Maven en IntelliJ IDEA y ejecutar `HelloApplication` (o `Launcher`).

## Guía de uso

1. **Crear una entidad:** botón **＋ Nueva entidad**. Las entidades nuevas se ubican automáticamente en una cuadrícula y pueden reposicionarse arrastrándolas.
2. **Editar una entidad:** clic derecho sobre ella para **Cambiar nombre**, **Añadir atributo**, **Conectar con…** o **Eliminar entidad**.
3. **Marcar llaves primarias:** clic derecho sobre un atributo y elegir **Marcar como PK**; el nombre del atributo se subraya.
4. **Crear una relación:** en una entidad, **Conectar con…** y seleccionar la entidad destino. Se solicita el nombre de la relación y su cardinalidad (`1:1`, `1:N`, `N:M`).
5. **Guardar y abrir:** botones **Guardar** y **Abrir** (formato `.der`).
6. **Exportar:** **Exportar PNG** para la imagen del diagrama y **Exportar SQL** para el script de base de datos.

## Formatos de entrada y salida

| Formato | Extensión | Descripción |
|---------|-----------|-------------|
| Proyecto | `.der` | Lista de elementos del diagrama serializada con la serialización estándar de Java |
| Imagen | `.png` | Captura (*snapshot*) del lienzo |
| Script SQL | `.sql` | Sentencias `CREATE TABLE` generadas a partir del diagrama |

### Reglas de generación SQL

- Cada entidad produce una tabla; cada atributo, una columna `VARCHAR(255)`, con `PRIMARY KEY` si está marcado como llave primaria.
- Una entidad sin atributos produce una tabla con la columna `id INT PRIMARY KEY`.
- Cada relación `N:M` entre dos entidades produce una **tabla intermedia** con `id_<entidad1>` e `id_<entidad2>` como llave primaria compuesta.

Ejemplo de salida para las entidades `Cliente` y `Producto` unidas por una relación `N:M` llamada `Compra`:

```sql
-- Generado automáticamente por Editor ER

CREATE TABLE Cliente (
    id VARCHAR(255) PRIMARY KEY,
    nombre VARCHAR(255)
);

CREATE TABLE Producto (
    id VARCHAR(255) PRIMARY KEY,
    descripcion VARCHAR(255)
);

-- Tabla intermedia para relación N:M
CREATE TABLE Compra (
    id_cliente INT,
    id_producto INT,
    PRIMARY KEY (id_cliente, id_producto)
);
```

## Estructura del repositorio

```text
Entidad_relacion_diagrama/
└── Practica_3/
    ├── pom.xml
    ├── mvnw / mvnw.cmd                       # Maven Wrapper
    └── src/main/
        ├── java/
        │   ├── module-info.java
        │   └── org/example/practica_3/
        │       ├── HelloApplication.java     # Ventana principal y flujo de la aplicación
        │       ├── Launcher.java
        │       ├── model/                    # Entidad, Atributo, Relacion, GestorDiagrama, ...
        │       └── view/                     # VistaEntidad, VistaAtributo, VistaRelacion
        └── resources/org/example/practica_3/
```

## Limitaciones y trabajo futuro

- Las relaciones `1:1` y `1:N` no generan claves foráneas en el SQL exportado; solo `N:M` produce una tabla adicional.
- Todos los atributos se exportan como `VARCHAR(255)` y los nombres se emiten sin escapar; no hay selección de tipos de dato.
- Las relaciones creadas desde la interfaz son binarias (dos entidades).
- El formato `.der` usa serialización nativa de Java: **abre únicamente archivos de origen confiable** y considera migrar a un formato abierto (JSON) para mayor portabilidad entre versiones.
- No hay pruebas automatizadas; `GestorDiagrama` (modelo y exportación SQL) es el candidato principal para pruebas unitarias con JUnit.
- Líneas de mejora: deshacer/rehacer, tipos de dato por atributo, generación de claves foráneas, notación Crow's Foot y exportación a otros formatos (SVG, PDF).

## Autor

**Proximalbag3226** · [github.com/Proximalbag3226](https://github.com/Proximalbag3226)
