package buscaminas.pruebas;

import buscaminas.algoritmos.MergeSort;
import buscaminas.algoritmos.QuickSort;
import buscaminas.estructuras.Cola;
import buscaminas.estructuras.ListaEnlazada;
import buscaminas.estructuras.Pila;
import buscaminas.modelo.Casilla;
import buscaminas.modelo.CriterioOrden;
import buscaminas.modelo.Dificultad;
import buscaminas.modelo.EstadoJuego;
import buscaminas.modelo.Juego;
import buscaminas.modelo.ModoExpansion;
import buscaminas.modelo.Ranking;
import buscaminas.modelo.RegistroPartida;
import buscaminas.modelo.Tablero;
import buscaminas.persistencia.RepositorioPartidas;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.Random;

/**
 * Pruebas unitarias del proyecto, sin dependencias externas.
 * Ejecutar con: pruebas.sh (Linux/Mac) o pruebas.bat (Windows).
 */
public final class PruebasBuscaminas {

    private static int aprobadas;
    private static int fallidas;

    /** Una prueba que puede lanzar excepciones. */
    private interface Prueba {
        void ejecutar() throws Exception;
    }

    public static void main(String[] args) {
        System.out.println("=== Pruebas del Buscaminas ===\n");

        // Estructuras de datos
        probar("Pila: LIFO", PruebasBuscaminas::pilaLifo);
        probar("Pila: desapilar vacía lanza excepción", PruebasBuscaminas::pilaVacia);
        probar("Cola: FIFO", PruebasBuscaminas::colaFifo);
        probar("Cola: desencolar vacía lanza excepción", PruebasBuscaminas::colaVacia);
        probar("Lista: agregar, obtener y eliminar", PruebasBuscaminas::listaOperaciones);
        probar("Lista: índice inválido lanza excepción", PruebasBuscaminas::listaIndiceInvalido);

        // Algoritmos de ordenamiento
        probar("QuickSort: ordena enteros aleatorios", PruebasBuscaminas::quickSortAleatorio);
        probar("QuickSort: arreglo vacío y de un elemento", PruebasBuscaminas::quickSortBordes);
        probar("MergeSort: ordena enteros aleatorios", PruebasBuscaminas::mergeSortAleatorio);
        probar("MergeSort: es estable", PruebasBuscaminas::mergeSortEstable);
        probar("Ordenamiento: lista enlazada", PruebasBuscaminas::ordenarLista);

        // Tablero y recursividad
        probar("Tablero: el primer clic y sus vecinas no tienen minas", PruebasBuscaminas::primerClicSeguro);
        probar("Tablero: cantidad de minas correcta", PruebasBuscaminas::cantidadMinas);
        probar("Tablero: números de minas adyacentes", PruebasBuscaminas::numerosAdyacentes);
        probar("Tablero: expansión recursiva", PruebasBuscaminas::expansionRecursiva);
        probar("Tablero: recursivo y Cola revelan lo mismo", PruebasBuscaminas::recursivoIgualCola);
        probar("Tablero: casilla marcada no se revela", PruebasBuscaminas::marcadaNoSeRevela);
        probar("Tablero: posición fuera de rango", PruebasBuscaminas::fueraDeRango);

        // Juego
        probar("Juego: pisar una mina pierde", PruebasBuscaminas::juegoPierde);
        probar("Juego: revelar todo gana", PruebasBuscaminas::juegoGana);
        probar("Juego: deshacer revierte la derrota", PruebasBuscaminas::deshacerDerrota);
        probar("Juego: deshacer bandera", PruebasBuscaminas::deshacerBandera);
        probar("Juego: puntaje con penalizaciones", PruebasBuscaminas::puntaje);

        // Validaciones y persistencia
        probar("Dificultad: valores inválidos", PruebasBuscaminas::dificultadInvalida);
        probar("Registro: convertir a línea y de vuelta", PruebasBuscaminas::registroLinea);
        probar("Registro: línea mal formada", PruebasBuscaminas::registroMalFormado);
        probar("Registro: nombre vacío o largo", PruebasBuscaminas::nombreInvalido);
        probar("Ranking: filtra ganadas y ordena", PruebasBuscaminas::rankingFiltra);
        probar("Repositorio: guarda, carga e ignora líneas dañadas", PruebasBuscaminas::repositorio);

        System.out.println("\nResultado: " + aprobadas + " aprobadas, " + fallidas + " fallidas.");
        if (fallidas > 0) {
            System.exit(1);
        }
    }

