/*package co.edu.univalle.poe.mvc.model;



import java.io.IOException;
import java.io.ObjectInputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;


public class Main {
        private static int fallos = 0;

    // ---------- Ayudas ----------
    private static void check(String nombre, boolean ok) {
        System.out.println((ok ? "  [OK]    " : "  [FALLA] ") + nombre);
        if (!ok) fallos++;
    }

    // Índice del otro bloque con el mismo símbolo que i
    private static int pareja(Juego j, int i) {
        for (int k = 0; k < j.getNivel().totalBloques(); k++) {
            if (k != i && j.getSimbolos(k).equals(j.getSimbolos(i))) return k;
        }
        return -1;
    }

    // Índice de un bloque NO emparejado con símbolo distinto al de i
    private static int distinto(Juego j, int i) {
        for (int k = 0; k < j.getNivel().totalBloques(); k++) {
            if (k != i && !j.estaEmparejado(k) && !j.getSimbolos(k).equals(j.getSimbolos(i))) return k;
        }
        return -1;
    }

    public static void main(String[] args) throws Exception {

        // ===== PRUEBA 1 — Nivel =====
        System.out.println("PRUEBA 1: Nivel");
        check("Fácil: 8 bloques, 4 parejas",
            Nivel.FACIL.totalBloques() == 8 && Nivel.FACIL.totalParejas() == 4);
        check("Intermedio: 16 bloques, 8 parejas",
            Nivel.INTERMEDIO.totalBloques() == 16 && Nivel.INTERMEDIO.totalParejas() == 8);
        check("Avanzado: 24 bloques, 12 parejas",
            Nivel.AVANZADO.totalBloques() == 24 && Nivel.AVANZADO.totalParejas() == 12);
        check("Fácil es 2 filas x 4 columnas",
            Nivel.FACIL.getFilas() == 2 && Nivel.FACIL.getColumnas() == 4);
        check("toString de FACIL es 'Fácil'", Nivel.FACIL.toString().equals("Fácil"));

        // ===== PRUEBA 2 — EstadoPartida (copias y esValido) =====
        System.out.println("PRUEBA 2: EstadoPartida");
        String[] s = {"A", "B", "C", "D", "A", "B", "C", "D"};
        EstadoPartida est = new EstadoPartida(Nivel.FACIL, s, new boolean[8], 0);
        s[0] = "Z"; // modifico el arreglo original DESPUÉS de construir
        check("El constructor copia el arreglo (clone)", est.getSimbolos()[0].equals("A"));
        est.getSimbolos()[1] = "Z"; // modifico la copia que devuelve el getter
        check("El getter devuelve una copia", est.getSimbolos()[1].equals("B"));
        check("Estado válido -> esValido() true", est.esValido());

        String[] tres = {"A", "A", "A", "B", "C", "D", "C", "D"};
        check("Símbolo 3 veces -> false",
            !new EstadoPartida(Nivel.FACIL, tres, new boolean[8], 0).esValido());
        check("Longitud incorrecta -> false",
            !new EstadoPartida(Nivel.FACIL, new String[6], new boolean[6], 0).esValido());
        check("Intentos negativos -> false",
            !new EstadoPartida(Nivel.FACIL, new String[]{"A","B","C","D","A","B","C","D"},
                                new boolean[8], -1).esValido());
        check("Nivel null -> false",
            !new EstadoPartida(null, new String[]{"A","B","C","D","A","B","C","D"},
                                new boolean[8], 0).esValido());
        check("Símbolo null -> false",
            !new EstadoPartida(Nivel.FACIL, new String[]{"A","B","C","D","A","B","C",null},
                                new boolean[8], 0).esValido());

        // ===== PRUEBA 3 — Juego.nuevo =====
        System.out.println("PRUEBA 3: Juego.nuevo");
        for (Nivel n : Nivel.values()) {
            Juego j = Juego.nuevo(n);
            Map<String, Integer> conteo = new HashMap<>();
            for (int i = 0; i < n.totalBloques(); i++) conteo.merge(j.getSimbolos(i), 1, Integer::sum);

            boolean todosDos = conteo.values().stream().allMatch(v -> v == 2);
            check(n + ": " + n.totalBloques() + " bloques", conteo.values().stream().mapToInt(v -> v).sum() == n.totalBloques());
            check(n + ": cada símbolo aparece 2 veces", todosDos && conteo.size() == n.totalParejas());
            check(n + ": arranca con 0 intentos y 0 parejas", j.getIntentos() == 0 && j.parejasEncontradas() == 0);
            check(n + ": ningún bloque visible", !j.esVisible(0) && !j.esVisible(n.totalBloques() - 1));
        }
        Juego mezcla = Juego.nuevo(Nivel.FACIL);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 8; i++) sb.append(mezcla.getSimbolos(i)).append(' ');
        System.out.println("  (mire a ojo: debe cambiar en cada ejecución) " + sb);

        // ===== PRUEBA 4 — aEstado() y desde() =====
        System.out.println("PRUEBA 4: aEstado / desde (ida y vuelta)");
        Juego a = Juego.nuevo(Nivel.INTERMEDIO);
        EstadoPartida e4 = a.aEstado();
        Juego b = Juego.desde(e4);
        boolean iguales = a.getNivel() == b.getNivel() && a.getIntentos() == b.getIntentos();
        for (int i = 0; i < 16; i++) iguales &= a.getSimbolos(i).equals(b.getSimbolos(i));
        check("Mismo nivel, intentos y símbolos en cada posición", iguales);
        check("El estado generado es válido", e4.esValido());

        // ===== PRUEBA 5 — seleccionar (casos de P01) =====
        System.out.println("PRUEBA 5: seleccionar");
        Juego j = Juego.nuevo(Nivel.FACIL);
        check("Primer clic -> PRIMER_BLOQUE", j.seleccionar(0) == ResultadoSeleccion.PRIMER_BLOQUE);
        check("Aún 0 intentos", j.getIntentos() == 0);
        check("Clic repetido sobre el mismo bloque -> IGNORADA", j.seleccionar(0) == ResultadoSeleccion.IGNORADA);
        check("Con selección pendiente NO se puede guardar", !j.puedeGuardar());
        int p = pareja(j, 0);
        check("Dos símbolos iguales -> PAREJA", j.seleccionar(p) == ResultadoSeleccion.PAREJA);
        check("Intentos == 1", j.getIntentos() == 1);
        check("Ambos bloques emparejados", j.estaEmparejado(0) && j.estaEmparejado(p));
        check("Parejas encontradas == 1", j.parejasEncontradas() == 1);
        check("Tras la pareja SÍ se puede guardar", j.puedeGuardar());
        check("Clic en bloque emparejado -> IGNORADA", j.seleccionar(0) == ResultadoSeleccion.IGNORADA);
        check("Y no suma intento", j.getIntentos() == 1);

        Juego j2 = Juego.nuevo(Nivel.FACIL);
        j2.seleccionar(0);
        int d = distinto(j2, 0);
        check("Dos símbolos distintos -> NO_COINCIDE", j2.seleccionar(d) == ResultadoSeleccion.NO_CONINCIDE);
        check("Intentos == 1", j2.getIntentos() == 1);
        check("Durante la pausa ambos bloques son visibles", j2.esVisible(0) && j2.esVisible(d));
        check("Durante la pausa NO se puede guardar", !j2.puedeGuardar());
        int c = 0;
        while (c == 0 || c == d) c++;
        check("Tercer clic durante la pausa -> IGNORADA", j2.seleccionar(c) == ResultadoSeleccion.IGNORADA);
        check("Y no suma intento", j2.getIntentos() == 1);
        j2.terminarPausa();
        check("Tras terminarPausa los bloques se ocultan", !j2.esVisible(0) && !j2.esVisible(d));
        check("Tras terminarPausa se puede guardar", j2.puedeGuardar());
        check("El siguiente clic vuelve a funcionar", j2.seleccionar(0) == ResultadoSeleccion.PRIMER_BLOQUE);

        // ===== PRUEBA 6 — Completar cada nivel (estaTerminado) =====
        System.out.println("PRUEBA 6: completar cada tablero");
        for (Nivel n : Nivel.values()) {
            Juego g = Juego.nuevo(n);
            check(n + ": al inicio no está terminado", !g.estaTerminado());
            for (int i = 0; i < n.totalBloques(); i++) {
                if (!g.estaEmparejado(i)) {
                    g.seleccionar(i);
                    g.seleccionar(pareja(g, i));
                }
            }
            check(n + ": terminado", g.estaTerminado());
            check(n + ": intentos == parejas (jugando perfecto)", g.getIntentos() == n.totalParejas());
            check(n + ": parejas encontradas == total", g.parejasEncontradas() == n.totalParejas());
            check(n + ": con la partida terminada NO se puede guardar", !g.puedeGuardar());
        }

        // ===== PRUEBA 7 — Reconstruir una partida a medias (sin archivo) =====
        System.out.println("PRUEBA 7: partida a medias -> aEstado -> desde");
        Juego m = Juego.nuevo(Nivel.INTERMEDIO);
        int p0 = pareja(m, 0);
        m.seleccionar(0);
        m.seleccionar(p0);                       // 1 pareja, 1 intento
        int x = (p0 == 1) ? 2 : 1;
        m.seleccionar(x);
        m.seleccionar(distinto(m, x));           // fallo, 2 intentos
        m.terminarPausa();
        check("Antes de guardar: 2 intentos y 1 pareja", m.getIntentos() == 2 && m.parejasEncontradas() == 1);
        check("Se puede guardar entre intentos", m.puedeGuardar());

        Juego r = Juego.desde(m.aEstado());
        boolean mismo = r.getNivel() == m.getNivel();
        for (int i = 0; i < 16; i++) {
            mismo &= r.getSimbolos(i).equals(m.getSimbolos(i));
            mismo &= r.estaEmparejado(i) == m.estaEmparejado(i);
        }
        check("Misma distribución y mismas parejas encontradas", mismo);
        check("Intentos conservados (2)", r.getIntentos() == 2);
        check("La pareja encontrada se ve", r.esVisible(0) && r.esVisible(p0));
        check("Los demás bloques siguen ocultos", !r.esVisible(x));
        check("Puede iniciar el siguiente intento", r.seleccionar(x) == ResultadoSeleccion.PRIMER_BLOQUE);
        r.seleccionar(pareja(r, x));
        for (int i = 0; i < 16; i++) {
            if (!r.estaEmparejado(i)) { r.seleccionar(i); r.seleccionar(pareja(r, i)); }
        }
        check("La partida recuperada se puede completar", r.estaTerminado());

        // ===== PRUEBA 8 — RepositorioPartida.guardar =====
        System.out.println("PRUEBA 8: guardar en archivo");
        Path archivo = Path.of("partida.dat");
        Path temporal = Path.of("partida.dat.temp");   // use el mismo nombre que en su clase
        Files.deleteIfExists(archivo);
        Files.deleteIfExists(temporal);

        RepositorioPartida repo = new RepositorioPartida();
        try {
            repo.guardar(Juego.nuevo(Nivel.FACIL).aEstado());
            check("Se creó partida.dat", Files.exists(archivo));
            check("No quedó el archivo temporal", !Files.exists(temporal));

            Juego g2 = Juego.nuevo(Nivel.AVANZADO);
            g2.seleccionar(0);
            g2.seleccionar(pareja(g2, 0));       // 1 intento
            repo.guardar(g2.aEstado());           // segundo guardado reemplaza el anterior
            check("Un segundo guardado no da error", true);

            // Lectura manual (provisional, hasta tener cargar())
            try (ObjectInputStream in = new ObjectInputStream(Files.newInputStream(archivo))) {
                Object o = in.readObject();
                check("El archivo contiene un EstadoPartida", o instanceof EstadoPartida);
                if (o instanceof EstadoPartida leido) {
                    check("Quedó el SEGUNDO guardado (nivel Avanzado, 1 intento)",
                        leido.getNivel() == Nivel.AVANZADO && leido.getIntentos() == 1);
                    check("El estado leído es válido", leido.esValido());
                }
            }
        } catch (PartidaException | IOException e) {
            check("guardar lanzó una excepción: " + e.getMessage(), false);
        }

        System.out.println("\n=== Fallos: " + fallos + " ===");

        // ===== PRUEBA 9 — cargar y archivos problemáticos (P03) =====
System.out.println("PRUEBA 9: cargar");

// 9.1 Ida y vuelta completa
Juego orig = Juego.nuevo(Nivel.INTERMEDIO);
orig.seleccionar(0);
orig.seleccionar(pareja(orig, 0));               // 1 pareja, 1 intento
repo.guardar(orig.aEstado());
try {
    Juego rec = Juego.desde(repo.cargar());
    boolean igual = rec.getNivel() == orig.getNivel() && rec.getIntentos() == orig.getIntentos();
    for (int i = 0; i < 16; i++) {
        igual &= rec.getSimbolos(i).equals(orig.getSimbolos(i));
        igual &= rec.estaEmparejado(i) == orig.estaEmparejado(i);
    }
    check("Guardar y cargar conserva nivel, símbolos, parejas e intentos", igual);
} catch (PartidaException e) {
    check("cargar lanzó: " + e.getMessage(), false);
}

// 9.2 Sin archivo
Files.deleteIfExists(archivo);
try {
    repo.cargar();
    check("Sin archivo debe lanzar excepción", false);
} catch (PartidaException e) {
    check("Sin archivo -> 'No hay una partida guardada'",
        e.getMessage().equals("No hay una partida guardada"));
}

// 9.3 Archivo con texto cualquiera
Files.writeString(archivo, "esto no es una partida");
try {
    repo.cargar();
    check("Archivo de texto debe lanzar excepción", false);
} catch (PartidaException e) {
    check("Archivo de texto -> 'No se pudo leer la partida'",
        e.getMessage().equals("No se pudo leer la partida"));
}

// 9.4 Archivo vacío
Files.write(archivo, new byte[0]);
try {
    repo.cargar();
    check("Archivo vacío debe lanzar excepción", false);
} catch (PartidaException e) {
    check("Archivo vacío -> error de lectura", e.getMessage().equals("No se pudo leer la partida"));
}

// 9.5 Un objeto serializado de OTRO tipo
try (java.io.ObjectOutputStream out = new java.io.ObjectOutputStream(Files.newOutputStream(archivo))) {
    out.writeObject("soy un String, no un EstadoPartida");
}
try {
    repo.cargar();
    check("Objeto de otro tipo debe lanzar excepción", false);
} catch (PartidaException e) {
    check("Otro tipo -> 'El archivo no contiene una partida válida'",
        e.getMessage().equals("El archivo no contiene una partida válida"));
}

// 9.6 Un EstadoPartida con datos incoherentes
try (java.io.ObjectOutputStream out = new java.io.ObjectOutputStream(Files.newOutputStream(archivo))) {
    out.writeObject(new EstadoPartida(Nivel.FACIL,
        new String[]{"A","A","A","B","C","D","C","D"}, new boolean[8], 0)); // "A" 3 veces
}
try {
    repo.cargar();
    check("Estado inválido debe lanzar excepción", false);
} catch (PartidaException e) {
    check("Estado inválido -> 'El archivo no contiene una partida válida'",
        e.getMessage().equals("El archivo no contiene una partida válida"));
}

Files.deleteIfExists(archivo);   // limpiar
    }
}*/
