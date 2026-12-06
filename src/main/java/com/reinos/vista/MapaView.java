package com.reinos.vista;

import com.reinos.modelo.jugador.Jugador;
import com.reinos.modelo.mapa.Casilla;
import com.reinos.modelo.mapa.Coordenada;
import com.reinos.modelo.mapa.Mapa;
import com.reinos.modelo.mapa.Terreno;
import com.reinos.modelo.partida.Partida;
import com.reinos.modelo.partida.TamanoCiudad;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import javafx.geometry.Bounds;
import javafx.geometry.Pos;
import javafx.geometry.VPos;
import javafx.scene.Cursor;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;

/**
 * Mapa de casillas hexagonales con su leyenda. Cada casilla es un
 * {@link Polygon} que se colorea según su país y su terreno, y
 * {@link #refrescar} lo redibuja desde el estado de la partida.
 */
public class MapaView extends Pane {

    /** Ancho del mapa, en píxeles. */
    public static final double ANCHO = 860;

    /** Alto del mapa, en píxeles. */
    public static final double ALTO = 690;

    /** Distancia del centro de una casilla a cada vértice. */
    private static final double LADO = 38;

    /** Espacio entre el borde del mapa y las casillas del borde. */
    private static final double MARGEN = 12;

    /** Grosor del borde de las casillas que se pueden atacar o están elegidas. */
    private static final double BORDE_RESALTADO = 4;

    /** Hexágono de cada casilla. */
    private final Map<Casilla, Polygon> hexagonos = new HashMap<>();

    /** Número de Defensa de cada casilla, visible solo si se puede atacar. */
    private final Map<Casilla, Text> defensas = new HashMap<>();

    /** Ondas de las casillas de agua. */
    private final Map<Casilla, Text> ondas = new HashMap<>();

    /** Dibujos de las sedes, que se rehacen en cada {@link #refrescar}. */
    private final Group sedes = new Group();

    /**
     * Crea el mapa con todas las casillas.
     *
     * @param mapa mapa de la partida
     * @param alElegir acción que se ejecuta al hacer clic en una casilla
     */
    public MapaView(Mapa mapa, Consumer<Casilla> alElegir) {
        getStyleClass().add("mapa");
        setPrefSize(ANCHO, ALTO);
        setMinSize(ANCHO, ALTO);
        setMaxSize(ANCHO, ALTO);

        // Casillas, números y ondas; el grupo se centra dentro del mapa.
        Group casillas = new Group();
        for (Casilla casilla : mapa.getCasillas()) {
            double[] centro = centro(casilla.getCoordenada());
            Polygon hexagono = crearHexagono(centro[0], centro[1]);
            hexagono.setOnMouseClicked(e -> alElegir.accept(casilla));
            hexagonos.put(casilla, hexagono);
            casillas.getChildren().add(hexagono);

            boolean agua = casilla.getTerreno() == Terreno.AGUA;
            Text defensa = texto(String.valueOf(casilla.getDefensa()), 20, Estilo.OSCURO);
            ubicar(defensa, centro[0], centro[1] - (agua ? 9 : 0));
            defensas.put(casilla, defensa);
            casillas.getChildren().add(defensa);
            if (agua) {
                Text onda = texto("~", 26, Color.web("#ffffffaa"));
                ondas.put(casilla, onda);
                casillas.getChildren().add(onda);
            }
        }
        casillas.getChildren().add(sedes);
        Bounds limites = casillas.getLayoutBounds();
        casillas.setLayoutX((ANCHO - limites.getWidth()) / 2 - limites.getMinX());
        casillas.setLayoutY((ALTO - limites.getHeight()) / 2 - limites.getMinY());
        getChildren().addAll(casillas, crearLeyenda(), crearMeta());
    }

