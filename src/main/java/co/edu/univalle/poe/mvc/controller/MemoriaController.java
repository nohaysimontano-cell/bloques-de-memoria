package co.edu.univalle.poe.mvc.controller;

import co.edu.univalle.poe.mvc.model.EstadoPartida;
import co.edu.univalle.poe.mvc.model.Juego;
import co.edu.univalle.poe.mvc.model.Nivel;
import co.edu.univalle.poe.mvc.model.RepositorioPartida;
import co.edu.univalle.poe.mvc.model.ResultadoSeleccion;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.animation.PauseTransition;
import javafx.util.Duration;
import java.time.*;
import javafx.scene.control.Alert;

public class MemoriaController {
    @FXML private ComboBox<Nivel> cmbNivel;
    @FXML private GridPane tablero;
    @FXML private Label lblNivel, lblIntentos, lblParejas, lblMensaje;
    @FXML private Button btnGuardar;

    private Juego juego;
    private Button[] botones;
    private PauseTransition pausa;
    private final RepositorioPartida repo = new RepositorioPartida();

    @FXML
    private void initialize() {
        cmbNivel.getItems().addAll(Nivel.values());
        cmbNivel.setValue(Nivel.FACIL);
        btnGuardar.setDisable(true);
    }

    @FXML
    private void onNuevaPartida() {
        juego = Juego.nuevo(cmbNivel.getValue());
        construirTablero();
    }

    @FXML
    private void onGuardar() {
        try {
            repo.guardar(juego.aEstado());
            mostrarAlerta(Alert.AlertType.INFORMATION, "Guadar partida", "Partida guardada correctamente");
        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al guardar", e.getMessage());
        }

    }

    @FXML
    private void onContinuar() {
        try {
            EstadoPartida estado = repo.cargar();
            cmbNivel.setValue(estado.getNivel());
            iniciarJuego(Juego.desde(estado));
        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.ERROR, "No se pudo continuar", e.getMessage());
        }

    }

    private void alSeleccionar(int i) {
        ResultadoSeleccion r = juego.seleccionar(i);

        if (r == ResultadoSeleccion.IGNORADA ) return;

        refrescar();

        switch (r) {
            case PRIMER_BLOQUE -> lblMensaje.setText("Elige el sugundo bloque");

            case PAREJA -> {
                lblMensaje.setText("¡Pareja encontrada!");
                if (juego.estaTerminado()) {

                    mostrarAlerta(Alert.AlertType.INFORMATION, 
                        "¡Lo lograste",
                        "Completaste la partida en  " + juego.getIntentos() + "intentos");
                }
            }
            case NO_CONINCIDE -> {
                lblMensaje.setText("No coinciden");
                iniciarPausa();
            }
        
            default -> {}
        }

    }

    private void iniciarPausa() {
        pausa = new PauseTransition(Duration.seconds((1)));
        pausa.setOnFinished(e -> {
            juego.terminarPausa();
            lblMensaje.setText("Elige un bloque");
            refrescar();
        });
        pausa.play();
    }


    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert a = new Alert(tipo);
        a.setTitle(titulo);
        a.setHeaderText(null);
        a.setContentText(mensaje);
        a.showAndWait();
    }

    private void iniciarJuego(Juego nuevo) {
        if (pausa != null) pausa.stop();
        juego = nuevo;
        lblMensaje.setText("Elige un bloque");
        construirTablero();
    }

    private void construirTablero() {
        tablero.getChildren().clear();
        Nivel n = juego.getNivel();
        botones = new Button[n.totalBloques()];

        for (int i = 0; i < botones.length; i++) {
            final int indice = i;
            Button b = new Button("?");
            b.setPrefSize(70, 70);
            b.setOnAction(e -> alSeleccionar(indice));
            botones[i] = b;
            tablero.add(b, i % n.getColumnas(), i / n.getColumnas());
        }
        refrescar();
    }

    private void refrescar() {
        for (int i = 0; i < botones.length; i++) {
            if (juego.esVisible(i)) {

                botones[i].setText(juego.getSimbolos(i));
            } else {
                botones[i].setText("?");
            }
        }   

        lblNivel.setText("Nivel: " + juego.getNivel());
        lblIntentos.setText("Intentos: " + juego.getIntentos());
        lblParejas.setText("Parejas: " + juego.parejasEncontradas() + "/"  );
        btnGuardar.setDisable(!juego.puedeGuardar());
    }

}
