package com.reinos.vista;

import com.reinos.modelo.jugador.Jugador;
import com.reinos.modelo.mapa.Casilla;
import com.reinos.modelo.mapa.Terreno;
import com.reinos.modelo.partida.SerieRetos;
import com.reinos.modelo.retos.Reto;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

/**
 * Panel lateral del reto. Tiene 5 estados: sin casilla, vista previa, reto,
 * después de fallar y turno de la CPU. Los botones llaman a
 * {@link PartidaController}, que es el único que modifica la partida.
 */
public class PanelRetoView extends VBox {

    /** Segundos finales en que la barra de tiempo se vuelve roja. */
    private static final int SEGUNDOS_FINALES = 5;

    /** Controlador que recibe las acciones del jugador. */
    private final PartidaController controlador;

    /** Barra del tiempo restante del reto actual. */
    private final ProgressBar barraTiempo = new ProgressBar(1);

    /** Segundos restantes del reto actual. */
    private final Label segundos = new Label();

    /**
     * Crea el panel en el estado sin casilla.
     *
     * @param controlador controlador que recibe las acciones del jugador
     */
    public PanelRetoView(PartidaController controlador) {
        this.controlador = controlador;
        getStyleClass().add("tarjeta");
        setSpacing(16);
        barraTiempo.getStyleClass().add("barra-tiempo");
        barraTiempo.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(barraTiempo, Priority.ALWAYS);
        segundos.setStyle("-fx-font-weight: bold;");
        segundos.setMinWidth(40);
    }

    /**
     * Muestra la instrucción de elegir una casilla.
     */
    public void mostrarSinCasilla() {
        Label titulo = texto("Elige una casilla con borde blanco", "encabezado");
        Label detalle = texto("Cada número indica cuántos aciertos seguidos necesitas para conquistarla.",
                "secundario");
        getChildren().setAll(espacio(), titulo, detalle, espacio());
    }

    /**
     * Muestra la vista previa del ataque a la casilla elegida.
     *
     * @param casilla casilla elegida
     * @param segundosPorReto tiempo que tendrá el jugador para cada reto
     */
    public void mostrarVistaPrevia(Casilla casilla, int segundosPorReto) {
        int defensa = casilla.getDefensa();
        Label titulo = texto("Necesitas " + defensa + (defensa == 1 ? " acierto" : " aciertos seguidos"),
                "encabezado");
        Label detalle = texto("Tendrás " + segundosPorReto + " segundos por reto.", "secundario");
        Button cancelar = boton("Cancelar", "boton-secundario");
        cancelar.setOnAction(e -> controlador.cancelar());
        Button comenzar = boton("Comenzar", "boton-principal");
        comenzar.setOnAction(e -> controlador.comenzar());
        HBox botones = new HBox(12, cancelar, comenzar);
        getChildren().setAll(new HBox(etiqueta(casilla)), espacio(), titulo, detalle, espacio(), botones);
        comenzar.requestFocus();
    }

    /**
     * Muestra un reto con sus 4 opciones, el avance de la serie y la barra de tiempo llena.
     *
     * @param serie serie de retos en curso
     * @param reto reto que se debe responder
     * @param segundosTotales tiempo del reto
     */
    public void mostrarReto(SerieRetos serie, Reto reto, int segundosTotales) {
        GridPane opciones = new GridPane();
        opciones.setHgap(10);
        opciones.setVgap(10);
        for (int i = 0; i < Reto.NUMERO_OPCIONES; i++) {
            int indice = i;
            Button opcion = boton((i + 1) + " · " + reto.opciones().get(i), "opcion");
            opcion.setOnAction(e -> controlador.responder(indice));
            opciones.add(opcion, i % 2, i / 2);
        }
        actualizarTiempo(segundosTotales, segundosTotales);
        HBox tiempo = new HBox(10, barraTiempo, segundos);
        tiempo.setAlignment(Pos.CENTER_LEFT);
        getChildren().setAll(cabecera(serie.getCasilla(), avance(serie)),
                texto(reto.enunciado(), "enunciado"), espacio(), tiempo, opciones);
    }

    /**
     * Actualiza la barra de tiempo; se vuelve roja en los últimos 5 segundos.
     *
     * @param restante segundos restantes
     * @param total segundos totales del reto
     */
    public void actualizarTiempo(double restante, int total) {
        barraTiempo.setProgress(Math.max(0, restante / total));
        int entero = (int) Math.ceil(Math.max(0, restante));
        segundos.setText(entero + " s");
        boolean pocoTiempo = restante <= SEGUNDOS_FINALES;
        barraTiempo.getStyleClass().remove("barra-tiempo-final");
        if (pocoTiempo) {
            barraTiempo.getStyleClass().add("barra-tiempo-final");
        }
        segundos.setTextFill(pocoTiempo ? Color.web("#c0392b") : Estilo.OSCURO);
    }

