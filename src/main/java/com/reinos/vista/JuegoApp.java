package com.reinos.vista;

import com.reinos.modelo.mapa.CargadorMapa;
import com.reinos.modelo.mapa.Mapa;
import com.reinos.modelo.partida.ConfiguracionPartida;
import com.reinos.modelo.partida.Partida;
import com.reinos.modelo.retos.BancoRetos;
import java.io.InputStream;
import java.net.URL;
import java.util.Objects;
import java.util.random.RandomGenerator;
import javafx.application.Application;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Ventana principal del juego. Usa una sola escena y cambia de pantalla
 * reemplazando su raíz.
 */
public class JuegoApp extends Application {

    /** Ancho de la ventana, en píxeles. */
    public static final int ANCHO = 1280;

    /** Alto de la ventana, en píxeles. */
    public static final int ALTO = 800;

    /** Escena única de la ventana. */
    private Scene escena;

    /**
     * Crea la aplicación; JavaFX la instancia al llamar a
     * {@link Application#launch(Class, String...)}.
     */
    public JuegoApp() {
    }

    /**
     * Muestra la ventana con la pantalla de configuración.
     *
     * @param ventana ventana que entrega JavaFX
     */
    @Override
    public void start(Stage ventana) {
        escena = new Scene(new ConfiguracionView(this), ANCHO, ALTO);
        escena.getStylesheets().add(hojaDeEstilos());
        ventana.setScene(escena);
        ventana.setTitle("Reinos del Saber");
        ventana.setResizable(false);
        ventana.show();
    }

    /**
     * Reemplaza la pantalla visible.
     *
     * @param pantalla nueva raíz de la escena
     */
    public void mostrar(Parent pantalla) {
        escena.setRoot(pantalla);
    }

    /**
     * Crea una partida con la configuración elegida y muestra su pantalla.
     *
     * @param configuracion configuración válida de la partida
     */
    public void iniciarPartida(ConfiguracionPartida configuracion) {
        RandomGenerator random = RandomGenerator.getDefault();
        Mapa mapa = CargadorMapa.cargar(abrir("/mapa.txt"));
        BancoRetos banco = new BancoRetos(random);
        banco.cargar(abrir("/retos/preguntas.csv"));
        Partida partida = new Partida(configuracion, mapa, banco, random);
        partida.iniciar();
        PartidaController controlador = new PartidaController(this, partida);
        mostrar(controlador.getVista());
        controlador.refrescar();
    }

    /**
     * Muestra la pantalla de configuración para empezar otra partida.
     */
    public void volverAConfiguracion() {
        mostrar(new ConfiguracionView(this));
    }

    /**
     * Abre un recurso del proyecto para leerlo.
     *
     * @param ruta ruta del recurso dentro de {@code src/main/resources}
     * @return flujo con el contenido del recurso
     */
    private static InputStream abrir(String ruta) {
        return Objects.requireNonNull(JuegoApp.class.getResourceAsStream(ruta), "Falta el recurso " + ruta);
    }

    /**
     * Busca la hoja de estilos del juego.
     *
     * @return dirección de {@code estilos.css} dentro de {@code src/main/resources}
     */
    private static String hojaDeEstilos() {
        URL estilos = Objects.requireNonNull(JuegoApp.class.getResource("/estilos.css"), "Falta el recurso /estilos.css");
        return estilos.toExternalForm();
    }
}
