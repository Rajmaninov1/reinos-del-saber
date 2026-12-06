package com.reinos.vista;

import com.reinos.modelo.jugador.Jugador;
import com.reinos.modelo.partida.Partida;
import com.reinos.modelo.partida.TamanoCiudad;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;

/**
 * Panel con el jugador que tiene el turno, sus acciones restantes y el
 * crecimiento de cada jugador hacia el siguiente tamaño de sede.
 */
public class PanelEstadoView extends VBox {

    /** Nombre de quien tiene el turno. */
    private final Label turno = new Label();

    /** País de quien tiene el turno, con su color. */
    private final Label pais = new Label();

    /** Tamaño de la sede y casillas de quien tiene el turno. */
    private final Label tamano = new Label();

    /** Círculos de las acciones restantes. */
    private final HBox acciones = new HBox(5);

    /** Tabla con el crecimiento de cada jugador. */
    private final GridPane crecimiento = new GridPane();

    /**
     * Crea el panel vacío; {@link #refrescar} lo llena.
     */
    public PanelEstadoView() {
        setSpacing(14);
        turno.getStyleClass().add("encabezado");
        pais.getStyleClass().add("etiqueta");
        tamano.getStyleClass().add("secundario");
        Region espacio = new Region();
        HBox.setHgrow(espacio, Priority.ALWAYS);
        HBox filaTurno = new HBox(turno, espacio, pais);
        filaTurno.setAlignment(Pos.CENTER_LEFT);
        acciones.setAlignment(Pos.CENTER_LEFT);
        VBox tarjetaTurno = new VBox(6, filaTurno, tamano, acciones);
        tarjetaTurno.getStyleClass().add("tarjeta");

        Label titulo = new Label("Crecimiento");
        titulo.setStyle("-fx-font-size: 17px; -fx-font-weight: bold;");
        crecimiento.setHgap(10);
        crecimiento.setVgap(6);
        VBox tarjetaCrecimiento = new VBox(8, titulo, crecimiento);
        tarjetaCrecimiento.getStyleClass().add("tarjeta");

        getChildren().addAll(tarjetaTurno, tarjetaCrecimiento);
    }

    /**
     * Actualiza el panel con el estado de la partida.
     *
     * @param partida partida en curso
     */
    public void refrescar(Partida partida) {
        Jugador actual = partida.getJugadorActual();
        int casillas = partida.casillasDe(actual).size();
        turno.setText("Turno de " + actual.getNombre());
        pais.setText(Estilo.nombre(actual.getPais()));
        pais.setStyle("-fx-background-color: " + Estilo.css(actual.getPais()) + ";");
        tamano.setText(Estilo.nombre(TamanoCiudad.desde(casillas)) + ", con " + casillas + " casillas");

        acciones.getChildren().setAll(new Label("Acciones restantes:"));
        for (int i = 0; i < partida.getAccionesRestantes(); i++) {
            Circle circulo = new Circle(7, Estilo.colorTierra(actual.getPais()));
            circulo.setStroke(Estilo.OSCURO);
            acciones.getChildren().add(circulo);
        }
        acciones.getChildren().add(new Label(String.valueOf(partida.getAccionesRestantes())));

        crecimiento.getChildren().clear();
        int fila = 0;
        for (Jugador jugador : partida.getJugadores()) {
            int total = partida.casillasDe(jugador).size();
            Rectangle color = new Rectangle(13, 13, Estilo.colorTierra(jugador.getPais()));
            color.setArcWidth(4);
            color.setArcHeight(4);
            Label nombre = new Label(jugador.getNombre());
            nombre.setStyle("-fx-font-weight: bold;");
            Label progreso = new Label(textoCrecimiento(total));
            progreso.getStyleClass().add("secundario");
            Label cantidad = new Label(String.valueOf(total));
            cantidad.setStyle("-fx-font-weight: bold;");
            cantidad.setTextFill(Color.web("#13283f"));
            crecimiento.addRow(fila++, color, nombre, progreso, cantidad);
        }
    }

    /**
     * Describe cuántas casillas le faltan a un jugador para el siguiente tamaño de sede.
     *
     * @param casillas casillas del jugador
     * @return texto como «Aldea: faltan 4 para Pueblo»
     */
    private static String textoCrecimiento(int casillas) {
        TamanoCiudad tamano = TamanoCiudad.desde(casillas);
        TamanoCiudad[] tamanos = TamanoCiudad.values();
        if (tamano.ordinal() == tamanos.length - 1) {
            return Estilo.nombre(tamano) + ": tamaño máximo";
        }
        TamanoCiudad siguiente = tamanos[tamano.ordinal() + 1];
        int faltan = siguiente.getCasillasMinimas() - casillas;
        return Estilo.nombre(tamano) + ": " + (faltan == 1 ? "falta 1" : "faltan " + faltan)
                + " para " + Estilo.nombre(siguiente);
    }
}
