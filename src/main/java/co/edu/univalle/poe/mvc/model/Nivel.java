package co.edu.univalle.poe.mvc.model;

public enum Nivel {
    FACIL("Fácil", 2, 4),
    INTERMEDIO("Intermedio", 4, 4),
    AVANZADO("Avanzado", 4, 6);

    private final String etiqueta;
    private final int filas, columnas;

    Nivel(String etiqueta, int filas, int columnas) {
    
        this.etiqueta = etiqueta;
        this.filas = filas;
        this.columnas = columnas;
    }

    public int totalBloques() {
        return filas * columnas;
    }

    public int totalParejas() {
        return totalBloques() / 2;
    }

    public int getFilas() {
        return filas;

    }
    public int getColumnas() {
        return columnas;
    }

    @Override
    public String toString() {
        return etiqueta;
    }


}
