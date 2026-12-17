package es.medac.handshake.cliente;

import es.medac.handshake.comun.Protocolo;
import es.medac.handshake.comun.Protocolo.Rol;

import javax.swing.SwingUtilities;

/**
 * MUDO (Cirugía de urgencia): tiene la hoja de intervención (qué objetos sacar y en
 * qué orden), pero NO ve al paciente. No puede hablar: se lo explica al Sordo con gestos.
 */
public class ClienteMudo extends ClienteVisual {

    public ClienteMudo(String[] args) {
        super(Rol.MUDO, args, "MUDO · Explica al Sordo con gestos qué hay que extraer", new PanelOrden());
        conectar();
    }

    @Override
    protected void recibir(String tipo, String datos) {
        if (Protocolo.GOAL.equals(tipo)) {
            panel.setDatos(datos);
        } else {
            recibirComun(tipo, datos);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ClienteMudo(args).setVisible(true));
    }
}
