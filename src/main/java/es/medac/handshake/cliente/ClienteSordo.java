package es.medac.handshake.cliente;

import es.medac.handshake.comun.Protocolo;
import es.medac.handshake.comun.Protocolo.Rol;

import javax.swing.SwingUtilities;

/**
 * SORDO (Cirugía de urgencia): ve al paciente, los órganos, los bordes, los cuerpos
 * extraños y la pinza, pero NO sabe qué objetos hay que extraer ni en qué orden.
 * Lleva auriculares: mientras dura la partida suena la canción del juego, así que
 * entiende al Mudo por gestos y da instrucciones habladas al Ciego.
 */
public class ClienteSordo extends ClienteVisual {

    private final ReproductorCancion cancion = new ReproductorCancion("/audio/sordo.mp3");

    public ClienteSordo(String[] args) {
        super(Rol.SORDO, args, "SORDO · Guía la pinza del Ciego con la voz", new PanelCuerpo());
        conectar();
    }

    @Override
    protected void recibir(String tipo, String datos) {
        switch (tipo) {
            case Protocolo.BOARD:
                panel.setDatos(datos);
                return;
            case Protocolo.STARTED:
                // empieza la partida (o se reanuda tras una caída): la canción empieza desde el principio
                cancion.empezar();
                break;
            case Protocolo.END:
                // victoria o derrota: se acaba la canción
                cancion.parar();
                break;
            case Protocolo.STATE:
                // "Nueva partida" a mitad de juego o se ha ido un jugador: silencio hasta el próximo STARTED
                if ("LISTOS".equals(datos) || "ESPERANDO_JUGADORES".equals(datos)) {
                    cancion.parar();
                }
                break;
            default:
                break;
        }
        recibirComun(tipo, datos);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ClienteSordo(args).setVisible(true));
    }
}
