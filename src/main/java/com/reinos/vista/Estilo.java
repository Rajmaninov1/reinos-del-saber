package com.reinos.vista;

import com.reinos.modelo.jugador.DificultadCPU;
import com.reinos.modelo.mapa.Pais;
import com.reinos.modelo.partida.TamanoCiudad;
import com.reinos.modelo.retos.Nivel;
import javafx.scene.paint.Color;

/**
 * Colores y textos que comparten las pantallas. Reúne en un solo lugar cómo
 * se muestra cada valor del modelo, para que el modelo no conozca JavaFX.
 */
public final class Estilo {

    /** Color del borde de las casillas que se pueden atacar. */
    public static final Color BORDE_ATACABLE = Color.WHITE;

    /** Color del borde de la casilla elegida o atacada por la CPU. */
    public static final Color BORDE_ELEGIDA = Color.web("#ffc83d");

    /** Color oscuro del texto y los bordes de las sedes. */
    public static final Color OSCURO = Color.web("#13283f");

    /** Evita que se creen instancias, porque la clase solo tiene métodos estáticos. */
    private Estilo() { }

    /**
     * Devuelve el color de la tierra de un país.
     *
     * @param pais país
     * @return color de la tierra
     */
    public static Color colorTierra(Pais pais) {
        return switch (pais) {
            case NUMEROS -> Color.web("#f0a232");
            case IDIOMAS -> Color.web("#4db86b");
            case PALABRAS -> Color.web("#a97ee8");
        };
    }

    /**
     * Devuelve el color del agua de un país, un tono oscuro del color de su tierra.
     *
     * @param pais país
     * @return color del agua
     */
    public static Color colorAgua(Pais pais) {
        return switch (pais) {
            case NUMEROS -> Color.web("#b8761a");
            case IDIOMAS -> Color.web("#287a41");
            case PALABRAS -> Color.web("#6e4cb3");
        };
    }

    /**
     * Devuelve el color de un país en formato CSS, para usarlo en etiquetas.
     *
     * @param pais país
     * @return color en formato {@code #rrggbb}
     */
    public static String css(Pais pais) {
        Color color = colorTierra(pais);
        return String.format("#%02x%02x%02x", Math.round(color.getRed() * 255),
                Math.round(color.getGreen() * 255), Math.round(color.getBlue() * 255));
    }

    /**
     * Devuelve el nombre de un país como se muestra en pantalla.
     *
     * @param pais país
     * @return nombre del país
     */
    public static String nombre(Pais pais) {
        return switch (pais) {
            case NUMEROS -> "Números";
            case IDIOMAS -> "Idiomas";
            case PALABRAS -> "Palabras";
        };
    }

    /**
     * Devuelve el nombre de un nivel de preguntas como se muestra en pantalla.
     *
     * @param nivel nivel
     * @return nombre del nivel
     */
    public static String nombre(Nivel nivel) {
        return switch (nivel) {
            case FACIL -> "Fácil";
            case MEDIO -> "Medio";
            case DIFICIL -> "Difícil";
        };
    }

    /**
     * Devuelve el nombre de una dificultad de la CPU como se muestra en pantalla.
     *
     * @param dificultad dificultad
     * @return nombre de la dificultad
     */
    public static String nombre(DificultadCPU dificultad) {
        return switch (dificultad) {
            case FACIL -> "Fácil";
            case MEDIA -> "Media";
            case DIFICIL -> "Difícil";
        };
    }

    /**
     * Devuelve el nombre de un tamaño de sede como se muestra en pantalla.
     *
     * @param tamano tamaño de la sede
     * @return nombre del tamaño
     */
    public static String nombre(TamanoCiudad tamano) {
        return switch (tamano) {
            case ALDEA -> "Aldea";
            case PUEBLO -> "Pueblo";
            case CIUDAD -> "Ciudad";
        };
    }
}
