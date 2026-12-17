package es.medac.handshake.servidor;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * Silueta del paciente para «Cirugía de urgencia».
 *
 * Mapa fijo, un carácter por casilla:
 *   '#'  fuera del cuerpo / borde de la herida (tocarlo es un error)
 *   '.'  tejido: la pinza se puede mover por aquí
 *   minúscula: órgano vital (tocarlo es un error)
 *       b cerebro · p pulmón · c corazón · h hígado · e estómago · i intestino
 *
 * Los cuerpos extraños (ver {@link es.medac.handshake.comun.Objeto}) se colocan al azar
 * sobre casillas de tejido alcanzables desde la entrada (el cuello).
 */
public final class Cuerpo {

    public static final char FUERA = '#';
    public static final char TEJIDO = '.';

    private static final String[] MAPA = {
            "######...######",
            "#####.....#####",
            "#####.bbb.#####",
            "#####.....#####",
            "######...######",
            "##...........##",
            "#.............#",
            "#..#pp...pp#..#",
            "#..#pp.c.pp#..#",
            "#..#pp...pp#..#",
            "#..#.......#..#",
            "#..#.hh.ee.#..#",
            "#..#.hh.ee.#..#",
            "#..#.......#..#",
            "##.#.iiiii.#.##",
            "####.iiiii.####",
            "####.......####",
            "####...#...####",
            "####...#...####",
            "####...#...####",
            "####...#...####",
            "###....#....###",
    };

    /** Casilla donde empieza la pinza (el cuello). */
    public static final int INICIO_FILA = 4;
    public static final int INICIO_COL = 7;

    private Cuerpo() {
    }

    public static int filas() {
        return MAPA.length;
    }

    public static int columnas() {
        return MAPA[0].length();
    }

    /** Carácter del mapa. Fuera de los límites devuelve FUERA. */
    public static char en(int fila, int col) {
        if (fila < 0 || fila >= filas() || col < 0 || col >= columnas()) {
            return FUERA;
        }
        return MAPA[fila].charAt(col);
    }

    public static boolean esBorde(int fila, int col) {
        return en(fila, col) == FUERA;
    }

    public static boolean esOrgano(int fila, int col) {
        return Character.isLowerCase(en(fila, col));
    }

    public static boolean esTejido(int fila, int col) {
        return en(fila, col) == TEJIDO;
    }

    /**
     * Casillas de tejido a las que se puede llegar desde el inicio sin tocar bordes
     * ni órganos (búsqueda en anchura). Así nunca ponemos un objeto inalcanzable.
     */
    public static List<int[]> tejidoAlcanzable() {
        boolean[][] visto = new boolean[filas()][columnas()];
        List<int[]> resultado = new ArrayList<>();
        Deque<int[]> cola = new ArrayDeque<>();
        cola.add(new int[]{INICIO_FILA, INICIO_COL});
        visto[INICIO_FILA][INICIO_COL] = true;
        int[][] pasos = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
        while (!cola.isEmpty()) {
            int[] actual = cola.poll();
            resultado.add(actual);
            for (int[] p : pasos) {
                int f = actual[0] + p[0];
                int c = actual[1] + p[1];
                if (esTejido(f, c) && !visto[f][c]) {
                    visto[f][c] = true;
                    cola.add(new int[]{f, c});
                }
            }
        }
        return resultado;
    }
}