    // ------------------------------------------------------------------
    // Estructuras
    // ------------------------------------------------------------------

    private static void pilaLifo() {
        Pila<Integer> pila = new Pila<>();
        pila.apilar(1);
        pila.apilar(2);
        pila.apilar(3);
        igual(3, pila.tamano());
        igual(3, pila.verCima());
        igual(3, pila.desapilar());
        igual(2, pila.desapilar());
        igual(1, pila.desapilar());
        verdadero(pila.estaVacia());
    }

    private static void pilaVacia() {
        lanza(IllegalStateException.class, () -> new Pila<String>().desapilar());
        lanza(IllegalStateException.class, () -> new Pila<String>().verCima());
    }

    private static void colaFifo() {
        Cola<String> cola = new Cola<>();
        cola.encolar("a");
        cola.encolar("b");
        cola.encolar("c");
        igual("a", cola.verFrente());
        igual("a", cola.desencolar());
        igual("b", cola.desencolar());
        cola.encolar("d");
        igual("c", cola.desencolar());
        igual("d", cola.desencolar());
        verdadero(cola.estaVacia());
    }

    private static void colaVacia() {
        lanza(IllegalStateException.class, () -> new Cola<String>().desencolar());
    }

    private static void listaOperaciones() {
        ListaEnlazada<String> lista = new ListaEnlazada<>();
        lista.agregarAlFinal("b");
        lista.agregarAlFinal("c");
        lista.agregarAlInicio("a");
        igual("[a, b, c]", lista.toString());
        igual("b", lista.obtener(1));
        igual("c", lista.eliminar(2));
        lista.agregarAlFinal("d"); // comprueba que "ultimo" se actualizó al eliminar
        igual("[a, b, d]", lista.toString());
        igual("a", lista.eliminar(0));
        verdadero(lista.contiene("d"));
        verdadero(!lista.contiene("z"));
        igual(2, lista.tamano());
    }

    private static void listaIndiceInvalido() {
        ListaEnlazada<Integer> lista = new ListaEnlazada<>();
        lanza(IndexOutOfBoundsException.class, () -> lista.obtener(0));
        lista.agregarAlFinal(5);
        lanza(IndexOutOfBoundsException.class, () -> lista.eliminar(1));
        lanza(IndexOutOfBoundsException.class, () -> lista.obtener(-1));
    }

    // ------------------------------------------------------------------
    // Ordenamiento
    // ------------------------------------------------------------------

    private static Integer[] aleatorios(int n, long semilla) {
        Random r = new Random(semilla);
        Integer[] a = new Integer[n];
        for (int i = 0; i < n; i++) {
            a[i] = r.nextInt(1000) - 500;
        }
        return a;
    }

    private static void verificarOrdenado(Integer[] a) {
        for (int i = 1; i < a.length; i++) {
            verdadero(a[i - 1] <= a[i]);
        }
    }

    private static void quickSortAleatorio() {
        for (int n : new int[]{2, 10, 101, 5000}) {
            Integer[] a = aleatorios(n, n);
            QuickSort.ordenar(a, Integer::compare);
            verificarOrdenado(a);
        }
    }

    private static void quickSortBordes() {
        Integer[] vacio = {};
        QuickSort.ordenar(vacio, Integer::compare);
        Integer[] uno = {7};
        QuickSort.ordenar(uno, Integer::compare);
        igual(7, uno[0]);
        Integer[] iguales = {3, 3, 3, 3};
        QuickSort.ordenar(iguales, Integer::compare);
        verificarOrdenado(iguales);
        lanza(IllegalArgumentException.class, () -> QuickSort.ordenar((Integer[]) null, Integer::compare));
    }

    private static void mergeSortAleatorio() {
        for (int n : new int[]{0, 1, 2, 10, 101, 5000}) {
            Integer[] a = aleatorios(n, n + 7);
            MergeSort.ordenar(a, Integer::compare);
            verificarOrdenado(a);
        }
    }

    private static void mergeSortEstable() {
        // Se ordena por la letra; los números deben quedar en su orden original.
        String[] a = {"b1", "a1", "b2", "a2", "b3", "a3"};
        MergeSort.ordenar(a, (x, y) -> Character.compare(x.charAt(0), y.charAt(0)));
        igual("a1 a2 a3 b1 b2 b3", String.join(" ", a));
    }