    /**
     * Redibuja colores, bordes, números y sedes desde el estado de la partida.
     *
     * @param partida partida en curso
     * @param atacables casillas que el jugador actual puede elegir; vacía si no puede elegir
     * @param elegida casilla resaltada en dorado, o {@code null}
     */
    public void refrescar(Partida partida, List<Casilla> atacables, Casilla elegida) {
        for (Map.Entry<Casilla, Polygon> entrada : hexagonos.entrySet()) {
            Casilla casilla = entrada.getKey();
            Polygon hexagono = entrada.getValue();
            boolean agua = casilla.getTerreno() == Terreno.AGUA;
            Color relleno = agua ? Estilo.colorAgua(casilla.getPais()) : Estilo.colorTierra(casilla.getPais());
            boolean atacable = atacables.contains(casilla);
            hexagono.setFill(relleno);
            hexagono.setCursor(atacable ? Cursor.HAND : Cursor.DEFAULT);
            if (casilla.equals(elegida)) {
                hexagono.setStroke(Estilo.BORDE_ELEGIDA);
                hexagono.setStrokeWidth(BORDE_RESALTADO);
            } else if (atacable) {
                hexagono.setStroke(Estilo.BORDE_ATACABLE);
                hexagono.setStrokeWidth(BORDE_RESALTADO);
            } else {
                hexagono.setStroke(relleno.darker());
                hexagono.setStrokeWidth(1.5);
            }
            // Los bordes resaltados se dibujan encima de los vecinos.
            if (atacable || casilla.equals(elegida)) {
                hexagono.toFront();
            }

            boolean mostrarDefensa = (atacable || casilla.equals(elegida)) && !casilla.esSede();
            defensas.get(casilla).setVisible(mostrarDefensa);
            defensas.get(casilla).toFront();
            Text onda = ondas.get(casilla);
            if (onda != null) {
                double[] centro = centro(casilla.getCoordenada());
                ubicar(onda, centro[0], centro[1] + (mostrarDefensa ? 12 : 0));
                onda.toFront();
            }
        }
        dibujarSedes(partida, atacables, elegida);
        sedes.toFront();
    }

    /**
     * Dibuja en cada sede casas según su tamaño, el nombre de su jugador y, si
     * se puede atacar, su Defensa.
     *
     * @param partida partida en curso
     * @param atacables casillas que el jugador actual puede elegir
     * @param elegida casilla elegida, o {@code null}
     */
    private void dibujarSedes(Partida partida, List<Casilla> atacables, Casilla elegida) {
        sedes.getChildren().clear();
        for (Jugador jugador : partida.getJugadores()) {
            Casilla sede = jugador.getSede();
            Polygon hexagono = hexagonos.get(sede);
            if (!atacables.contains(sede) && !sede.equals(elegida)) {
                hexagono.setStroke(Estilo.OSCURO);
                hexagono.setStrokeWidth(BORDE_RESALTADO);
                hexagono.toFront();
            }
            double[] centro = centro(sede.getCoordenada());
            int casas = TamanoCiudad.desde(partida.casillasDe(jugador).size()).ordinal() + 1;
            double anchoCasas = casas * 12 - 2;
            for (int i = 0; i < casas; i++) {
                sedes.getChildren().add(crearCasa(centro[0] - anchoCasas / 2 + i * 12, centro[1] - 2));
            }
            Label nombre = new Label(jugador.getNombre());
            nombre.setStyle("-fx-background-color: #13283f; -fx-text-fill: white; -fx-font-size: 11px;"
                    + " -fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 1 6 1 6;");
            HBox caja = new HBox(nombre);
            caja.setAlignment(Pos.CENTER);
            caja.setPrefWidth(LADO * 2);
            caja.setLayoutX(centro[0] - LADO);
            caja.setLayoutY(centro[1] + 6);
            caja.setMouseTransparent(true);
            sedes.getChildren().add(caja);
            if (atacables.contains(sede) || sede.equals(elegida)) {
                Text defensa = texto(String.valueOf(sede.getDefensa()), 15, Estilo.OSCURO);
                ubicar(defensa, centro[0], centro[1] - 24);
                sedes.getChildren().add(defensa);
            }
        }
    }

    /**
     * Crea una casa de la sede: una pared y un techo.
     *
     * @param x borde izquierdo de la casa
     * @param y base del techo
     * @return casa dibujada
     */
    private static Group crearCasa(double x, double y) {
        Rectangle pared = new Rectangle(x, y, 10, 9);
        pared.setFill(Color.web("#fff4e0"));
        pared.setStroke(Estilo.OSCURO);
        Polygon techo = new Polygon(x - 1, y, x + 5, y - 7, x + 11, y);
        techo.setFill(Color.web("#d9573b"));
        techo.setStroke(Estilo.OSCURO);
        Group casa = new Group(pared, techo);
        casa.setMouseTransparent(true);
        return casa;
    }

