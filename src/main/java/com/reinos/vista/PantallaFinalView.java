package com.reinos.vista;

import com.reinos.modelo.jugador.Jugador;
import com.reinos.modelo.partida.Partida;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;

/**
 * Pantalla final: muestra el ganador y las casillas de cada jugador, y permite
 * volver a la configuración para jugar otra partida.
 */
public class PantallaFinalView extends VBox {

    /**
     * Crea la pantalla final de una partida terminada.
     *
     * @param app aplicación, para volver a la configuración
     * @param partida partida en estado {@code FINALIZADA}
     */
    public PantallaFinalView(JuegoApp app, Partida partida) {
        setAlignment(Pos.CENTER);
        setSpacing(28);

        Label titulo = new Label("Reinos del Saber");
        titulo.getStyleClass().add("titulo");

        Jugador ganador = partida.getGanador();
        Label resultado = new Label("¡Ganó " + ganador.getNombre() + "!");
        resultado.getStyleClass().add("enunciado");
        Label detalle = new Label("Conquistó la sede de " + perdedor(partida).getNombre()
                + " en la ronda " + partida.getRonda() + ".");
        detalle.getStyleClass().add("secundario");

        GridPane tabla = new GridPane();
        tabla.setHgap(14);
        tabla.setVgap(8);
        tabla.addRow(0, new Label(""), negrita("Jugador"), negrita("País"), negrita("Casillas"));
        int fila = 1;
        for (Jugador jugador : partida.getJugadores()) {
            Rectangle color = new Rectangle(14, 14, Estilo.colorTierra(jugador.getPais()));
            tabla.addRow(fila++, color, new Label(jugador.getNombre()),
                    new Label(Estilo.nombre(jugador.getPais())),
                    new Label(String.valueOf(partida.casillasDe(jugador).size())));
        }

        Button otra = new Button("Jugar otra partida");
        otra.getStyleClass().add("boton-principal");
        otra.setPrefSize(260, 52);
        otra.setDefaultButton(true);
        otra.setOnAction(e -> app.volverAConfiguracion());

        VBox tarjeta = new VBox(18, resultado, detalle, tabla, otra);
        tarjeta.getStyleClass().add("tarjeta");
        tarjeta.setAlignment(Pos.CENTER_LEFT);
        tarjeta.setMaxWidth(560);
        tarjeta.setPadding(new Insets(28));
        getChildren().addAll(titulo, tarjeta);
    }

    /**
     * Busca al jugador cuya sede fue conquistada.
     *
     * @param partida partida terminada
     * @return jugador que perdió su sede
     */
    private static Jugador perdedor(Partida partida) {
        for (Jugador jugador : partida.getJugadores()) {
            if (jugador.getSede().getPais() != jugador.getPais()) {
                return jugador;
            }
        }
        throw new IllegalStateException("Ninguna sede fue conquistada");
    }

    /**
     * Crea un texto en negrita para el encabezado de la tabla.
     *
     * @param contenido texto
     * @return texto en negrita
     */
    private static Label negrita(String contenido) {
        Label texto = new Label(contenido);
        texto.setStyle("-fx-font-weight: bold;");
        return texto;
    }
}