    /**
     * Muestra la respuesta correcta después de un fallo o de agotarse el tiempo.
     *
     * @param casilla casilla que se atacaba
     * @param reto reto fallado
     * @param elegida opción elegida, o -1 si se agotó el tiempo
     */
    public void mostrarFallo(Casilla casilla, Reto reto, int elegida) {
        GridPane opciones = new GridPane();
        opciones.setHgap(10);
        opciones.setVgap(10);
        for (int i = 0; i < Reto.NUMERO_OPCIONES; i++) {
            String texto = (i + 1) + " · " + reto.opciones().get(i);
            String estilo = "opcion-apagada";
            if (i == reto.indiceCorrecto()) {
                texto += ": correcta";
                estilo = "opcion-correcta";
            } else if (i == elegida) {
                texto += ": tu respuesta";
                estilo = "opcion-elegida";
            }
            Button opcion = boton(texto, "opcion");
            opcion.getStyleClass().add(estilo);
            opcion.setMouseTransparent(true);
            opcion.setFocusTraversable(false);
            opciones.add(opcion, i % 2, i / 2);
        }
        Label aviso = texto(elegida < 0 ? "Tiempo agotado" : "Serie terminada", "aviso");
        Button continuar = boton("Continuar", "boton-principal");
        continuar.setMaxWidth(Double.MAX_VALUE);
        continuar.setDefaultButton(true);
        continuar.setOnAction(e -> controlador.continuar());
        getChildren().setAll(cabecera(casilla, aviso), texto(reto.enunciado(), "enunciado"),
                espacio(), opciones, continuar);
        continuar.requestFocus();
    }

    /**
     * Muestra el aviso de que la CPU está atacando.
     *
     * @param cpu jugador de la CPU que tiene el turno
     * @param ultimaAccion resultado de su acción anterior, o {@code null}
     */
    public void mostrarTurnoCPU(Jugador cpu, String ultimaAccion) {
        Label pais = new Label(Estilo.nombre(cpu.getPais()));
        pais.getStyleClass().add("etiqueta");
        pais.setStyle("-fx-background-color: " + Estilo.css(cpu.getPais()) + ";");
        Label titulo = texto(cpu.getNombre() + " ataca…", "encabezado");
        Label detalle = texto(ultimaAccion == null
                ? "La casilla atacada se resalta en el mapa durante 1,2 segundos."
                : ultimaAccion, "secundario");
        getChildren().setAll(espacio(), new HBox(pais), titulo, detalle, espacio());
    }

    /**
     * Crea la fila superior del panel: la etiqueta de la casilla y un elemento a la derecha.
     *
     * @param casilla casilla atacada
     * @param derecha elemento de la derecha
     * @return fila superior
     */
    private static HBox cabecera(Casilla casilla, Node derecha) {
        Region espacio = new Region();
        HBox.setHgrow(espacio, Priority.ALWAYS);
        HBox fila = new HBox(etiqueta(casilla), espacio, derecha);
        fila.setAlignment(Pos.CENTER_LEFT);
        return fila;
    }

    /**
     * Crea los círculos de aciertos de la serie, rellenos los ya logrados.
     *
     * @param serie serie en curso
     * @return fila con el avance
     */
    private static HBox avance(SerieRetos serie) {
        HBox fila = new HBox(5, new Label("Aciertos:"));
        fila.setAlignment(Pos.CENTER_LEFT);
        for (int i = 0; i < serie.getRequeridos(); i++) {
            Circle circulo = new Circle(7, i < serie.getAciertos() ? Color.web("#2e8b4f") : Color.TRANSPARENT);
            circulo.setStroke(Estilo.OSCURO);
            fila.getChildren().add(circulo);
        }
        return fila;
    }

    /**
     * Crea la etiqueta con el país y el terreno de una casilla, como «Idiomas · Agua».
     *
     * @param casilla casilla atacada
     * @return etiqueta
     */
    private static Label etiqueta(Casilla casilla) {
        String terreno = casilla.esSede() ? "Sede" : casilla.getTerreno() == Terreno.AGUA ? "Agua" : "Tierra";
        Label etiqueta = new Label(Estilo.nombre(casilla.getPais()) + " · " + terreno);
        etiqueta.getStyleClass().add("etiqueta");
        etiqueta.setStyle("-fx-background-color: " + Estilo.css(casilla.getPais()) + ";");
        return etiqueta;
    }

    /**
     * Crea un texto con varias líneas y la clase de estilo indicada.
     *
     * @param contenido texto
     * @param estilo clase de estilo
     * @return texto
     */
    private static Label texto(String contenido, String estilo) {
        Label texto = new Label(contenido);
        texto.getStyleClass().add(estilo);
        texto.setWrapText(true);
        return texto;
    }

    /**
     * Crea un botón de tamaño fijo con la clase de estilo indicada.
     *
     * @param contenido texto del botón
     * @param estilo clase de estilo
     * @return botón
     */
    private static Button boton(String contenido, String estilo) {
        Button boton = new Button(contenido);
        boton.getStyleClass().add(estilo);
        boton.setPrefSize(158, 62);
        return boton;
    }

    /**
     * Crea un espacio que ocupa el alto sobrante del panel.
     *
     * @return espacio flexible
     */
    private static Region espacio() {
        Region espacio = new Region();
        VBox.setVgrow(espacio, Priority.ALWAYS);
        return espacio;
    }
}
