package co.edu.univalle.poe.mvc.model;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

public class EstadoPartida implements Serializable {
    private static final long serialVersionUID = 1L;

    private final Nivel nivel;
    private final String[] simbolos;
    private final boolean[] emparejados;
    private final int intentos;

    public EstadoPartida(Nivel nivel, String[] simbolos, boolean[] emparejados, int intentos){
        this.nivel = nivel;
        this.simbolos = simbolos.clone();
        this.emparejados = emparejados.clone();
        this.intentos = intentos;
    }

        public Nivel getNivel() {
            return nivel;
        }

        public String[] getSimbolos() {
            return simbolos.clone();

        }

        public boolean[] getEmparejados() {
            return emparejados.clone();
        }

        public int getIntentos() {
            return intentos;
        }

        public boolean esValido() {
            if (nivel == null || simbolos == null || emparejados == null) return false;

            int total = nivel.totalBloques();
            if (simbolos.length != total || emparejados.length != total) return false;

            if (intentos < 0) return false;

            Map<String, Integer> conteo = new HashMap<>();

            for (String s : simbolos) {
                if (s == null) return false;
                conteo.merge(s, 1, Integer::sum);

            }

            for (int veces : conteo.values()) {
                if (veces != 2 ) return false;
            }

            return true;
        }

    

}
