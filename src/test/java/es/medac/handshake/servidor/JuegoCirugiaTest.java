package es.medac.handshake.servidor;

import es.medac.handshake.comun.Objeto;
import es.medac.handshake.servidor.Juego.Resultado;
import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas de la lógica de «Cirugía de urgencia» sin red: se juega contra la clase
 * JuegoCirugia leyendo solo lo que recibirían el Sordo (tablero) y el Mudo (objetivo).
 */
class JuegoCirugiaTest {

    private static final String[] ORDENES = {"UP", "DOWN", "LEFT", "RIGHT"};
    private static final int[][] PASOS = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};

    // ------------------------------------------------------------ lectura de mensajes

    private static int[] pinza(JuegoCirugia juego) {
        String[] cab = juego.tablero().split(";")[0].split(",");
        return new int[]{Integer.parseInt(cab[0]), Integer.parseInt(cab[1])};
    }

    private static String evento(JuegoCirugia juego) {
        return juego.tablero().split(";")[0].split(",")[2];
    }

    private static String[] mapa(JuegoCirugia juego) {
        return juego.tablero().split(";")[1].split("/");
    }

    private static int[] buscar(String[] mapa, char letra) {
        for (int f = 0; f < mapa.length; f++) {
            int c = mapa[f].indexOf(letra);
            if (c >= 0) {
                return new int[]{f, c};
            }
        }
        return null;
    }

    /** Camino más corto (lista de órdenes) sin tocar bordes ni órganos. */
    private static List<String> camino(String[] mapa, int[] desde, int[] hasta) {
        int filas = mapa.length;
        int cols = mapa[0].length();
        int[][] previo = new int[filas * cols][];
        String[] orden = new String[filas * cols];
        boolean[] visto = new boolean[filas * cols];
        Deque<int[]> cola = new ArrayDeque<>();
        cola.add(desde);
        visto[desde[0] * cols + desde[1]] = true;
        while (!cola.isEmpty()) {
            int[] a = cola.poll();
            if (a[0] == hasta[0] && a[1] == hasta[1]) {
                break;
            }
            for (int i = 0; i < 4; i++) {
                int f = a[0] + PASOS[i][0];
                int c = a[1] + PASOS[i][1];
                if (f < 0 || f >= filas || c < 0 || c >= cols) {
                    continue;
                }
                char ch = mapa[f].charAt(c);
                if (ch == '#' || Character.isLowerCase(ch) || visto[f * cols + c]) {
                    continue;
                }
                visto[f * cols + c] = true;
                previo[f * cols + c] = a;
                orden[f * cols + c] = ORDENES[i];
                cola.add(new int[]{f, c});
            }
        }
        List<String> resultado = new ArrayList<>();
        int[] actual = hasta;
        while (actual[0] != desde[0] || actual[1] != desde[1]) {
            int k = actual[0] * cols + actual[1];
            assertNotNull(previo[k], "Objeto inalcanzable");
            resultado.add(0, orden[k]);
            actual = previo[k];
        }
        return resultado;
    }

    private static void irA(JuegoCirugia juego, int[] destino) {
        for (String o : camino(mapa(juego), pinza(juego), destino)) {
            assertEquals(Resultado.NADA, juego.aplicarAccion(o));
        }
    }

    // ------------------------------------------------------------ pruebas

    @Test
    void sePuedeGanarSinErroresEnCualquierPartida() {
        for (int semilla = 0; semilla < 200; semilla++) {
            JuegoCirugia juego = new JuegoCirugia(new Random(semilla));
            String[] letras = juego.objetivo().split(";")[0].split(",");
            assertEquals(JuegoCirugia.A_EXTRAER, letras.length);
            for (int i = 0; i < letras.length; i++) {
                int[] objetivo = buscar(mapa(juego), letras[i].charAt(0));
                assertNotNull(objetivo, "El objeto del pedido tiene que estar en el cuerpo");
                irA(juego, objetivo);
                Resultado r = juego.aplicarAccion("PRESS");
                assertEquals(i == letras.length - 1 ? Resultado.VICTORIA : Resultado.ACIERTO, r);
                assertEquals(String.valueOf(i + 1), juego.objetivo().split(";")[1]);
            }
        }
    }

    @Test
    void hayObjetosSenueloEnElCuerpo() {
        JuegoCirugia juego = new JuegoCirugia(new Random(7));
        String tablero = juego.tablero().split(";")[1];
        int objetos = 0;
        for (char ch : tablero.toCharArray()) {
            if (Objeto.deLetra(ch) != null) {
                objetos++;
            }
        }
        assertEquals(JuegoCirugia.EN_CUERPO, objetos);
    }

    @Test
    void tocarElBordeEsErrorYLaPinzaNoSeMueve() {
        JuegoCirugia juego = new JuegoCirugia(new Random(1));
        // en el cuello (4,7) a izquierda y derecha quedan 6 y 8: tejido; 5 y 9 son borde
        juego.aplicarAccion("LEFT");
        int[] antes = pinza(juego);
        assertEquals(Resultado.FALLO, juego.aplicarAccion("LEFT"));
        assertEquals("BORDE", evento(juego));
        int[] despues = pinza(juego);
        assertEquals(antes[0], despues[0]);
        assertEquals(antes[1], despues[1]);
    }

    @Test
    void tocarUnOrganoEsError() {
        JuegoCirugia juego = new JuegoCirugia(new Random(1));
        // del cuello (4,7) subiendo: (3,7) tejido y (2,7) cerebro
        juego.aplicarAccion("UP");
        assertEquals(Resultado.FALLO, juego.aplicarAccion("UP"));
        assertEquals("ORGANO", evento(juego));
    }

    @Test
    void extraerElObjetoQueNoTocaEsError() {
        JuegoCirugia juego = new JuegoCirugia(new Random(3));
        String segundo = juego.objetivo().split(";")[0].split(",")[1];
        irA(juego, buscar(mapa(juego), segundo.charAt(0)));
        assertEquals(Resultado.FALLO, juego.aplicarAccion("PRESS"));
        assertEquals("EQUIVOCADO", evento(juego));
        assertNotNull(buscar(mapa(juego), segundo.charAt(0)), "El objeto equivocado no se extrae");
    }

    @Test
    void cortarEnVacioEsError() {
        JuegoCirugia juego = new JuegoCirugia(new Random(5));
        assertEquals(Resultado.FALLO, juego.aplicarAccion("PRESS")); // en el cuello nunca hay objetos
        assertEquals("VACIO", evento(juego));
    }

    @Test
    void asimetriaElTableroNoDiceElOrdenYElObjetivoNoDiceDondeEstan() {
        JuegoCirugia juego = new JuegoCirugia(new Random(11));
        String objetivo = juego.objetivo();
        assertFalse(objetivo.contains("/"), "El objetivo no lleva el mapa");
        assertFalse(objetivo.contains("#"), "El objetivo no lleva el mapa");
        String tablero = juego.tablero();
        assertFalse(tablero.contains(objetivo.split(";")[0]), "El tablero no lleva la lista ordenada");
    }

    @Test
    void cadaObjetoTieneSuImagenYUnaLetraDistinta() {
        java.util.Set<Character> letras = new java.util.HashSet<>();
        for (Objeto o : Objeto.values()) {
            assertNotNull(getClass().getResource(o.imagen()), "Falta la imagen " + o.imagen());
            assertTrue(letras.add(o.letra()), "Letra repetida: " + o.letra());
            assertTrue(Character.isUpperCase(o.letra()), "La letra tiene que ser mayúscula: " + o.letra());
        }
        assertTrue(Objeto.values().length >= JuegoCirugia.EN_CUERPO, "Hacen falta al menos EN_CUERPO objetos");
    }

    @Test
    void reiniciarDejaLaPartidaComoNueva() {
        JuegoCirugia juego = new JuegoCirugia(new Random(2));
        juego.aplicarAccion("DOWN");
        juego.aplicarAccion("PRESS");
        juego.reiniciar();
        assertTrue(juego.tablero().startsWith(Cuerpo.INICIO_FILA + "," + Cuerpo.INICIO_COL + ",NADA;"));
        assertTrue(juego.objetivo().endsWith(";0"));
    }
}
