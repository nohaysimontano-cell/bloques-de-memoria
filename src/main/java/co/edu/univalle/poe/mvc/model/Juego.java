package co.edu.univalle.poe.mvc.model;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;




public class Juego {
    private static final List<String> SIMBOLOS = List.of(
        "🍎", "🍌", "🍇", "🍒", "🍉", "🍋", "🥝", "🍓", "🍑", "🍍", "🥥", "🍐"
    );
    private final Nivel nivel;
    private final String[] simbolos;
    private boolean[] emparejados;
    private int intentos;
    private int primero = -1;
    private int segundo = -1;
    private boolean enPausa = false;


    private Juego(Nivel nivel, String[] simbolos, boolean[] emparejados, int intentos) {
        this.nivel = nivel;
        this.simbolos = simbolos;
        this.emparejados = emparejados;
        this.intentos = intentos;
    }

    public static Juego nuevo(Nivel nivel) {
        List<String> baraja = new ArrayList<>();

        for (int i = 0; i < nivel.totalParejas(); i++) {
            baraja.add(SIMBOLOS.get(i));
            baraja.add(SIMBOLOS.get(i));

            
            
        }
        Collections.shuffle(baraja);

        String[] barajA = baraja.toArray(new String[0]);

        boolean[] emparejados = new boolean[nivel.totalBloques()];

        return new Juego(nivel, barajA, emparejados, 0);

    }

    public static Juego desde(EstadoPartida e) {
        return new Juego(
            e.getNivel(),
            e.getSimbolos(),
            e.getEmparejados(),
            e.getIntentos()
        );
    }

    public EstadoPartida aEstado() {
        return new EstadoPartida(
            nivel,
            simbolos,
            emparejados,
            intentos
        );
    }

    public Nivel getNivel() {
        return nivel;
    }

    public int getIntentos() {
        return intentos;
    }

    public String getSimbolos(int i) {
        return simbolos[i];
    }

    public boolean estaEmparejado(int i) {
        return emparejados[i];
    }

    public boolean esPendiente(int i) {
        return i == primero;
    }

    public int parejasEncontradas() {
        int contador = 0; 

        for (boolean e : emparejados) {
            if (e) {
                contador ++;
            }
        }

        return contador / 2;
    }

    public boolean esVisible(int i) {
        return emparejados[i] || i == primero || i == segundo;
    }

    public ResultadoSeleccion seleccionar(int i) {
        
        if (enPausa || emparejados[i] || i == primero) {
            return ResultadoSeleccion.IGNORADA;
        }

        if (primero == -1) {
            primero = i;
            return ResultadoSeleccion.PRIMER_BLOQUE;
        }

        intentos++;

        if (simbolos[primero].equals(simbolos[i])) {

            emparejados[primero] = true;
            emparejados[i] = true;
            primero = -1;

            return ResultadoSeleccion.PAREJA;

        }

        
        segundo = i;
        enPausa = true;
        return ResultadoSeleccion.NO_CONINCIDE;
    }

    public void terminarPausa() {
        primero = -1;
        segundo = -1;
        enPausa = false;
    }

    public boolean estaTerminado() {
        for (boolean e : emparejados) {
            if (!e) {
                return false;
            }
            
        }
        return true;
    }

    public boolean puedeGuardar() {
        return !enPausa && primero == -1 && !estaTerminado();
    }


    
}