    /**
     * Crea la leyenda de la esquina inferior izquierda.
     *
     * @return leyenda
     */
    private VBox crearLeyenda() {
        VBox leyenda = new VBox(6,
                filaLeyenda(cuadro(Color.TRANSPARENT, Estilo.BORDE_ATACABLE), "Puedes atacar"),
                filaLeyenda(cuadro(Color.TRANSPARENT, Estilo.BORDE_ELEGIDA), "Casilla elegida"),
                filaLeyenda(cuadro(Color.web("#287a41"), Color.web("#287a41")), "Agua"),
                filaLeyenda(new Label("1-4"), "Aciertos necesarios"));
        leyenda.getStyleClass().add("recuadro-oscuro");
        leyenda.setLayoutX(14);
        leyenda.setLayoutY(ALTO - 140);
        return leyenda;
    }

    /**
     * Crea el recuadro de la esquina inferior derecha con la meta del juego.
     *
     * @return recuadro con la meta
     */
    private VBox crearMeta() {
        VBox meta = new VBox(new Label("Conquista una sede rival\npara ganar la partida."));
        meta.getStyleClass().add("recuadro-oscuro");
        meta.setLayoutX(ANCHO - 230);
        meta.setLayoutY(ALTO - 76);
        return meta;
    }

    /**
     * Crea una fila de la leyenda.
     *
     * @param simbolo símbolo de la fila
     * @param descripcion texto de la fila
     * @return fila de la leyenda
     */
    private static HBox filaLeyenda(Node simbolo, String descripcion) {
        HBox fila = new HBox(10, simbolo, new Label(descripcion));
        fila.setAlignment(Pos.CENTER_LEFT);
        return fila;
    }

    /**
     * Crea el cuadro de color de una fila de la leyenda.
     *
     * @param relleno color de relleno
     * @param borde color del borde
     * @return cuadro
     */
    private static Rectangle cuadro(Color relleno, Color borde) {
        Rectangle cuadro = new Rectangle(14, 14, relleno);
        cuadro.setStroke(borde);
        cuadro.setStrokeWidth(2.5);
        cuadro.setArcWidth(4);
        cuadro.setArcHeight(4);
        return cuadro;
    }

    /**
     * Calcula el centro de una casilla en pantalla, con las fórmulas de la guía técnica.
     *
     * @param coordenada coordenada de la casilla
     * @return posiciones {@code x} e {@code y} del centro
     */
    private static double[] centro(Coordenada coordenada) {
        double x = LADO * Math.sqrt(3) * (coordenada.q() + coordenada.r() / 2.0) + LADO * Math.sqrt(3) / 2 + MARGEN;
        double y = LADO * 1.5 * coordenada.r() + LADO + MARGEN;
        return new double[] {x, y};
    }

    /**
     * Crea un hexágono con un vértice hacia arriba.
     *
     * @param centroX posición horizontal del centro
     * @param centroY posición vertical del centro
     * @return hexágono
     */
    private static Polygon crearHexagono(double centroX, double centroY) {
        Polygon hexagono = new Polygon();
        for (int i = 0; i < 6; i++) {
            double angulo = Math.toRadians(60 * i + 30);
            hexagono.getPoints().addAll(
                    centroX + LADO * Math.cos(angulo),
                    centroY + LADO * Math.sin(angulo));
        }
        return hexagono;
    }

    /**
     * Crea un texto en negrita que no recibe clics, para que el clic llegue a la casilla.
     *
     * @param contenido texto
     * @param tamano tamaño de la letra
     * @param color color de la letra
     * @return texto
     */
    private static Text texto(String contenido, double tamano, Color color) {
        Text texto = new Text(contenido);
        texto.setFont(Font.font(null, FontWeight.BOLD, tamano));
        texto.setFill(color);
        texto.setTextOrigin(VPos.CENTER);
        texto.setMouseTransparent(true);
        return texto;
    }

    /**
     * Centra un texto en un punto.
     *
     * @param texto texto que se mueve
     * @param x posición horizontal del centro
     * @param y posición vertical del centro
     */
    private static void ubicar(Text texto, double x, double y) {
        texto.setX(x - texto.getLayoutBounds().getWidth() / 2);
        texto.setY(y);
    }
}
