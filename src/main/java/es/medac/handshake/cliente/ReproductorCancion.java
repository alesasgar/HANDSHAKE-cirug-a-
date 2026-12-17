package es.medac.handshake.cliente;

import javazoom.jl.player.AudioDevice;
import javazoom.jl.player.FactoryRegistry;
import javazoom.jl.player.Player;

import java.io.BufferedInputStream;
import java.io.InputStream;

/**
 * Reproduce una canción MP3 del classpath (src/main/resources) en un hilo aparte.
 *
 * La usa el SORDO: suena por sus auriculares desde que empieza la partida hasta que
 * termina (victoria, derrota o "Nueva partida"). Si la partida dura más que la canción,
 * vuelve a empezar, para que el Sordo nunca oiga lo que se dice en la mesa.
 *
 * El MP3 se decodifica con JLayer (javazoom), porque Java no reproduce MP3 por sí solo.
 */
public class ReproductorCancion {

    private final String recurso;
    private Player reproductor;
    /** Cada llamada a empezar() abre una "generación"; los hilos de generaciones viejas se paran solos. */
    private int generacion;

    /** @param recurso ruta dentro del classpath, p. ej. "/audio/sordo.mp3" */
    public ReproductorCancion(String recurso) {
        this.recurso = recurso;
    }

    /** Empieza la canción desde el principio (si ya sonaba, la reinicia). */
    public synchronized void empezar() {
        parar();
        int mia = ++generacion;
        Thread hilo = new Thread(() -> sonar(mia), "cancion-sordo");
        hilo.setDaemon(true);
        hilo.start();
    }

    /** Para la canción. No pasa nada si no estaba sonando. */
    public synchronized void parar() {
        generacion++;
        if (reproductor != null) {
            reproductor.close();
            reproductor = null;
        }
    }

    public synchronized boolean sonando() {
        return reproductor != null;
    }

    private void sonar(int mia) {
        while (true) {
            Player p;
            InputStream in = ReproductorCancion.class.getResourceAsStream(recurso);
            if (in == null) {
                System.err.println("[cancion] No se encuentra " + recurso);
                return;
            }
            try {
                p = new Player(new BufferedInputStream(in), crearDispositivo());
            } catch (Exception e) {
                System.err.println("[cancion] No se puede reproducir (¿hay salida de audio?): " + e.getMessage());
                cerrar(in);
                return;
            }
            synchronized (this) {
                if (mia != generacion) { // nos han parado mientras abríamos el fichero
                    p.close();
                    return;
                }
                reproductor = p;
            }
            try {
                p.play(); // bloquea hasta el final de la canción o hasta close()
            } catch (Exception e) {
                synchronized (this) {
                    if (mia != generacion) {
                        return; // close() desde otro hilo ha cortado la canción: es lo esperado
                    }
                    // fallo real (p. ej. sin tarjeta de sonido): no reintentamos en bucle
                    System.err.println("[cancion] Error reproduciendo " + recurso + ": " + e.getMessage());
                    reproductor = null;
                    return;
                }
            }
            synchronized (this) {
                if (mia != generacion) {
                    return; // parada desde fuera (fin de partida)
                }
                reproductor = null; // la canción ha terminado sola: vuelve a empezar
            }
        }
    }

    /** Dispositivo de audio por defecto del sistema. Protegido para poder sustituirlo en pruebas. */
    protected AudioDevice crearDispositivo() throws Exception {
        return FactoryRegistry.systemRegistry().createAudioDevice();
    }

    private static void cerrar(InputStream in) {
        try {
            in.close();
        } catch (Exception ignorada) {
            // nada que hacer
        }
    }
}
