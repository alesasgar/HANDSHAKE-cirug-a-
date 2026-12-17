package es.medac.handshake.cliente;

import javax.swing.JPanel;

/**
 * Panel central del SORDO y del MUDO. Cada temática pinta su propio panel
 * a partir de la línea de texto que manda el servidor (BOARD o GOAL).
 */
public abstract class PanelJuego extends JPanel {

    /** Recibe los datos del servidor (o "" para dejar el panel vacío) y repinta. */
    public abstract void setDatos(String datos);
}