    private static void ordenarLista() {
        ListaEnlazada<Integer> lista = new ListaEnlazada<>();
        for (int v : new int[]{5, 3, 9, 1, 7}) {
            lista.agregarAlFinal(v);
        }
        QuickSort.ordenar(lista, Integer::compare);
        igual("[1, 3, 5, 7, 9]", lista.toString());
        MergeSort.ordenar(lista, (x, y) -> Integer.compare(y, x));
        igual("[9, 7, 5, 3, 1]", lista.toString());
        lista.agregarAlFinal(0);
        igual(0, lista.obtener(5));
    }

    // ------------------------------------------------------------------
    // Tablero
    // ------------------------------------------------------------------

    private static void primerClicSeguro() {
        for (int semilla = 0; semilla < 200; semilla++) {
            Tablero t = new Tablero(9, 9, 10, new Random(semilla));
            int f = semilla % 9;
            int c = (semilla * 7) % 9;
            t.colocarMinas(f, c);
            for (int df = -1; df <= 1; df++) {
                for (int dc = -1; dc <= 1; dc++) {
                    if (t.estaDentro(f + df, c + dc)) {
                        verdadero(!t.getCasilla(f + df, c + dc).tieneMina());
                    }
                }
            }
        }
    }

    private static void cantidadMinas() {
        Tablero t = new Tablero(16, 30, 99, new Random(1));
        t.colocarMinas(8, 15);
        int minas = 0;
        for (int f = 0; f < 16; f++) {
            for (int c = 0; c < 30; c++) {
                if (t.getCasilla(f, c).tieneMina()) {
                    minas++;
                }
            }
        }
        igual(99, minas);
    }

    /**
     * Tablero 3x3 con una mina en la esquina (0,0):
     * <pre>
     *  *  1  0
     *  1  1  0
     *  0  0  0
     * </pre>
     */
    private static Tablero tableroEsquina() {
        Tablero t = new Tablero(3, 3, 1);
        t.colocarMinasEn(new int[][]{{0, 0}});
        return t;
    }

    private static void numerosAdyacentes() {
        Tablero t = tableroEsquina();
        igual(1, t.getCasilla(0, 1).getMinasAdyacentes());
        igual(1, t.getCasilla(1, 1).getMinasAdyacentes());
        igual(0, t.getCasilla(2, 2).getMinasAdyacentes());
    }

    private static void expansionRecursiva() {
        Tablero t = tableroEsquina();
        ListaEnlazada<Casilla> reveladas = t.revelar(2, 2, ModoExpansion.RECURSIVO);
        igual(8, reveladas.tamano());          // todas menos la mina
        verdadero(t.todasLibresReveladas());
        verdadero(t.getCasilla(0, 0).estaOculta());
    }

    private static void recursivoIgualCola() {
        for (int semilla = 0; semilla < 50; semilla++) {
            Tablero a = new Tablero(16, 16, 40, new Random(semilla));
            Tablero b = new Tablero(16, 16, 40, new Random(semilla));
            a.revelar(8, 8, ModoExpansion.RECURSIVO);
            b.revelar(8, 8, ModoExpansion.COLA);
            for (int f = 0; f < 16; f++) {
                for (int c = 0; c < 16; c++) {
                    igual(a.getCasilla(f, c).getEstado(), b.getCasilla(f, c).getEstado());
                }
            }
            igual(a.getLibresReveladas(), b.getLibresReveladas());
        }
    }

    private static void marcadaNoSeRevela() {
        Tablero t = tableroEsquina();
        verdadero(t.alternarMarca(1, 2));
        t.revelar(2, 2, ModoExpansion.RECURSIVO);
        verdadero(t.getCasilla(1, 2).estaMarcada());
        verdadero(!t.todasLibresReveladas());
        igual(0, t.revelar(1, 2, ModoExpansion.RECURSIVO).tamano());
    }

    private static void fueraDeRango() {
        Tablero t = tableroEsquina();
        lanza(IndexOutOfBoundsException.class, () -> t.getCasilla(3, 0));
        lanza(IndexOutOfBoundsException.class, () -> t.revelar(-1, 0, ModoExpansion.RECURSIVO));
        lanza(IllegalArgumentException.class, () -> new Tablero(3, 3, 9));
    }

