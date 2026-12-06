package com.reinos.vista;

import com.reinos.modelo.jugador.DificultadCPU;
import com.reinos.modelo.partida.ConfiguracionPartida;
import com.reinos.modelo.retos.Nivel;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

/**
 * Pantalla de configuración: número de personas, nombre y nivel de cada una y
 * dificultad de la CPU. El botón Iniciar solo se habilita si la configuración
 * es válida según {@link ConfiguracionPartida}.
 */
public class ConfiguracionView extends VBox {

    /** Selector del número de personas, de 1 a 3. */
    private final ComboBox<Integer> personas = new ComboBox<>();

    /** Campos de nombre, uno por puesto. */
    private final List<TextField> nombres = new ArrayList<>();

    /** Selectores de nivel, uno por puesto. */
    private final List<ComboBox<Nivel>> niveles = new ArrayList<>();

    /** Etiquetas de cada puesto, para ocultar los que no se usan. */
    private final List<Label> etiquetas = new ArrayList<>();

    /** Selector de la dificultad de la CPU. */
    private final ComboBox<DificultadCPU> dificultadCPU = new ComboBox<>();

    /** Fila de la dificultad de la CPU, que se oculta si no hay puestos de CPU. */
    private final HBox filaCPU;

    /** Mensaje que explica por qué no se puede iniciar. */
    private final Label mensaje = new Label();

    /** Botón que crea la partida. */
    private final Button iniciar = new Button("Iniciar");

    /**
     * Crea la pantalla de configuración.
     *
     * @param app aplicación que muestra la partida
     */
    public ConfiguracionView(JuegoApp app) {
        setAlignment(Pos.CENTER);
        setSpacing(28);

        Label titulo = new Label("Reinos del Saber");
        titulo.getStyleClass().add("titulo");

        personas.getItems().addAll(1, 2, 3);
        personas.setValue(1);
        HBox filaPersonas = new HBox(12, new Label("Personas que juegan"), personas);
        filaPersonas.setAlignment(Pos.CENTER_LEFT);

        GridPane puestos = new GridPane();
        puestos.setHgap(12);
        puestos.setVgap(10);
        for (int i = 0; i < ConfiguracionPartida.PARTICIPANTES; i++) {
            Label etiqueta = new Label("Jugador " + (i + 1));
            TextField nombre = new TextField();
            nombre.setPromptText("Nombre");
            nombre.setPrefWidth(260);
            ComboBox<Nivel> nivel = new ComboBox<>();
            nivel.getItems().addAll(Nivel.values());
            nivel.setConverter(convertidor(n -> Estilo.nombre(n) + " (" + n.getSegundos() + " s por reto)"));
            nivel.setValue(Nivel.FACIL);
            etiquetas.add(etiqueta);
            nombres.add(nombre);
            niveles.add(nivel);
            puestos.addRow(i, etiqueta, nombre, nivel);
            nombre.textProperty().addListener((obs, antes, ahora) -> actualizar());
            nivel.valueProperty().addListener((obs, antes, ahora) -> actualizar());
        }

        dificultadCPU.getItems().addAll(DificultadCPU.values());
        dificultadCPU.setConverter(convertidor(Estilo::nombre));
        dificultadCPU.setValue(DificultadCPU.MEDIA);
        filaCPU = new HBox(12, new Label("Dificultad de la CPU"), dificultadCPU);
        filaCPU.setAlignment(Pos.CENTER_LEFT);

        Label ayuda = new Label("Siempre juegan 3. Los puestos que no ocupen personas los juega la CPU.");
        ayuda.getStyleClass().add("secundario");
        mensaje.getStyleClass().add("aviso");

        iniciar.getStyleClass().add("boton-principal");
        iniciar.setPrefSize(220, 52);
        iniciar.setDefaultButton(true);
        iniciar.setOnAction(e -> app.iniciarPartida(crearConfiguracion()));

        Label encabezado = new Label("Nueva partida");
        encabezado.getStyleClass().add("encabezado");
        VBox tarjeta = new VBox(18, encabezado, filaPersonas, puestos, filaCPU, ayuda, mensaje, iniciar);
        tarjeta.getStyleClass().add("tarjeta");
        tarjeta.setMaxWidth(720);
        tarjeta.setPadding(new Insets(28));

        getChildren().addAll(titulo, tarjeta);
        personas.valueProperty().addListener((obs, antes, ahora) -> actualizar());
        actualizar();
    }

    /**
     * Muestra solo los puestos de personas elegidos y habilita Iniciar si la
     * configuración es válida.
     */
    private void actualizar() {
        int cantidad = personas.getValue();
        for (int i = 0; i < nombres.size(); i++) {
            boolean visible = i < cantidad;
            for (Node nodo : List.of(etiquetas.get(i), nombres.get(i), niveles.get(i))) {
                nodo.setVisible(visible);
                nodo.setManaged(visible);
            }
        }
        boolean hayCPU = cantidad < ConfiguracionPartida.PARTICIPANTES;
        filaCPU.setVisible(hayCPU);
        filaCPU.setManaged(hayCPU);
        try {
            crearConfiguracion().validar();
            mensaje.setText("");
            iniciar.setDisable(false);
        } catch (IllegalStateException e) {
            mensaje.setText(e.getMessage());
            iniciar.setDisable(true);
        }
    }

    /**
     * Crea la configuración con los datos de los puestos visibles.
     *
     * @return configuración sin validar
     */
    private ConfiguracionPartida crearConfiguracion() {
        ConfiguracionPartida configuracion = new ConfiguracionPartida();
        for (int i = 0; i < personas.getValue(); i++) {
            configuracion.agregarHumano(nombres.get(i).getText(), niveles.get(i).getValue());
        }
        configuracion.setDificultadCPU(dificultadCPU.getValue());
        return configuracion;
    }

    /**
     * Crea un convertidor que muestra cada opción de un selector con el texto indicado.
     *
     * @param <T> tipo de las opciones
     * @param texto función que da el texto de cada opción
     * @return convertidor para el selector
     */
    private static <T> StringConverter<T> convertidor(Function<T, String> texto) {
        return new StringConverter<>() {
            @Override
            public String toString(T valor) {
                return valor == null ? "" : texto.apply(valor);
            }

            @Override
            public T fromString(String cadena) {
                return null;
            }
        };
    }
}
