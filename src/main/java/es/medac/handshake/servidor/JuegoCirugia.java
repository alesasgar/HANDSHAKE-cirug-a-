package es.medac.handshake.servidor;

import es.medac.handshake.comun.Objeto;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Temática «Cirugía de urgencia».
 *
 * Dentro del paciente hay {@value #EN_CUERPO} cuerpos extraños. Solo {@value #A_EXTRAER}
 * hay que sacarlos, y en un orden concreto; el resto son señuelos que no se deben tocar.
 * - El MUDO sabe qué objetos hay que extraer y en qué orden (pero no ve el cuerpo).
 * - El SORDO ve el cuerpo, los órganos, los bordes, los objetos y la pinza (pero no el orden).
 * - El CIEGO mueve la pinza con las flechas y extrae con ESPACIO.
 *
 * Son errores (restan tiempo): tocar un borde, tocar un órgano, extraer el objeto que
 * no toca y cortar en una casilla vacía. Al tocar un borde o un órgano la pinza no se mueve.
 *
 * Formato de tablero() (lo recibe SOLO el Sordo):
 *   fila,col,EVENTO;fila/fila/.../fila
 *   fila,col  posición de la pinza
 *   EVENTO    lo que acaba de pasar: NADA, OK, BORDE, ORGANO, EQUIVOCADO, VACIO
 *   filas     el mapa de {@link Cuerpo} con la letra de cada objeto encima del tejido
 *
 * Formato de objetivo() (lo recibe SOLO el Mudo):
 *   B,V,A,M;n   letras de los objetos en orden de extracción ; cuántos van extraídos
 */
public class JuegoCirugia implements Juego {

    public static final int EN_CUERPO = 10;
    public static final int A_EXTRAER = 4;
    /** Los objetos no se colocan tan cerca de la entrada (distancia Manhattan). */
    private static final int DISTANCIA_MINIMA_INICIO = 3;

    /** Último evento, para que el panel del Sordo lo muestre. */
    public enum Evento {NADA, OK, BORDE, ORGANO, EQUIVOCADO, VACIO}

    private final Random azar;
    private final char[][] objetos = new char[Cuerpo.filas()][Cuerpo.columnas()];
    private final List<Objeto> orden = new ArrayList<>();
    private int extraidos;
    private int pinzaFila;
    private int pinzaCol;
    private Evento evento = Evento.NADA;

    public JuegoCirugia() {
        this(new Random());
    }

    /** Con semilla fija para los tests. */
    public JuegoCirugia(Random azar) {
        this.azar = azar;
        reiniciar();
    }

    @Override
    public void reiniciar() {
        for (char[] fila : objetos) {
            Arrays.fill(fila, '\0');
        }
        pinzaFila = Cuerpo.INICIO_FILA;
        pinzaCol = Cuerpo.INICIO_COL;
        extraidos = 0;
        evento = Evento.NADA;

        // Elegimos qué objetos aparecen: los A_EXTRAER primeros son el pedido, el resto señuelos
        List<Objeto> elegidos = new ArrayList<>(Arrays.asList(Objeto.values()));
        Collections.shuffle(elegidos, azar);
        elegidos = elegidos.subList(0, EN_CUERPO);
        orden.clear();
        orden.addAll(elegidos.subList(0, A_EXTRAER));

        // Casillas posibles: tejido alcanzable y no pegado a la entrada
        List<int[]> libres = new ArrayList<>();
        for (int[] casilla : Cuerpo.tejidoAlcanzable()) {
            int distancia = Math.abs(casilla[0] - Cuerpo.INICIO_FILA) + Math.abs(casilla[1] - Cuerpo.INICIO_COL);
            if (distancia >= DISTANCIA_MINIMA_INICIO) {
                libres.add(casilla);
            }
        }
        Collections.shuffle(libres, azar);
        for (int i = 0; i < elegidos.size(); i++) {
            int[] casilla = libres.get(i);
            objetos[casilla[0]][casilla[1]] = elegidos.get(i).letra();
        }
    }

    @Override
    public String tablero() {
        StringBuilder sb = new StringBuilder();
        sb.append(pinzaFila).append(',').append(pinzaCol).append(',').append(evento).append(';');
        for (int f = 0; f < Cuerpo.filas(); f++) {
            if (f > 0) {
                sb.append('/');
            }
            for (int c = 0; c < Cuerpo.columnas(); c++) {
                sb.append(objetos[f][c] != '\0' ? objetos[f][c] : Cuerpo.en(f, c));
            }
        }
        return sb.toString();
    }

    @Override
    public String objetivo() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < orden.size(); i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(orden.get(i).letra());
        }
        return sb.append(';').append(extraidos).toString();
    }

    @Override
    public Resultado aplicarAccion(String accion) {
        switch (accion.trim().toUpperCase()) {
            case "UP":
                return mover(-1, 0);
            case "DOWN":
                return mover(1, 0);
            case "LEFT":
                return mover(0, -1);
            case "RIGHT":
                return mover(0, 1);
            case "PRESS":
                return extraer();
            default:
                evento = Evento.NADA;
                return Resultado.NADA;
        }
    }

    private Resultado mover(int df, int dc) {
        int f = pinzaFila + df;
        int c = pinzaCol + dc;
        if (Cuerpo.esBorde(f, c)) {
            evento = Evento.BORDE;
            return Resultado.FALLO;
        }
        if (Cuerpo.esOrgano(f, c)) {
            evento = Evento.ORGANO;
            return Resultado.FALLO;
        }
        pinzaFila = f;
        pinzaCol = c;
        evento = Evento.NADA;
        return Resultado.NADA;
    }

    private Resultado extraer() {
        char aqui = objetos[pinzaFila][pinzaCol];
        if (aqui == '\0') {
            evento = Evento.VACIO;
            return Resultado.FALLO;
        }
        if (aqui != orden.get(extraidos).letra()) {
            evento = Evento.EQUIVOCADO;
            return Resultado.FALLO;
        }
        objetos[pinzaFila][pinzaCol] = '\0';
        extraidos++;
        evento = Evento.OK;
        return extraidos == orden.size() ? Resultado.VICTORIA : Resultado.ACIERTO;
    }
}