    // ------------------------------------------------------------------
    // Juego
    // ------------------------------------------------------------------

    /** Juego fácil (9x9) con minas en la primera fila: (0,0)...(0,8) y (1,0). */
    private static Juego juegoConocido() {
        Juego juego = new Juego(Dificultad.FACIL, ModoExpansion.RECURSIVO);
        int[][] minas = new int[10][];
        for (int c = 0; c < 9; c++) {
            minas[c] = new int[]{0, c};
        }
        minas[9] = new int[]{1, 0};
        juego.getTablero().colocarMinasEn(minas);
        return juego;
    }

    private static void juegoPierde() {
        Juego juego = juegoConocido();
        juego.revelar(0, 4);
        igual(EstadoJuego.PERDIDO, juego.getEstado());
        verdadero(juego.getMinaExplotada() == juego.getTablero().getCasilla(0, 4));
        igual(0, juego.revelar(5, 5).tamano()); // no se puede seguir jugando
    }

    private static void juegoGana() {
        Juego juego = juegoConocido();
        juego.revelar(8, 8);
        igual(EstadoJuego.GANADO, juego.getEstado());
        verdadero(!juego.puedeDeshacer());
    }

    private static void deshacerDerrota() {
        Juego juego = juegoConocido();
        juego.revelar(1, 1);              // casilla con número
        juego.revelar(0, 0);              // mina
        igual(EstadoJuego.PERDIDO, juego.getEstado());
        verdadero(juego.deshacer());
        igual(EstadoJuego.JUGANDO, juego.getEstado());
        verdadero(juego.getTablero().getCasilla(0, 0).estaOculta());
        verdadero(juego.getTablero().getCasilla(1, 1).estaRevelada());
        igual(1, juego.getDeshaceres());
        juego.revelar(8, 8);
        igual(EstadoJuego.GANADO, juego.getEstado());
    }

    private static void deshacerBandera() {
        Juego juego = juegoConocido();
        verdadero(juego.alternarMarca(0, 0));
        igual(9, juego.getMinasRestantes());
        verdadero(juego.deshacer());
        igual(10, juego.getMinasRestantes());
        verdadero(!juego.deshacer()); // pila vacía
    }

    private static void puntaje() {
        Juego juego = juegoConocido();
        juego.revelar(1, 1);
        juego.avanzarSegundo();
        juego.avanzarSegundo();
        juego.alternarMarca(0, 0);
        juego.deshacer();
        juego.revelar(8, 8);
        // 10 minas · 100 − 2 s · 5 − 1 deshacer · 100 = 890
        igual(890, juego.calcularPuntaje());
    }

    // ------------------------------------------------------------------
    // Validaciones y persistencia
    // ------------------------------------------------------------------

    private static void dificultadInvalida() {
        lanza(IllegalArgumentException.class, () -> Dificultad.personalizada(2, 10, 5));
        lanza(IllegalArgumentException.class, () -> Dificultad.personalizada(10, 50, 5));
        lanza(IllegalArgumentException.class, () -> Dificultad.personalizada(5, 5, 17));
        lanza(IllegalArgumentException.class, () -> Dificultad.personalizada(5, 5, 0));
        igual(16, Dificultad.personalizada(5, 5, 16).getMinas());
    }

    private static void registroLinea() {
        RegistroPartida r = new RegistroPartida("Ana;María", "Fácil", RegistroPartida.Resultado.GANADA,
                42, 30, 1, 690, "2026-12-07 10:00");
        RegistroPartida copia = RegistroPartida.desdeLinea(r.aLinea());
        igual("Ana,María", copia.getNombre());
        igual("Fácil", copia.getDificultad());
        igual(42, copia.getSegundos());
        igual(690, copia.getPuntaje());
        igual("2026-12-07 10:00", copia.getFecha());
        verdadero(copia.esGanada());
    }

    private static void registroMalFormado() {
        lanza(IllegalArgumentException.class, () -> RegistroPartida.desdeLinea("a;b;c"));
        lanza(IllegalArgumentException.class,
                () -> RegistroPartida.desdeLinea("Ana;Fácil;GANADA;xx;1;0;10;2026-01-01 00:00"));
        lanza(IllegalArgumentException.class,
                () -> RegistroPartida.desdeLinea("Ana;Fácil;EMPATE;1;1;0;10;2026-01-01 00:00"));
    }

