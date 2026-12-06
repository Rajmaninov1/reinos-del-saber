package com.reinos.vista;

import com.reinos.modelo.jugador.Jugador;
import com.reinos.modelo.jugador.JugadorHumano;
import com.reinos.modelo.mapa.Casilla;
import com.reinos.modelo.partida.EstadoPartida;
import com.reinos.modelo.partida.Partida;
import com.reinos.modelo.retos.Nivel;
import com.reinos.modelo.retos.Reto;
import java.util.List;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.PauseTransition;
import javafx.animation.Timeline;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

/**
 * Conecta la pantalla de partida con {@link Partida}. Es la única clase de la
 * interfaz que llama a los métodos que modifican la partida; después de cada
 * llamada ejecuta {@link #refrescar()}, que redibuja todo desde el modelo.
 */
public class PartidaController {

    /** Pausa entre el aviso del turno de la CPU y su acción. */
    private static final Duration PAUSA_ANTES_CPU = Duration.millis(600);

    /** Tiempo que la casilla atacada por la CPU queda resaltada. */
    private static final Duration PAUSA_DESPUES_CPU = Duration.millis(1200);

    /** Tiempo inicial de cada reto en que se ignoran las respuestas, contra el doble clic. */
    private static final long BLOQUEO_RESPUESTA_NANOS = 300_000_000L;

    /** Aplicación, para mostrar la pantalla final. */
    private final JuegoApp app;

    /** Partida en curso. */
    private final Partida partida;

    /** Raíz de la pantalla de partida. */
    private final BorderPane raiz = new BorderPane();

    /** Ronda actual, en la esquina superior derecha. */
    private final Label ronda = new Label();

    /** Mapa de casillas. */
    private final MapaView mapa;

    /** Panel del turno y del crecimiento. */
    private final PanelEstadoView panelEstado = new PanelEstadoView();

    /** Panel lateral del reto. */
    private final PanelRetoView panelReto;

    /** Atiende las teclas 1 a 4 en toda la ventana. */
    private final EventHandler<KeyEvent> teclas = this::teclaPulsada;

    /** Temporizador del reto actual; se reinicia con cada reto. */
    private final Timeline reloj = new Timeline();

    /** Casilla elegida en la vista previa, o {@code null}. */
    private Casilla elegida;

    /** Si el panel muestra un fallo y espera a que se pulse Continuar. */
    private boolean esperandoContinuar;

    /** Si hay una acción de la CPU en curso, con sus pausas. */
    private boolean cpuEnCurso;

    /** Momento en que se mostró el reto actual, según {@link System#nanoTime()}. */
    private long inicioReto;

    /** Segundos que tiene el reto actual. */
    private int segundosReto;

    /**
     * Crea la pantalla de partida.
     *
     * @param app aplicación que muestra la pantalla final
     * @param partida partida ya iniciada
     */
    public PartidaController(JuegoApp app, Partida partida) {
        this.app = app;
        this.partida = partida;
        this.mapa = new MapaView(partida.getMapa(), this::elegirCasilla);
        this.panelReto = new PanelRetoView(this);

        Label titulo = new Label("Reinos del Saber");
        titulo.getStyleClass().add("titulo");
        ronda.getStyleClass().add("ronda");
        Region espacio = new Region();
        HBox.setHgrow(espacio, Priority.ALWAYS);
        HBox arriba = new HBox(titulo, espacio, ronda);
        arriba.setAlignment(Pos.CENTER_LEFT);
        arriba.setPadding(new Insets(0, 0, 12, 0));

        VBox derecha = new VBox(14, panelEstado, panelReto);
        derecha.setPrefWidth(365);
        derecha.setMinWidth(365);
        VBox.setVgrow(panelReto, Priority.ALWAYS);
        BorderPane.setMargin(derecha, new Insets(0, 0, 0, 14));

        raiz.setTop(arriba);
        raiz.setCenter(mapa);
        raiz.setRight(derecha);
        raiz.setPadding(new Insets(14, 20, 20, 20));

        reloj.getKeyFrames().add(new KeyFrame(Duration.millis(100), e -> avanzarReloj()));
        reloj.setCycleCount(Animation.INDEFINITE);

        raiz.sceneProperty().addListener((obs, anterior, nueva) -> {
            if (anterior != null) {
                anterior.removeEventFilter(KeyEvent.KEY_PRESSED, teclas);
            }
            if (nueva != null) {
                nueva.addEventFilter(KeyEvent.KEY_PRESSED, teclas);
            }
        });
    }

    /**
     * Devuelve la raíz de la pantalla de partida.
     *
     * @return pantalla de partida
     */
    public Parent getVista() {
        return raiz;
    }

    /**
     * Redibuja la pantalla desde el estado de la partida y, si es el turno de
     * la CPU, agenda su acción.
     */
    public void refrescar() {
        if (partida.getEstado() == EstadoPartida.FINALIZADA) {
            reloj.stop();
            app.mostrar(new PantallaFinalView(app, partida));
            return;
        }
        ronda.setText("Ronda " + partida.getRonda());
        panelEstado.refrescar(partida);
        switch (partida.getEstado()) {
            case ELIGIENDO_CASILLA -> {
                mapa.refrescar(partida, partida.casillasAtacables(), elegida);
                if (elegida == null) {
                    panelReto.mostrarSinCasilla();
                } else {
                    panelReto.mostrarVistaPrevia(elegida, nivelActual().getSegundos());
                }
            }
            case RESPONDIENDO_RETO -> {
                mapa.refrescar(partida, List.of(), partida.getSerie().getCasilla());
                segundosReto = nivelActual().getSegundos();
                panelReto.mostrarReto(partida.getSerie(), partida.getRetoActual(), segundosReto);
                inicioReto = System.nanoTime();
                reloj.playFromStart();
            }
            case TURNO_CPU -> {
                mapa.refrescar(partida, List.of(), null);
                panelReto.mostrarTurnoCPU(partida.getJugadorActual(), null);
                agendarCPU();
            }
            default -> throw new IllegalStateException("Estado inesperado: " + partida.getEstado());
        }
    }