    private static void nombreInvalido() {
        lanza(IllegalArgumentException.class, () -> RegistroPartida.limpiarNombre("   "));
        lanza(IllegalArgumentException.class, () -> RegistroPartida.limpiarNombre(null));
        lanza(IllegalArgumentException.class, () -> RegistroPartida.limpiarNombre("123456789012345678901"));
        igual("Luis", RegistroPartida.limpiarNombre("  Luis "));
    }

    private static RegistroPartida registro(String nombre, String dif, boolean ganada, int seg, int pts) {
        return new RegistroPartida(nombre, dif, ganada ? RegistroPartida.Resultado.GANADA
                : RegistroPartida.Resultado.PERDIDA, seg, 10, 0, pts, "2026-12-0" + (seg % 9 + 1) + " 10:00");
    }

    private static void rankingFiltra() {
        ListaEnlazada<RegistroPartida> historial = new ListaEnlazada<>();
        historial.agregarAlFinal(registro("Carla", "Fácil", true, 50, 750));
        historial.agregarAlFinal(registro("Beto", "Fácil", false, 5, 0));
        historial.agregarAlFinal(registro("Ana", "Fácil", true, 30, 850));
        historial.agregarAlFinal(registro("Dani", "Medio", true, 100, 3500));

        ListaEnlazada<RegistroPartida> faciles = Ranking.filtrarGanadas(historial, "Fácil");
        igual(2, faciles.tamano());
        Ranking.ordenar(faciles, CriterioOrden.TIEMPO);
        igual("Ana", faciles.obtener(0).getNombre());

        ListaEnlazada<RegistroPartida> todas = Ranking.filtrarGanadas(historial, Ranking.TODAS);
        igual(3, todas.tamano());
        Ranking.ordenar(todas, CriterioOrden.PUNTAJE);
        igual("Dani", todas.obtener(0).getNombre());
        Ranking.ordenar(todas, CriterioOrden.NOMBRE);
        igual("Ana", todas.obtener(0).getNombre());
        igual("Dani", todas.obtener(2).getNombre());
    }

    private static void repositorio() throws Exception {
        File archivo = File.createTempFile("partidas", ".txt");
        archivo.deleteOnExit();
        try (Writer w = new OutputStreamWriter(new FileOutputStream(archivo), StandardCharsets.UTF_8)) {
            w.write("línea dañada\n\n");
        }
        RepositorioPartidas repo = new RepositorioPartidas(archivo.getPath());
        repo.guardar(registro("Ana", "Fácil", true, 30, 850));
        repo.guardar(registro("Beto", "Difícil", false, 12, 0));

        ListaEnlazada<RegistroPartida> cargadas = repo.cargarTodas();
        igual(2, cargadas.tamano());
        igual(1, repo.getLineasInvalidas());
        igual("Ana", cargadas.obtener(0).getNombre());
        igual("Difícil", cargadas.obtener(1).getDificultad());

        repo.borrarTodo();
        igual(0, repo.cargarTodas().tamano());
    }

    // ------------------------------------------------------------------
    // Mini framework de aserciones
    // ------------------------------------------------------------------

    private static void probar(String nombre, Prueba prueba) {
        try {
            prueba.ejecutar();
            aprobadas++;
            System.out.println("  [OK]    " + nombre);
        } catch (Throwable e) {
            fallidas++;
            System.out.println("  [FALLA] " + nombre + " -> " + e);
        }
    }

    private static void igual(Object esperado, Object obtenido) {
        if (esperado == null ? obtenido != null : !esperado.equals(obtenido)) {
            throw new AssertionError("se esperaba <" + esperado + "> pero se obtuvo <" + obtenido + ">");
        }
    }

    private static void verdadero(boolean condicion) {
        if (!condicion) {
            throw new AssertionError("la condición debía ser verdadera");
        }
    }

    private static void lanza(Class<? extends Throwable> tipo, Prueba prueba) {
        try {
            prueba.ejecutar();
        } catch (Throwable e) {
            if (tipo.isInstance(e)) {
                return;
            }
            throw new AssertionError("se esperaba " + tipo.getSimpleName() + " pero se lanzó " + e);
        }
        throw new AssertionError("se esperaba " + tipo.getSimpleName() + " y no se lanzó nada");
    }
}