    /**
     * Atiende el clic en una casilla: si se puede atacar, la muestra en la vista previa.
     *
     * @param casilla casilla pulsada
     */
    private void elegirCasilla(Casilla casilla) {
        if (partida.getEstado() != EstadoPartida.ELIGIENDO_CASILLA || esperandoContinuar || cpuEnCurso
                || !partida.casillasAtacables().contains(casilla)) {
            return;
        }
        elegida = casilla;
        refrescar();
    }

    /**
     * Descarta la casilla elegida sin gastar la acción.
     */
    public void cancelar() {
        if (partida.getEstado() != EstadoPartida.ELIGIENDO_CASILLA) {
            return;
        }
        elegida = null;
        refrescar();
    }

    /**
     * Ataca la casilla elegida y muestra el primer reto.
     */
    public void comenzar() {
        if (partida.getEstado() != EstadoPartida.ELIGIENDO_CASILLA || elegida == null) {
            return;
        }
        Casilla casilla = elegida;
        elegida = null;
        partida.atacar(casilla);
        refrescar();
    }

    /**
     * Responde el reto actual. Se ignora fuera del estado de reto y durante los
     * primeros 300 ms de cada reto.
     *
     * @param indice opción elegida, de 0 a 3
     */
    public void responder(int indice) {
        if (partida.getEstado() != EstadoPartida.RESPONDIENDO_RETO || esperandoContinuar
                || System.nanoTime() - inicioReto < BLOQUEO_RESPUESTA_NANOS) {
            return;
        }
        reloj.stop();
        Casilla casilla = partida.getSerie().getCasilla();
        Reto reto = partida.getRetoActual();
        if (partida.responder(indice)) {
            refrescar();
        } else {
            mostrarFallo(casilla, reto, indice);
        }
    }

    /**
     * Vuelve a la partida después de ver la respuesta correcta.
     */
    public void continuar() {
        if (!esperandoContinuar) {
            return;
        }
        esperandoContinuar = false;
        refrescar();
    }

    /**
     * Actualiza la barra de tiempo y, al llegar a cero, da el reto por fallado.
     */
    private void avanzarReloj() {
        double restante = segundosReto - (System.nanoTime() - inicioReto) / 1e9;
        panelReto.actualizarTiempo(restante, segundosReto);
        if (restante <= 0 && partida.getEstado() == EstadoPartida.RESPONDIENDO_RETO && !esperandoContinuar) {
            reloj.stop();
            Casilla casilla = partida.getSerie().getCasilla();
            Reto reto = partida.getRetoActual();
            partida.tiempoAgotado();
            mostrarFallo(casilla, reto, -1);
        }
    }

    /**
     * Muestra la respuesta correcta y espera a que se pulse Continuar. El
     * modelo ya pudo pasar al siguiente turno, así que no se refresca todavía.
     *
     * @param casilla casilla que se atacaba
     * @param reto reto fallado
     * @param elegidaPorJugador opción elegida, o -1 si se agotó el tiempo
     */
    private void mostrarFallo(Casilla casilla, Reto reto, int elegidaPorJugador) {
        esperandoContinuar = true;
        panelReto.mostrarFallo(casilla, reto, elegidaPorJugador);
    }

    /**
     * Agenda una acción de la CPU: espera, la ejecuta, resalta la casilla
     * atacada y vuelve a refrescar. Nunca bloquea el hilo de JavaFX.
     */
    private void agendarCPU() {
        if (cpuEnCurso) {
            return;
        }
        cpuEnCurso = true;
        PauseTransition antes = new PauseTransition(PAUSA_ANTES_CPU);
        antes.setOnFinished(e -> {
            Jugador cpu = partida.getJugadorActual();
            Casilla atacada = partida.ejecutarAccionCPU();
            boolean conquistada = atacada.getPais() == cpu.getPais();
            mapa.refrescar(partida, List.of(), atacada);
            panelReto.mostrarTurnoCPU(cpu, conquistada
                    ? "Conquistó la casilla resaltada en el mapa."
                    : "Atacó la casilla resaltada en el mapa y falló.");
            PauseTransition despues = new PauseTransition(PAUSA_DESPUES_CPU);
            despues.setOnFinished(f -> {
                cpuEnCurso = false;
                refrescar();
            });
            despues.play();
        });
        antes.play();
    }

    /**
     * Atiende las teclas 1 a 4, que equivalen a las opciones del reto.
     *
     * @param evento tecla pulsada
     */
    private void teclaPulsada(KeyEvent evento) {
        if (partida.getEstado() != EstadoPartida.RESPONDIENDO_RETO || esperandoContinuar) {
            return;
        }
        int indice = switch (evento.getCode()) {
            case DIGIT1, NUMPAD1 -> 0;
            case DIGIT2, NUMPAD2 -> 1;
            case DIGIT3, NUMPAD3 -> 2;
            case DIGIT4, NUMPAD4 -> 3;
            default -> -1;
        };
        if (indice >= 0) {
            evento.consume();
            responder(indice);
        }
    }

    /**
     * Devuelve el nivel de la persona que tiene el turno.
     *
     * @return nivel de preguntas del jugador actual
     */
    private Nivel nivelActual() {
        return ((JugadorHumano) partida.getJugadorActual()).getNivel();
    }
}
